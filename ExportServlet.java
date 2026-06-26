package com.smarttimetable.service;

import com.smarttimetable.dao.TimetableSlotDao;
import com.smarttimetable.dao.TimetableVersionDao;
import com.smarttimetable.model.TimetableSlot;
import com.smarttimetable.model.TimetableVersion;

import java.sql.SQLException;
import java.util.List;

/**
 * Module 7 — Persistence: save/load/history/duplicate.
 *
 * "Save" and "Generate" are effectively the same operation in this design
 * (see TimetableGenerationService.generateAndSave — every generation IS a
 * save), so this service focuses on the read side: loading a specific past
 * version back as the active one, and listing history. Duplicate logic
 * lives in TimetableGenerationService since it reuses the engine's
 * persistence helpers directly.
 */
public class PersistenceService {

    private final TimetableVersionDao timetableVersionDao = new TimetableVersionDao();
    private final TimetableSlotDao timetableSlotDao = new TimetableSlotDao();

    /** Module 7 — Load: makes a previously generated version the section's active/current one. */
    public void loadVersion(int sectionId, int timetableVersionId) throws SQLException {
        timetableVersionDao.setActiveVersion(sectionId, timetableVersionId);
    }

    /** Returns the slots for one version — what actually renders in the grid once a version is loaded. */
    public List<TimetableSlot> getSlotsForVersion(int timetableVersionId) throws SQLException {
        return timetableSlotDao.findByVersionId(timetableVersionId);
    }

    public TimetableVersion getActiveVersionForSection(int sectionId) throws SQLException {
        return timetableVersionDao.findActiveBySectionId(sectionId);
    }

    /** Module 7 — History: every version ever generated for a section, most recent first. */
    public List<TimetableVersion> getHistoryForSection(int sectionId) throws SQLException {
        return timetableVersionDao.findBySectionId(sectionId);
    }

    public void deleteVersion(int timetableVersionId) throws SQLException {
        timetableVersionDao.delete(timetableVersionId);
    }
}
