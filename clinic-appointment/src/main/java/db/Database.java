package db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static String url = "jdbc:sqlite:clinic.db";

    /** Point the app at a different database file (SmokeTest uses clinic-test.db). Call before initSchema(). */
    public static void useFile(String fileName) {
        url = "jdbc:sqlite:" + fileName;
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(url);
        try (Statement s = conn.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    /** Call once at startup, in Main. */
    public static void initSchema() throws SQLException, IOException {
        String schema;
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            schema = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection conn = getConnection(); Statement s = conn.createStatement()) {
            for (String sql : schema.split(";")) {
                if (!sql.isBlank()) s.execute(sql);
            }
        }
    }
}