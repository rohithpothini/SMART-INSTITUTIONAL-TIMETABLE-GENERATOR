package com.smarttimetable.model;

/**
 * Represents a Section — the actual unit that a timetable is generated for.
 * Example: "CSE 2nd Year - Section A".
 *
 * We keep className denormalized here (alongside classId) purely for
 * convenience when displaying section lists in the UI without an extra join
 * every single time. The source of truth is still the `class` table.
 */
public class Section {

    private int sectionId;
    private int classId;
    private String className;      // denormalized, for display convenience
    private String sectionName;
    private int studentCount;

    public Section() {
    }

    public Section(int sectionId, int classId, String className,
                    String sectionName, int studentCount) {
        this.sectionId = sectionId;
        this.classId = classId;
        this.className = className;
        this.sectionName = sectionName;
        this.studentCount = studentCount;
    }

    public int getSectionId() {
        return sectionId;
    }

    public void setSectionId(int sectionId) {
        this.sectionId = sectionId;
    }

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    /** Convenience label like "CSE 2nd Year - A" for dropdowns and headers. */
    public String getDisplayLabel() {
        return className + " - " + sectionName;
    }

    @Override
    public String toString() {
        return "Section{id=" + sectionId + ", label='" + getDisplayLabel() + "'}";
    }
}
