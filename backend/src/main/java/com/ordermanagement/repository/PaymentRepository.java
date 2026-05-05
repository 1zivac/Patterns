package com.ordermanagement.repository;

import com.ordermanagement.db.DatabaseConnectionPool;
import com.ordermanagement.model.Payment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentRepository {

    private final DatabaseConnectionPool pool = DatabaseConnectionPool.getInstance();

    public Payment save(Payment p) {
        String sql = "INSERT INTO payments (order_id, payment_type, amount, status, transaction_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, p.getOrderId());
            ps.setString(2, p.getPaymentType());
            ps.setDouble(3, p.getAmount());
            ps.setString(4, p.getStatus() != null ? p.getStatus() : "PENDING");
            ps.setString(5, p.getTransactionId());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) p.setId(keys.getLong(1));
            keys.close();
            return p;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save payment", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
    }

    public List<Payment> findByOrderId(Long orderId) {
        Connection conn = null;
        List<Payment> list = new ArrayList<>();
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement(
                    "SELECT * FROM payments WHERE order_id = ? ORDER BY created_at DESC");
            ps.setLong(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
            rs.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch payments", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return list;
    }

    public void updateStatus(Long id, String status) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("UPDATE payments SET status=?, paid_at=NOW() WHERE id=?");
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update payment status", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
    }

    private Payment map(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getLong("id"));
        p.setOrderId(rs.getLong("order_id"));
        p.setPaymentType(rs.getString("payment_type"));
        p.setAmount(rs.getDouble("amount"));
        p.setStatus(rs.getString("status"));
        p.setTransactionId(rs.getString("transaction_id"));
        Timestamp paid = rs.getTimestamp("paid_at");
        if (paid != null) p.setPaidAt(paid.toLocalDateTime());
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) p.setCreatedAt(created.toLocalDateTime());
        return p;
    }

    private void closeQuietly(Statement st) {
        if (st != null) try { st.close(); } catch (SQLException ignored) {}
    }
}
