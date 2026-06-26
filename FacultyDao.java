package com.smarttimetable.model;

/**
 * Represents a single cell in the generated timetable grid:
 * "On day X, period Y, this subject is taught by this faculty member."
 *
 * subjectId / facultyId can both be null (a free/empty period is valid).
 * isLabBlockStart marks the FIRST of a 2-period lab block so the frontend
 * can render a merged cell instead of two separate boxes.
 */
public class TimetableSlot {

    private int timetableSlotId;
    private int timetableVersionId;
    private int dayIndex;      // 0 = Monday ... 6 = Sunday
    private int periodIndex;   // 0-based period number in the day

    private Integer subjectId; // boxed Integer so it can be null (free period)
    private String subjectName; // denormalized for display, not persisted directly
    private Integer facultyId;
    private String facultyName; // denormalized for display

    private boolean isLabBlockStart;

    public TimetableSlot() {
    }

    public TimetableSlot(int dayIndex, int periodIndex, Integer subjectId, Integer facultyId) {
        this.dayIndex = dayIndex;
        this.periodIndex = periodIndex;
        this.subjectId = subjectId;
        this.facultyId = facultyId;
    }

    public boolean isFree() {
        return subjectId == null && facultyId == null;
    }

    public int getTimetableSlotId() {
        return timetableSlotId;
    }

    public void setTimetableSlotId(int timetableSlotId) {
        this.timetableSlotId = timetableSlotId;
    }

    public int getTimetableVersionId() {
        return timetableVersionId;
    }

    public void setTimetableVersionId(int timetableVersionId) {
        this.timetableVersionId = timetableVersionId;
    }

    public int getDayIndex() {
        return dayIndex;
    }

    public void setDayIndex(int dayIndex) {
        this.dayIndex = dayIndex;
    }

    public int getPeriodIndex() {
        return periodIndex;
    }

    public void setPeriodIndex(int periodIndex) {
        this.periodIndex = periodIndex;
    }

    public Integer getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Integer subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public Integer getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(Integer facultyId) {
        this.facultyId = facultyId;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public void setFacultyName(String facultyName) {
        this.facultyName = facultyName;
    }

    public boolean isLabBlockStart() {
        return isLabBlockStart;
    }

    public void setLabBlockStart(boolean labBlockStart) {
        isLabBlockStart = labBlockStart;
    }

    @Override
    public String toString() {
        return "Slot{day=" + dayIndex + ", period=" + periodIndex
                + ", subject=" + subjectName + ", faculty=" + facultyName + "}";
    }
}
