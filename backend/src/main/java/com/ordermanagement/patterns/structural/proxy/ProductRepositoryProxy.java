package com.ordermanagement.patterns.structural.proxy;

import com.ordermanagement.model.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

// PATTERN: Proxy (Pattern 10) — Caching Proxy with 60-second TTL
public class ProductRepositoryProxy implements IProductRepository {

    private static final Logger logger = Logger.getLogger(ProductRepositoryProxy.class.getName());
    private static final long TTL_MS = 60_000L; // 60 seconds

    private final ProductRepositoryImpl realRepository;

    // Cache entries: key -> [value, timestamp]
    private final Map<Long, Product> idCache = new HashMap<>();
    private final Map<Long, Long> idCacheTimestamps = new HashMap<>();
    private List<Product> allCache;
    private long allCacheTimestamp = 0L;
    private final Map<String, List<Product>> categoryCache = new HashMap<>();
    private final Map<String, Long> categoryCacheTimestamps = new HashMap<>();

    public ProductRepositoryProxy() {
        this.realRepository = new ProductRepositoryImpl();
    }

    private boolean isExpired(long timestamp) {
        return (System.currentTimeMillis() - timestamp) > TTL_MS;
    }

    @Override
    public Product findById(Long id) {
        Long ts = idCacheTimestamps.get(id);
        if (ts != null && !isExpired(ts)) {
            logger.info("[Cache HIT] findById(" + id + ")");
            return idCache.get(id);
        }
        logger.info("[Cache MISS] findById(" + id + ") — querying DB");
        Product product = realRepository.findById(id);
        if (product != null) {
            idCache.put(id, product);
            idCacheTimestamps.put(id, System.currentTimeMillis());
        }
        return product;
    }

    @Override
    public List<Product> findAll() {
        if (allCache != null && !isExpired(allCacheTimestamp)) {
            logger.info("[Cache HIT] findAll()");
            return allCache;
        }
        logger.info("[Cache MISS] findAll() — querying DB");
        allCache = realRepository.findAll();
        allCacheTimestamp = System.currentTimeMillis();
        return allCache;
    }

    @Override
    public List<Product> findByCategory(String category) {
        Long ts = categoryCacheTimestamps.get(category);
        if (ts != null && !isExpired(ts)) {
            logger.info("[Cache HIT] findByCategory(" + category + ")");
            return categoryCache.get(category);
        }
        logger.info("[Cache MISS] findByCategory(" + category + ") — querying DB");
        List<Product> products = realRepository.findByCategory(category);
        categoryCache.put(category, products);
        categoryCacheTimestamps.put(category, System.currentTimeMillis());
        return products;
    }

    /** Invalidates all caches (call after save/update/delete). */
    public void invalidateCache() {
        idCache.clear();
        idCacheTimestamps.clear();
        allCache = null;
        allCacheTimestamp = 0L;
        categoryCache.clear();
        categoryCacheTimestamps.clear();
        logger.info("Product cache invalidated.");
    }

    /** Invalidates cache for a specific product id. */
    public void invalidateCache(Long id) {
        idCache.remove(id);
        idCacheTimestamps.remove(id);
        allCache = null;
        allCacheTimestamp = 0L;
        categoryCache.clear();
        categoryCacheTimestamps.clear();
        logger.info("Product cache invalidated for id=" + id);
    }
}
