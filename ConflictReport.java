-- ============================================================================
-- SMART INSTITUTIONAL TIMETABLE GENERATOR (V2)
-- Database Schema
-- Engine: SQLite 3
--
-- Design notes (read this before touching the tables):
--   - We keep "Class" and "Section" separate so a single class (e.g. "CSE 3rd Year")
--     can have multiple sections (A, B, C) each with their own timetable.
--   - faculty_subject is a many-to-many bridge: a teacher can teach several
--     subjects, and a subject can be taught by more than one qualified teacher.
--   - timetable_slot is the actual generated grid. One row = one period, for one
--     section, on one day. day_index uses 0=Mon .. 6=Sun so we can loop with %7.
--   - We store generated timetables as immutable snapshots (timetable_version)
--     so "history" (Module 7) is just old rows, not destructive overwrites.
-- ============================================================================

PRAGMA foreign_keys = ON;

-- ----------------------------------------------------------------------------
-- 1. CLASS  -> e.g. "B.Tech CSE - 2nd Year"
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS class (
    class_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    class_name    TEXT NOT NULL,              -- "CSE 2nd Year"
    created_at    TEXT NOT NULL DEFAULT (datetime('now'))
);

-- ----------------------------------------------------------------------------
-- 2. SECTION -> belongs to a class, e.g. Section "A" of "CSE 2nd Year"
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS section (
    section_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    class_id       INTEGER NOT NULL,
    section_name   TEXT NOT NULL,             -- "A", "B"...
    student_count  INTEGER DEFAULT 0,
    FOREIGN KEY (class_id) REFERENCES class(class_id) ON DELETE CASCADE,
    UNIQUE (class_id, section_name)
);

-- ----------------------------------------------------------------------------
-- 3. SUBJECT
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS subject (
    subject_id        INTEGER PRIMARY KEY AUTOINCREMENT,
    subject_name       TEXT NOT NULL,
    subject_code       TEXT,
    is_lab              INTEGER NOT NULL DEFAULT 0,   -- 1 = lab (needs 2 consecutive slots)
    weekly_periods       INTEGER NOT NULL DEFAULT 3,   -- how many periods/week this subject needs
    priority_level       INTEGER NOT NULL DEFAULT 0,   -- higher = scheduled first (Module 4)
    created_at           TEXT NOT NULL DEFAULT (datetime('now'))
);

-- ----------------------------------------------------------------------------
-- 4. FACULTY (renamed conceptually from "Teacher" -> Faculty for Module 3,
--    we keep the word "teacher" in comments since that's the familiar term)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS faculty (
    faculty_id          INTEGER PRIMARY KEY AUTOINCREMENT,
    faculty_name         TEXT NOT NULL,
    email                 TEXT,
    max_periods_per_day   INTEGER NOT NULL DEFAULT 6,   -- Module 3: workload cap
    max_periods_per_week  INTEGER NOT NULL DEFAULT 24,
    created_at            TEXT NOT NULL DEFAULT (datetime('now'))
);

-- ----------------------------------------------------------------------------
-- 5. FACULTY_SUBJECT -> bridge table (many-to-many: teacher <-> subject)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS faculty_subject (
    faculty_subject_id INTEGER PRIMARY KEY AUTOINCREMENT,
    faculty_id          INTEGER NOT NULL,
    subject_id           INTEGER NOT NULL,
    FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subject(subject_id) ON DELETE CASCADE,
    UNIQUE (faculty_id, subject_id)
);

-- ----------------------------------------------------------------------------
-- 6. FACULTY_AVAILABILITY -> Module 3: which day/period a faculty member is
--    NOT available (e.g. blocked for a meeting every Tuesday period 3)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS faculty_availability (
    availability_id INTEGER PRIMARY KEY AUTOINCREMENT,
    faculty_id        INTEGER NOT NULL,
    day_index          INTEGER NOT NULL,   -- 0=Mon ... 6=Sun
    period_index        INTEGER NOT NULL,   -- 0-based period slot in the day
    is_available         INTEGER NOT NULL DEFAULT 0,  -- 0 = blocked/unavailable
    FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id) ON DELETE CASCADE,
    UNIQUE (faculty_id, day_index, period_index)
);

-- ----------------------------------------------------------------------------
-- 7. PERIOD_TEMPLATE -> defines the daily period structure used by the engine
--    (period 0 = 9:00-9:50, etc.) and marks lunch break + fixed periods.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS period_template (
    period_template_id INTEGER PRIMARY KEY AUTOINCREMENT,
    period_index          INTEGER NOT NULL UNIQUE,  -- 0-based ordering
    start_time              TEXT NOT NULL,             -- "09:00"
    end_time                TEXT NOT NULL,             -- "09:50"
    is_lunch                  INTEGER NOT NULL DEFAULT 0, -- Module 4: lunch lock
    label                     TEXT                        -- "Period 1", "Lunch"
);

