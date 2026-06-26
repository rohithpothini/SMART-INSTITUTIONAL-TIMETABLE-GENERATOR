package com.smarttimetable.engine;

import com.smarttimetable.model.FixedPeriod;
import com.smarttimetable.model.Subject;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Bundles every piece of input data the TimetableEngine needs to generate a
 * schedule for ONE section. Keeping all of this in a single object instead
 * of passing 8 separate parameters into generate() keeps the engine's
 * method signatures sane and makes it trivial to unit test (just build one
 * of these by hand with sample data).
 *
 * This class is intentionally a plain data bundle — all the actual
 * scheduling decisions happen in TimetableEngine, not here.
 */
public class SchedulingContext {

    private int sectionId;
    private int totalWorkingDays;        // how many distinct days/week this section has class (usually 5 or 6)
    private int periodsPerDay;            // how many periods exist in a day, INCLUDING lunch
    private int lunchPeriodIndex;         // which period index is the locked lunch break (-1 if none)

    private List<Subject> subjects;                          // subjects to schedule, already priority-sorted
    private Map<Integer, List<Integer>> facultyIdsBySubjectId; // subjectId -> list of qualified facultyId
    private Map<Integer, Integer> facultyMaxPerDay;            // facultyId -> max periods/day
    private Map<Integer, Set<Integer>> facultyBlockedSlots;     // facultyId -> set of encoded blocked (day,period) keys
    private Map<Integer, Set<Integer>> facultyBusyElsewhere;    // facultyId -> set of encoded slots already used in OTHER sections' active timetables
    private List<FixedPeriod> fixedPeriods;                     // locked periods that must be pre-filled, untouched by the solver

    private long randomSeed; // stored so a generated result can be reproduced/audited later

    public int getSectionId() {
        return sectionId;
    }

    public void setSectionId(int sectionId) {
        this.sectionId = sectionId;
    }

    public int getTotalWorkingDays() {
        return totalWorkingDays;
    }

    public void setTotalWorkingDays(int totalWorkingDays) {
        this.totalWorkingDays = totalWorkingDays;
    }

    public int getPeriodsPerDay() {
        return periodsPerDay;
    }

    public void setPeriodsPerDay(int periodsPerDay) {
        this.periodsPerDay = periodsPerDay;
    }

    public int getLunchPeriodIndex() {
        return lunchPeriodIndex;
    }

    public void setLunchPeriodIndex(int lunchPeriodIndex) {
        this.lunchPeriodIndex = lunchPeriodIndex;
    }

    public List<Subject> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<Subject> subjects) {
        this.subjects = subjects;
    }

    public Map<Integer, List<Integer>> getFacultyIdsBySubjectId() {
        return facultyIdsBySubjectId;
    }

    public void setFacultyIdsBySubjectId(Map<Integer, List<Integer>> facultyIdsBySubjectId) {
        this.facultyIdsBySubjectId = facultyIdsBySubjectId;
    }

    public Map<Integer, Integer> getFacultyMaxPerDay() {
        return facultyMaxPerDay;
    }

    public void setFacultyMaxPerDay(Map<Integer, Integer> facultyMaxPerDay) {
        this.facultyMaxPerDay = facultyMaxPerDay;
    }

    public Map<Integer, Set<Integer>> getFacultyBlockedSlots() {
        return facultyBlockedSlots;
    }

    public void setFacultyBlockedSlots(Map<Integer, Set<Integer>> facultyBlockedSlots) {
        this.facultyBlockedSlots = facultyBlockedSlots;
    }

    public Map<Integer, Set<Integer>> getFacultyBusyElsewhere() {
        return facultyBusyElsewhere;
    }

    public void setFacultyBusyElsewhere(Map<Integer, Set<Integer>> facultyBusyElsewhere) {
        this.facultyBusyElsewhere = facultyBusyElsewhere;
    }

    public List<FixedPeriod> getFixedPeriods() {
        return fixedPeriods;
    }

    public void setFixedPeriods(List<FixedPeriod> fixedPeriods) {
        this.fixedPeriods = fixedPeriods;
    }

    public long getRandomSeed() {
        return randomSeed;
    }

    public void setRandomSeed(long randomSeed) {
        this.randomSeed = randomSeed;
    }
}
