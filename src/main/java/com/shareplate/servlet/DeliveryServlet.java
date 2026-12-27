package com.shareplate.servlet;

import com.shareplate.model.Delivery;
import com.shareplate.service.DeliveryService;
import com.shareplate.service.ServiceException;
import com.shareplate.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@WebServlet("/api/deliveries/*")
public class DeliveryServlet extends HttpServlet {
    private DeliveryService deliveryService;

    @Override
    public void init() throws ServletException {
        this.deliveryService = new DeliveryService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        String pathInfo = req.getPathInfo();

        try {
            int id = extractId(pathInfo);
            if (id > 0) {
                Delivery delivery = deliveryService.getDelivery(id);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(delivery));
            } else {
                String volunteerIdStr = req.getParameter("volunteer_id");
                String status = req.getParameter("status");

                List<Delivery> deliveries;
                if (volunteerIdStr != null) {
                    deliveries = deliveryService.getDeliveriesByVolunteer(Integer.parseInt(volunteerIdStr));
                } else if (status != null && !status.isEmpty()) {
                    deliveries = deliveryService.getDeliveriesByStatus(status);
                } else {
                    deliveries = deliveryService.getAllDeliveries();
                }
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(deliveries));
            }
        } catch (ServiceException e) {
            res.setStatus(e.getStatusCode());
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        try {
            Map<String, Object> body = readJsonBody(req);
            int requestId = ((Number) body.get("requestId")).intValue();
            int volunteerId = ((Number) body.get("volunteerId")).intValue();
            LocalDateTime scheduled = null;
            if (body.get("scheduledPickup") != null) {
                scheduled = LocalDateTime.parse(body.get("scheduledPickup").toString());
            }

            Delivery delivery = deliveryService.assignDelivery(requestId, volunteerId, scheduled);
            res.setStatus(HttpServletResponse.SC_CREATED);
            res.getWriter().write(JsonUtil.getMapper().writeValueAsString(delivery));
        } catch (ServiceException e) {
            res.setStatus(e.getStatusCode());
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        try {
            int id = extractId(req.getPathInfo());
            if (id <= 0) throw new IllegalArgumentException("Invalid ID");

            String action = extractAction(req.getPathInfo());
            Integer userId = (Integer) req.getSession().getAttribute("userId");

            if ("accept".equals(action)) {
                deliveryService.acceptDelivery(id, userId);
                res.getWriter().write("{\"message\": \"Delivery accepted\"}");
            } else if ("decline".equals(action)) {
                Map<String, Object> body = readJsonBody(req);
                String reason = body != null ? (String) body.get("reason") : null;
                deliveryService.declineDelivery(id, userId, reason);
                res.getWriter().write("{\"message\": \"Delivery declined\"}");
            } else if ("pickup".equals(action)) {
                deliveryService.pickupDelivery(id, userId);
                res.getWriter().write("{\"message\": \"Marked as picked up\"}");
            } else if ("complete".equals(action)) {
                deliveryService.completeDelivery(id, userId);
                res.getWriter().write("{\"message\": \"Delivery completed\"}");
            } else if ("fail".equals(action)) {
                Map<String, Object> body = readJsonBody(req);
                String failureReason = body != null ? (String) body.get("failureReason") : null;
                deliveryService.failDelivery(id, userId, failureReason);
                res.getWriter().write("{\"message\": \"Failure reported\"}");
            } else {
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                res.getWriter().write("{\"error\": \"Unknown action\"}");
            }
        } catch (ServiceException e) {
            res.setStatus(e.getStatusCode());
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        res.getWriter().write("{\"error\": \"Deliveries cannot be deleted. Use status updates instead.\"}");
    }

    private int extractId(String pathInfo) {
        if (pathInfo == null || pathInfo.equals("/")) return -1;
        String[] parts = pathInfo.split("/");
        if (parts.length >= 2) {
            try { return Integer.parseInt(parts[1]); }
            catch (NumberFormatException e) { return -1; }
        }
        return -1;
    }

    private String extractAction(String pathInfo) {
        if (pathInfo == null) return null;
        String[] parts = pathInfo.split("/");
        if (parts.length >= 3) return parts[2];
        return null;
    }

    private Map<String, Object> readJsonBody(HttpServletRequest req) {
        try {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = req.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            if (sb.length() == 0) return null;
            return JsonUtil.getMapper().readValue(sb.toString(), new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            return null;
        }
    }
}
