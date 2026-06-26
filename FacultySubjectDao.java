package com.smarttimetable.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Central place that knows HOW to connect to the SQLite database.
 *
 * Every DAO calls DatabaseConnection.getConnection() instead of building its
 * own JDBC URL. That way, if we ever move from a file-based SQLite DB to a
 * different path (or even a different database engine), there is exactly
 * ONE line to change.
 *
 * NOTE ON THE DRIVER: this project uses the Xerial sqlite-jdbc driver. It is
 * NOT bundled in this repo (see README "Setup Guide" — Maven Central is
 * blocked in some sandboxed dev environments, so we ask you to fetch it once
 * with Maven/the provided curl command). Once `lib/sqlite-jdbc-3.45.1.0.jar`
 * is on the classpath, this class works with zero changes.
 */
public final class DatabaseConnection {

    // Path is relative to wherever the server process is started from.
    // See README for how this is configured for Tomcat deployment.
    private static final String DB_FILE_PATH = "database/timetable.db";
    private static final String JDBC_URL = "jdbc:sqlite:" + DB_FILE_PATH;

    private DatabaseConnection() {
        // Utility class — never instantiated.
    }

    /**
     * Opens a brand new JDBC connection. SQLite connections are cheap and
     * NOT meant to be pooled/shared across threads, so callers should open
     * one per request/operation and close it in a try-with-resources block.
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Explicitly load the driver class. Most modern JDBC drivers
            // register themselves automatically via META-INF/services, but
            // calling Class.forName() here makes the dependency obvious to
            // anyone reading the code, and fails fast with a clear error
            // if the driver jar is missing from the classpath.
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "SQLite JDBC driver not found on classpath. "
                + "Did you add lib/sqlite-jdbc-3.45.1.0.jar? See README Setup Guide.", e);
        }

        Connection connection = DriverManager.getConnection(JDBC_URL);

        // Foreign keys are OFF by default in SQLite unless we turn them on
        // per-connection. Without this, the ON DELETE CASCADE rules in our
        // schema would silently do nothing.
        try (Statement pragmaStatement = connection.createStatement()) {
            pragmaStatement.execute("PRAGMA foreign_keys = ON;");
        }

        return connection;
    }

    /**
     * Runs the schema.sql file against the database if tables don't already
     * exist. Safe to call every time the app starts (schema.sql uses
     * CREATE TABLE IF NOT EXISTS everywhere).
     */
    public static void initializeSchemaIfNeeded(String schemaFilePath) {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            String schemaSql = java.nio.file.Files.readString(java.nio.file.Path.of(schemaFilePath));

            // SQLite's JDBC driver executes one statement per execute() call,
            // so we split the schema file on semicolons. This is safe here
            // because schema.sql contains no semicolons inside string
            // literals or comments that would break the split.
            for (String singleStatement : schemaSql.split(";")) {
                String trimmed = singleStatement.trim();
                if (!trimmed.isEmpty()) {
                    statement.execute(trimmed);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize database schema from " + schemaFilePath, e);
        }
    }
}
