package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Payment;

public class PaymentJdbcDao {

    private final Connection conn;

    public PaymentJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Payment> findAll() throws SQLException {
        String sql = "SELECT * FROM payment";
        List<Payment> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Payment(rs.getObject("payment_id"), rs.getObject("customer_id"), rs.getObject("staff_id"), rs.getObject("rental_id"), rs.getObject("amount"), rs.getObject("payment_date"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Payment findById(String payment_id) throws SQLException {
        String sql = "SELECT * FROM payment WHERE payment_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, payment_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Payment(rs.getObject("payment_id"), rs.getObject("customer_id"), rs.getObject("staff_id"), rs.getObject("rental_id"), rs.getObject("amount"), rs.getObject("payment_date"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Payment entity) throws SQLException {
        String sql = "INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getPaymentId());
            ps.setObject(2, entity.getCustomerId());
            ps.setObject(3, entity.getStaffId());
            ps.setObject(4, entity.getRentalId());
            ps.setObject(5, entity.getAmount());
            ps.setObject(6, entity.getPaymentDate());
            ps.setObject(7, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Payment entity) throws SQLException {
        String sql = "UPDATE payment SET payment_id = ?, customer_id = ?, staff_id = ?, rental_id = ?, amount = ?, payment_date = ?, last_update = ? WHERE payment_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getPaymentId());
            ps.setObject(2, entity.getCustomerId());
            ps.setObject(3, entity.getStaffId());
            ps.setObject(4, entity.getRentalId());
            ps.setObject(5, entity.getAmount());
            ps.setObject(6, entity.getPaymentDate());
            ps.setObject(7, entity.getLastUpdate());
            ps.setObject(8, entity.getPaymentId());
            return ps.executeUpdate();
        }
    }

    public int delete(String payment_id) throws SQLException {
        String sql = "DELETE FROM payment WHERE payment_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, payment_id);
            return ps.executeUpdate();
        }
    }

}
