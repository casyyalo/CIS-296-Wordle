package com.example.project.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/** Points at the SQLite file, creates the tables on first run, and hands out connections. */
public class DatabaseManager {
    private static final String SCHEMA = """
            CREATE TABLE IF NOT EXISTS Players (
                player_id INTEGER PRIMARY KEY,
                username  TEXT    NOT NULL UNIQUE COLLATE NOCASE,
                wins      INTEGER NOT NULL DEFAULT 0,
                losses    INTEGER NOT NULL DEFAULT 0,
                draws     INTEGER NOT NULL DEFAULT 0
            );
            CREATE TABLE IF NOT EXISTS Games (
                game_id     INTEGER PRIMARY KEY,
                player1_id  INTEGER NOT NULL REFERENCES Players (player_id),
                player2_id  INTEGER NOT NULL REFERENCES Players (player_id),
                target_word TEXT    NOT NULL CHECK (length(target_word) = 7 AND target_word NOT GLOB '*[^A-Z]*'),
                winner_id   INTEGER REFERENCES Players (player_id),
                result      TEXT GENERATED ALWAYS AS (CASE WHEN winner_id IS NULL THEN 'DRAW' ELSE 'WIN' END) VIRTUAL,
                date_played TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
                CHECK (player1_id <> player2_id AND (winner_id IS NULL OR winner_id IN (player1_id, player2_id)))
            );
            """;
    private final String url;
    private final Properties config = new Properties();
    private static final String FILE_NAME = "Wordle_database.db";
    public DatabaseManager() { this(locate()); }

    private static String locate() {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent()) {
            Path file = dir.resolve(FILE_NAME);
            if (Files.exists(file) || Files.exists(dir.resolve(".git"))) return file.toString();
        }
        return FILE_NAME;
    }

    public DatabaseManager(String dbPath) {
        url = "jdbc:sqlite:" + dbPath;
        config.setProperty("foreign_keys", "true");
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate(SCHEMA);
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot open database " + dbPath, e);
        }
    }

    /** A new connection with foreign keys on. Callers close it. */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, config);
    }
}
