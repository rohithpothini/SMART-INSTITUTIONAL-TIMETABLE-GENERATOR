package com.smarttimetable.engine;

import com.smarttimetable.model.FixedPeriod;
import com.smarttimetable.model.Subject;
import com.smarttimetable.model.TimetableSlot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * TimetableEngine — the constraint-based scheduling algorithm at the heart
 * of Module 2.
 *
 * HOW IT WORKS (read this before modifying anything below):
 *
 *   1. Build an empty grid of (day, period) cells for the section.
 *   2. Pre-fill every FIXED period (Module 4) — these cells are locked and
 *      the solver skips over them completely for the rest of the run.
 *   3. Pre-fill the lunch break period on every day (also locked).
 *   4. For each subject, in PRIORITY order (high priority placed first so
 *      it gets the best pick of remaining slots), repeatedly place one
 *      "session" at a time until its weekly requirement is met:
 *        - A lab subject's session occupies 2 CONSECUTIVE free periods on
 *          the same day.
 *        - A normal subject's session occupies exactly 1 period.
 *      For SUBJECT BALANCING, we don't allow more than one session of the
 *      same subject on the same day until every day has at least one,
 *      spreading the subject across the week instead of clustering it.
 *   5. For every placement, a qualified faculty member is chosen who is:
 *        - actually qualified to teach that subject,
 *        - not already teaching this section at this exact slot (impossible
 *          by construction, since we only place into free cells),
 *        - not already teaching ANOTHER section at this exact slot
 *          (faculty conflict prevention, Module 3),
 *        - not blocked for this slot via faculty_availability,
 *        - under their max-periods-per-day cap for that day.
 *   6. RANDOMIZATION: candidate slots and candidate faculty are shuffled
 *      with a seeded Random before being tried, so re-running generation
 *      produces a different (but still valid) layout. The seed is recorded
 *      in the result so a specific run can be reproduced for debugging.
 *   7. Anything that genuinely cannot be placed (over-constrained input) is
 *      recorded in unplacedSessions instead of crashing or silently
 *      dropping data.
 *
 * This class has ZERO database/JDBC code in it on purpose — it only works
 * with plain Java objects (SchedulingContext in, SchedulingResult out), so
 * it can be unit tested or reused without touching SQLite at all.
 */
public class TimetableEngine {

    private final Random random;
    private final long seedUsed;

    /** Tracks, per faculty member, which (day,period) slots they occupy as a RESULT of this run, layered on top of facultyBusyElsewhere. */
    private final Map<Integer, Set<Integer>> facultyOccupiedThisRun = new HashMap<>();

    /** Tracks, per faculty member per day, how many periods they've been assigned so far in this run. */
    private final Map<Integer, Map<Integer, Integer>> facultyPeriodsUsedPerDay = new HashMap<>();

    public TimetableEngine() {
        this(System.nanoTime());
    }

    /** Allows a specific seed to be supplied — used when "regenerating" deterministically for testing or reproduction. */
    public TimetableEngine(long seed) {
        this.seedUsed = seed;
        this.random = new Random(seed);
    }

