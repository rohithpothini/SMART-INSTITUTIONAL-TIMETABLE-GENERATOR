package com.smarttimetable.dao;

import com.smarttimetable.model.FixedPeriod;
import com.smarttimetable.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the `fixed_period` table — periods locked in advance that the
 * generation engine must never overwrite (Module 4: "Fixed periods").
 */
public class FixedPeriodDao {

    public int insert(FixedPeriod fixedPeriod) throws SQLException {
        String sql = "INSERT INTO fixed_period (section_id, day_index, period_index, subject_id, faculty_id, label) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, fixedPeriod.getSectionId());
            statement.setInt(2, fixedPeriod.getDayIndex());
            statement.setInt(3, fixedPeriod.getPeriodIndex());
            setNullableInt(statement, 4, fixedPeriod.getSubjectId());
            setNullableInt(statement, 5, fixedPeriod.getFacultyId());
            statement.setString(6, fixedPeriod.getLabel());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Insert into fixed_period failed — no generated ID returned.");
    }

    public void delete(int fixedPeriodId) throws SQLException {
        String sql = "DELETE FROM fixed_period WHERE fixed_period_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, fixedPeriodId);
            statement.executeUpdate();
        }
    }

    /** Returns every fixed/locked period for one section — this is what the engine "pre-fills" before scheduling anything else. */
    public List<FixedPeriod> findBySectionId(int sectionId) throws SQLException {
        String sql = "SELECT * FROM fixed_period WHERE section_id = ?";
        List<FixedPeriod> fixedPeriods = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sectionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    fixedPeriods.add(mapRowToFixedPeriod(resultSet));
                }
            }
        }
        return fixedPeriods;
    }

    /** Helper to write a possibly-null Integer into a PreparedStatement without manual null-checking at every call site. */
    private void setNullableInt(PreparedStatement statement, int parameterIndex, Integer value) throws SQLException {
        if (value == null) {
            statement.setNull(parameterIndex, java.sql.Types.INTEGER);
        } else {
            statement.setInt(parameterIndex, value);
        }
    }

    private FixedPeriod mapRowToFixedPeriod(ResultSet resultSet) throws SQLException {
        FixedPeriod fixedPeriod = new FixedPeriod();
        fixedPeriod.setFixedPeriodId(resultSet.getInt("fixed_period_id"));
        fixedPeriod.setSectionId(resultSet.getInt("section_id"));
        fixedPeriod.setDayIndex(resultSet.getInt("day_index"));
        fixedPeriod.setPeriodIndex(resultSet.getInt("period_index"));

        int subjectId = resultSet.getInt("subject_id");
        fixedPeriod.setSubjectId(resultSet.wasNull() ? null : subjectId);

        int facultyId = resultSet.getInt("faculty_id");
        fixedPeriod.setFacultyId(resultSet.wasNull() ? null : facultyId);

        fixedPeriod.setLabel(resultSet.getString("label"));
        return fixedPeriod;
    }
}
