package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Category;

public class CategoryJdbcDao {

    private final Connection conn;

    public CategoryJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Category> findAll() throws SQLException {
        String sql = "SELECT * FROM category";
        List<Category> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Category(rs.getObject("category_id"), rs.getObject("name"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Category findById(String category_id) throws SQLException {
        String sql = "SELECT * FROM category WHERE category_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, category_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Category(rs.getObject("category_id"), rs.getObject("name"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Category entity) throws SQLException {
        String sql = "INSERT INTO category (category_id, name, last_update) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getCategoryId());
            ps.setObject(2, entity.getName());
            ps.setObject(3, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Category entity) throws SQLException {
        String sql = "UPDATE category SET category_id = ?, name = ?, last_update = ? WHERE category_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getCategoryId());
            ps.setObject(2, entity.getName());
            ps.setObject(3, entity.getLastUpdate());
            ps.setObject(4, entity.getCategoryId());
            return ps.executeUpdate();
        }
    }

    public int delete(String category_id) throws SQLException {
        String sql = "DELETE FROM category WHERE category_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, category_id);
            return ps.executeUpdate();
        }
    }

}
