package com.smarttimetable.dao;

import com.smarttimetable.model.Faculty;
import com.smarttimetable.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all direct SQL access for the `faculty` table.
 *
 * Pattern used throughout this project: every DAO method opens its own
 * connection in a try-with-resources block and closes it before returning.
 * SQLite connections are lightweight, so this is simpler and safer than
 * trying to hand-roll a connection pool for a project this size.
 */
public class FacultyDao {

    /** Inserts a new faculty member and returns the generated faculty_id. */
    public int insert(Faculty faculty) throws SQLException {
        String sql = "INSERT INTO faculty (faculty_name, email, max_periods_per_day, max_periods_per_week) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, faculty.getFacultyName());
            statement.setString(2, faculty.getEmail());
            statement.setInt(3, faculty.getMaxPeriodsPerDay());
            statement.setInt(4, faculty.getMaxPeriodsPerWeek());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Insert into faculty failed — no generated ID returned.");
    }

    /** Updates every editable field of an existing faculty member. */
    public void update(Faculty faculty) throws SQLException {
        String sql = "UPDATE faculty SET faculty_name = ?, email = ?, "
                   + "max_periods_per_day = ?, max_periods_per_week = ? WHERE faculty_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, faculty.getFacultyName());
            statement.setString(2, faculty.getEmail());
            statement.setInt(3, faculty.getMaxPeriodsPerDay());
            statement.setInt(4, faculty.getMaxPeriodsPerWeek());
            statement.setInt(5, faculty.getFacultyId());
            statement.executeUpdate();
        }
    }

    /** Deletes a faculty member. Cascades to faculty_subject / faculty_availability via FK. */
    public void delete(int facultyId) throws SQLException {
        String sql = "DELETE FROM faculty WHERE faculty_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, facultyId);
            statement.executeUpdate();
        }
    }

    public Faculty findById(int facultyId) throws SQLException {
        String sql = "SELECT * FROM faculty WHERE faculty_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, facultyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToFaculty(resultSet);
                }
            }
        }
        return null;
    }

    public List<Faculty> findAll() throws SQLException {
        String sql = "SELECT * FROM faculty ORDER BY faculty_name ASC";
        List<Faculty> facultyList = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                facultyList.add(mapRowToFaculty(resultSet));
            }
        }
        return facultyList;
    }

    /** Maps the current row of a ResultSet into a Faculty object. Kept private — internal mapping detail. */
    private Faculty mapRowToFaculty(ResultSet resultSet) throws SQLException {
        Faculty faculty = new Faculty();
        faculty.setFacultyId(resultSet.getInt("faculty_id"));
        faculty.setFacultyName(resultSet.getString("faculty_name"));
        faculty.setEmail(resultSet.getString("email"));
        faculty.setMaxPeriodsPerDay(resultSet.getInt("max_periods_per_day"));
        faculty.setMaxPeriodsPerWeek(resultSet.getInt("max_periods_per_week"));
        return faculty;
    }
}
