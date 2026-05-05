package com.ordermanagement.repository;

import com.ordermanagement.db.DatabaseConnectionPool;
import com.ordermanagement.model.Order;
import com.ordermanagement.model.OrderItem;
import com.ordermanagement.model.OrderStatusHistory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderRepository {

    private final DatabaseConnectionPool pool = DatabaseConnectionPool.getInstance();

    public Order save(Order order) {
        String sql = "INSERT INTO orders (user_id, status, total_amount, delivery_type, "
                + "delivery_address, delivery_cost, has_insurance, has_gift_wrap, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, order.getUserId());
            ps.setString(2, order.getStatus() != null ? order.getStatus() : "NEW");
            ps.setDouble(3, order.getTotalAmount());
            ps.setString(4, order.getDeliveryType());
            ps.setString(5, order.getDeliveryAddress());
            ps.setDouble(6, order.getDeliveryCost());
            ps.setBoolean(7, order.isHasInsurance());
            ps.setBoolean(8, order.isHasGiftWrap());
            ps.setString(9, order.getNotes());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) order.setId(keys.getLong(1));
            keys.close();
            if (order.getItems() != null) saveItems(conn, order.getId(), order.getItems());
            return order;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save order", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
    }

    private void saveItems(Connection conn, Long orderId, List<OrderItem> items) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price, is_bundle, bundle_name) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        try {
            for (OrderItem item : items) {
                ps.setLong(1, orderId);
                ps.setLong(2, item.getProductId());
                ps.setInt(3, item.getQuantity());
                ps.setDouble(4, item.getUnitPrice());
                ps.setBoolean(5, item.isBundle());
                ps.setString(6, item.getBundleName());
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) item.setId(keys.getLong(1));
                keys.close();
                item.setOrderId(orderId);
            }
        } finally {
            ps.close();
        }
    }

    public Optional<Order> findById(Long id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT * FROM orders WHERE id = ?");
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Order order = map(rs);
                rs.close();
                order.setItems(findItems(conn, id));
                return Optional.of(order);
            }
            rs.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find order by id", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    public List<Order> findAll() {
        Connection conn = null;
        List<Order> orders = new ArrayList<>();
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT * FROM orders ORDER BY created_at DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) orders.add(map(rs));
            rs.close();
            for (Order o : orders) o.setItems(findItems(conn, o.getId()));
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch orders", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return orders;
    }

    public List<Order> findByUserId(Long userId) {
        Connection conn = null;
        List<Order> orders = new ArrayList<>();
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC");
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) orders.add(map(rs));
            rs.close();
            for (Order o : orders) o.setItems(findItems(conn, o.getId()));
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch orders by user", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return orders;
    }

    public List<Order> findByStatus(String status) {
        Connection conn = null;
        List<Order> orders = new ArrayList<>();
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("SELECT * FROM orders WHERE status = ? ORDER BY created_at DESC");
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) orders.add(map(rs));
            rs.close();
            for (Order o : orders) o.setItems(findItems(conn, o.getId()));
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch orders by status", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return orders;
    }

    public void updateStatus(Long id, String status) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement("UPDATE orders SET status = ?, updated_at = NOW() WHERE id = ?");
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
            closeQuietly(ps);
            ps = conn.prepareStatement(
                    "INSERT INTO order_status_history (order_id, new_status) VALUES (?, ?)");
            ps.setLong(1, id);
            ps.setString(2, status);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update order status", e);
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
            ps = conn.prepareStatement("DELETE FROM order_items WHERE order_id = ?");
            ps.setLong(1, id);
            ps.executeUpdate();
            closeQuietly(ps);
            ps = conn.prepareStatement("DELETE FROM orders WHERE id = ?");
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete order", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
    }

    public List<OrderStatusHistory> findStatusHistory(Long orderId) {
        List<OrderStatusHistory> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = pool.getConnection();
            ps = conn.prepareStatement(
                    "SELECT * FROM order_status_history WHERE order_id = ? ORDER BY changed_at ASC");
            ps.setLong(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderStatusHistory h = new OrderStatusHistory();
                h.setId(rs.getLong("id"));
                h.setOrderId(rs.getLong("order_id"));
                h.setOldStatus(rs.getString("old_status"));
                h.setNewStatus(rs.getString("new_status"));
                Timestamp ts = rs.getTimestamp("changed_at");
                if (ts != null) h.setChangedAt(ts.toLocalDateTime());
                h.setComment(rs.getString("comment"));
                list.add(h);
            }
            rs.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch status history", e);
        } finally {
            closeQuietly(ps);
            pool.releaseConnection(conn);
        }
        return list;
    }

    private List<OrderItem> findItems(Connection conn, Long orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        PreparedStatement ps = conn.prepareStatement("SELECT * FROM order_items WHERE order_id = ?");
        try {
            ps.setLong(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setId(rs.getLong("id"));
                item.setOrderId(rs.getLong("order_id"));
                item.setProductId(rs.getLong("product_id"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getDouble("unit_price"));
                item.setBundle(rs.getBoolean("is_bundle"));
                item.setBundleName(rs.getString("bundle_name"));
                items.add(item);
            }
            rs.close();
        } finally {
            ps.close();
        }
        return items;
    }

    private Order map(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setUserId(rs.getLong("user_id"));
        o.setStatus(rs.getString("status"));
        o.setTotalAmount(rs.getDouble("total_amount"));
        o.setDeliveryType(rs.getString("delivery_type"));
        o.setDeliveryAddress(rs.getString("delivery_address"));
        o.setDeliveryCost(rs.getDouble("delivery_cost"));
        o.setHasInsurance(rs.getBoolean("has_insurance"));
        o.setHasGiftWrap(rs.getBoolean("has_gift_wrap"));
        o.setNotes(rs.getString("notes"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) o.setCreatedAt(ts.toLocalDateTime());
        return o;
    }

    private void closeQuietly(Statement st) {
        if (st != null) try { st.close(); } catch (SQLException ignored) {}
    }
}
