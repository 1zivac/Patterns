package com.ordermanagement.patterns.structural.proxy;

import com.ordermanagement.db.DatabaseConnectionPool;
import com.ordermanagement.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

// PATTERN: Proxy (Pattern 10) — Real Subject
public class ProductRepositoryImpl implements IProductRepository {

    private static final Logger logger = Logger.getLogger(ProductRepositoryImpl.class.getName());

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getLong("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getDouble("price"));
        p.setStockQuantity(rs.getInt("stock_quantity"));
        p.setCategory(rs.getString("category"));
        p.setImageUrl(rs.getString("image_url"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) p.setCreatedAt(ts.toLocalDateTime());
        return p;
    }

    @Override
    public Product findById(Long id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        DatabaseConnectionPool pool = DatabaseConnectionPool.getInstance();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.severe("findById error: " + e.getMessage());
        } finally {
            pool.releaseConnection(conn);
        }
        return null;
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT * FROM products ORDER BY id";
        List<Product> products = new ArrayList<>();
        DatabaseConnectionPool pool = DatabaseConnectionPool.getInstance();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) products.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.severe("findAll error: " + e.getMessage());
        } finally {
            pool.releaseConnection(conn);
        }
        return products;
    }

    @Override
    public List<Product> findByCategory(String category) {
        String sql = "SELECT * FROM products WHERE category = ? ORDER BY id";
        List<Product> products = new ArrayList<>();
        DatabaseConnectionPool pool = DatabaseConnectionPool.getInstance();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, category);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) products.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.severe("findByCategory error: " + e.getMessage());
        } finally {
            pool.releaseConnection(conn);
        }
        return products;
    }
}
