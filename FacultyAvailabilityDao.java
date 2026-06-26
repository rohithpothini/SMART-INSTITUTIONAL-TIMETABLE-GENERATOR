package com.smarttimetable.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single faculty member (teacher).
 *
 * This is a plain data holder (POJO) — no DB or business logic lives here.
 * That logic belongs in FacultyDao (persistence) and FacultyService (rules).
 */
public class Faculty {

    private int facultyId;
    private String facultyName;
    private String email;
    private int maxPeriodsPerDay;
    private int maxPeriodsPerWeek;

    // Subjects this faculty member is qualified to teach.
    // Populated by the service layer via FacultySubjectDao when needed —
    // left empty by default so a plain DAO fetch doesn't trigger extra queries.
    private List<Subject> subjectsTaught = new ArrayList<>();

    public Faculty() {
        // Default constructor required for building objects before population
    }

    public Faculty(int facultyId, String facultyName, String email,
                    int maxPeriodsPerDay, int maxPeriodsPerWeek) {
        this.facultyId = facultyId;
        this.facultyName = facultyName;
        this.email = email;
        this.maxPeriodsPerDay = maxPeriodsPerDay;
        this.maxPeriodsPerWeek = maxPeriodsPerWeek;
    }

    public int getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(int facultyId) {
        this.facultyId = facultyId;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public void setFacultyName(String facultyName) {
        this.facultyName = facultyName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getMaxPeriodsPerDay() {
        return maxPeriodsPerDay;
    }

    public void setMaxPeriodsPerDay(int maxPeriodsPerDay) {
        this.maxPeriodsPerDay = maxPeriodsPerDay;
    }

    public int getMaxPeriodsPerWeek() {
        return maxPeriodsPerWeek;
    }

    public void setMaxPeriodsPerWeek(int maxPeriodsPerWeek) {
        this.maxPeriodsPerWeek = maxPeriodsPerWeek;
    }

    public List<Subject> getSubjectsTaught() {
        return subjectsTaught;
    }

    public void setSubjectsTaught(List<Subject> subjectsTaught) {
        this.subjectsTaught = subjectsTaught;
    }

    @Override
    public String toString() {
        return "Faculty{id=" + facultyId + ", name='" + facultyName + "'}";
    }
}
