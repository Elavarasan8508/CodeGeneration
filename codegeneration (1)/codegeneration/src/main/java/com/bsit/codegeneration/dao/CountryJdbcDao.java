package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Country;

public class CountryJdbcDao {

    private final Connection conn;

    public CountryJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Country> findAll() throws SQLException {
        String sql = "SELECT * FROM country";
        List<Country> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Country(rs.getObject("country_id"), rs.getObject("country"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Country findById(String country_id) throws SQLException {
        String sql = "SELECT * FROM country WHERE country_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, country_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Country(rs.getObject("country_id"), rs.getObject("country"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Country entity) throws SQLException {
        String sql = "INSERT INTO country (country_id, country, last_update) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getCountryId());
            ps.setObject(2, entity.getCountry());
            ps.setObject(3, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Country entity) throws SQLException {
        String sql = "UPDATE country SET country_id = ?, country = ?, last_update = ? WHERE country_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getCountryId());
            ps.setObject(2, entity.getCountry());
            ps.setObject(3, entity.getLastUpdate());
            ps.setObject(4, entity.getCountryId());
            return ps.executeUpdate();
        }
    }

    public int delete(String country_id) throws SQLException {
        String sql = "DELETE FROM country WHERE country_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, country_id);
            return ps.executeUpdate();
        }
    }

}
