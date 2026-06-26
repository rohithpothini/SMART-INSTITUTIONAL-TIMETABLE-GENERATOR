package com.smarttimetable.model;

/**
 * Represents a subject (course) that needs to be scheduled.
 *
 * isLab        -> true means this subject needs a 2-CONSECUTIVE-slot block
 *                 every time it's scheduled (Module 4 academic rule).
 * weeklyPeriods -> how many periods of this subject must appear across the
 *                 week. The engine treats this as a hard target, not a cap.
 * priorityLevel -> higher number = engine tries to place this subject's
 *                 periods first, before lower-priority subjects. Useful for
 *                 "core" subjects that need the best slots (e.g. morning).
 */
public class Subject {

    private int subjectId;
    private String subjectName;
    private String subjectCode;
    private boolean isLab;
    private int weeklyPeriods;
    private int priorityLevel;

    public Subject() {
    }

    public Subject(int subjectId, String subjectName, String subjectCode,
                    boolean isLab, int weeklyPeriods, int priorityLevel) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.subjectCode = subjectCode;
        this.isLab = isLab;
        this.weeklyPeriods = weeklyPeriods;
        this.priorityLevel = priorityLevel;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public boolean isLab() {
        return isLab;
    }

    public void setLab(boolean lab) {
        this.isLab = lab;
    }

    public int getWeeklyPeriods() {
        return weeklyPeriods;
    }

    public void setWeeklyPeriods(int weeklyPeriods) {
        this.weeklyPeriods = weeklyPeriods;
    }

    public int getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(int priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    /**
     * A lab subject occupies 2 consecutive periods per session, so the number
     * of *sessions* per week is half the weekly period count (rounded up).
     * Example: a lab with weeklyPeriods=4 runs as 2 separate 2-hour sessions.
     */
    public int getSessionsPerWeek() {
        if (!isLab) {
            return weeklyPeriods;
        }
        return (int) Math.ceil(weeklyPeriods / 2.0);
    }

    @Override
    public String toString() {
        return "Subject{id=" + subjectId + ", name='" + subjectName + "', isLab=" + isLab + "}";
    }
}
