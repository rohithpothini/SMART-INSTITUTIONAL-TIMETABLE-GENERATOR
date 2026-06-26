-- ============================================================================
-- SAMPLE DATASET — Smart Institutional Timetable Generator V2
--
-- Run this AFTER schema.sql to populate the database with realistic demo
-- data: one class with two sections, a full subject list (including labs
-- and a priority subject), a faculty roster with overlapping qualifications
-- (so the engine actually has choices to make), an academic term with a
-- holiday and a special class date, and a couple of fixed periods.
--
-- This is enough data to immediately click "Generate Timetable" and see a
-- non-trivial, realistic result — not an empty database that requires a
-- lot of manual data entry before the project can be demoed.
-- ============================================================================

-- ---- Classes & Sections ----
INSERT INTO class (class_name) VALUES ('B.Tech CSE - 2nd Year');
INSERT INTO class (class_name) VALUES ('B.Tech ECE - 3rd Year');

INSERT INTO section (class_id, section_name, student_count) VALUES (1, 'A', 62);
INSERT INTO section (class_id, section_name, student_count) VALUES (1, 'B', 58);
INSERT INTO section (class_id, section_name, student_count) VALUES (2, 'A', 54);

-- ---- Subjects ----
-- weekly_periods: how many periods/week. priority_level: higher = scheduled first.
INSERT INTO subject (subject_name, subject_code, is_lab, weekly_periods, priority_level) VALUES
    ('Data Structures & Algorithms', 'CS201', 0, 5, 8),
    ('DSA Lab',                       'CS201L', 1, 2, 8),
    ('Database Management Systems',  'CS202', 0, 4, 6),
    ('DBMS Lab',                      'CS202L', 1, 2, 6),
    ('Engineering Mathematics III',  'MA201', 0, 4, 7),
    ('Digital Logic Design',         'EC201', 0, 3, 5),
    ('Object Oriented Programming',  'CS203', 0, 4, 6),
    ('Technical Communication',      'HU101', 0, 2, 2),
    ('Environmental Science',        'GE101', 0, 2, 1);

-- ---- Faculty ----
INSERT INTO faculty (faculty_name, email, max_periods_per_day, max_periods_per_week) VALUES
    ('Dr. Anjali Rao',     'anjali.rao@college.edu',     5, 22),
    ('Mr. Vikram Sharma',  'vikram.sharma@college.edu',  6, 26),
    ('Dr. Priya Nair',     'priya.nair@college.edu',     5, 20),
    ('Ms. Fatima Sheikh',  'fatima.sheikh@college.edu',  6, 24),
    ('Mr. Arjun Mehta',    'arjun.mehta@college.edu',    4, 18),
    ('Dr. Lakshmi Iyer',   'lakshmi.iyer@college.edu',   5, 22);

-- ---- Faculty <-> Subject qualifications ----
-- Note several subjects have MORE THAN ONE qualified faculty member on
-- purpose — this is what lets the engine's randomization actually choose
-- between real alternatives instead of having only one valid assignment.
INSERT INTO faculty_subject (faculty_id, subject_id) VALUES
    (1, 1), (1, 2),                  -- Dr. Rao: DSA + DSA Lab
    (2, 1), (2, 2),                  -- Mr. Sharma: also qualified for DSA + DSA Lab
    (3, 3), (3, 4),                  -- Dr. Nair: DBMS + DBMS Lab
    (4, 5),                          -- Ms. Sheikh: Engineering Maths
    (5, 6),                          -- Mr. Mehta: Digital Logic Design
    (6, 7),                          -- Dr. Iyer: OOP
    (2, 8),                          -- Mr. Sharma also teaches Technical Communication
    (4, 9);                          -- Ms. Sheikh also teaches Environmental Science

-- ---- Faculty availability blocks ----
-- Dr. Rao is unavailable Wednesday period 3 (e.g. a standing department meeting).
INSERT INTO faculty_availability (faculty_id, day_index, period_index, is_available) VALUES (1, 2, 2, 0);

-- ---- Academic term (Module 5) ----
INSERT INTO calendar_config (term_name, start_date, end_date, working_days) VALUES
    ('Semester 1, 2026-27', '2026-07-01', '2026-11-30', '0,1,2,3,4');

-- ---- Calendar exceptions: one holiday, one special class date ----
INSERT INTO calendar_exception (calendar_config_id, exception_date, exception_type, note) VALUES
    (1, '2026-08-15', 'HOLIDAY', 'Independence Day'),
    (1, '2026-08-30', 'SPECIAL_CLASS', 'Makeup Sunday class for missed lab session');

-- ---- Fixed periods (Module 4) ----
-- Monday period 0 is always Assembly for Section A (no subject/faculty attached).
INSERT INTO fixed_period (section_id, day_index, period_index, subject_id, faculty_id, label) VALUES
    (1, 0, 0, NULL, NULL, 'Assembly');
