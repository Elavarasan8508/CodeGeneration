package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.City;

public class CityJdbcDao {

    private final Connection conn;

    public CityJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<City> findAll() throws SQLException {
        String sql = "SELECT * FROM city";
        List<City> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new City(rs.getObject("city_id"), rs.getObject("city"), rs.getObject("country_id"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public City findById(String city_id) throws SQLException {
        String sql = "SELECT * FROM city WHERE city_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, city_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new City(rs.getObject("city_id"), rs.getObject("city"), rs.getObject("country_id"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(City entity) throws SQLException {
        String sql = "INSERT INTO city (city_id, city, country_id, last_update) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getCityId());
            ps.setObject(2, entity.getCity());
            ps.setObject(3, entity.getCountryId());
            ps.setObject(4, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(City entity) throws SQLException {
        String sql = "UPDATE city SET city_id = ?, city = ?, country_id = ?, last_update = ? WHERE city_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getCityId());
            ps.setObject(2, entity.getCity());
            ps.setObject(3, entity.getCountryId());
            ps.setObject(4, entity.getLastUpdate());
            ps.setObject(5, entity.getCityId());
            return ps.executeUpdate();
        }
    }

    public int delete(String city_id) throws SQLException {
        String sql = "DELETE FROM city WHERE city_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, city_id);
            return ps.executeUpdate();
        }
    }

}
