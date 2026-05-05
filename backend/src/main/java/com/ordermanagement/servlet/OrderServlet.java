package com.ordermanagement.servlet;

import com.ordermanagement.model.Order;
import com.ordermanagement.model.OrderItem;
import com.ordermanagement.patterns.behavioral.chain.ValidationException;
import com.ordermanagement.patterns.structural.facade.OrderFacade;
import com.ordermanagement.repository.OrderRepository;
import com.ordermanagement.repository.PaymentRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class OrderServlet extends BaseServlet {

    private final OrderRepository orderRepository = new OrderRepository();
    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final OrderFacade facade = new OrderFacade(orderRepository, paymentRepository);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!requireAuth(req, res)) return;

        String pathInfo = req.getPathInfo();
        boolean admin = isAdmin(req);
        Long currentUserId = getCurrentUserId(req);

        if (pathInfo == null || pathInfo.equals("/")) {
            String status = req.getParameter("status");
            List<Order> orders;
            if (admin) {
                orders = status != null ? orderRepository.findByStatus(status) : orderRepository.findAll();
            } else {
                orders = orderRepository.findByUserId(currentUserId);
            }
            sendJson(res, orders);
            return;
        }

        String[] parts = pathInfo.split("/");

        // GET /api/orders/user/{userId}
        if (parts.length == 3 && "user".equals(parts[1])) {
            try {
                Long userId = Long.parseLong(parts[2]);
                if (!admin && !userId.equals(currentUserId)) {
                    sendError(res, 403, "Access denied");
                    return;
                }
                sendJson(res, orderRepository.findByUserId(userId));
            } catch (NumberFormatException e) {
                sendError(res, 400, "Invalid user id");
            }
            return;
        }

        // GET /api/orders/{id}/history
        if (parts.length == 3 && "history".equals(parts[2])) {
            try {
                Long orderId = Long.parseLong(parts[1]);
                if (!admin) {
                    orderRepository.findById(orderId).ifPresentOrElse(o -> {
                        if (!o.getUserId().equals(currentUserId)) {
                            try { sendError(res, 403, "Access denied"); } catch (IOException ex) { throw new RuntimeException(ex); }
                            return;
                        }
                        try { sendJson(res, orderRepository.findStatusHistory(orderId)); } catch (IOException ex) { throw new RuntimeException(ex); }
                    }, () -> { try { sendError(res, 404, "Order not found"); } catch (IOException ex) { throw new RuntimeException(ex); } });
                    return;
                }
                sendJson(res, orderRepository.findStatusHistory(orderId));
            } catch (NumberFormatException e) {
                sendError(res, 400, "Invalid id");
            }
            return;
        }

        // GET /api/orders/{id}
        Long id = getPathId(req);
        if (id == null) { sendError(res, 400, "Invalid id"); return; }
        orderRepository.findById(id)
                .ifPresentOrElse(
                        o -> {
                            try {
                                if (!admin && !o.getUserId().equals(currentUserId)) {
                                    sendError(res, 403, "Access denied");
                                    return;
                                }
                                sendJson(res, o);
                            } catch (IOException ex) { throw new RuntimeException(ex); }
                        },
                        () -> { try { sendError(res, 404, "Order not found"); } catch (IOException ex) { throw new RuntimeException(ex); } }
                );
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!requireAuth(req, res)) return;
        try {
            Map<String, Object> body = readJson(req, Map.class);

            Long userId;
            if (isAdmin(req)) {
                userId = Long.valueOf(body.get("userId").toString());
            } else {
                // customers can only create orders for themselves
                userId = getCurrentUserId(req);
            }
            String deliveryType  = (String) body.getOrDefault("deliveryType",  "STANDARD");
            String paymentType   = (String) body.getOrDefault("paymentType",   "CASH");
            String address       = (String) body.getOrDefault("deliveryAddress", "");
            boolean insurance    = Boolean.parseBoolean(body.getOrDefault("hasInsurance",  false).toString());
            boolean giftWrap     = Boolean.parseBoolean(body.getOrDefault("hasGiftWrap",   false).toString());
            String notes         = (String) body.getOrDefault("notes", "");

            List<Map<String, Object>> rawItems = (List<Map<String, Object>>) body.get("items");
            if (rawItems == null || rawItems.isEmpty()) {
                sendError(res, 400, "Order must contain at least one item");
                return;
            }
            List<OrderItem> items = rawItems.stream().map(i -> {
                OrderItem item = new OrderItem();
                item.setProductId(Long.valueOf(i.get("productId").toString()));
                item.setQuantity(Integer.parseInt(i.get("quantity").toString()));
                Object up = i.get("unitPrice");
                item.setUnitPrice(up != null ? Double.parseDouble(up.toString()) : 0.0);
                return item;
            }).toList();

            Order order = facade.createOrder(userId, items, deliveryType, paymentType,
                    address, insurance, giftWrap, notes);
            sendJson(res, HttpServletResponse.SC_CREATED, order);
        } catch (ValidationException e) {
            sendError(res, 422, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            sendError(res, 500, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!requireAdmin(req, res)) return;
        String pathInfo = req.getPathInfo();
        if (pathInfo == null) { sendError(res, 400, "Path required"); return; }
        String[] parts = pathInfo.split("/");

        // PUT /api/orders/{id}/status
        if (parts.length == 3 && "status".equals(parts[2])) {
            try {
                Long id = Long.parseLong(parts[1]);
                Map<String, String> body = readJson(req, Map.class);
                String action = body.get("action");
                facade.advanceStatus(id, action);
                orderRepository.findById(id).ifPresentOrElse(
                        o -> { try { sendJson(res, o); } catch (IOException ex) { throw new RuntimeException(ex); } },
                        () -> { try { sendError(res, 404, "Order not found"); } catch (IOException ex) { throw new RuntimeException(ex); } }
                );
            } catch (IllegalStateException e) {
                sendError(res, 409, e.getMessage());
            } catch (Exception e) {
                sendError(res, 500, e.getMessage());
            }
            return;
        }
        sendError(res, 404, "Endpoint not found");
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!requireAdmin(req, res)) return;
        Long id = getPathId(req);
        if (id == null) { sendError(res, 400, "Invalid id"); return; }
        try {
            facade.cancelOrder(id);
            res.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (Exception e) {
            sendError(res, 500, e.getMessage());
        }
    }
}
