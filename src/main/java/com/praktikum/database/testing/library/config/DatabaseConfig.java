package com.praktikum.database.testing.library.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Logger;

/*
 * Singleton class untuk mengelola koneksi database
 * Handle loading configuration, establishing connection, dan error handling
 */
public class DatabaseConfig {
    // Logger untuk mencatat aktivitas dan error
    private static final Logger logger = Logger.getLogger(DatabaseConfig.class.getName());

    // Properties object untuk menyimpan configuration dari file
    private static Properties properties = new Properties();

    // Database connection parameters
    private static String DB_URL;
    private static String DB_USERNAME;
    private static String DB_PASSWORD;
    private static String DB_DRIVER;

    // Static initialization block - dieksekusi sekali ketika class pertama kali loaded
    static {
        loadProperties();
        // Kita panggil testConnection di sini untuk memastikan config valid saat startup
        testConnection();
    }

    /**
     * Load database configuration dari file database.properties
     */
    private static void loadProperties() {
        try (InputStream input = DatabaseConfig.class
                .getClassLoader()
                .getResourceAsStream("database.properties")) {

            if (input == null) {
                throw new RuntimeException("Error: File database.properties tidak ditemukan di classpath");
            }

            properties.load(input);

            DB_URL = properties.getProperty("db.url");
            DB_USERNAME = properties.getProperty("db.username");
            DB_PASSWORD = properties.getProperty("db.password");
            DB_DRIVER = properties.getProperty("db.driver");

            validateConfiguration();

            // Load JDBC driver class
            Class.forName(DB_DRIVER);

            logger.info("Database configuration berhasil di-load");

        } catch (IOException | ClassNotFoundException e) {
            logger.severe("Error: Gagal load database configuration: " + e.getMessage());
            throw new RuntimeException("Error konfigurasi database", e);
        }
    }

    /**
     * Validasi configuration required
     */
    private static void validateConfiguration() {
        if (DB_URL == null || DB_URL.trim().isEmpty()) throw new RuntimeException("Database URL harus diisi");
        if (DB_USERNAME == null || DB_USERNAME.trim().isEmpty()) throw new RuntimeException("Database username harus diisi");
        if (DB_PASSWORD == null || DB_PASSWORD.trim().isEmpty()) throw new RuntimeException("Database password harus diisi");
        if (DB_DRIVER == null || DB_DRIVER.trim().isEmpty()) throw new RuntimeException("Database driver harus diisi");
    }

    /**
     * Mendapatkan koneksi database baru
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
    }

    /**
     * Menutup koneksi database
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                logger.fine("Koneksi database ditutup");
            } catch (SQLException e) {
                logger.warning("Gagal menutup koneksi database: " + e.getMessage());
            }
        }
    }

    /**
     * Test koneksi ke database
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            boolean isValid = conn != null && !conn.isClosed();
            if (isValid) {
                logger.info("Test koneksi database: BERHASIL");
                // Print info detail jika berhasil
                printDatabaseInfo();
            } else {
                logger.severe("Test koneksi database: GAGAL - Koneksi null atau closed");
            }
            return isValid;
        } catch (SQLException e) {
            logger.severe("Test koneksi database: GAGAL - " + e.getMessage());
            return false;
        }
    }

    /**
     * Print informasi database
     */
    public static void printDatabaseInfo() {
        try (Connection conn = getConnection()) {
            var metaData = conn.getMetaData();
            logger.info("   Informasi Database:");
            logger.info("   Product: " + metaData.getDatabaseProductName());
            logger.info("   Version: " + metaData.getDatabaseProductVersion());
            logger.info("   URL: " + metaData.getURL());
            logger.info("   User: " + metaData.getUserName());
        } catch (SQLException e) {
            logger.warning("Gagal mendapatkan info database: " + e.getMessage());
        }
    }

    // Getters
    public static String getDbUrl() { return DB_URL; }
    public static String getDbUsername() { return DB_USERNAME; }
}