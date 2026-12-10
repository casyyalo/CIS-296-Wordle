package com.example.project.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Player records: create by username, read statistics, and build the leaderboard. */
public class PlayerDAO {
    public record Player(int id, String username, int wins, int losses, int draws) {
        public int gamesPlayed() { return wins + losses + draws; }
        public double winRate() { return gamesPlayed() == 0 ? 0 : (double) wins / gamesPlayed(); }
    }

    private static final String SELECT = "SELECT player_id, username, wins, losses, draws FROM Players ";
    private final DatabaseManager db;

    public PlayerDAO(DatabaseManager db) { this.db = db; }

    /** Returns the player with this username, creating a 0-0-0 record the first time the name is seen (JOIN). */
    public Player getOrCreate(String username) throws SQLException {
        String name = clean(username);
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT OR IGNORE INTO Players (username) VALUES (?)"))
        {
            ps.setString(1, name);
            ps.executeUpdate();
            return find(c, name);
        }
    }

    /** The player's current statistics, or null if the username has never played. */
    public Player find(String username) throws SQLException {
        try (Connection c = db.getConnection()) { return find(c, clean(username)); }
    }

    /** Top players who have played at least once: most wins, then fewest losses, then most draws, then by name. */
    public List<Player> getLeaderboard(int limit) throws SQLException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT
                + "WHERE wins + losses + draws > 0 ORDER BY wins DESC, losses, draws DESC, username LIMIT ?")) {
            ps.setInt(1, limit);
            return read(ps);
        }
    }

    private static Player find(Connection c, String name) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE username = ?")) {
            ps.setString(1, name);
            List<Player> found = read(ps);
            return found.isEmpty() ? null : found.get(0);
        }
    }

    private static List<Player> read(PreparedStatement ps) throws SQLException {
        List<Player> players = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) players.add(new Player(rs.getInt(1),
                    rs.getString(2), rs.getInt(3),
                    rs.getInt(4), rs.getInt(5)));
        }
        return players;
    }

    private static String clean(String username) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Username is required");
        return username.strip();
    }
}
