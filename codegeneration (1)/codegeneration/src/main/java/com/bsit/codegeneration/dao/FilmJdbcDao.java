package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Film;

public class FilmJdbcDao {

    private final Connection conn;

    public FilmJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Film> findAll() throws SQLException {
        String sql = "SELECT * FROM film";
        List<Film> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Film(rs.getObject("film_id"), rs.getObject("title"), rs.getObject("description"), rs.getObject("release_year"), rs.getObject("language_id"), rs.getObject("original_language_id"), rs.getObject("rental_duration"), rs.getObject("rental_rate"), rs.getObject("length"), rs.getObject("replacement_cost"), rs.getObject("rating"), rs.getObject("special_features"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Film findById(String film_id) throws SQLException {
        String sql = "SELECT * FROM film WHERE film_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, film_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Film(rs.getObject("film_id"), rs.getObject("title"), rs.getObject("description"), rs.getObject("release_year"), rs.getObject("language_id"), rs.getObject("original_language_id"), rs.getObject("rental_duration"), rs.getObject("rental_rate"), rs.getObject("length"), rs.getObject("replacement_cost"), rs.getObject("rating"), rs.getObject("special_features"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Film entity) throws SQLException {
        String sql = "INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getFilmId());
            ps.setObject(2, entity.getTitle());
            ps.setObject(3, entity.getDescription());
            ps.setObject(4, entity.getReleaseYear());
            ps.setObject(5, entity.getLanguageId());
            ps.setObject(6, entity.getOriginalLanguageId());
            ps.setObject(7, entity.getRentalDuration());
            ps.setObject(8, entity.getRentalRate());
            ps.setObject(9, entity.getLength());
            ps.setObject(10, entity.getReplacementCost());
            ps.setObject(11, entity.getRating());
            ps.setObject(12, entity.getSpecialFeatures());
            ps.setObject(13, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Film entity) throws SQLException {
        String sql = "UPDATE film SET film_id = ?, title = ?, description = ?, release_year = ?, language_id = ?, original_language_id = ?, rental_duration = ?, rental_rate = ?, length = ?, replacement_cost = ?, rating = ?, special_features = ?, last_update = ? WHERE film_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getFilmId());
            ps.setObject(2, entity.getTitle());
            ps.setObject(3, entity.getDescription());
            ps.setObject(4, entity.getReleaseYear());
            ps.setObject(5, entity.getLanguageId());
            ps.setObject(6, entity.getOriginalLanguageId());
            ps.setObject(7, entity.getRentalDuration());
            ps.setObject(8, entity.getRentalRate());
            ps.setObject(9, entity.getLength());
            ps.setObject(10, entity.getReplacementCost());
            ps.setObject(11, entity.getRating());
            ps.setObject(12, entity.getSpecialFeatures());
            ps.setObject(13, entity.getLastUpdate());
            ps.setObject(14, entity.getFilmId());
            return ps.executeUpdate();
        }
    }

    public int delete(String film_id) throws SQLException {
        String sql = "DELETE FROM film WHERE film_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, film_id);
            return ps.executeUpdate();
        }
    }

}
