package com.smarttimetable.model;

/**
 * Represents a single date exception in the calendar — either a HOLIDAY
 * (no classes happen, even if it falls on a working day) or a SPECIAL_CLASS
 * date (classes DO happen, even if it falls on a non-working day, e.g. a
 * Saturday makeup class). This is the original V1 "holiday exclusion" /
 * "special class inclusion" feature.
 */
public class CalendarException {

    public enum ExceptionType {
        HOLIDAY,
        SPECIAL_CLASS
    }

    private int calendarExceptionId;
    private int calendarConfigId;
    private String exceptionDate; // ISO "yyyy-MM-dd"
    private ExceptionType exceptionType;
    private String note;

    public CalendarException() {
    }

    public CalendarException(String exceptionDate, ExceptionType exceptionType, String note) {
        this.exceptionDate = exceptionDate;
        this.exceptionType = exceptionType;
        this.note = note;
    }

    public int getCalendarExceptionId() {
        return calendarExceptionId;
    }

    public void setCalendarExceptionId(int calendarExceptionId) {
        this.calendarExceptionId = calendarExceptionId;
    }

    public int getCalendarConfigId() {
        return calendarConfigId;
    }

    public void setCalendarConfigId(int calendarConfigId) {
        this.calendarConfigId = calendarConfigId;
    }

    public String getExceptionDate() {
        return exceptionDate;
    }

    public void setExceptionDate(String exceptionDate) {
        this.exceptionDate = exceptionDate;
    }

    public ExceptionType getExceptionType() {
        return exceptionType;
    }

    public void setExceptionType(ExceptionType exceptionType) {
        this.exceptionType = exceptionType;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public boolean isHoliday() {
        return exceptionType == ExceptionType.HOLIDAY;
    }
}
