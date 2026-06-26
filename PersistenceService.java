package com.smarttimetable.dao;

import com.smarttimetable.model.ConflictReport;
import com.smarttimetable.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the `conflict_report` table — persisted output of the
 * ConflictChecker (Module 6: Analytics -> Conflict reports).
 */
public class ConflictReportDao {

    /** Saves every detected conflict for one timetable version in a single batch. */
    public void insertBatch(int timetableVersionId, List<ConflictReport> conflicts) throws SQLException {
        String sql = "INSERT INTO conflict_report "
                   + "(timetable_version_id, conflict_type, day_index, period_index, description) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (ConflictReport conflict : conflicts) {
                    statement.setInt(1, timetableVersionId);
                    statement.setString(2, conflict.getConflictType().name());
                    setNullableInt(statement, 3, conflict.getDayIndex());
                    setNullableInt(statement, 4, conflict.getPeriodIndex());
                    statement.setString(5, conflict.getDescription());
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

    public List<ConflictReport> findByVersionId(int timetableVersionId) throws SQLException {
        String sql = "SELECT * FROM conflict_report WHERE timetable_version_id = ?";
        List<ConflictReport> conflicts = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, timetableVersionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    conflicts.add(mapRowToConflict(resultSet));
                }
            }
        }
        return conflicts;
    }

    private void setNullableInt(PreparedStatement statement, int parameterIndex, Integer value) throws SQLException {
        if (value == null) {
            statement.setNull(parameterIndex, java.sql.Types.INTEGER);
        } else {
            statement.setInt(parameterIndex, value);
        }
    }

    private ConflictReport mapRowToConflict(ResultSet resultSet) throws SQLException {
        ConflictReport conflict = new ConflictReport();
        conflict.setConflictReportId(resultSet.getInt("conflict_report_id"));
        conflict.setTimetableVersionId(resultSet.getInt("timetable_version_id"));
        conflict.setConflictType(ConflictReport.ConflictType.valueOf(resultSet.getString("conflict_type")));

        int dayIndex = resultSet.getInt("day_index");
        conflict.setDayIndex(resultSet.wasNull() ? null : dayIndex);

        int periodIndex = resultSet.getInt("period_index");
        conflict.setPeriodIndex(resultSet.wasNull() ? null : periodIndex);

        conflict.setDescription(resultSet.getString("description"));
        return conflict;
    }
}
