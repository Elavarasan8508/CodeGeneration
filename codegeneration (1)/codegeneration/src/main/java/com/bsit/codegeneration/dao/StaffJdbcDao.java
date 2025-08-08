package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Staff;

public class StaffJdbcDao {

    private final Connection conn;

    public StaffJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Staff> findAll() throws SQLException {
        String sql = "SELECT * FROM staff";
        List<Staff> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Staff(rs.getObject("staff_id"), rs.getObject("first_name"), rs.getObject("last_name"), rs.getObject("address_id"), rs.getObject("picture"), rs.getObject("email"), rs.getObject("store_id"), rs.getObject("active"), rs.getObject("username"), rs.getObject("password"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Staff findById(String staff_id) throws SQLException {
        String sql = "SELECT * FROM staff WHERE staff_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, staff_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Staff(rs.getObject("staff_id"), rs.getObject("first_name"), rs.getObject("last_name"), rs.getObject("address_id"), rs.getObject("picture"), rs.getObject("email"), rs.getObject("store_id"), rs.getObject("active"), rs.getObject("username"), rs.getObject("password"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Staff entity) throws SQLException {
        String sql = "INSERT INTO staff (staff_id, first_name, last_name, address_id, picture, email, store_id, active, username, password, last_update) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getStaffId());
            ps.setObject(2, entity.getFirstName());
            ps.setObject(3, entity.getLastName());
            ps.setObject(4, entity.getAddressId());
            ps.setObject(5, entity.getPicture());
            ps.setObject(6, entity.getEmail());
            ps.setObject(7, entity.getStoreId());
            ps.setObject(8, entity.getActive());
            ps.setObject(9, entity.getUsername());
            ps.setObject(10, entity.getPassword());
            ps.setObject(11, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Staff entity) throws SQLException {
        String sql = "UPDATE staff SET staff_id = ?, first_name = ?, last_name = ?, address_id = ?, picture = ?, email = ?, store_id = ?, active = ?, username = ?, password = ?, last_update = ? WHERE staff_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getStaffId());
            ps.setObject(2, entity.getFirstName());
            ps.setObject(3, entity.getLastName());
            ps.setObject(4, entity.getAddressId());
            ps.setObject(5, entity.getPicture());
            ps.setObject(6, entity.getEmail());
            ps.setObject(7, entity.getStoreId());
            ps.setObject(8, entity.getActive());
            ps.setObject(9, entity.getUsername());
            ps.setObject(10, entity.getPassword());
            ps.setObject(11, entity.getLastUpdate());
            ps.setObject(12, entity.getStaffId());
            return ps.executeUpdate();
        }
    }

    public int delete(String staff_id) throws SQLException {
        String sql = "DELETE FROM staff WHERE staff_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, staff_id);
            return ps.executeUpdate();
        }
    }

}
