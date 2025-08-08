package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Rental;

public class RentalJdbcDao {

    private final Connection conn;

    public RentalJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Rental> findAll() throws SQLException {
        String sql = "SELECT * FROM rental";
        List<Rental> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Rental(rs.getObject("rental_id"), rs.getObject("rental_date"), rs.getObject("inventory_id"), rs.getObject("customer_id"), rs.getObject("return_date"), rs.getObject("staff_id"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Rental findById(String rental_id) throws SQLException {
        String sql = "SELECT * FROM rental WHERE rental_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, rental_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Rental(rs.getObject("rental_id"), rs.getObject("rental_date"), rs.getObject("inventory_id"), rs.getObject("customer_id"), rs.getObject("return_date"), rs.getObject("staff_id"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Rental entity) throws SQLException {
        String sql = "INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getRentalId());
            ps.setObject(2, entity.getRentalDate());
            ps.setObject(3, entity.getInventoryId());
            ps.setObject(4, entity.getCustomerId());
            ps.setObject(5, entity.getReturnDate());
            ps.setObject(6, entity.getStaffId());
            ps.setObject(7, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Rental entity) throws SQLException {
        String sql = "UPDATE rental SET rental_id = ?, rental_date = ?, inventory_id = ?, customer_id = ?, return_date = ?, staff_id = ?, last_update = ? WHERE rental_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getRentalId());
            ps.setObject(2, entity.getRentalDate());
            ps.setObject(3, entity.getInventoryId());
            ps.setObject(4, entity.getCustomerId());
            ps.setObject(5, entity.getReturnDate());
            ps.setObject(6, entity.getStaffId());
            ps.setObject(7, entity.getLastUpdate());
            ps.setObject(8, entity.getRentalId());
            return ps.executeUpdate();
        }
    }

    public int delete(String rental_id) throws SQLException {
        String sql = "DELETE FROM rental WHERE rental_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, rental_id);
            return ps.executeUpdate();
        }
    }

}
