package com.smarttimetable.dao;

import com.smarttimetable.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the `class` table — e.g. "CSE 2nd Year", "ECE 3rd Year".
 * Deliberately tiny: a Class is just a name + id, all the interesting data
 * (sections, timetables) hangs off Section, not Class directly.
 */
public class ClassDao {

    public int insert(String className) throws SQLException {
        String sql = "INSERT INTO class (class_name) VALUES (?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, className);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Insert into class failed — no generated ID returned.");
    }

    public void delete(int classId) throws SQLException {
        String sql = "DELETE FROM class WHERE class_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, classId);
            statement.executeUpdate();
        }
    }

    /** Returns a list of [class_id, class_name] pairs for populating dropdowns. */
    public List<String[]> findAll() throws SQLException {
        String sql = "SELECT class_id, class_name FROM class ORDER BY class_name ASC";
        List<String[]> classes = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                classes.add(new String[] {
                    String.valueOf(resultSet.getInt("class_id")),
                    resultSet.getString("class_name")
                });
            }
        }
        return classes;
    }
}
