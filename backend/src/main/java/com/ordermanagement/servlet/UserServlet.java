package com.ordermanagement.servlet;

import com.ordermanagement.model.User;
import com.ordermanagement.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class UserServlet extends BaseServlet {

    private final UserRepository repository = new UserRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!requireAuth(req, res)) return;
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            if (!requireAdmin(req, res)) return;
            sendJson(res, repository.findAll());
            return;
        }
        Long id = getPathId(req);
        if (id == null) { sendError(res, 400, "Invalid id"); return; }
        if (!isAdmin(req) && !id.equals(getCurrentUserId(req))) {
            sendError(res, 403, "Access denied");
            return;
        }
        repository.findById(id)
                .ifPresentOrElse(
                        u -> { try { sendJson(res, u); } catch (IOException e) { throw new RuntimeException(e); } },
                        () -> { try { sendError(res, 404, "User not found"); } catch (IOException e) { throw new RuntimeException(e); } }
                );
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!requireAdmin(req, res)) return;
        try {
            User u = readJson(req, User.class);
            User saved = repository.save(u);
            sendJson(res, HttpServletResponse.SC_CREATED, saved);
        } catch (Exception e) {
            sendError(res, 500, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!requireAuth(req, res)) return;
        Long id = getPathId(req);
        if (id == null) { sendError(res, 400, "Invalid id"); return; }
        if (!isAdmin(req) && !id.equals(getCurrentUserId(req))) {
            sendError(res, 403, "Access denied");
            return;
        }
        try {
            User u = readJson(req, User.class);
            u.setId(id);
            repository.update(u);
            sendJson(res, u);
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
            res.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (Exception e) {
            sendError(res, 500, e.getMessage());
        }
    }
}
