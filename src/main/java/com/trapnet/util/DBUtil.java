package com.trapnet.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    private static final String URL = System.getenv().getOrDefault(
            "TRAPNET_DB_URL",
            "jdbc:mysql://localhost:3306/trapnet?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = System.getenv("TRAPNET_DB_USER");
    private static final String PASS = System.getenv("TRAPNET_DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        if (USER == null || USER.isEmpty() || PASS == null || PASS.isEmpty()) {
            throw new SQLException("Set TRAPNET_DB_USER and TRAPNET_DB_PASSWORD before connecting to the database");
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found", e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}