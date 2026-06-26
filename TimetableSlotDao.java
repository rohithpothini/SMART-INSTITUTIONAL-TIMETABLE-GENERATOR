package com.smarttimetable.model;

/**
 * Represents a period that is LOCKED in advance and must never be touched
 * by the auto-generation engine (Module 4: "Fixed periods").
 *
 * Two common uses:
 *   1. A non-academic slot like "Assembly" or "Sports" — subjectId/facultyId
 *      stay null, only `label` is shown.
 *   2. A pinned academic slot — e.g. the principal insists Maths must always
 *      be period 1 on Monday for Section A — here subjectId/facultyId are set.
 *
 * The engine treats every (dayIndex, periodIndex) found in this table as
 * "already filled" before it starts placing anything else.
 */
public class FixedPeriod {

    private int fixedPeriodId;
    private int sectionId;
    private int dayIndex;
    private int periodIndex;
    private Integer subjectId; // nullable
    private Integer facultyId; // nullable
    private String label;      // e.g. "Assembly", "Sports Period"

    public FixedPeriod() {
    }

    public int getFixedPeriodId() {
        return fixedPeriodId;
    }

    public void setFixedPeriodId(int fixedPeriodId) {
        this.fixedPeriodId = fixedPeriodId;
    }

    public int getSectionId() {
        return sectionId;
    }

    public void setSectionId(int sectionId) {
        this.sectionId = sectionId;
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

    public Integer getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(Integer facultyId) {
        this.facultyId = facultyId;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}
