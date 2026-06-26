package com.smarttimetable.service;

import com.smarttimetable.dao.SectionDao;
import com.smarttimetable.dao.TimetableSlotDao;
import com.smarttimetable.model.Section;
import com.smarttimetable.model.TimetableSlot;
import com.smarttimetable.util.JsonWriter;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

/**
 * Module 8 — Export: PDF, Excel, and JSON.
 *
 * "Print" is intentionally NOT implemented here — it is a pure frontend
 * concern (the browser's native print dialog rendering the already-visible
 * HTML timetable grid via CSS @media print rules). Implementing it on the
 * backend would mean generating a SECOND rendering of the same data for no
 * real benefit, so frontend/js/utils/printHelper.js handles it directly.
 *
 * PDF uses Apache PDFBox, Excel uses Apache POI — both standard, widely
 * used libraries for exactly this kind of task (see README Setup Guide for
 * how to add them to the classpath).
 */
public class ExportService {

    private static final String[] DAY_LABELS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};

    private final TimetableSlotDao timetableSlotDao = new TimetableSlotDao();
    private final SectionDao sectionDao = new SectionDao();

    /** Module 8 — JSON export: a clean, complete machine-readable dump of one timetable version. */
    public String exportToJson(int timetableVersionId) throws SQLException {
        List<TimetableSlot> slots = timetableSlotDao.findByVersionId(timetableVersionId);

        List<Object> slotList = new ArrayList<>();
        for (TimetableSlot slot : slots) {
            Map<String, Object> slotMap = new LinkedHashMap<>();
            slotMap.put("day", DAY_LABELS[slot.getDayIndex()]);
            slotMap.put("dayIndex", slot.getDayIndex());
            slotMap.put("period", slot.getPeriodIndex());
            slotMap.put("subject", slot.getSubjectName());
            slotMap.put("faculty", slot.getFacultyName());
            slotMap.put("isLabBlockStart", slot.isLabBlockStart());
            slotList.add(slotMap);
        }

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("timetableVersionId", timetableVersionId);
        root.put("slots", slotList);

        return JsonWriter.toJson(root);
    }

    /**
     * Module 8 — Excel export: writes a proper weekly grid (days as rows,
     * periods as columns) into a real .xlsx workbook using Apache POI.
     */
    public byte[] exportToExcel(int timetableVersionId) throws SQLException, IOException {
        int sectionId = resolveSectionIdForVersion(timetableVersionId);
        Section section = sectionDao.findById(sectionId);
        List<TimetableSlot> slots = timetableSlotDao.findByVersionId(timetableVersionId);

        Map<Integer, TimetableSlot> lookup = buildSlotLookup(slots);
        int maxPeriod = slots.stream().mapToInt(TimetableSlot::getPeriodIndex).max().orElse(6);

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Timetable");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Header row: blank corner cell + one column per period
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue(section != null ? section.getDisplayLabel() : "Timetable");
            headerRow.getCell(0).setCellStyle(headerStyle);
            for (int period = 0; period <= maxPeriod; period++) {
                Cell cell = headerRow.createCell(period + 1);
                cell.setCellValue("Period " + (period + 1));
                cell.setCellStyle(headerStyle);
            }

            // One row per working day
            for (int day = 0; day < 5; day++) {
                Row row = sheet.createRow(day + 1);
                Cell dayCell = row.createCell(0);
                dayCell.setCellValue(DAY_LABELS[day]);
                dayCell.setCellStyle(headerStyle);

                for (int period = 0; period <= maxPeriod; period++) {
                    TimetableSlot slot = lookup.get(encodeKey(day, period));
                    String text = "-";
                    if (slot != null) {
                        String subjectPart = slot.getSubjectName() != null ? slot.getSubjectName() : "Free";
                        String facultyPart = slot.getFacultyName() != null ? (" (" + slot.getFacultyName() + ")") : "";
                        text = subjectPart + facultyPart;
                    }
                    row.createCell(period + 1).setCellValue(text);
                }
            }

            for (int col = 0; col <= maxPeriod + 1; col++) {
                sheet.autoSizeColumn(col);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * Module 8 — PDF export: renders the same weekly grid as a simple,
     * readable table using Apache PDFBox's low-level content stream API.
     */
    public byte[] exportToPdf(int timetableVersionId) throws SQLException, IOException {
        int sectionId = resolveSectionIdForVersion(timetableVersionId);
        Section section = sectionDao.findById(sectionId);
        List<TimetableSlot> slots = timetableSlotDao.findByVersionId(timetableVersionId);

        Map<Integer, TimetableSlot> lookup = buildSlotLookup(slots);
        int maxPeriod = slots.stream().mapToInt(TimetableSlot::getPeriodIndex).max().orElse(6);
        int columnCount = maxPeriod + 2; // day-label column + one per period

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            // Build a landscape page explicitly (swap A4's width/height) rather than relying on
            // a page-rotation flag, which only changes how viewers DISPLAY the page and would
            // throw off all the width/height math used below to lay out the grid.
            PDRectangle a4Portrait = PDRectangle.A4;
            PDRectangle landscapeA4 = new PDRectangle(a4Portrait.getHeight(), a4Portrait.getWidth());
            PDPage page = new PDPage(landscapeA4);
            document.addPage(page);

            float margin = 30f;
            float pageWidth = page.getMediaBox().getWidth() - 2 * margin;
            float columnWidth = pageWidth / columnCount;
            float rowHeight = 28f;
            float startY = page.getMediaBox().getHeight() - margin;

            PDType1Font titleFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font bodyFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(titleFont, 14);
                content.newLineAtOffset(margin, startY);
                content.showText(sanitizeForPdf("Timetable - " + (section != null ? section.getDisplayLabel() : "Section " + sectionId)));
                content.endText();

                float gridTop = startY - 25f;

                // Header row
                drawCell(content, bodyFont, margin, gridTop, columnWidth, rowHeight, "", true);
                for (int period = 0; period <= maxPeriod; period++) {
                    drawCell(content, bodyFont, margin + columnWidth * (period + 1), gridTop, columnWidth, rowHeight,
                            "Period " + (period + 1), true);
                }

                // One row per day
                for (int day = 0; day < 5; day++) {
                    float rowY = gridTop - rowHeight * (day + 1);
                    drawCell(content, bodyFont, margin, rowY, columnWidth, rowHeight, DAY_LABELS[day], true);

                    for (int period = 0; period <= maxPeriod; period++) {
                        TimetableSlot slot = lookup.get(encodeKey(day, period));
                        String text = "-";
                        if (slot != null) {
                            text = slot.getSubjectName() != null ? slot.getSubjectName() : "Free";
                        }
                        drawCell(content, bodyFont, margin + columnWidth * (period + 1), rowY, columnWidth, rowHeight, text, false);
                    }
                }
            }

            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }

    /** Draws one bordered grid cell with centered-ish text — small helper kept private since it's only meaningful inside PDF export. */
    private void drawCell(PDPageContentStream content, PDType1Font font, float x, float y,
                           float width, float height, String text, boolean isHeader) throws IOException {

        content.setLineWidth(0.5f);
        content.addRect(x, y - height, width, height);
        content.stroke();

        if (text != null && !text.isEmpty()) {
            float fontSize = isHeader ? 9f : 8f;
            String safeText = sanitizeForPdf(text);
            String displayText = safeText.length() > 18 ? safeText.substring(0, 18) : safeText;

            content.beginText();
            content.setFont(font, fontSize);
            content.newLineAtOffset(x + 4, y - height + 10);
            content.showText(displayText);
            content.endText();
        }
    }

    /**
     * The Standard 14 PDF fonts only support WinAnsiEncoding, which covers
     * basic Latin characters but NOT every Unicode character a user might
     * type into a subject or faculty name (e.g. curly quotes, em-dashes,
     * non-Latin scripts). Rather than let PDFBox throw an IllegalArgumentException
     * at export time, we replace anything outside the safe printable ASCII
     * range with '?' so export always succeeds, even if a name displays
     * imperfectly in the rare edge case.
     */
    private String sanitizeForPdf(String text) {
        StringBuilder safe = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            safe.append((c >= 32 && c <= 126) ? c : '?');
        }
        return safe.toString();
    }

    private Map<Integer, TimetableSlot> buildSlotLookup(List<TimetableSlot> slots) {
        Map<Integer, TimetableSlot> lookup = new HashMap<>();
        for (TimetableSlot slot : slots) {
            lookup.put(encodeKey(slot.getDayIndex(), slot.getPeriodIndex()), slot);
        }
        return lookup;
    }

    private int encodeKey(int day, int period) {
        return day * 100 + period;
    }

    private int resolveSectionIdForVersion(int timetableVersionId) throws SQLException {
        // Slots don't carry section_id directly (they belong to a version, which belongs to a section),
        // so we resolve it via the version lookup rather than duplicating section_id onto every slot row.
        com.smarttimetable.dao.TimetableVersionDao versionDao = new com.smarttimetable.dao.TimetableVersionDao();
        var version = versionDao.findById(timetableVersionId);
        if (version == null) {
            throw new SQLException("Timetable version " + timetableVersionId + " not found.");
        }
        return version.getSectionId();
    }
}
