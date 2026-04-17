package com.blogsphere.dao;

import com.blogsphere.db.DBConnection;
import java.sql.*;

public class UserDAO {

    // REGISTER new user
    // returns new user id, or -1 if email already exists
    public int register(String name, String email, String pass)
            throws SQLException {

        if (emailExists(email)) return -1;

        String sql =
            "INSERT INTO users (full_name, email, password)" +
            " VALUES (?, ?, MD5(?))";

        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, pass);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) return k.getInt(1);
            }
        }
        return -1;
    }

    // LOGIN — check email and password
    // returns JSON string on success, null if wrong credentials
    public String login(String email, String pass) throws SQLException {
        String sql =
            "SELECT id, full_name FROM users" +
            " WHERE email=? AND password=MD5(?)";

        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, pass);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int    id   = rs.getInt("id");
                    String name = rs.getString("full_name");
                    return String.format(
                        "{\"id\":%d,\"name\":\"%s\",\"email\":\"%s\"}",
                        id,
                        name.replace("\"", "\\\""),
                        email
                    );
                }
            }
        }
        return null;
    }

    // CHECK if email already registered
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email=?";
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}