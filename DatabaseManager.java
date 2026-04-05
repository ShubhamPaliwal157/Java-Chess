package com.chess.db;

import java.sql.*;
import java.util.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:chess_games.db";
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            createTables();
        } catch (Exception e) {
            System.err.println("DB init failed: " + e.getMessage());
        }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    private void createTables() throws SQLException {
        String gamesTable = """
            CREATE TABLE IF NOT EXISTS games (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                player_name TEXT NOT NULL,
                ai_depth INTEGER NOT NULL,
                result TEXT,
                move_count INTEGER,
                pgn TEXT,
                fen TEXT,
                played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )""";
        String playersTable = """
            CREATE TABLE IF NOT EXISTS players (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT UNIQUE NOT NULL,
                elo INTEGER DEFAULT 1200,
                wins INTEGER DEFAULT 0,
                losses INTEGER DEFAULT 0,
                draws INTEGER DEFAULT 0
            )""";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(gamesTable);
            stmt.execute(playersTable);
        }
    }

    public void saveGame(String playerName, int aiDepth, String result, int moveCount, String pgn, String fen) {
        String sql = "INSERT INTO games (player_name, ai_depth, result, move_count, pgn, fen) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, playerName);
            ps.setInt(2, aiDepth);
            ps.setString(3, result);
            ps.setInt(4, moveCount);
            ps.setString(5, pgn);
            ps.setString(6, fen);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Save game error: " + e.getMessage());
        }
    }

    public void ensurePlayer(String name) {
        String sql = "INSERT OR IGNORE INTO players (name) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Ensure player error: " + e.getMessage());
        }
    }

    public void updatePlayerStats(String name, String result) {
        ensurePlayer(name);
        String col = switch (result) {
            case "WIN" -> "wins";
            case "LOSS" -> "losses";
            default -> "draws";
        };
        // Update ELO
        int eloChange = switch (result) {
            case "WIN" -> 25;
            case "LOSS" -> -20;
            default -> 5;
        };
        String sql = "UPDATE players SET " + col + " = " + col + " + 1, elo = MAX(100, elo + ?) WHERE name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, eloChange);
            ps.setString(2, name);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Update stats error: " + e.getMessage());
        }
    }

    public PlayerStats getPlayerStats(String name) {
        ensurePlayer(name);
        String sql = "SELECT elo, wins, losses, draws FROM players WHERE name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new PlayerStats(name, rs.getInt("elo"), rs.getInt("wins"), rs.getInt("losses"), rs.getInt("draws"));
            }
        } catch (SQLException e) {
            System.err.println("Get stats error: " + e.getMessage());
        }
        return new PlayerStats(name, 1200, 0, 0, 0);
    }

    public List<GameRecord> getRecentGames(String playerName, int limit) {
        List<GameRecord> games = new ArrayList<>();
        String sql = "SELECT id, result, move_count, ai_depth, played_at FROM games WHERE player_name = ? ORDER BY played_at DESC LIMIT ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, playerName);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                games.add(new GameRecord(rs.getInt("id"), playerName, rs.getString("result"), rs.getInt("move_count"), rs.getInt("ai_depth"), rs.getString("played_at")));
            }
        } catch (SQLException e) {
            System.err.println("Get games error: " + e.getMessage());
        }
        return games;
    }

    public List<PlayerStats> getLeaderboard(int limit) {
        List<PlayerStats> board = new ArrayList<>();
        String sql = "SELECT name, elo, wins, losses, draws FROM players ORDER BY elo DESC LIMIT ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                board.add(new PlayerStats(rs.getString("name"), rs.getInt("elo"), rs.getInt("wins"), rs.getInt("losses"), rs.getInt("draws")));
            }
        } catch (SQLException e) {
            System.err.println("Leaderboard error: " + e.getMessage());
        }
        return board;
    }

    public void close() {
        try { if (connection != null && !connection.isClosed()) connection.close(); }
        catch (SQLException e) { e.printStackTrace(); }
    }

    public record PlayerStats(String name, int elo, int wins, int losses, int draws) {
        public int totalGames() { return wins + losses + draws; }
    }

    public record GameRecord(int id, String playerName, String result, int moveCount, int aiDepth, String playedAt) {}
}