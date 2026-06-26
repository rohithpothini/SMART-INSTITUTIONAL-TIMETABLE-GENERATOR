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
 * Manages the faculty_subject bridge table — i.e. "which teachers can teach
 * which subjects". This is the backbone of the engine's allocation step:
 * before assigning a faculty member to a slot, the engine asks this DAO
 * "who is qualified to teach Subject X?" and picks from that list only.
 */
public class FacultySubjectDao {

    /** Links a faculty member to a subject they are qualified to teach. */
    public void assignSubjectToFaculty(int facultyId, int subjectId) throws SQLException {
        String sql = "INSERT OR IGNORE INTO faculty_subject (faculty_id, subject_id) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, facultyId);
            statement.setInt(2, subjectId);
            statement.executeUpdate();
        }
    }

    public void removeSubjectFromFaculty(int facultyId, int subjectId) throws SQLException {
        String sql = "DELETE FROM faculty_subject WHERE faculty_id = ? AND subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, facultyId);
            statement.setInt(2, subjectId);
            statement.executeUpdate();
        }
    }

    /** Returns every subject a given faculty member is qualified to teach. */
    public List<Subject> findSubjectsByFacultyId(int facultyId) throws SQLException {
        String sql = "SELECT s.* FROM subject s "
                   + "JOIN faculty_subject fs ON fs.subject_id = s.subject_id "
                   + "WHERE fs.faculty_id = ? ORDER BY s.subject_name ASC";

        List<Subject> subjects = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, facultyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Subject subject = new Subject();
                    subject.setSubjectId(resultSet.getInt("subject_id"));
                    subject.setSubjectName(resultSet.getString("subject_name"));
                    subject.setSubjectCode(resultSet.getString("subject_code"));
                    subject.setLab(resultSet.getInt("is_lab") == 1);
                    subject.setWeeklyPeriods(resultSet.getInt("weekly_periods"));
                    subject.setPriorityLevel(resultSet.getInt("priority_level"));
                    subjects.add(subject);
                }
            }
        }
        return subjects;
    }

    /**
     * Returns the faculty_id of every faculty member qualified to teach the
     * given subject. The engine uses this list as the candidate pool when
     * it needs to assign a teacher to a Subject-X period.
     */
    public List<Integer> findFacultyIdsBySubjectId(int subjectId) throws SQLException {
        String sql = "SELECT faculty_id FROM faculty_subject WHERE subject_id = ?";
        List<Integer> facultyIds = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, subjectId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    facultyIds.add(resultSet.getInt("faculty_id"));
                }
            }
        }
        return facultyIds;
    }
}
