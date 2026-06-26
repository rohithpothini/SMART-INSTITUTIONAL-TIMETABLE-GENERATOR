package com.smarttimetable.model;

/**
 * Represents one saved/generated timetable "snapshot" for a section.
 *
 * Every time the engine generates a new timetable for a section, a NEW
 * TimetableVersion row is created instead of overwriting the old one. This
 * is what gives us Module 7 (history, duplicate, save/load) almost for free
 * — "history" is just "list all versions for this section ordered by date".
 */
public class TimetableVersion {

    private int timetableVersionId;
    private int sectionId;
    private String sectionLabel; // denormalized for display, e.g. "CSE 2nd Year - A"
    private int calendarConfigId;
    private String versionName;
    private int qualityScore;     // Module 2 / Module 6: 0-100
    private long generationSeed;  // stored so a result can be reproduced/audited
    private boolean isActive;     // true = this is the "current" version shown by default
    private String createdAt;

    public TimetableVersion() {
    }

    public int getTimetableVersionId() {
        return timetableVersionId;
    }

    public void setTimetableVersionId(int timetableVersionId) {
        this.timetableVersionId = timetableVersionId;
    }

    public int getSectionId() {
        return sectionId;
    }

    public void setSectionId(int sectionId) {
        this.sectionId = sectionId;
    }

    public String getSectionLabel() {
        return sectionLabel;
    }

    public void setSectionLabel(String sectionLabel) {
        this.sectionLabel = sectionLabel;
    }

    public int getCalendarConfigId() {
        return calendarConfigId;
    }

    public void setCalendarConfigId(int calendarConfigId) {
        this.calendarConfigId = calendarConfigId;
    }

    public String getVersionName() {
        return versionName;
    }

    public void setVersionName(String versionName) {
        this.versionName = versionName;
    }

    public int getQualityScore() {
        return qualityScore;
    }

    public void setQualityScore(int qualityScore) {
        this.qualityScore = qualityScore;
    }

    public long getGenerationSeed() {
        return generationSeed;
    }

    public void setGenerationSeed(long generationSeed) {
        this.generationSeed = generationSeed;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
