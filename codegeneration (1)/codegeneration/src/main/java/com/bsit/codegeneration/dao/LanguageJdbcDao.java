package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Language;

public class LanguageJdbcDao {

    private final Connection conn;

    public LanguageJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Language> findAll() throws SQLException {
        String sql = "SELECT * FROM language";
        List<Language> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Language(rs.getObject("language_id"), rs.getObject("name"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Language findById(String language_id) throws SQLException {
        String sql = "SELECT * FROM language WHERE language_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, language_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Language(rs.getObject("language_id"), rs.getObject("name"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Language entity) throws SQLException {
        String sql = "INSERT INTO language (language_id, name, last_update) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getLanguageId());
            ps.setObject(2, entity.getName());
            ps.setObject(3, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Language entity) throws SQLException {
        String sql = "UPDATE language SET language_id = ?, name = ?, last_update = ? WHERE language_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getLanguageId());
            ps.setObject(2, entity.getName());
            ps.setObject(3, entity.getLastUpdate());
            ps.setObject(4, entity.getLanguageId());
            return ps.executeUpdate();
        }
    }

    public int delete(String language_id) throws SQLException {
        String sql = "DELETE FROM language WHERE language_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, language_id);
            return ps.executeUpdate();
        }
    }

}
