package com.ordermanagement.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

public abstract class BaseServlet extends HttpServlet {

    protected static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    protected void sendJson(HttpServletResponse res, Object data) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(HttpServletResponse.SC_OK);
        mapper.writeValue(res.getWriter(), data);
    }

    protected void sendJson(HttpServletResponse res, int status, Object data) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(status);
        mapper.writeValue(res.getWriter(), data);
    }

    protected <T> T readJson(HttpServletRequest req, Class<T> clazz) throws IOException {
        return mapper.readValue(req.getInputStream(), clazz);
    }

    protected void sendError(HttpServletResponse res, int status, String message) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(status);
        mapper.writeValue(res.getWriter(), Map.of("error", message));
    }

    protected Long getPathId(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) return null;
        String[] parts = pathInfo.split("/");
        if (parts.length < 2) return null;
        try {
            return Long.parseLong(parts[1]);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected String getPathSegment(HttpServletRequest req, int index) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null) return null;
        String[] parts = pathInfo.split("/");
        if (parts.length <= index) return null;
        return parts[index];
    }

    protected boolean isAuthenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("userId") != null;
    }

    protected boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && "ADMIN".equals(session.getAttribute("role"));
    }

    protected Long getCurrentUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        return (Long) session.getAttribute("userId");
    }

    protected boolean requireAuth(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!isAuthenticated(req)) { sendError(res, 401, "Authentication required"); return false; }
        return true;
    }

    protected boolean requireAdmin(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!isAuthenticated(req)) { sendError(res, 401, "Authentication required"); return false; }
        if (!isAdmin(req)) { sendError(res, 403, "Admin access required"); return false; }
        return true;
    }
}
