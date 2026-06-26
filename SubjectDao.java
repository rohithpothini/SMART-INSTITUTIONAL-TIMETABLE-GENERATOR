package com.smarttimetable.model;

/**
 * Represents one detected scheduling conflict for a generated timetable
 * (Module 6: Conflict reports). The ConflictChecker (in the engine package)
 * produces these; the ConflictReportDao persists them so the Analytics page
 * can display past conflict history without re-running detection.
 */
public class ConflictReport {

    /** Mirrors the CHECK constraint values allowed in the conflict_report table. */
    public enum ConflictType {
        FACULTY_DOUBLE_BOOKING,
        FACULTY_OVERLOAD,
        SUBJECT_UNDER_SCHEDULED,
        SUBJECT_OVER_SCHEDULED,
        LAB_NOT_CONSECUTIVE,
        LUNCH_BREAK_VIOLATION
    }

    private int conflictReportId;
    private int timetableVersionId;
    private ConflictType conflictType;
    private Integer dayIndex;    // nullable: some conflicts aren't tied to one slot
    private Integer periodIndex;
    private String description;

    public ConflictReport() {
    }

    public ConflictReport(ConflictType conflictType, Integer dayIndex, Integer periodIndex, String description) {
        this.conflictType = conflictType;
        this.dayIndex = dayIndex;
        this.periodIndex = periodIndex;
        this.description = description;
    }

    public int getConflictReportId() {
        return conflictReportId;
    }

    public void setConflictReportId(int conflictReportId) {
        this.conflictReportId = conflictReportId;
    }

    public int getTimetableVersionId() {
        return timetableVersionId;
    }

    public void setTimetableVersionId(int timetableVersionId) {
        this.timetableVersionId = timetableVersionId;
    }

    public ConflictType getConflictType() {
        return conflictType;
    }

    public void setConflictType(ConflictType conflictType) {
        this.conflictType = conflictType;
    }

    public Integer getDayIndex() {
        return dayIndex;
    }

    public void setDayIndex(Integer dayIndex) {
        this.dayIndex = dayIndex;
    }

    public Integer getPeriodIndex() {
        return periodIndex;
    }

    public void setPeriodIndex(Integer periodIndex) {
        this.periodIndex = periodIndex;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
