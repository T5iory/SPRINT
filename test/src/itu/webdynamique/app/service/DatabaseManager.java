package itu.webdynamique.app.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    private static final String URL = System.getenv().getOrDefault(
            "SPRINT1_DB_URL", "jdbc:mysql://localhost:3306/sprint1_patient?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = System.getenv().getOrDefault("SPRINT1_DB_USER", "sprint1");
    private static final String PASSWORD = System.getenv().getOrDefault("SPRINT1_DB_PASSWORD", "sprint123");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Pilote JDBC MySQL introuvable", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
