package com.example.project.database;

import com.example.project.database.GameDAO.Game;
import com.example.project.database.PlayerDAO.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

/** Every test gets a brand-new database file in a temperature folder, so tests never touch the real one. */
class DatabaseTest {
    private PlayerDAO players;
    private GameDAO games;
    private Player donovan, player2, carol;

    @BeforeEach
    void setUp(@TempDir Path dir) throws SQLException {
        DatabaseManager db = new DatabaseManager(dir.resolve("test.db").toString());
        players = new PlayerDAO(db);
        games = new GameDAO(db);
        donovan = players.getOrCreate("Donovan");
        player2 = players.getOrCreate("Edmund");
        carol = players.getOrCreate("Carol");
    }

    @Test
    void newPlayerStartsAtZeroAndIsCreatedOnlyOnce() throws SQLException {
        assertEquals(new Player(donovan.id(), "Donovan", 0, 0, 0), donovan);
        assertEquals(donovan, players.getOrCreate("  donovan "));   // same name: no duplicate row
        assertEquals(donovan, players.find("DONOVAN"));
        assertNull(players.find("Nobody"));
        assertThrows(IllegalArgumentException.class, () -> players.getOrCreate("   "));
        assertTrue(players.getLeaderboard(100).isEmpty());          // nobody has played yet
    }

    @Test
    void winIsSavedAndUpdatesWinnerAndLoser() throws SQLException {
        int id = games.saveGame(donovan.id(), player2.id(), "example", player2.id());

        assertEquals(new Player(player2.id(), "Edmund", 1, 0, 0), players.find("Edmund"));
        assertEquals(new Player(donovan.id(), "Donovan", 0, 1, 0), players.find("Donovan"));
        assertEquals(0, players.find("Carol").gamesPlayed());       // bystander untouched
        Game g = games.getGamesForPlayer(donovan.id(), 10).get(0);
        assertEquals(List.of(id, "Donovan", "Edmund", "EXAMPLE", "Edmund", "WIN"),
                List.of(g.id(), g.player1(), g.player2(), g.targetWord(), g.winner(), g.result()));
        assertNotNull(g.datePlayed());
    }

    @Test
    void drawIsSavedAndUpdatesBothPlayers() throws SQLException {
        games.saveGame(donovan.id(), player2.id(), "EXAMPLE", null);

        assertEquals(1, players.find("Donovan").draws());
        assertEquals(1, players.find("Edmund").draws());
        Game g = games.getGamesForPlayer(player2.id(), 10).get(0);
        assertNull(g.winner());
        assertEquals("DRAW", g.result());
    }

    @Test
    void invalidMatchIsRejectedAndNothingIsSaved() {
        assertThrows(SQLException.class, () -> games.saveGame(donovan.id(), player2.id(), "WORDLE", null));   // 6 letters
        assertThrows(SQLException.class, () -> games.saveGame(donovan.id(), player2.id(), "EXAMPL3", null));  // not letters
        assertThrows(SQLException.class, () -> games.saveGame(donovan.id(), player2.id(), "EXAMPLE", carol.id())); // winner not playing
        assertThrows(SQLException.class, () -> games.saveGame(donovan.id(), donovan.id(), "EXAMPLE", null)); // same player twice
        assertThrows(SQLException.class, () -> games.saveGame(donovan.id(), 999, "EXAMPLE", null));          // unknown player

        assertDoesNotThrow(() -> {
            assertEquals(0, players.find("Donovan").gamesPlayed());
            assertEquals(0, players.find("Edmund").gamesPlayed());
            assertTrue(games.getGamesForPlayer(donovan.id(), 10).isEmpty());
        });
    }

    @Test
    void leaderboardRanksByWinsThenFewestLossesAndRespectsLimit() throws SQLException {
        games.saveGame(carol.id(), donovan.id(), "EXAMPLE", carol.id());
        games.saveGame(carol.id(), player2.id(), "ANOTHER", carol.id());
        games.saveGame(donovan.id(), player2.id(), "PLAYERS", donovan.id());
        players.getOrCreate("Newbie");
        // Carol 2-0-0, Donovan 1-1-0, Player2 0-2-0, Newbie has no games so is not listed

        List<Player> top = players.getLeaderboard(10);
        assertEquals(List.of("Carol", "Donovan", "Edmund"), top.stream().map(Player::username).toList());
        assertEquals(1.0, top.get(0).winRate());
        assertEquals(2, players.getLeaderboard(2).size());
        assertEquals(List.of("PLAYERS", "EXAMPLE"),
                games.getGamesForPlayer(donovan.id(), 10).stream().map(Game::targetWord).toList()); // newest first
    }

    @Test
    void twoServerThreadsSavingAtTheSameTimeLoseNothing() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Future<?> a = pool.submit(() -> { for (int i = 0; i < 25; i++) games.saveGame(donovan.id(), player2.id(), "EXAMPLE", donovan.id()); return null; });
        Future<?> b = pool.submit(() -> { for (int i = 0; i < 25; i++) games.saveGame(carol.id(), player2.id(), "EXAMPLE", null); return null; });
        a.get();
        b.get();
        pool.shutdown();

        assertEquals(new Player(donovan.id(), "Donovan", 25, 0, 0), players.find("Donovan"));
        assertEquals(new Player(player2.id(), "Edmund", 0, 25, 25), players.find("Edmund"));
        assertEquals(50, games.getGamesForPlayer(player2.id(), 100).size());
    }
}