-- ----------------------------------------------------------------------------
-- 8. FIXED_PERIOD -> Module 4: periods that are locked in advance and the
--    engine must NOT touch (e.g. "Assembly" every Monday period 0, or a
--    specific subject pinned to a specific slot).
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS fixed_period (
    fixed_period_id INTEGER PRIMARY KEY AUTOINCREMENT,
    section_id        INTEGER NOT NULL,
    day_index           INTEGER NOT NULL,
    period_index         INTEGER NOT NULL,
    subject_id           INTEGER,         -- nullable: could just be "Assembly" with no subject
    faculty_id           INTEGER,
    label                 TEXT,             -- free text label, e.g. "Assembly"
    FOREIGN KEY (section_id) REFERENCES section(section_id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subject(subject_id) ON DELETE SET NULL,
    FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id) ON DELETE SET NULL,
    UNIQUE (section_id, day_index, period_index)
);

-- ----------------------------------------------------------------------------
-- 9. CALENDAR_CONFIG -> Module 5: one row per "academic term" the user defines
--    (keeps the original start date / end date / working days behaviour)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS calendar_config (
    calendar_config_id INTEGER PRIMARY KEY AUTOINCREMENT,
    term_name             TEXT NOT NULL,             -- "Semester 1, 2026"
    start_date              TEXT NOT NULL,             -- ISO "2026-06-01"
    end_date                TEXT NOT NULL,
    working_days            TEXT NOT NULL,             -- CSV of day_index e.g. "0,1,2,3,4"
    created_at              TEXT NOT NULL DEFAULT (datetime('now'))
);

-- ----------------------------------------------------------------------------
-- 10. CALENDAR_EXCEPTION -> Module 5: holidays AND special class dates,
--     distinguished by exception_type. This is the original "holiday
--     exclusion" / "special class inclusion" feature, generalized.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS calendar_exception (
    calendar_exception_id INTEGER PRIMARY KEY AUTOINCREMENT,
    calendar_config_id      INTEGER NOT NULL,
    exception_date            TEXT NOT NULL,           -- ISO date
    exception_type             TEXT NOT NULL CHECK (exception_type IN ('HOLIDAY','SPECIAL_CLASS')),
    note                        TEXT,
    FOREIGN KEY (calendar_config_id) REFERENCES calendar_config(calendar_config_id) ON DELETE CASCADE
);

-- ----------------------------------------------------------------------------
-- 11. TIMETABLE_VERSION -> Module 7 (Persistence): every "Generate" click
--     creates a new immutable version. Loading/duplicating/history all work
--     off this table instead of mutating slot data in place.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS timetable_version (
    timetable_version_id INTEGER PRIMARY KEY AUTOINCREMENT,
    section_id               INTEGER NOT NULL,
    calendar_config_id        INTEGER NOT NULL,
    version_name                TEXT NOT NULL,          -- "Draft 1", "Final - approved"
    quality_score                 INTEGER,                -- Module 2 + 6: 0-100 score
    generation_seed                INTEGER,                -- for reproducible randomization
    is_active                       INTEGER NOT NULL DEFAULT 1,  -- soft "current" flag
    created_at                      TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (section_id) REFERENCES section(section_id) ON DELETE CASCADE,
    FOREIGN KEY (calendar_config_id) REFERENCES calendar_config(calendar_config_id) ON DELETE CASCADE
);

-- ----------------------------------------------------------------------------
-- 12. TIMETABLE_SLOT -> the actual generated grid cells for one version.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS timetable_slot (
    timetable_slot_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    timetable_version_id    INTEGER NOT NULL,
    day_index                 INTEGER NOT NULL,
    period_index                INTEGER NOT NULL,
    subject_id                  INTEGER,        -- nullable: free period
    faculty_id                  INTEGER,
    is_lab_block_start             INTEGER NOT NULL DEFAULT 0, -- marks the first of a 2-slot lab
    FOREIGN KEY (timetable_version_id) REFERENCES timetable_version(timetable_version_id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subject(subject_id) ON DELETE SET NULL,
    FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id) ON DELETE SET NULL,
    UNIQUE (timetable_version_id, day_index, period_index)
);

-- ----------------------------------------------------------------------------
-- 13. CONFLICT_REPORT -> Module 6: persisted conflict-detection results for a
--     given timetable version (so analytics can be re-displayed without
--     re-running the checker every time).
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS conflict_report (
    conflict_report_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    timetable_version_id    INTEGER NOT NULL,
    conflict_type              TEXT NOT NULL,  -- "FACULTY_DOUBLE_BOOKING", "OVERLOAD", etc.
    day_index                    INTEGER,
    period_index                  INTEGER,
    description                    TEXT NOT NULL,
    FOREIGN KEY (timetable_version_id) REFERENCES timetable_version(timetable_version_id) ON DELETE CASCADE
);

-- ============================================================================
-- INDEXES — speed up the lookups the engine and analytics run constantly
-- ============================================================================
CREATE INDEX IF NOT EXISTS idx_slot_version       ON timetable_slot(timetable_version_id);
CREATE INDEX IF NOT EXISTS idx_slot_faculty        ON timetable_slot(faculty_id);
CREATE INDEX IF NOT EXISTS idx_faculty_subject_fid  ON faculty_subject(faculty_id);
CREATE INDEX IF NOT EXISTS idx_faculty_subject_sid  ON faculty_subject(subject_id);
CREATE INDEX IF NOT EXISTS idx_version_section       ON timetable_version(section_id);
CREATE INDEX IF NOT EXISTS idx_exception_calendar     ON calendar_exception(calendar_config_id);
CREATE INDEX IF NOT EXISTS idx_fixed_period_section    ON fixed_period(section_id);
