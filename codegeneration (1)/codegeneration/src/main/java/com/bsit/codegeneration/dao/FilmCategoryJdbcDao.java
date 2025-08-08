package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.FilmCategory;

public class FilmCategoryJdbcDao {

    private final Connection conn;

    public FilmCategoryJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<FilmCategory> findAll() throws SQLException {
        String sql = "SELECT * FROM film_category";
        List<FilmCategory> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new FilmCategory(rs.getObject("film_id"), rs.getObject("category_id"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public FilmCategory findById(String film_id) throws SQLException {
        String sql = "SELECT * FROM film_category WHERE film_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, film_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new FilmCategory(rs.getObject("film_id"), rs.getObject("category_id"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(FilmCategory entity) throws SQLException {
        String sql = "INSERT INTO film_category (film_id, category_id, last_update) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getFilmId());
            ps.setObject(2, entity.getCategoryId());
            ps.setObject(3, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(FilmCategory entity) throws SQLException {
        String sql = "UPDATE film_category SET film_id = ?, category_id = ?, last_update = ? WHERE film_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getFilmId());
            ps.setObject(2, entity.getCategoryId());
            ps.setObject(3, entity.getLastUpdate());
            ps.setObject(4, entity.getFilmId());
            return ps.executeUpdate();
        }
    }

    public int delete(String film_id) throws SQLException {
        String sql = "DELETE FROM film_category WHERE film_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, film_id);
            return ps.executeUpdate();
        }
    }

}
