package vv0ta3fa9.plugin.kJobs.database.impl;

import vv0ta3fa9.plugin.kJobs.KJobs;
import vv0ta3fa9.plugin.kJobs.database.DatabaseManager;

import java.sql.*;
import java.util.UUID;

public class MySQLDatabaseManager implements DatabaseManager {

    private final KJobs plugin;
    private Connection connection;

    private final String host;
    private final int port;
    private final String database;
    private final String username;
    private final String password;

    public MySQLDatabaseManager(KJobs plugin) {
        this.plugin = plugin;
        var cfg = plugin.getConfigManager().getConfig();
        this.host     = cfg.getString("database.mysql.host",     "localhost");
        this.port     = cfg.getInt   ("database.mysql.port",     3306);
        this.database = cfg.getString("database.mysql.database", "kjobs");
        this.username = cfg.getString("database.mysql.username", "root");
        this.password = cfg.getString("database.mysql.password", "");
    }

    @Override
    public void connect() throws Exception {
        boolean ssl = plugin.getConfigManager().getConfig()
                .getBoolean("database.mysql.ssl", false);
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=" + ssl + "&autoReconnect=true&characterEncoding=utf8";
        connection = DriverManager.getConnection(url, username, password);
        createTables();
    }

    @Override
    public void disconnect() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                plugin.getLogger().severe("Ошибка закрытия MySQL: " + e.getMessage());
            }
        }
    }

    private void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS kjobs_stats (" +
                "  uuid    VARCHAR(36)  NOT NULL," +
                "  job     VARCHAR(32)  NOT NULL," +
                "  earned  DOUBLE       NOT NULL DEFAULT 0," +
                "  PRIMARY KEY (uuid, job)" +
                ")"
            );
        }
    }

    @Override
    public void addEarnings(UUID uuid, String job, double amount) {
        String sql =
            "INSERT INTO kjobs_stats (uuid, job, earned) VALUES (?, ?, ?)" +
            " ON DUPLICATE KEY UPDATE earned = earned + VALUES(earned)";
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
