package com.ordermanagement.servlet;

import com.ordermanagement.model.Product;
import com.ordermanagement.patterns.structural.proxy.ProductRepositoryProxy;
import com.ordermanagement.repository.ProductRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ProductServlet extends BaseServlet {

    // PATTERN 10: Proxy — reads go through caching proxy
    private final ProductRepositoryProxy proxy = new ProductRepositoryProxy();
    // writes go directly to real repository, then invalidate cache
    private final ProductRepository repository = new ProductRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            sendJson(res, proxy.findAll());
            return;
        }

        String[] parts = pathInfo.split("/");

        // GET /api/products/category/{cat}
        if (parts.length == 3 && "category".equals(parts[1])) {
            sendJson(res, proxy.findByCategory(parts[2]));
            return;
        }

        // GET /api/products/{id}
        Long id = getPathId(req);
        if (id == null) { sendError(res, 400, "Invalid id"); return; }

        Product p = proxy.findById(id);
        if (p != null) {
            sendJson(res, p);
        } else {
            sendError(res, 404, "Product not found");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!requireAdmin(req, res)) return;
        try {
            Product p = readJson(req, Product.class);
            Product saved = repository.save(p);
            proxy.invalidateCache();
            sendJson(res, HttpServletResponse.SC_CREATED, saved);
        } catch (Exception e) {
            sendError(res, 500, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!requireAdmin(req, res)) return;
        Long id = getPathId(req);
        if (id == null) { sendError(res, 400, "Invalid id"); return; }
        try {
            Product p = readJson(req, Product.class);
            p.setId(id);
            repository.update(p);
            proxy.invalidateCache(id);
            sendJson(res, p);
        } catch (Exception e) {
            sendError(res, 500, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!requireAdmin(req, res)) return;
        Long id = getPathId(req);
        if (id == null) { sendError(res, 400, "Invalid id"); return; }
        try {
            repository.delete(id);
            proxy.invalidateCache(id);
            res.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (Exception e) {
            sendError(res, 500, e.getMessage());
        }
    }
}
