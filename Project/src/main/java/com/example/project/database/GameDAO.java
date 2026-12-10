package com.example.project.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Match records: save a finished match (and both players' stats) atomically, and read match history. */
public class GameDAO {
    public record Game(int id, String player1, String player2, String targetWord, String winner, String result, String datePlayed) {}

    private static final String INSERT_GAME = "INSERT INTO Games (player1_id, player2_id, target_word, winner_id) VALUES (?, ?, ?, ?)";
    // 1 = winner (NULL for a draw), 2/3 = the two players. "x or y" is always 0 or 1, never NULL.
    private static final String UPDATE_STATS = """
            UPDATE Players SET wins   = wins   + (player_id IS ?1),
                               losses = losses + (?1 IS NOT NULL AND player_id IS NOT ?1),
                               draws  = draws  + (?1 IS NULL)
            WHERE player_id IN (?2, ?3)""";
    private static final String HISTORY = """
            SELECT g.game_id, p1.username, p2.username, g.target_word, w.username, g.result, g.date_played
            FROM Games g
            JOIN Players p1 ON p1.player_id = g.player1_id
            JOIN Players p2 ON p2.player_id = g.player2_id
            LEFT JOIN Players w ON w.player_id = g.winner_id
            WHERE ? IN (g.player1_id, g.player2_id)
            ORDER BY g.game_id DESC LIMIT ?""";
    private final DatabaseManager db;

    public GameDAO(DatabaseManager db) { this.db = db; }

    /** Saves a finished match and updates both players' wins/losses/draws. winnerId is null for a draw. Returns the game_id. */
    public int saveGame(int player1Id, int player2Id, String targetWord, Integer winnerId) throws SQLException {
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement game = c.prepareStatement(INSERT_GAME, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement stats = c.prepareStatement(UPDATE_STATS)) {
                game.setInt(1, player1Id);
                game.setInt(2, player2Id);
                game.setString(3, targetWord.toUpperCase(Locale.ROOT));
                game.setObject(4, winnerId);
                game.executeUpdate();
                int gameId;
                try (ResultSet key = game.getGeneratedKeys()) { key.next(); gameId = key.getInt(1); }
                stats.setObject(1, winnerId);
                stats.setInt(2, player1Id);
                stats.setInt(3, player2Id);
                stats.executeUpdate();
                c.commit();
                return gameId;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** A player's most recent matches, newest first. Winner is null for a draw. */
    public List<Game> getGamesForPlayer(int playerId, int limit) throws SQLException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(HISTORY)) {
            ps.setInt(1, playerId);
            ps.setInt(2, limit);
            List<Game> games = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) games.add(new Game(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getString(6), rs.getString(7)));
            }
            return games;
        }
    }
}
