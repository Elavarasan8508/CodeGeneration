package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Actor;

public class ActorJdbcDao {

    private final Connection conn;

    public ActorJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Actor> findAll() throws SQLException {
        String sql = "SELECT * FROM actor";
        List<Actor> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Actor(rs.getObject("actor_id"), rs.getObject("first_name"), rs.getObject("last_name"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Actor findById(String actor_id) throws SQLException {
        String sql = "SELECT * FROM actor WHERE actor_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, actor_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Actor(rs.getObject("actor_id"), rs.getObject("first_name"), rs.getObject("last_name"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Actor entity) throws SQLException {
        String sql = "INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getActorId());
            ps.setObject(2, entity.getFirstName());
            ps.setObject(3, entity.getLastName());
            ps.setObject(4, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Actor entity) throws SQLException {
        String sql = "UPDATE actor SET actor_id = ?, first_name = ?, last_name = ?, last_update = ? WHERE actor_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getActorId());
            ps.setObject(2, entity.getFirstName());
            ps.setObject(3, entity.getLastName());
            ps.setObject(4, entity.getLastUpdate());
            ps.setObject(5, entity.getActorId());
            return ps.executeUpdate();
        }
    }

    public int delete(String actor_id) throws SQLException {
        String sql = "DELETE FROM actor WHERE actor_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, actor_id);
            return ps.executeUpdate();
        }
    }

}
