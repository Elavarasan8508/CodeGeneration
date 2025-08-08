package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.FilmActor;

public class FilmActorJdbcDao {

    private final Connection conn;

    public FilmActorJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<FilmActor> findAll() throws SQLException {
        String sql = "SELECT * FROM film_actor";
        List<FilmActor> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new FilmActor(rs.getObject("actor_id"), rs.getObject("film_id"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public FilmActor findById(String actor_id) throws SQLException {
        String sql = "SELECT * FROM film_actor WHERE actor_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, actor_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new FilmActor(rs.getObject("actor_id"), rs.getObject("film_id"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(FilmActor entity) throws SQLException {
        String sql = "INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getActorId());
            ps.setObject(2, entity.getFilmId());
            ps.setObject(3, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(FilmActor entity) throws SQLException {
        String sql = "UPDATE film_actor SET actor_id = ?, film_id = ?, last_update = ? WHERE actor_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getActorId());
            ps.setObject(2, entity.getFilmId());
            ps.setObject(3, entity.getLastUpdate());
            ps.setObject(4, entity.getActorId());
            return ps.executeUpdate();
        }
    }

    public int delete(String actor_id) throws SQLException {
        String sql = "DELETE FROM film_actor WHERE actor_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, actor_id);
            return ps.executeUpdate();
        }
    }

}
