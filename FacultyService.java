package com.smarttimetable.dao;

import com.smarttimetable.model.CalendarException;
import com.smarttimetable.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the `calendar_exception` table — holidays AND special class dates
 * for a given term. This is the original V1 "holiday exclusion" / "special
 * class inclusion" feature, now scoped per calendar_config (per term).
 */
public class CalendarExceptionDao {

    public int insert(int calendarConfigId, CalendarException exception) throws SQLException {
        String sql = "INSERT INTO calendar_exception (calendar_config_id, exception_date, exception_type, note) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, calendarConfigId);
            statement.setString(2, exception.getExceptionDate());
            statement.setString(3, exception.getExceptionType().name());
            statement.setString(4, exception.getNote());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Insert into calendar_exception failed — no generated ID returned.");
    }

    public void delete(int calendarExceptionId) throws SQLException {
        String sql = "DELETE FROM calendar_exception WHERE calendar_exception_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, calendarExceptionId);
            statement.executeUpdate();
        }
    }

    /** Returns every holiday/special-date exception for one term, ordered chronologically. */
    public List<CalendarException> findByCalendarConfigId(int calendarConfigId) throws SQLException {
        String sql = "SELECT * FROM calendar_exception WHERE calendar_config_id = ? ORDER BY exception_date ASC";
        List<CalendarException> exceptions = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, calendarConfigId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    exceptions.add(mapRowToException(resultSet));
                }
            }
        }
        return exceptions;
    }

    private CalendarException mapRowToException(ResultSet resultSet) throws SQLException {
        CalendarException exception = new CalendarException();
        exception.setCalendarExceptionId(resultSet.getInt("calendar_exception_id"));
        exception.setCalendarConfigId(resultSet.getInt("calendar_config_id"));
        exception.setExceptionDate(resultSet.getString("exception_date"));
        exception.setExceptionType(CalendarException.ExceptionType.valueOf(resultSet.getString("exception_type")));
        exception.setNote(resultSet.getString("note"));
        return exception;
    }
}
