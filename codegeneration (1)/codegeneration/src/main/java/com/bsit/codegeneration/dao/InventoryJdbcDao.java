package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Inventory;

public class InventoryJdbcDao {

    private final Connection conn;

    public InventoryJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Inventory> findAll() throws SQLException {
        String sql = "SELECT * FROM inventory";
        List<Inventory> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Inventory(rs.getObject("inventory_id"), rs.getObject("film_id"), rs.getObject("store_id"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Inventory findById(String inventory_id) throws SQLException {
        String sql = "SELECT * FROM inventory WHERE inventory_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, inventory_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Inventory(rs.getObject("inventory_id"), rs.getObject("film_id"), rs.getObject("store_id"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Inventory entity) throws SQLException {
        String sql = "INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getInventoryId());
            ps.setObject(2, entity.getFilmId());
            ps.setObject(3, entity.getStoreId());
            ps.setObject(4, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Inventory entity) throws SQLException {
        String sql = "UPDATE inventory SET inventory_id = ?, film_id = ?, store_id = ?, last_update = ? WHERE inventory_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getInventoryId());
            ps.setObject(2, entity.getFilmId());
            ps.setObject(3, entity.getStoreId());
            ps.setObject(4, entity.getLastUpdate());
            ps.setObject(5, entity.getInventoryId());
            return ps.executeUpdate();
        }
    }

    public int delete(String inventory_id) throws SQLException {
        String sql = "DELETE FROM inventory WHERE inventory_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, inventory_id);
            return ps.executeUpdate();
        }
    }

}
