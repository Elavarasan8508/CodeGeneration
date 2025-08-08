package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Customer;

public class CustomerJdbcDao {

    private final Connection conn;

    public CustomerJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Customer> findAll() throws SQLException {
        String sql = "SELECT * FROM customer";
        List<Customer> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Customer(rs.getObject("customer_id"), rs.getObject("store_id"), rs.getObject("first_name"), rs.getObject("last_name"), rs.getObject("email"), rs.getObject("address_id"), rs.getObject("active"), rs.getObject("create_date"), rs.getObject("last_update")));
            }
        }
        return list;
    }

    public Customer findById(String customer_id) throws SQLException {
        String sql = "SELECT * FROM customer WHERE customer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, customer_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Customer(rs.getObject("customer_id"), rs.getObject("store_id"), rs.getObject("first_name"), rs.getObject("last_name"), rs.getObject("email"), rs.getObject("address_id"), rs.getObject("active"), rs.getObject("create_date"), rs.getObject("last_update"));
                }
            }
        }
        return null;
    }

    public int insert(Customer entity) throws SQLException {
        String sql = "INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, active, create_date, last_update) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getCustomerId());
            ps.setObject(2, entity.getStoreId());
            ps.setObject(3, entity.getFirstName());
            ps.setObject(4, entity.getLastName());
            ps.setObject(5, entity.getEmail());
            ps.setObject(6, entity.getAddressId());
            ps.setObject(7, entity.getActive());
            ps.setObject(8, entity.getCreateDate());
            ps.setObject(9, entity.getLastUpdate());
            return ps.executeUpdate();
        }
    }

    public int update(Customer entity) throws SQLException {
        String sql = "UPDATE customer SET customer_id = ?, store_id = ?, first_name = ?, last_name = ?, email = ?, address_id = ?, active = ?, create_date = ?, last_update = ? WHERE customer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getCustomerId());
            ps.setObject(2, entity.getStoreId());
            ps.setObject(3, entity.getFirstName());
            ps.setObject(4, entity.getLastName());
            ps.setObject(5, entity.getEmail());
            ps.setObject(6, entity.getAddressId());
            ps.setObject(7, entity.getActive());
            ps.setObject(8, entity.getCreateDate());
            ps.setObject(9, entity.getLastUpdate());
            ps.setObject(10, entity.getCustomerId());
            return ps.executeUpdate();
        }
    }

    public int delete(String customer_id) throws SQLException {
        String sql = "DELETE FROM customer WHERE customer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, customer_id);
            return ps.executeUpdate();
        }
    }

}