    public SchedulingResult generate(SchedulingContext context) {
        SchedulingResult result = new SchedulingResult();
        result.setSeedUsed(seedUsed);

        // grid[day][period] = true means the cell is already filled (locked or scheduled)
        boolean[][] grid = new boolean[context.getTotalWorkingDays()][context.getPeriodsPerDay()];

        // Lock in lunch break across every day first — nothing is ever scheduled here.
        if (context.getLunchPeriodIndex() >= 0) {
            for (int day = 0; day < context.getTotalWorkingDays(); day++) {
                grid[day][context.getLunchPeriodIndex()] = true;
            }
        }

        // Lock in fixed/pinned periods (Module 4) and emit them as slots directly.
        for (FixedPeriod fixedPeriod : context.getFixedPeriods()) {
            int day = fixedPeriod.getDayIndex();
            int period = fixedPeriod.getPeriodIndex();
            if (isInBounds(context, day, period)) {
                grid[day][period] = true;

                TimetableSlot slot = new TimetableSlot(day, period, fixedPeriod.getSubjectId(), fixedPeriod.getFacultyId());
                result.addSlot(slot);

                if (fixedPeriod.getFacultyId() != null) {
                    markFacultyOccupied(fixedPeriod.getFacultyId(), day, period);
                    incrementFacultyDailyCount(fixedPeriod.getFacultyId(), day);
                }
            }
        }

        // Track, per subject, which days already have at least one session placed —
        // this is what enforces "subject balancing" (spread across the week).
        Map<Integer, Set<Integer>> daysUsedBySubject = new HashMap<>();

        // Place subjects in priority order — higher priority subjects get first pick of slots.
        for (Subject subject : context.getSubjects()) {
            int sessionsNeeded = subject.getSessionsPerWeek();
            int sessionsPlaced = 0;
            int slotsPerSession = subject.isLab() ? 2 : 1;

            daysUsedBySubject.putIfAbsent(subject.getSubjectId(), new HashSet<>());

            // Try repeatedly until we've placed every required session, or we run out of options.
            int attemptsRemaining = sessionsNeeded * context.getTotalWorkingDays() * context.getPeriodsPerDay();
            while (sessionsPlaced < sessionsNeeded && attemptsRemaining > 0) {
                attemptsRemaining--;

                PlacementAttempt placement = findPlacement(context, grid, subject, slotsPerSession, daysUsedBySubject.get(subject.getSubjectId()));

                if (placement == null) {
                    // No valid slot found in this pass — relax the "balance across days" rule
                    // and try again, since a fully-balanced placement may simply not exist.
                    placement = findPlacement(context, grid, subject, slotsPerSession, Collections.emptySet());
                }

                if (placement == null) {
                    break; // genuinely cannot place another session of this subject right now
                }

                // Commit the placement to the grid and the result.
                for (int offset = 0; offset < slotsPerSession; offset++) {
                    int period = placement.periodIndex + offset;
                    grid[placement.dayIndex][period] = true;

                    TimetableSlot slot = new TimetableSlot(placement.dayIndex, period, subject.getSubjectId(), placement.facultyId);
                    slot.setLabBlockStart(subject.isLab() && offset == 0);
                    result.addSlot(slot);
                }

                markFacultyOccupied(placement.facultyId, placement.dayIndex, placement.periodIndex);
                if (slotsPerSession == 2) {
                    markFacultyOccupied(placement.facultyId, placement.dayIndex, placement.periodIndex + 1);
                }
                incrementFacultyDailyCount(placement.facultyId, placement.dayIndex);

                daysUsedBySubject.get(subject.getSubjectId()).add(placement.dayIndex);
                sessionsPlaced++;
            }

            if (sessionsPlaced < sessionsNeeded) {
                int missing = sessionsNeeded - sessionsPlaced;
                result.addUnplacedSession(missing + " session(s) of \"" + subject.getSubjectName()
                        + "\" could not be placed — likely too few free slots or qualified faculty available.");
            }
        }

        return result;
    }

    /**
     * Searches for ONE valid (day, period, faculty) placement for the next
     * session of the given subject. Days and periods are shuffled before
     * being tried — this is the "randomization" half of "randomization with
     * optimization": every call can return a different valid answer instead
     * of always picking the first technically-valid slot in row-major order.
     */
    private PlacementAttempt findPlacement(SchedulingContext context, boolean[][] grid, Subject subject,
                                            int slotsPerSession, Set<Integer> daysToAvoid) {

        List<Integer> dayOrder = shuffledRange(context.getTotalWorkingDays());
        List<Integer> periodOrder = shuffledRange(context.getPeriodsPerDay());

        List<Integer> qualifiedFaculty = context.getFacultyIdsBySubjectId().get(subject.getSubjectId());
        if (qualifiedFaculty == null || qualifiedFaculty.isEmpty()) {
            return null; // no one is qualified to teach this subject at all — a setup/data problem, not a scheduling one
        }

        for (int day : dayOrder) {
            if (daysToAvoid.contains(day)) {
                continue; // subject balancing: skip days that already have a session of this subject, on the first pass
            }

            for (int period : periodOrder) {
                if (period + slotsPerSession > context.getPeriodsPerDay()) {
                    continue; // a 2-slot lab can't start in the very last period of the day
                }
                if (!cellsAreFree(grid, day, period, slotsPerSession)) {
                    continue;
                }

                Integer facultyId = pickAvailableFaculty(context, qualifiedFaculty, day, period, slotsPerSession);
                if (facultyId != null) {
                    return new PlacementAttempt(day, period, facultyId);
                }
            }
        }
        return null;
    }

