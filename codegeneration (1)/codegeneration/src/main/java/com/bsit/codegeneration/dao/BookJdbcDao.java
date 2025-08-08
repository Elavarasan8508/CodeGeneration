package com.bsit.codegeneration.dao;

import java.sql.*;
import java.util.*;
import com.bsit.codegeneration.record.Book;

public class BookJdbcDao {

    private final Connection conn;

    public BookJdbcDao(Connection conn) {
        this.conn = conn;
    }

    public List<Book> findAll() throws SQLException {
        String sql = "SELECT * FROM book";
        List<Book> list = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Book(rs.getObject("book_id"), rs.getObject("title"), rs.getObject("author"), rs.getObject("price")));
            }
        }
        return list;
    }

    public Book findById(String book_id) throws SQLException {
        String sql = "SELECT * FROM book WHERE book_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, book_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Book(rs.getObject("book_id"), rs.getObject("title"), rs.getObject("author"), rs.getObject("price"));
                }
            }
        }
        return null;
    }

    public int insert(Book entity) throws SQLException {
        String sql = "INSERT INTO book (title, author, price) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, entity.getTitle());
            ps.setObject(2, entity.getAuthor());
            ps.setObject(3, entity.getPrice());
            return ps.executeUpdate();
        }
    }

    public int update(Book entity) throws SQLException {
        String sql = "UPDATE book SET book_id = ?, title = ?, author = ?, price = ? WHERE book_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, entity.getBookId());
            ps.setObject(2, entity.getTitle());
            ps.setObject(3, entity.getAuthor());
            ps.setObject(4, entity.getPrice());
            ps.setObject(5, entity.getBookId());
            return ps.executeUpdate();
        }
    }

    public int delete(String book_id) throws SQLException {
        String sql = "DELETE FROM book WHERE book_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, book_id);
            return ps.executeUpdate();
        }
    }

}
