package com.clutch.bag;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.UUID;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class BagDatabase {
    private final ClutchBagPlugin plugin;
    private Connection connection;

    public BagDatabase(ClutchBagPlugin plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        try {
            Class.forName("org.sqlite.JDBC");
            if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
                throw new IllegalStateException("플러그인 데이터 폴더를 생성할 수 없습니다.");
            }

            File databaseFile = new File(plugin.getDataFolder(), "clutchbag.db");
            connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFile.getAbsolutePath());
            createTable();
        } catch (ClassNotFoundException | SQLException exception) {
            throw new IllegalStateException("SQLite 데이터베이스를 초기화할 수 없습니다.", exception);
        }
    }

    public synchronized ItemStack[] loadBag(UUID uuid) {
        String sql = "SELECT contents FROM bags WHERE player_uuid = ?";
        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                return BagSerializer.deserialize(resultSet.getString("contents"));
            }
        } catch (SQLException | RuntimeException exception) {
            plugin.getLogger().severe("가방 데이터를 불러오는 중 오류가 발생했습니다: " + exception.getMessage());
            return null;
        }
    }

    public synchronized void saveBag(UUID uuid, String playerName, Inventory inventory) {
        String sql = """
                INSERT INTO bags (player_uuid, player_name, contents, updated_at)
                VALUES (?, ?, ?, ?)
                ON CONFLICT(player_uuid) DO UPDATE SET
                    player_name = excluded.player_name,
                    contents = excluded.contents,
                    updated_at = excluded.updated_at
                """;

        try (PreparedStatement statement = getConnection().prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            statement.setString(2, playerName);
            statement.setString(3, BagSerializer.serialize(inventory));
            statement.setLong(4, Instant.now().getEpochSecond());
            statement.executeUpdate();
        } catch (SQLException | RuntimeException exception) {
            plugin.getLogger().severe("가방 데이터를 저장하는 중 오류가 발생했습니다: " + exception.getMessage());
        }
    }

    public synchronized void close() {
        if (connection == null) {
            return;
        }

        try {
            connection.close();
        } catch (SQLException exception) {
            plugin.getLogger().warning("SQLite 연결을 닫는 중 오류가 발생했습니다: " + exception.getMessage());
        } finally {
            connection = null;
        }
    }

    private void createTable() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS bags (
                    player_uuid TEXT PRIMARY KEY,
                    player_name TEXT,
                    contents TEXT,
                    updated_at INTEGER
                )
                """;

        try (Statement statement = getConnection().createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    private Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new SQLException("SQLite 연결이 열려 있지 않습니다.");
        }
        return connection;
    }
}
