package com.ordermanagement.db;

import com.ordermanagement.config.ApplicationConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.logging.Logger;

// PATTERN: Singleton (Pattern 1b)
public class DatabaseConnectionPool {

    private static final Logger logger = Logger.getLogger(DatabaseConnectionPool.class.getName());
    private static volatile DatabaseConnectionPool instance;

    private final LinkedList<Connection> pool = new LinkedList<>();
    private final String url;
    private final String username;
    private final String password;
    private final int poolSize;

    private DatabaseConnectionPool() {
        ApplicationConfig config = ApplicationConfig.getInstance();
        this.url = config.getProperty("db.url", "jdbc:postgresql://localhost:5432/order_management");
        this.username = config.getProperty("db.username", "postgres");
        this.password = config.getProperty("db.password", "postgres");
        this.poolSize = config.getIntProperty("db.pool.size", 10);
        initPool();
    }

    // Thread-safe double-checked locking singleton
    public static DatabaseConnectionPool getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnectionPool.class) {
                if (instance == null) {
                    instance = new DatabaseConnectionPool();
                }
            }
        }
        return instance;
    }

    private void initPool() {
        for (int i = 0; i < poolSize; i++) {
            try {
                Connection conn = DriverManager.getConnection(url, username, password);
                pool.add(conn);
            } catch (SQLException e) {
                logger.warning("Could not create connection " + (i + 1) + ": " + e.getMessage());
            }
        }
        logger.info("Database connection pool initialized with " + pool.size() + " connections.");
    }

    public synchronized Connection getConnection() throws SQLException {
        if (pool.isEmpty()) {
            logger.warning("Connection pool exhausted — creating temporary connection.");
            return DriverManager.getConnection(url, username, password);
        }
        Connection conn = pool.removeFirst();
        try {
            if (!conn.isValid(2)) {
                logger.warning("Stale connection detected — replacing.");
                conn = DriverManager.getConnection(url, username, password);
            }
        } catch (SQLException e) {
            conn = DriverManager.getConnection(url, username, password);
        }
        return conn;
    }

    public synchronized void releaseConnection(Connection connection) {
        if (connection != null) {
            if (pool.size() < poolSize) {
                pool.addLast(connection);
            } else {
                try {
                    connection.close();
                } catch (SQLException e) {
                    logger.warning("Error closing excess connection: " + e.getMessage());
                }
            }
        }
    }

    public synchronized int getAvailableConnections() {
        return pool.size();
    }
}
