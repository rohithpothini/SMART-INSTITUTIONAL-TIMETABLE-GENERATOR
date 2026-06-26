package com.smarttimetable.dao;

import com.smarttimetable.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

/**
 * Tracks faculty_availability — specifically the slots a faculty member is
 * BLOCKED for (e.g. they have an admin meeting every Tuesday period 3).
 *
 * Design choice: we only ever store rows for BLOCKED slots, never for
 * available ones. A faculty member with no rows here is assumed fully
 * available. This keeps the table small (most teachers have very few
 * blocked slots) instead of pre-populating every possible slot for every
 * teacher as "available = true".
 */
public class FacultyAvailabilityDao {

    /** Marks a single (day, period) slot as unavailable for a faculty member. */
    public void blockSlot(int facultyId, int dayIndex, int periodIndex) throws SQLException {
        String sql = "INSERT OR IGNORE INTO faculty_availability "
                   + "(faculty_id, day_index, period_index, is_available) VALUES (?, ?, ?, 0)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, facultyId);
            statement.setInt(2, dayIndex);
            statement.setInt(3, periodIndex);
            statement.executeUpdate();
        }
    }

    /** Removes a block, making the faculty member available again at that slot. */
    public void unblockSlot(int facultyId, int dayIndex, int periodIndex) throws SQLException {
        String sql = "DELETE FROM faculty_availability WHERE faculty_id = ? AND day_index = ? AND period_index = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, facultyId);
            statement.setInt(2, dayIndex);
            statement.setInt(3, periodIndex);
            statement.executeUpdate();
        }
    }

    /**
     * Returns every blocked slot for a faculty member as a Set of encoded
     * "day*100+period" integers — this encoding makes "is this slot
     * blocked?" a single O(1) Set.contains() check inside the engine's hot
     * loop, instead of a linear scan or a nested map lookup.
     */
    public Set<Integer> findBlockedSlotKeys(int facultyId) throws SQLException {
        String sql = "SELECT day_index, period_index FROM faculty_availability "
                   + "WHERE faculty_id = ? AND is_available = 0";

        Set<Integer> blockedKeys = new HashSet<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, facultyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int dayIndex = resultSet.getInt("day_index");
                    int periodIndex = resultSet.getInt("period_index");
                    blockedKeys.add(encodeSlotKey(dayIndex, periodIndex));
                }
            }
        }
        return blockedKeys;
    }

    /** Encodes (day, period) into a single int so it can live in a fast HashSet. Day is capped well under 100. */
    public static int encodeSlotKey(int dayIndex, int periodIndex) {
        return dayIndex * 100 + periodIndex;
    }
}
