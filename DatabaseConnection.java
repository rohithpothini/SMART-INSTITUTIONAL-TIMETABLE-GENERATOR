package com.smarttimetable.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents one academic term's calendar settings — this is the original
 * "start date / end date / working days" feature from V1, generalized so
 * multiple terms/semesters can exist side by side (Module 5: semester
 * planner).
 *
 * workingDays is stored in the DB as a CSV string ("0,1,2,3,4" = Mon-Fri)
 * because SQLite has no native array type. The getters/setters here convert
 * between that CSV and a usable List<Integer> so callers never touch CSV.
 */
public class CalendarConfig {

    private int calendarConfigId;
    private String termName;
    private String startDate; // ISO format "yyyy-MM-dd"
    private String endDate;
    private String workingDaysCsv; // raw DB representation, e.g. "0,1,2,3,4"

    public CalendarConfig() {
    }

    public int getCalendarConfigId() {
        return calendarConfigId;
    }

    public void setCalendarConfigId(int calendarConfigId) {
        this.calendarConfigId = calendarConfigId;
    }

    public String getTermName() {
        return termName;
    }

    public void setTermName(String termName) {
        this.termName = termName;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getWorkingDaysCsv() {
        return workingDaysCsv;
    }

    public void setWorkingDaysCsv(String workingDaysCsv) {
        this.workingDaysCsv = workingDaysCsv;
    }

    /** Converts "0,1,2,3,4" into [0,1,2,3,4] for the engine/calendar logic to use directly. */
    public List<Integer> getWorkingDaysAsList() {
        if (workingDaysCsv == null || workingDaysCsv.isBlank()) {
            return new ArrayList<>();
        }
        return Arrays.stream(workingDaysCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }

    /** Converts a List<Integer> of day indices back into the CSV format the DB stores. */
    public void setWorkingDaysFromList(List<Integer> days) {
        this.workingDaysCsv = days.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    public boolean isWorkingDay(int dayIndex) {
        return getWorkingDaysAsList().contains(dayIndex);
    }
}
