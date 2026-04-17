package com.blogsphere.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/blogsphere" +
        "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    private static final String USER     = "root";
    private static final String PASSWORD = "Sreejareddy@1512"; // ← change this

    private static Connection conn = null;

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver not found!", e);
        }
        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("DB Connected!");
        }
        return conn;
    }

    public static void main(String[] args) {
        try {
            getConnection();
            System.out.println("SUCCESS!");
        } catch (SQLException e) {
            System.err.println("FAILED: " + e.getMessage());
        }
    }
}