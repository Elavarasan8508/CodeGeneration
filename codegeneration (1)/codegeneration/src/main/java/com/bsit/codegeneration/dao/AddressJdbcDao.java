package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Address;

public class AddressJdbcDao {

    private final Connection conn;

    public AddressJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Address> findAll() throws SQLException {
        String sql = "SELECT * FROM address";
        List<Address> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Address(rs.getObject("address_id"), rs.getObject("address"), rs.getObject("address2"), rs.getObject("district"), rs.getObject("city_id"), rs.getObject("postal_code"), rs.getObject("phone"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Address findById(String address_id) throws SQLException {
        String sql = "SELECT * FROM address WHERE address_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, address_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Address(rs.getObject("address_id"), rs.getObject("address"), rs.getObject("address2"), rs.getObject("district"), rs.getObject("city_id"), rs.getObject("postal_code"), rs.getObject("phone"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Address entity) throws SQLException {
        String sql = "INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getAddressId());
            ps.setObject(2, entity.getAddress());
            ps.setObject(3, entity.getAddress2());
            ps.setObject(4, entity.getDistrict());
            ps.setObject(5, entity.getCityId());
            ps.setObject(6, entity.getPostalCode());
            ps.setObject(7, entity.getPhone());
            ps.setObject(8, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Address entity) throws SQLException {
        String sql = "UPDATE address SET address_id = ?, address = ?, address2 = ?, district = ?, city_id = ?, postal_code = ?, phone = ?, last_update = ? WHERE address_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getAddressId());
            ps.setObject(2, entity.getAddress());
            ps.setObject(3, entity.getAddress2());
            ps.setObject(4, entity.getDistrict());
            ps.setObject(5, entity.getCityId());
            ps.setObject(6, entity.getPostalCode());
            ps.setObject(7, entity.getPhone());
            ps.setObject(8, entity.getLastUpdate());
            ps.setObject(9, entity.getAddressId());
            return ps.executeUpdate();
        }
    }

    public int delete(String address_id) throws SQLException {
        String sql = "DELETE FROM address WHERE address_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, address_id);
            return ps.executeUpdate();
        }
    }

}
