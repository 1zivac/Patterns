package com.ordermanagement.servlet;

import com.ordermanagement.model.Payment;
import com.ordermanagement.patterns.creational.factory.PaymentProcessor;
import com.ordermanagement.patterns.creational.factory.PaymentProcessorFactory;
import com.ordermanagement.repository.OrderRepository;
import com.ordermanagement.repository.PaymentRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

public class PaymentServlet extends BaseServlet {

    private final PaymentRepository repository = new PaymentRepository();
    private final OrderRepository orderRepository = new OrderRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null) { sendError(res, 400, "Path required"); return; }

        String[] parts = pathInfo.split("/");
        // GET /api/payments/order/{orderId}
        if (parts.length == 3 && "order".equals(parts[1])) {
            try {
                Long orderId = Long.parseLong(parts[2]);
                sendJson(res, repository.findByOrderId(orderId));
            } catch (NumberFormatException e) {
                sendError(res, 400, "Invalid order id");
            }
            return;
        }
        sendError(res, 404, "Endpoint not found");
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!requireAuth(req, res)) return;
        try {
            Map<String, Object> body = readJson(req, Map.class);

            Long orderId      = Long.valueOf(body.get("orderId").toString());
            String type       = body.getOrDefault("paymentType", "CASH").toString();
            double amount     = Double.parseDouble(body.get("amount").toString());

            // Customers can only pay their own orders
            if (!isAdmin(req)) {
                Long currentUserId = getCurrentUserId(req);
                boolean owns = orderRepository.findById(orderId)
                        .map(o -> o.getUserId().equals(currentUserId))
                        .orElse(false);
                if (!owns) { sendError(res, 403, "Access denied"); return; }
            }

            // PATTERN 2: Factory Method — creates the right processor
            PaymentProcessor processor = PaymentProcessorFactory.create(type);
            boolean success = processor.processPayment(amount, String.valueOf(orderId));

            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setPaymentType(type);
            payment.setAmount(amount);
            payment.setStatus(success ? "COMPLETED" : "FAILED");
            payment.setTransactionId("TXN-" + orderId + "-" + System.currentTimeMillis());

            Payment saved = repository.save(payment);
            sendJson(res, HttpServletResponse.SC_CREATED, saved);
        } catch (Exception e) {
            sendError(res, 500, e.getMessage());
        }
    }
}
