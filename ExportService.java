package com.smarttimetable.dao;

import com.smarttimetable.model.CalendarConfig;
import com.smarttimetable.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the `calendar_config` table — one row per academic term
 * (Module 5: semester planner). This carries forward the original V1
 * "start date / end date / working days" feature, just scoped to a named
 * term instead of being a single global setting.
 */
public class CalendarConfigDao {

    public int insert(CalendarConfig config) throws SQLException {
        String sql = "INSERT INTO calendar_config (term_name, start_date, end_date, working_days) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, config.getTermName());
            statement.setString(2, config.getStartDate());
            statement.setString(3, config.getEndDate());
            statement.setString(4, config.getWorkingDaysCsv());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Insert into calendar_config failed — no generated ID returned.");
    }

    public void update(CalendarConfig config) throws SQLException {
        String sql = "UPDATE calendar_config SET term_name = ?, start_date = ?, end_date = ?, working_days = ? "
                   + "WHERE calendar_config_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, config.getTermName());
            statement.setString(2, config.getStartDate());
            statement.setString(3, config.getEndDate());
            statement.setString(4, config.getWorkingDaysCsv());
            statement.setInt(5, config.getCalendarConfigId());
            statement.executeUpdate();
        }
    }

    public CalendarConfig findById(int calendarConfigId) throws SQLException {
        String sql = "SELECT * FROM calendar_config WHERE calendar_config_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, calendarConfigId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToConfig(resultSet);
                }
            }
        }
        return null;
    }

    /** Returns all terms, most recently created first — powers the "semester planner" list view. */
    public List<CalendarConfig> findAll() throws SQLException {
        String sql = "SELECT * FROM calendar_config ORDER BY start_date DESC";
        List<CalendarConfig> configs = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                configs.add(mapRowToConfig(resultSet));
            }
        }
        return configs;
    }

    private CalendarConfig mapRowToConfig(ResultSet resultSet) throws SQLException {
        CalendarConfig config = new CalendarConfig();
        config.setCalendarConfigId(resultSet.getInt("calendar_config_id"));
        config.setTermName(resultSet.getString("term_name"));
        config.setStartDate(resultSet.getString("start_date"));
        config.setEndDate(resultSet.getString("end_date"));
        config.setWorkingDaysCsv(resultSet.getString("working_days"));
        return config;
    }
}
