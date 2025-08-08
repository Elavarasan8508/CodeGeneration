package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Store;

public class StoreJdbcDao {

    private final Connection conn;

    public StoreJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Store> findAll() throws SQLException {
        String sql = "SELECT * FROM store";
        List<Store> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Store(rs.getObject("store_id"), rs.getObject("manager_staff_id"), rs.getObject("address_id"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Store findById(String store_id) throws SQLException {
        String sql = "SELECT * FROM store WHERE store_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, store_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Store(rs.getObject("store_id"), rs.getObject("manager_staff_id"), rs.getObject("address_id"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Store entity) throws SQLException {
        String sql = "INSERT INTO store (store_id, manager_staff_id, address_id, last_update) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getStoreId());
            ps.setObject(2, entity.getManagerStaffId());
            ps.setObject(3, entity.getAddressId());
            ps.setObject(4, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Store entity) throws SQLException {
        String sql = "UPDATE store SET store_id = ?, manager_staff_id = ?, address_id = ?, last_update = ? WHERE store_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getStoreId());
            ps.setObject(2, entity.getManagerStaffId());
            ps.setObject(3, entity.getAddressId());
            ps.setObject(4, entity.getLastUpdate());
            ps.setObject(5, entity.getStoreId());
            return ps.executeUpdate();
        }
    }

    public int delete(String store_id) throws SQLException {
        String sql = "DELETE FROM store WHERE store_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, store_id);
            return ps.executeUpdate();
        }
    }

}
