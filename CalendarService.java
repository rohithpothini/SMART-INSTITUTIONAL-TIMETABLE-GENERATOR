package com.smarttimetable.dao;

import com.smarttimetable.model.TimetableVersion;
import com.smarttimetable.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the `timetable_version` table — Module 7 (Persistence).
 *
 * Every "Generate" click creates a NEW version row rather than overwriting
 * the previous one. This single design decision is what gives us:
 *   - Save        -> insert() is called automatically right after generation
 *   - Load         -> findById() / findActiveBySectionId()
 *   - History      -> findBySectionId() returns every past version
 *   - Duplicate    -> duplicate() copies a version's slots into a new row
 * without any of those needing special-case logic.
 */
public class TimetableVersionDao {

    public int insert(TimetableVersion version) throws SQLException {
        String sql = "INSERT INTO timetable_version "
                   + "(section_id, calendar_config_id, version_name, quality_score, generation_seed, is_active) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, version.getSectionId());
            statement.setInt(2, version.getCalendarConfigId());
            statement.setString(3, version.getVersionName());
            statement.setInt(4, version.getQualityScore());
            statement.setLong(5, version.getGenerationSeed());
            statement.setInt(6, version.isActive() ? 1 : 0);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Insert into timetable_version failed — no generated ID returned.");
    }

    /** Marks one version active and every other version for the same section inactive — used when the user "loads" an old version as current. */
    public void setActiveVersion(int sectionId, int timetableVersionId) throws SQLException {
        String deactivateAllSql = "UPDATE timetable_version SET is_active = 0 WHERE section_id = ?";
        String activateOneSql = "UPDATE timetable_version SET is_active = 1 WHERE timetable_version_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            // Both statements should logically happen together. SQLite auto-commits each
            // statement by default; for a project this size that's an acceptable trade-off,
            // but we keep both statements adjacent here to make the "transaction-like" intent clear.
            try (PreparedStatement deactivateStatement = connection.prepareStatement(deactivateAllSql)) {
                deactivateStatement.setInt(1, sectionId);
                deactivateStatement.executeUpdate();
            }
            try (PreparedStatement activateStatement = connection.prepareStatement(activateOneSql)) {
                activateStatement.setInt(1, timetableVersionId);
                activateStatement.executeUpdate();
            }
        }
    }

    public void delete(int timetableVersionId) throws SQLException {
        String sql = "DELETE FROM timetable_version WHERE timetable_version_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, timetableVersionId);
            statement.executeUpdate();
        }
    }

    public TimetableVersion findById(int timetableVersionId) throws SQLException {
        String sql = "SELECT tv.*, sec.section_name, c.class_name "
                   + "FROM timetable_version tv "
                   + "JOIN section sec ON sec.section_id = tv.section_id "
                   + "JOIN class c ON c.class_id = sec.class_id "
                   + "WHERE tv.timetable_version_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, timetableVersionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToVersion(resultSet);
                }
            }
        }
        return null;
    }

    /** The currently "loaded" version for a section, if any. */
    public TimetableVersion findActiveBySectionId(int sectionId) throws SQLException {
        String sql = "SELECT tv.*, sec.section_name, c.class_name "
                   + "FROM timetable_version tv "
                   + "JOIN section sec ON sec.section_id = tv.section_id "
                   + "JOIN class c ON c.class_id = sec.class_id "
                   + "WHERE tv.section_id = ? AND tv.is_active = 1 LIMIT 1";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sectionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToVersion(resultSet);
                }
            }
        }
        return null;
    }

    /** Module 7 "History": every version ever generated for a section, newest first. */
    public List<TimetableVersion> findBySectionId(int sectionId) throws SQLException {
        String sql = "SELECT tv.*, sec.section_name, c.class_name "
                   + "FROM timetable_version tv "
                   + "JOIN section sec ON sec.section_id = tv.section_id "
                   + "JOIN class c ON c.class_id = sec.class_id "
                   + "WHERE tv.section_id = ? ORDER BY tv.created_at DESC";

        List<TimetableVersion> versions = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sectionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    versions.add(mapRowToVersion(resultSet));
                }
            }
        }
        return versions;
    }

    private TimetableVersion mapRowToVersion(ResultSet resultSet) throws SQLException {
        TimetableVersion version = new TimetableVersion();
        version.setTimetableVersionId(resultSet.getInt("timetable_version_id"));
        version.setSectionId(resultSet.getInt("section_id"));
        version.setSectionLabel(resultSet.getString("class_name") + " - " + resultSet.getString("section_name"));
        version.setCalendarConfigId(resultSet.getInt("calendar_config_id"));
        version.setVersionName(resultSet.getString("version_name"));
        version.setQualityScore(resultSet.getInt("quality_score"));
        version.setGenerationSeed(resultSet.getLong("generation_seed"));
        version.setActive(resultSet.getInt("is_active") == 1);
        version.setCreatedAt(resultSet.getString("created_at"));
        return version;
    }
}
