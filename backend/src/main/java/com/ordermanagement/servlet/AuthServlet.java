package com.ordermanagement.servlet;

import com.ordermanagement.model.User;
import com.ordermanagement.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.MessageDigest;
import java.util.Map;
import java.util.Optional;

public class AuthServlet extends BaseServlet {

    private final UserRepository userRepository = new UserRepository();

    // POST /api/auth/login  — body: { "email": "...", "password": "..." }
    // POST /api/auth/logout
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        if ("/login".equals(path)) {
            handleLogin(req, res);
        } else if ("/logout".equals(path)) {
            handleLogout(req, res);
        } else if ("/register".equals(path)) {
            handleRegister(req, res);
        } else {
            sendError(res, 404, "Not found");
        }
    }

    // GET /api/auth/me
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            sendError(res, 401, "Not authenticated");
            return;
        }
        Long userId = (Long) session.getAttribute("userId");
        userRepository.findById(userId)
            .ifPresentOrElse(
                u -> { try { u.setPasswordHash(null); sendJson(res, u); } catch (IOException e) { throw new RuntimeException(e); } },
                () -> { try { sendError(res, 404, "User not found"); } catch (IOException e) { throw new RuntimeException(e); } }
            );
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Map<?, ?> body = readJson(req, Map.class);
            String email = (String) body.get("email");
            String password = (String) body.get("password");
            if (email == null || password == null) {
                sendError(res, 400, "Email and password required");
                return;
            }
            String passwordHash = md5(password);
            Optional<User> userOpt = userRepository.findByEmailAndPassword(email, passwordHash);
            if (userOpt.isEmpty()) {
                sendError(res, 401, "Invalid email or password");
                return;
            }
            User user = userOpt.get();
            HttpSession session = req.getSession(true);
            session.setAttribute("userId", user.getId());
            session.setAttribute("role", user.getRole());
            session.setMaxInactiveInterval(3600); // 1 hour
            user.setPasswordHash(null);
            sendJson(res, user);
        } catch (Exception e) {
            sendError(res, 500, e.getMessage());
        }
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        sendJson(res, Map.of("message", "Logged out"));
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Map<?, ?> body = readJson(req, Map.class);
            String name     = (String) body.get("name");
            String email    = (String) body.get("email");
            String password = (String) body.get("password");
            String phone    = body.get("phone") != null ? body.get("phone").toString() : "";
            String address  = body.get("address") != null ? body.get("address").toString() : "";

            if (name == null || name.isBlank())     { sendError(res, 400, "Имя обязательно"); return; }
            if (email == null || email.isBlank())   { sendError(res, 400, "Email обязателен"); return; }
            if (password == null || password.length() < 6) { sendError(res, 400, "Пароль минимум 6 символов"); return; }
            if (userRepository.existsByEmail(email)) { sendError(res, 409, "Email уже зарегистрирован"); return; }

            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPhone(phone);
            user.setAddress(address);
            user.setRole("CUSTOMER");
            user.setPasswordHash(md5(password));

            User saved = userRepository.save(user);
            HttpSession session = req.getSession(true);
            session.setAttribute("userId", saved.getId());
            session.setAttribute("role", "CUSTOMER");
            session.setMaxInactiveInterval(3600);
            saved.setPasswordHash(null);
            sendJson(res, HttpServletResponse.SC_CREATED, saved);
        } catch (Exception e) {
            sendError(res, 500, e.getMessage());
        }
    }

    private static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
