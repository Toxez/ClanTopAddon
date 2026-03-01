package ua.vdev.clantopaddon.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.File;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class KillDatabase {

    private HikariDataSource ds;
    private final File dataFolder;

    public KillDatabase(File dataFolder) {
        this.dataFolder = dataFolder;
    }

    public void init() {
        File dbFile = new File(dataFolder, "kills.db");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
        config.setDriverClassName("org.sqlite.JDBC");
        config.setPoolName("ClanTop-Pool");
        config.setMaximumPoolSize(1);
        config.setConnectionTimeout(10_000);

        ds = new HikariDataSource(config);
        createTable();
    }

    private void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS clan_kills (
                    clan_name VARCHAR(32) NOT NULL COLLATE NOCASE,
                    kills     BIGINT      NOT NULL DEFAULT 0,
                    PRIMARY KEY (clan_name)
                )
                """;
        try (Connection c = ds.getConnection(); Statement s = c.createStatement()) {
            s.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Map<String, Long> loadAll() {
        Map<String, Long> result = new HashMap<>();
        String sql = "SELECT clan_name, kills FROM clan_kills";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString("clan_name").toLowerCase(), rs.getLong("kills"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public void increment(String clanName) {
        String sql = """
                INSERT INTO clan_kills (clan_name, kills) VALUES (?, 1)
                ON CONFLICT(clan_name) DO UPDATE SET kills = kills + 1
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, clanName.toLowerCase());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void save(String clanName, long kills) {
        String sql = """
                INSERT INTO clan_kills (clan_name, kills) VALUES (?, ?)
                ON CONFLICT(clan_name) DO UPDATE SET kills = excluded.kills
                """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, clanName.toLowerCase());
            ps.setLong(2, kills);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(String clanName) {
        String sql = "DELETE FROM clan_kills WHERE clan_name = ?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, clanName.toLowerCase());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void close() {
        if (ds != null && !ds.isClosed()) {
            ds.close();
        }
    }
}