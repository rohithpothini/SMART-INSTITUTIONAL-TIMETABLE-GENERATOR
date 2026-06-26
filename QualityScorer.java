package com.smarttimetable.dao;

import com.smarttimetable.model.Section;
import com.smarttimetable.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the `section` table — the actual unit a timetable is generated
 * for (e.g. "CSE 2nd Year - Section A"). Every query here joins back to
 * `class` so callers get the human-readable class name for free, instead
 * of having to make a second round-trip.
 */
public class SectionDao {

    public int insert(Section section) throws SQLException {
        String sql = "INSERT INTO section (class_id, section_name, student_count) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, section.getClassId());
            statement.setString(2, section.getSectionName());
            statement.setInt(3, section.getStudentCount());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Insert into section failed — no generated ID returned.");
    }

    public void delete(int sectionId) throws SQLException {
        String sql = "DELETE FROM section WHERE section_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sectionId);
            statement.executeUpdate();
        }
    }

    public Section findById(int sectionId) throws SQLException {
        String sql = "SELECT sec.section_id, sec.class_id, c.class_name, sec.section_name, sec.student_count "
                   + "FROM section sec JOIN class c ON c.class_id = sec.class_id "
                   + "WHERE sec.section_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sectionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToSection(resultSet);
                }
            }
        }
        return null;
    }

    /** Returns every section across every class, joined with the class name for display. */
    public List<Section> findAll() throws SQLException {
        String sql = "SELECT sec.section_id, sec.class_id, c.class_name, sec.section_name, sec.student_count "
                   + "FROM section sec JOIN class c ON c.class_id = sec.class_id "
                   + "ORDER BY c.class_name ASC, sec.section_name ASC";

        List<Section> sections = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                sections.add(mapRowToSection(resultSet));
            }
        }
        return sections;
    }

    private Section mapRowToSection(ResultSet resultSet) throws SQLException {
        Section section = new Section();
        section.setSectionId(resultSet.getInt("section_id"));
        section.setClassId(resultSet.getInt("class_id"));
        section.setClassName(resultSet.getString("class_name"));
        section.setSectionName(resultSet.getString("section_name"));
        section.setStudentCount(resultSet.getInt("student_count"));
        return section;
    }
}
