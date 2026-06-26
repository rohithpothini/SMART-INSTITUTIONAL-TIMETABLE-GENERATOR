package com.smarttimetable.engine;

import com.smarttimetable.model.ConflictReport;
import com.smarttimetable.model.Subject;
import com.smarttimetable.model.TimetableSlot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Computes a 0–100 "quality score" for a generated timetable (Module 2 +
 * Module 6). The score is built from four weighted components so it
 * reflects real scheduling quality, not just "did it run without errors":
 *
 *   COMPLETENESS   (40 pts) — were all required subject periods actually placed?
 *   BALANCE        (25 pts) — is each subject spread across different days,
 *                              rather than clustered on one or two days?
 *   GAP_MINIMIZATION (20 pts) — how many "free" (idle) periods exist between
 *                              the first and last scheduled period each day?
 *                              Fewer gaps = a tighter, more practical schedule.
 *   CONFLICT_PENALTY (15 pts) — deducted per conflict found by ConflictChecker.
 *
 * Each component is computed independently and clamped to its own max, so a
 * single bad dimension can't make the whole score collapse to zero, and a
 * perfect schedule with zero conflicts and full completeness scores 100.
 */
public class QualityScorer {

    private static final int COMPLETENESS_WEIGHT = 40;
    private static final int BALANCE_WEIGHT = 25;
    private static final int GAP_WEIGHT = 20;
    private static final int CONFLICT_WEIGHT = 15;

    public int computeScore(List<TimetableSlot> slots, List<Subject> subjects,
                             int totalWorkingDays, int periodsPerDay, List<ConflictReport> conflicts) {

        int completenessScore = scoreCompleteness(slots, subjects);
        int balanceScore = scoreBalance(slots, subjects, totalWorkingDays);
        int gapScore = scoreGapMinimization(slots, totalWorkingDays, periodsPerDay);
        int conflictScore = scoreConflictPenalty(conflicts);

        int total = completenessScore + balanceScore + gapScore + conflictScore;

        // Clamp defensively — the four components are each individually
        // bounded, but we guard the sum too in case of future tuning bugs.
        return Math.max(0, Math.min(100, total));
    }

    /** 40 pts max: percentage of required weekly periods that were actually scheduled, averaged across all subjects. */
    private int scoreCompleteness(List<TimetableSlot> slots, List<Subject> subjects) {
        if (subjects.isEmpty()) {
            return COMPLETENESS_WEIGHT;
        }

        Map<Integer, Long> actualPeriodsBySubject = new HashMap<>();
        for (TimetableSlot slot : slots) {
            if (slot.getSubjectId() != null) {
                actualPeriodsBySubject.merge(slot.getSubjectId(), 1L, Long::sum);
            }
        }

        double totalRatio = 0;
        for (Subject subject : subjects) {
            long actual = actualPeriodsBySubject.getOrDefault(subject.getSubjectId(), 0L);
            double ratio = subject.getWeeklyPeriods() == 0 ? 1.0 : Math.min(1.0, (double) actual / subject.getWeeklyPeriods());
            totalRatio += ratio;
        }

        double averageRatio = totalRatio / subjects.size();
        return (int) Math.round(averageRatio * COMPLETENESS_WEIGHT);
    }

    /**
     * 25 pts max: rewards spreading each subject's periods across DIFFERENT
     * days instead of stacking them. For each subject, "ideal spread" means
     * using as many distinct days as it has sessions (up to totalWorkingDays).
     */
    private int scoreBalance(List<TimetableSlot> slots, List<Subject> subjects, int totalWorkingDays) {
        if (subjects.isEmpty()) {
            return BALANCE_WEIGHT;
        }

        // For each subject: which distinct days does it appear on, and how many periods total?
        Map<Integer, java.util.Set<Integer>> daysUsedBySubject = new HashMap<>();
        Map<Integer, Long> totalPeriodsBySubject = new HashMap<>();

        for (TimetableSlot slot : slots) {
            if (slot.getSubjectId() == null) {
                continue;
            }
            daysUsedBySubject.computeIfAbsent(slot.getSubjectId(), k -> new java.util.HashSet<>()).add(slot.getDayIndex());
            totalPeriodsBySubject.merge(slot.getSubjectId(), 1L, Long::sum);
        }

        double totalRatio = 0;
        for (Subject subject : subjects) {
            long totalPeriods = totalPeriodsBySubject.getOrDefault(subject.getSubjectId(), 0L);
            if (totalPeriods == 0) {
                continue; // not scheduled at all — completeness already penalizes this, skip here to avoid double-counting
            }
            int distinctDaysUsed = daysUsedBySubject.getOrDefault(subject.getSubjectId(), java.util.Collections.emptySet()).size();

            // Ideal number of distinct days = however many sessions it has, capped at totalWorkingDays.
            int idealDays = Math.min((int) totalPeriods, totalWorkingDays);
            double ratio = idealDays == 0 ? 1.0 : Math.min(1.0, (double) distinctDaysUsed / idealDays);
            totalRatio += ratio;
        }

        double averageRatio = subjects.isEmpty() ? 1.0 : totalRatio / subjects.size();
        return (int) Math.round(averageRatio * BALANCE_WEIGHT);
    }

    /**
     * 20 pts max: penalizes "gap" periods — free slots sandwiched between
     * two scheduled periods on the same day (e.g. class, FREE, class).
     * A tightly packed day with no internal gaps scores full marks.
     */
    private int scoreGapMinimization(List<TimetableSlot> slots, int totalWorkingDays, int periodsPerDay) {
        boolean[][] occupied = new boolean[totalWorkingDays][periodsPerDay];
        for (TimetableSlot slot : slots) {
            if (slot.getDayIndex() < totalWorkingDays && slot.getPeriodIndex() < periodsPerDay) {
                occupied[slot.getDayIndex()][slot.getPeriodIndex()] = true;
            }
        }

        int totalGapPeriods = 0;
        int totalCheckablePeriods = 0;

        for (int day = 0; day < totalWorkingDays; day++) {
            int firstUsed = -1;
            int lastUsed = -1;
            for (int period = 0; period < periodsPerDay; period++) {
                if (occupied[day][period]) {
                    if (firstUsed == -1) {
                        firstUsed = period;
                    }
                    lastUsed = period;
                }
            }
            if (firstUsed == -1) {
                continue; // no periods scheduled this day at all — nothing to evaluate
            }
            for (int period = firstUsed; period <= lastUsed; period++) {
                totalCheckablePeriods++;
                if (!occupied[day][period]) {
                    totalGapPeriods++;
                }
            }
        }

        if (totalCheckablePeriods == 0) {
            return GAP_WEIGHT; // nothing scheduled at all — not a "gap" problem specifically
        }

        double gapRatio = (double) totalGapPeriods / totalCheckablePeriods;
        double cleanlinessRatio = 1.0 - gapRatio; // fewer gaps = higher score
        return (int) Math.round(cleanlinessRatio * GAP_WEIGHT);
    }

    /** 15 pts max: starts at full marks, loses 3 points per detected conflict, floors at 0. */
    private int scoreConflictPenalty(List<ConflictReport> conflicts) {
        int pointsLostPerConflict = 3;
        int lost = conflicts.size() * pointsLostPerConflict;
        return Math.max(0, CONFLICT_WEIGHT - lost);
    }
}
