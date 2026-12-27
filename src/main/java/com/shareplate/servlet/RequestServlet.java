package com.shareplate.servlet;

import com.shareplate.model.FoodRequest;
import com.shareplate.service.RequestService;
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
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@WebServlet("/api/requests/*")
public class RequestServlet extends HttpServlet {
    private RequestService requestService;

    @Override
    public void init() throws ServletException {
        this.requestService = new RequestService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        String pathInfo = req.getPathInfo();

        try {
            int id = extractId(pathInfo);
            if (id > 0) {
                FoodRequest requestObj = requestService.getRequest(id);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(requestObj));
            } else {
                String ngoIdStr = req.getParameter("ngo_id");
                String donationIdStr = req.getParameter("donation_id");
                String status = req.getParameter("status");

                List<FoodRequest> requests;
                if (ngoIdStr != null) {
                    requests = requestService.getRequestsByNgo(Integer.parseInt(ngoIdStr));
                } else if (donationIdStr != null) {
                    requests = requestService.getRequestsByDonation(Integer.parseInt(donationIdStr));
                } else {
                    requests = requestService.getAllRequests();
                }

                // Filter by status client-side if provided along with other params
                if (status != null && !status.isEmpty()) {
                    requests = requests.stream()
                        .filter(r -> status.equals(r.getStatus()))
                        .collect(java.util.stream.Collectors.toList());
                }

                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(requests));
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
            Integer userId = (Integer) req.getSession().getAttribute("userId");
            Map<String, Object> body = readJsonBody(req);

            int donationId = ((Number) body.get("donationId")).intValue();
            BigDecimal quantity = new BigDecimal(body.get("requestedQuantity").toString());

            FoodRequest result = requestService.createRequest(donationId, userId, quantity);
            res.setStatus(HttpServletResponse.SC_CREATED);
            res.getWriter().write(JsonUtil.getMapper().writeValueAsString(result));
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

            if ("approve".equals(action)) {
                requestService.approveRequest(id);
                res.getWriter().write("{\"message\": \"Request approved\"}");
            } else if ("reject".equals(action)) {
                requestService.rejectRequest(id);
                res.getWriter().write("{\"message\": \"Request rejected\"}");
            } else if ("cancel".equals(action)) {
                requestService.cancelRequest(id, userId);
                res.getWriter().write("{\"message\": \"Request cancelled\"}");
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
        try {
            int id = extractId(req.getPathInfo());
            if (id <= 0) throw new IllegalArgumentException("Invalid ID");
            Integer userId = (Integer) req.getSession().getAttribute("userId");

            requestService.deleteRequest(id, userId);
            res.getWriter().write("{\"message\": \"Deleted successfully\"}");
        } catch (ServiceException e) {
            res.setStatus(e.getStatusCode());
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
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

    private Map<String, Object> readJsonBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        return JsonUtil.getMapper().readValue(sb.toString(), new TypeReference<Map<String, Object>>() {});
    }
}
