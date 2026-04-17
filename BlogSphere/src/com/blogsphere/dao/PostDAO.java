package com.blogsphere.dao;

import com.blogsphere.db.DBConnection;
import com.blogsphere.model.Post;
import java.sql.*;
import java.util.*;

public class PostDAO {

    private static final String BASE =
        "SELECT p.id, p.user_id, u.full_name, c.name AS cat," +
        " p.title, p.excerpt, p.content, p.img_url," +
        " DATE_FORMAT(p.created_at,'%d/%m/%Y %h:%i %p') AS dt" +
        " FROM posts p" +
        " JOIN users u ON p.user_id = u.id" +
        " JOIN categories c ON p.category_id = c.id";

    // GET all posts
    public List<Post> getAll() throws SQLException {
        List<Post> list = new ArrayList<>();
        Connection c = DBConnection.getConnection();
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(BASE + " ORDER BY p.created_at DESC")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    // GET one post by id
    public Post getById(int id) throws SQLException {
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(
                BASE + " WHERE p.id=? ORDER BY p.created_at DESC")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    // SEARCH posts
    public List<Post> search(String kw) throws SQLException {
        String like = "%" + kw + "%";
        String sql = BASE +
            " WHERE p.title LIKE ? OR p.excerpt LIKE ? OR c.name LIKE ?" +
            " ORDER BY p.created_at DESC";
        List<Post> list = new ArrayList<>();
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // CREATE new post
    public int create(Post p) throws SQLException {
        String sql =
            "INSERT INTO posts (user_id, category_id, title, excerpt, content, img_url)" +
            " VALUES (?, (SELECT id FROM categories WHERE name=?), ?, ?, ?, ?)";
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,    p.getUserId());
            ps.setString(2, p.getCategory());
            ps.setString(3, p.getTitle());
            ps.setString(4, p.getExcerpt());
            ps.setString(5, p.getContent());
            ps.setString(6, p.getImgUrl());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) return k.getInt(1);
            }
        }
        return -1;
    }

    // Map one ResultSet row to Post object
    private Post map(ResultSet rs) throws SQLException {
        Post p = new Post();
        p.setId(rs.getInt("id"));
        p.setUserId(rs.getInt("user_id"));
        p.setAuthorName(rs.getString("full_name"));
        p.setCategory(rs.getString("cat"));
        p.setTitle(rs.getString("title"));
        p.setExcerpt(rs.getString("excerpt"));
        p.setContent(rs.getString("content"));
        p.setImgUrl(rs.getString("img_url"));
        p.setCreatedAt(rs.getString("dt"));
        return p;
    }
}