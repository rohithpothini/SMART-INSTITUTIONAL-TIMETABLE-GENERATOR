package com.smarttimetable.engine;

import com.smarttimetable.model.ConflictReport;
import com.smarttimetable.model.Subject;
import com.smarttimetable.model.TimetableSlot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Inspects an already-generated set of TimetableSlots and reports any
 * problems found — Module 6 "Conflict reports".
 *
 * In normal operation, TimetableEngine should never PRODUCE a double
 * booking or an over-the-cap faculty assignment, because it checks those
 * constraints before placing anything. This checker exists for two reasons:
 *   1. Defense in depth — if a future change to the engine introduces a
 *      bug, this independent pass will catch it instead of the bad data
 *      silently reaching the database.
 *   2. It is reused to validate hand-edited timetables (Module 7 allows
 *      manual adjustment after generation), where a user could easily
 *      introduce a conflict the engine itself would never create.
 */
public class ConflictChecker {

    public List<ConflictReport> checkConflicts(List<TimetableSlot> slots, List<Subject> subjects,
                                                Map<Integer, Integer> facultyMaxPerDay) {
        List<ConflictReport> conflicts = new ArrayList<>();

        conflicts.addAll(findFacultyDoubleBookings(slots));
        conflicts.addAll(findFacultyOverloads(slots, facultyMaxPerDay));
        conflicts.addAll(findSubjectUnderScheduling(slots, subjects));

        return conflicts;
    }

    /** A faculty member cannot teach two different slots at the exact same (day, period) — across ANY subject. */
    private List<ConflictReport> findFacultyDoubleBookings(List<TimetableSlot> slots) {
        List<ConflictReport> conflicts = new ArrayList<>();
        Map<String, List<TimetableSlot>> grouped = new HashMap<>();

        for (TimetableSlot slot : slots) {
            if (slot.getFacultyId() == null) {
                continue;
            }
            String key = slot.getFacultyId() + "_" + slot.getDayIndex() + "_" + slot.getPeriodIndex();
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(slot);
        }

        for (Map.Entry<String, List<TimetableSlot>> entry : grouped.entrySet()) {
            if (entry.getValue().size() > 1) {
                TimetableSlot any = entry.getValue().get(0);
                conflicts.add(new ConflictReport(
                        ConflictReport.ConflictType.FACULTY_DOUBLE_BOOKING,
                        any.getDayIndex(), any.getPeriodIndex(),
                        "Faculty ID " + any.getFacultyId() + " is booked for " + entry.getValue().size()
                                + " different periods at the same day/time slot."
                ));
            }
        }
        return conflicts;
    }

    /** A faculty member should never exceed their configured max periods/day. */
    private List<ConflictReport> findFacultyOverloads(List<TimetableSlot> slots, Map<Integer, Integer> facultyMaxPerDay) {
        List<ConflictReport> conflicts = new ArrayList<>();

        // Count periods per (faculty, day)
        Map<String, Integer> countPerFacultyDay = new HashMap<>();
        for (TimetableSlot slot : slots) {
            if (slot.getFacultyId() == null) {
                continue;
            }
            String key = slot.getFacultyId() + "_" + slot.getDayIndex();
            countPerFacultyDay.merge(key, 1, Integer::sum);
        }

        for (Map.Entry<String, Integer> entry : countPerFacultyDay.entrySet()) {
            String[] parts = entry.getKey().split("_");
            int facultyId = Integer.parseInt(parts[0]);
            int dayIndex = Integer.parseInt(parts[1]);
            int maxAllowed = facultyMaxPerDay.getOrDefault(facultyId, Integer.MAX_VALUE);

            if (entry.getValue() > maxAllowed) {
                conflicts.add(new ConflictReport(
                        ConflictReport.ConflictType.FACULTY_OVERLOAD,
                        dayIndex, null,
                        "Faculty ID " + facultyId + " has " + entry.getValue() + " periods on day " + dayIndex
                                + ", exceeding their daily cap of " + maxAllowed + "."
                ));
            }
        }
        return conflicts;
    }

    /** Flags any subject that ended up with fewer scheduled periods than its weekly requirement. */
    private List<ConflictReport> findSubjectUnderScheduling(List<TimetableSlot> slots, List<Subject> subjects) {
        List<ConflictReport> conflicts = new ArrayList<>();

        Map<Integer, Long> actualPeriodsBySubject = new HashMap<>();
        for (TimetableSlot slot : slots) {
            if (slot.getSubjectId() == null) {
                continue;
            }
            actualPeriodsBySubject.merge(slot.getSubjectId(), 1L, Long::sum);
        }

        for (Subject subject : subjects) {
            long actual = actualPeriodsBySubject.getOrDefault(subject.getSubjectId(), 0L);
            if (actual < subject.getWeeklyPeriods()) {
                conflicts.add(new ConflictReport(
                        ConflictReport.ConflictType.SUBJECT_UNDER_SCHEDULED,
                        null, null,
                        "\"" + subject.getSubjectName() + "\" has only " + actual + " of "
                                + subject.getWeeklyPeriods() + " required weekly periods scheduled."
                ));
            }
        }
        return conflicts;
    }
}