    /** Shuffles a candidate faculty list and returns the first one who is free + under their daily cap for every slot in this session. */
    private Integer pickAvailableFaculty(SchedulingContext context, List<Integer> qualifiedFaculty,
                                          int day, int period, int slotsPerSession) {

        List<Integer> shuffledFaculty = new ArrayList<>(qualifiedFaculty);
        Collections.shuffle(shuffledFaculty, random);

        for (int facultyId : shuffledFaculty) {
            if (isFacultyFreeForSession(context, facultyId, day, period, slotsPerSession)
                    && isUnderDailyCap(context, facultyId, day)) {
                return facultyId;
            }
        }
        return null;
    }

    private boolean isFacultyFreeForSession(SchedulingContext context, int facultyId, int day, int period, int slotsPerSession) {
        for (int offset = 0; offset < slotsPerSession; offset++) {
            int checkPeriod = period + offset;
            int key = encodeSlotKey(day, checkPeriod);

            // Blocked via faculty_availability (Module 3)
            Set<Integer> blocked = context.getFacultyBlockedSlots().getOrDefault(facultyId, Collections.emptySet());
            if (blocked.contains(key)) {
                return false;
            }

            // Already teaching another active section at this exact slot (Module 3: conflict prevention)
            Set<Integer> busyElsewhere = context.getFacultyBusyElsewhere().getOrDefault(facultyId, Collections.emptySet());
            if (busyElsewhere.contains(key)) {
                return false;
            }

            // Already used by this engine run (e.g. for a fixed period or an earlier subject)
            Set<Integer> occupiedThisRun = facultyOccupiedThisRun.getOrDefault(facultyId, Collections.emptySet());
            if (occupiedThisRun.contains(key)) {
                return false;
            }
        }
        return true;
    }

    private boolean isUnderDailyCap(SchedulingContext context, int facultyId, int day) {
        int maxPerDay = context.getFacultyMaxPerDay().getOrDefault(facultyId, Integer.MAX_VALUE);
        int usedSoFar = facultyPeriodsUsedPerDay
                .getOrDefault(facultyId, Collections.emptyMap())
                .getOrDefault(day, 0);
        return usedSoFar < maxPerDay;
    }

    private void markFacultyOccupied(Integer facultyId, int day, int period) {
        if (facultyId == null) {
            return;
        }
        facultyOccupiedThisRun.computeIfAbsent(facultyId, k -> new HashSet<>()).add(encodeSlotKey(day, period));
    }

    private void incrementFacultyDailyCount(Integer facultyId, int day) {
        if (facultyId == null) {
            return;
        }
        facultyPeriodsUsedPerDay
                .computeIfAbsent(facultyId, k -> new HashMap<>())
                .merge(day, 1, Integer::sum);
    }

    private boolean cellsAreFree(boolean[][] grid, int day, int startPeriod, int count) {
        for (int offset = 0; offset < count; offset++) {
            if (grid[day][startPeriod + offset]) {
                return false;
            }
        }
        return true;
    }

    private boolean isInBounds(SchedulingContext context, int day, int period) {
        return day >= 0 && day < context.getTotalWorkingDays()
                && period >= 0 && period < context.getPeriodsPerDay();
    }

    /** Returns a shuffled list [0, 1, ..., n-1] — used to randomize day/period try-order each placement attempt. */
    private List<Integer> shuffledRange(int n) {
        List<Integer> range = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            range.add(i);
        }
        Collections.shuffle(range, random);
        return range;
    }

    /** Same encoding scheme as FacultyAvailabilityDao — kept consistent so DB-loaded blocked-slot sets line up with engine-computed ones. */
    private int encodeSlotKey(int day, int period) {
        return day * 100 + period;
    }

    /** Internal value-holder for one candidate (day, period, faculty) placement. Not exposed outside the engine. */
    private static class PlacementAttempt {
        final int dayIndex;
        final int periodIndex;
        final int facultyId;

        PlacementAttempt(int dayIndex, int periodIndex, int facultyId) {
            this.dayIndex = dayIndex;
            this.periodIndex = periodIndex;
            this.facultyId = facultyId;
        }
    }
}
