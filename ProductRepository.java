package com.warrantytracker;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC operations for purchased products only. */
public class ProductRepository {
    public Product save(String name, String invoice, java.time.LocalDate purchase, int months)
            throws SQLException {
        int id = DatabaseManager.nextId("products", "product_id");
        String sql = "INSERT INTO products (product_id, product_name, invoice_no, " +
                     "purchase_date, warranty_months) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, invoice);
            ps.setDate(4, Date.valueOf(purchase));
            ps.setInt(5, months);
            ps.executeUpdate();
        }
        return new Product(id, name, invoice, purchase, months);
    }

    public Product findById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? read(rs) : null;
            }
        }
    }

    public Product findByInvoice(String invoice) throws SQLException {
        String sql = "SELECT * FROM products WHERE UPPER(invoice_no) = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, invoice.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? read(rs) : null;
            }
        }
    }

    public List<Product> findAll() throws SQLException {
        List<Product> products = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(
                     "SELECT * FROM products ORDER BY product_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) products.add(read(rs));
        }
        return products;
    }

    private Product read(ResultSet rs) throws SQLException {
        return new Product(rs.getInt("product_id"), rs.getString("product_name"),
                rs.getString("invoice_no"), rs.getDate("purchase_date").toLocalDate(),
                rs.getInt("warranty_months"));
    }
}
