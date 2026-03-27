package vv0ta3fa9.plugin.kJobs.database.impl;

import vv0ta3fa9.plugin.kJobs.KJobs;
import vv0ta3fa9.plugin.kJobs.database.DatabaseManager;

import java.io.File;
import java.sql.*;
import java.util.UUID;

public class SQLiteDatabaseManager implements DatabaseManager {

    private final KJobs plugin;
    private Connection connection;

    public SQLiteDatabaseManager(KJobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public void connect() throws Exception {
        File dbFile = new File(plugin.getDataFolder(), "kjobs.db");
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
        createTables();
    }

    @Override
    public void disconnect() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                plugin.getLogger().severe("Ошибка закрытия SQLite: " + e.getMessage());
            }
        }
    }

    private void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS kjobs_stats (" +
                "  uuid TEXT NOT NULL," +
                "  job  TEXT NOT NULL," +
                "  earned REAL NOT NULL DEFAULT 0," +
                "  PRIMARY KEY (uuid, job)" +
                ")"
            );
        }
    }

    @Override
    public void addEarnings(UUID uuid, String job, double amount) {
        String sql =
            "INSERT INTO kjobs_stats (uuid, job, earned) VALUES (?, ?, ?)" +
            " ON CONFLICT(uuid, job) DO UPDATE SET earned = earned + excluded.earned";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setString(2, job);
            stmt.setDouble(3, amount);
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Ошибка записи заработка: " + e.getMessage());
        }
    }

    @Override
    public double getEarnings(UUID uuid, String job) {
        String sql = "SELECT earned FROM kjobs_stats WHERE uuid = ? AND job = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setString(2, job);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("earned");
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Ошибка чтения заработка: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public double getTotalEarnings(UUID uuid) {
        String sql = "SELECT SUM(earned) FROM kjobs_stats WHERE uuid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Ошибка чтения суммарного заработка: " + e.getMessage());
        }
        return 0;
    }
}
