package com.ordermanagement.repository;

import com.ordermanagement.db.DatabaseConnectionPool;
import com.ordermanagement.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductRepository {

    private final DatabaseConnectionPool pool = DatabaseConnectionPool.getInstance();

    public Product save(Product p) {
        String sql = "INSERT INTO products (name, description, price, stock_quantity, category, image_url) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStockQuantity());
            ps.setString(5, p.getCategory());
            ps.setString(6, p.getImageUrl());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) p.setId(keys.getLong(1));
            keys.close();
            return p;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save product", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
    }

    public Optional<Product> findById(Long id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT * FROM products WHERE id = ?");
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Product p = map(rs);
                rs.close();
                return Optional.of(p);
            }
            rs.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find product", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    public List<Product> findAll() {
        Connection conn = null;
        List<Product> list = new ArrayList<>();
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT * FROM products ORDER BY name");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
            rs.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch products", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return list;
    }

    public List<Product> findByCategory(String category) {
        Connection conn = null;
        List<Product> list = new ArrayList<>();
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT * FROM products WHERE category = ? ORDER BY name");
            ps.setString(1, category);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
            rs.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch products by category", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return list;
    }

    public void update(Product p) {
        String sql = "UPDATE products SET name=?, description=?, price=?, stock_quantity=?, category=?, image_url=? WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStockQuantity());
            ps.setString(5, p.getCategory());
            ps.setString(6, p.getImageUrl());
            ps.setLong(7, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update product", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
    }

    public void delete(Long id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("DELETE FROM products WHERE id = ?");
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete product", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
    }

    public void updateStock(Long id, int delta) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("UPDATE products SET stock_quantity = stock_quantity + ? WHERE id = ?");
            ps.setInt(1, delta);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update stock", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
    }

    private Product map(ResultSet rs) throws SQLException {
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

    private void closeQuietly(Statement st) {
        if (st != null) try { st.close(); } catch (SQLException ignored) {}
    }
}
