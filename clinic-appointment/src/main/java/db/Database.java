package db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:clinic.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement s = conn.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    /** The connection of the transaction currently running on this thread, or null if there is none. */
    private static final ThreadLocal<Connection> currentTransaction = new ThreadLocal<>();

    /**
     * Runs all the database work inside {@code work} as ONE transaction:
     * either every statement is committed, or (if anything throws) none of them are.
     * Used by the Unit of Work's commit().
     */
    public static void inTransaction(Runnable work) {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            currentTransaction.set(conn);
            try {
                work.run();
                conn.commit();
            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                currentTransaction.remove();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Transaction failed", e);
        }
    }

    /** Runs a SELECT and returns each row as a column-name -> value map. Used by the TDGs. */
    public static List<Map<String, String>> query(String sql, String... params) {
        return withConnection(sql, conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    List<Map<String, String>> rows = new ArrayList<>();
                    while (rs.next()) {
                        Map<String, String> row = new HashMap<>();
                        for (int i = 1; i <= meta.getColumnCount(); i++) {
                            row.put(meta.getColumnLabel(i), rs.getString(i));
                        }
                        rows.add(row);
                    }
                    return rows;
                }
            }
        });
    }

    /** Runs an INSERT / UPDATE / DELETE and returns how many rows it changed. Used by the TDGs. */
    public static int execute(String sql, String... params) {
        return withConnection(sql, conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                bind(ps, params);
                return ps.executeUpdate();
            }
        });
    }

    @FunctionalInterface
    private interface SqlWork<R> {
        R run(Connection conn) throws SQLException;
    }

    /** Inside a transaction: reuse its connection (and leave it open). Otherwise: open one just for this call. */
    private static <R> R withConnection(String sql, SqlWork<R> work) {
        try {
            Connection tx = currentTransaction.get();
            if (tx != null) {
                return work.run(tx);
            }
            try (Connection conn = getConnection()) {
                return work.run(conn);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error running: " + sql, e);
        }
    }

    private static void bind(PreparedStatement ps, String... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setString(i + 1, params[i]);   // ? placeholders are numbered from 1
        }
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