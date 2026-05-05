package com.ordermanagement.repository;

import com.ordermanagement.db.DatabaseConnectionPool;
import com.ordermanagement.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository {

    private final DatabaseConnectionPool pool = DatabaseConnectionPool.getInstance();

    public User save(User u) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement(
                    "INSERT INTO users (name, email, phone, address, role, password_hash) VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, u.getName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPhone());
            ps.setString(4, u.getAddress());
            ps.setString(5, u.getRole() != null ? u.getRole() : "CUSTOMER");
            ps.setString(6, u.getPasswordHash());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) u.setId(keys.getLong(1));
            keys.close();
            return u;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save user", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
    }

    public boolean existsByEmail(String email) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT 1 FROM users WHERE email = ?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            boolean exists = rs.next();
            rs.close();
            return exists;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check email", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
    }

    public Optional<User> findById(Long id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT * FROM users WHERE id = ?");
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User u = map(rs);
                rs.close();
                return Optional.of(u);
            }
            rs.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    public Optional<User> findByEmail(String email) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT * FROM users WHERE email = ?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User u = map(rs);
                rs.close();
                return Optional.of(u);
            }
            rs.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by email", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    public List<User> findAll() {
        Connection conn = null;
        List<User> list = new ArrayList<>();
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT * FROM users ORDER BY name");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
            rs.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch users", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return list;
    }

    public void update(User u) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement(
                    "UPDATE users SET name=?, email=?, phone=?, address=? WHERE id=?");
            ps.setString(1, u.getName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPhone());
            ps.setString(4, u.getAddress());
            ps.setLong(5, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update user", e);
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
            ps = conn.prepareStatement("DELETE FROM users WHERE id = ?");
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete user", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
    }

    public Optional<User> findByEmailAndPassword(String email, String passwordHash) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT * FROM users WHERE email = ? AND password_hash = ?");
            ps.setString(1, email);
            ps.setString(2, passwordHash);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User u = map(rs);
                u.setRole(rs.getString("role"));
                u.setPasswordHash(rs.getString("password_hash"));
                rs.close();
                return Optional.of(u);
            }
            rs.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by email and password", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setAddress(rs.getString("address"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) u.setCreatedAt(ts.toLocalDateTime());
        u.setRole(rs.getString("role"));
        return u;
    }

    private void closeQuietly(Statement st) {
        if (st != null) try { st.close(); } catch (SQLException ignored) {}
    }
}
