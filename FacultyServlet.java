package com.smarttimetable.engine;

import com.smarttimetable.model.TimetableSlot;

import java.util.ArrayList;
import java.util.List;

/**
 * The output of one TimetableEngine.generate() call: the actual grid of
 * slots produced, plus diagnostics about how the generation went.
 *
 * unplacedSessions is important — a real-world timetable problem is
 * sometimes OVER-constrained (e.g. too many subjects, too few periods).
 * Rather than silently failing or throwing an exception, the engine places
 * everything it possibly can and reports what it could NOT place, so the
 * user sees a clear, honest result instead of a mysteriously incomplete grid.
 */
public class SchedulingResult {

    private final List<TimetableSlot> slots = new ArrayList<>();
    private final List<String> unplacedSessions = new ArrayList<>();
    private long seedUsed;

    public List<TimetableSlot> getSlots() {
        return slots;
    }

    public void addSlot(TimetableSlot slot) {
        slots.add(slot);
    }

    public List<String> getUnplacedSessions() {
        return unplacedSessions;
    }

    public void addUnplacedSession(String description) {
        unplacedSessions.add(description);
    }

    public boolean isFullyScheduled() {
        return unplacedSessions.isEmpty();
    }

    public long getSeedUsed() {
        return seedUsed;
    }

    public void setSeedUsed(long seedUsed) {
        this.seedUsed = seedUsed;
    }
}
