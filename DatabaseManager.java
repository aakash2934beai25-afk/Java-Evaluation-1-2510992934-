package com.warrantytracker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** JDBC connection and database table creation, kept separate from menu logic. */
public class DatabaseManager {
    private static Connection connection;

    private DatabaseManager() { }

    public static void open() throws SQLException, IOException, ClassNotFoundException {
        Files.createDirectories(Path.of("data"));
        Class.forName("org.hsqldb.jdbcDriver");
        connection = DriverManager.getConnection(
                "jdbc:hsqldb:file:data/warranty_modular", "sa", "");
        createTables();
    }

    public static Connection getConnection() {
        if (connection == null) {
            throw new IllegalStateException("Database not connected.");
        }
        return connection;
    }

    private static boolean tableExists(String table) throws SQLException {
        try (ResultSet result = connection.getMetaData().getTables(
                null, null, table, new String[] { "TABLE" })) {
            return result.next();
        }
    }

    private static void createTables() throws SQLException {
        try (Statement st = connection.createStatement()) {
            // Optional current-user profile; existing databases are upgraded automatically.
            if (!tableExists("USER_PROFILES")) {
                st.executeUpdate("CREATE TABLE user_profiles (" +
                        "profile_id INTEGER PRIMARY KEY, " +
                        "full_name VARCHAR(100) NOT NULL, " +
                        "email VARCHAR(120) NOT NULL, " +
                        "phone VARCHAR(25) NOT NULL, " +
                        "city VARCHAR(100))");
            }
            if (!tableExists("PRODUCTS")) {
                st.executeUpdate("CREATE TABLE products (" +
                        "product_id INTEGER PRIMARY KEY, " +
                        "product_name VARCHAR(120) NOT NULL, " +
                        "invoice_no VARCHAR(60) NOT NULL, " +
                        "purchase_date DATE NOT NULL, warranty_months INTEGER NOT NULL, " +
                        "UNIQUE(invoice_no))");
            }
            if (!tableExists("CLAIMS")) {
                st.executeUpdate("CREATE TABLE claims (" +
                        "claim_id INTEGER PRIMARY KEY, product_id INTEGER NOT NULL, " +
                        "claim_date DATE NOT NULL, issue_text VARCHAR(400) NOT NULL, " +
                        "status VARCHAR(30) NOT NULL, resolution VARCHAR(500), " +
                        "FOREIGN KEY(product_id) REFERENCES products(product_id))");
            }
            if (!tableExists("SERVICE_ACTIONS")) {
                st.executeUpdate("CREATE TABLE service_actions (" +
                        "action_id INTEGER PRIMARY KEY, claim_id INTEGER NOT NULL, " +
                        "action_date DATE NOT NULL, details VARCHAR(400) NOT NULL, " +
                        "FOREIGN KEY(claim_id) REFERENCES claims(claim_id))");
            }
            if (!tableExists("REPLACEMENTS")) {
                st.executeUpdate("CREATE TABLE replacements (" +
                        "replacement_id INTEGER PRIMARY KEY, claim_id INTEGER NOT NULL, " +
                        "replacement_date DATE NOT NULL, item_name VARCHAR(120) NOT NULL, " +
                        "notes VARCHAR(400), " +
                        "FOREIGN KEY(claim_id) REFERENCES claims(claim_id))");
            }
        }
    }

    // For a single-user academic console application, IDs can be generated with MAX + 1.
    public static int nextId(String table, String idColumn) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet result = st.executeQuery("SELECT MAX(" + idColumn + ") FROM " + table)) {
            return result.next() ? result.getInt(1) + 1 : 1;
        }
    }

    public static void close() {
        if (connection != null) {
            try (Statement st = connection.createStatement()) {
                st.execute("SHUTDOWN");
            } catch (SQLException ex) {
                System.out.println("Database shutdown message: " + ex.getMessage());
            }
            try { connection.close(); } catch (SQLException ignored) { }
            connection = null;
        }
    }
}
