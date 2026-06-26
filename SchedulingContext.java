package com.smarttimetable.dao;

import com.smarttimetable.model.TimetableSlot;
import com.smarttimetable.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the `timetable_slot` table — the actual generated grid cells.
 *
 * This DAO is written around BATCH inserts deliberately: the engine
 * produces an entire week's worth of slots (often 30-40+ rows) in one shot,
 * and inserting them one-by-one with separate round trips would be slow and
 * pointless. insertBatch() wraps everything in a single JDBC batch.
 */
public class TimetableSlotDao {

    /**
     * Inserts an entire generated timetable (all slots for one version) in
     * a single batch operation. Called exactly once per "Generate" click.
     */
    public void insertBatch(int timetableVersionId, List<TimetableSlot> slots) throws SQLException {
        String sql = "INSERT INTO timetable_slot "
                   + "(timetable_version_id, day_index, period_index, subject_id, faculty_id, is_lab_block_start) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false); // batch as a single unit for speed + atomicity

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (TimetableSlot slot : slots) {
                    statement.setInt(1, timetableVersionId);
                    statement.setInt(2, slot.getDayIndex());
                    statement.setInt(3, slot.getPeriodIndex());
                    setNullableInt(statement, 4, slot.getSubjectId());
                    setNullableInt(statement, 5, slot.getFacultyId());
                    statement.setInt(6, slot.isLabBlockStart() ? 1 : 0);
                    statement.addBatch();
                }
                statement.executeBatch();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    /** Returns every slot for one timetable version, with subject/faculty names joined in for direct display. */
    public List<TimetableSlot> findByVersionId(int timetableVersionId) throws SQLException {
        String sql = "SELECT ts.*, sub.subject_name, f.faculty_name "
                   + "FROM timetable_slot ts "
                   + "LEFT JOIN subject sub ON sub.subject_id = ts.subject_id "
                   + "LEFT JOIN faculty f ON f.faculty_id = ts.faculty_id "
                   + "WHERE ts.timetable_version_id = ? "
                   + "ORDER BY ts.day_index ASC, ts.period_index ASC";

        List<TimetableSlot> slots = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, timetableVersionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    slots.add(mapRowToSlot(resultSet));
                }
            }
        }
        return slots;
    }

    /**
     * Returns every slot, across ALL sections' ACTIVE timetable versions,
     * where the given faculty member is teaching. This is the query the
     * engine's conflict-prevention step relies on: "is this teacher already
     * busy at this exact day+period in some OTHER section's timetable?"
     */
    public List<TimetableSlot> findActiveSlotsByFacultyId(int facultyId) throws SQLException {
        String sql = "SELECT ts.* FROM timetable_slot ts "
                   + "JOIN timetable_version tv ON tv.timetable_version_id = ts.timetable_version_id "
                   + "WHERE ts.faculty_id = ? AND tv.is_active = 1";

        List<TimetableSlot> slots = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, facultyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    slots.add(mapRowToSlot(resultSet));
                }
            }
        }
        return slots;
    }

    private void setNullableInt(PreparedStatement statement, int parameterIndex, Integer value) throws SQLException {
        if (value == null) {
            statement.setNull(parameterIndex, java.sql.Types.INTEGER);
        } else {
            statement.setInt(parameterIndex, value);
        }
    }

    private TimetableSlot mapRowToSlot(ResultSet resultSet) throws SQLException {
        TimetableSlot slot = new TimetableSlot();
        slot.setTimetableSlotId(resultSet.getInt("timetable_slot_id"));
        slot.setTimetableVersionId(resultSet.getInt("timetable_version_id"));
        slot.setDayIndex(resultSet.getInt("day_index"));
        slot.setPeriodIndex(resultSet.getInt("period_index"));

        int subjectId = resultSet.getInt("subject_id");
        slot.setSubjectId(resultSet.wasNull() ? null : subjectId);

        int facultyId = resultSet.getInt("faculty_id");
        slot.setFacultyId(resultSet.wasNull() ? null : facultyId);

        slot.setLabBlockStart(resultSet.getInt("is_lab_block_start") == 1);

        // These columns only exist when the join to subject/faculty was performed.
        try {
            slot.setSubjectName(resultSet.getString("subject_name"));
            slot.setFacultyName(resultSet.getString("faculty_name"));
        } catch (SQLException ignored) {
            // Column not present in this query variant — fine, denormalized fields stay null.
        }

        return slot;
    }
}
