package com.smarttimetable.dao;

import com.smarttimetable.model.Subject;
import com.smarttimetable.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all direct SQL access for the `subject` table.
 */
public class SubjectDao {

    public int insert(Subject subject) throws SQLException {
        String sql = "INSERT INTO subject (subject_name, subject_code, is_lab, weekly_periods, priority_level) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, subject.getSubjectName());
            statement.setString(2, subject.getSubjectCode());
            statement.setInt(3, subject.isLab() ? 1 : 0);
            statement.setInt(4, subject.getWeeklyPeriods());
            statement.setInt(5, subject.getPriorityLevel());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Insert into subject failed — no generated ID returned.");
    }

    public void update(Subject subject) throws SQLException {
        String sql = "UPDATE subject SET subject_name = ?, subject_code = ?, is_lab = ?, "
                   + "weekly_periods = ?, priority_level = ? WHERE subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, subject.getSubjectName());
            statement.setString(2, subject.getSubjectCode());
            statement.setInt(3, subject.isLab() ? 1 : 0);
            statement.setInt(4, subject.getWeeklyPeriods());
            statement.setInt(5, subject.getPriorityLevel());
            statement.setInt(6, subject.getSubjectId());
            statement.executeUpdate();
        }
    }

    public void delete(int subjectId) throws SQLException {
        String sql = "DELETE FROM subject WHERE subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, subjectId);
            statement.executeUpdate();
        }
    }

    public Subject findById(int subjectId) throws SQLException {
        String sql = "SELECT * FROM subject WHERE subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, subjectId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToSubject(resultSet);
                }
            }
        }
        return null;
    }

    /** Subjects are returned highest-priority first — this is the natural order the engine wants to process them in. */
    public List<Subject> findAll() throws SQLException {
        String sql = "SELECT * FROM subject ORDER BY priority_level DESC, subject_name ASC";
        List<Subject> subjects = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                subjects.add(mapRowToSubject(resultSet));
            }
        }
        return subjects;
    }

    private Subject mapRowToSubject(ResultSet resultSet) throws SQLException {
        Subject subject = new Subject();
        subject.setSubjectId(resultSet.getInt("subject_id"));
        subject.setSubjectName(resultSet.getString("subject_name"));
        subject.setSubjectCode(resultSet.getString("subject_code"));
        subject.setLab(resultSet.getInt("is_lab") == 1);
        subject.setWeeklyPeriods(resultSet.getInt("weekly_periods"));
        subject.setPriorityLevel(resultSet.getInt("priority_level"));
        return subject;
    }
}
