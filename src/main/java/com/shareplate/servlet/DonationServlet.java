package com.shareplate.servlet;

import com.shareplate.model.FoodDonation;
import com.shareplate.service.DonationService;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@WebServlet("/api/donations/*")
public class DonationServlet extends HttpServlet {
    private DonationService donationService;

    @Override
    public void init() throws ServletException {
        this.donationService = new DonationService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        String pathInfo = req.getPathInfo();

        try {
            int id = extractId(pathInfo);
            if (id > 0) {
                FoodDonation donation = donationService.getDonation(id);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(donation));
            } else {
                String status = req.getParameter("status");
                String category = req.getParameter("category");
                String search = req.getParameter("search");
                String donorIdStr = req.getParameter("donor_id");

                List<FoodDonation> donations;
                if (donorIdStr != null) {
                    donations = donationService.getDonationsByDonor(Integer.parseInt(donorIdStr));
                } else if (search != null || category != null || status != null) {
                    donations = donationService.searchDonations(search, category, status);
                } else {
                    donations = donationService.getAllDonations();
                }
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(donations));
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

            FoodDonation donation = new FoodDonation();
            donation.setDonorId(userId);
            donation.setFoodName((String) body.get("foodName"));
            donation.setCategory((String) body.get("category"));
            donation.setDescription((String) body.get("description"));
            donation.setQuantity(new BigDecimal(body.get("quantity").toString()));
            donation.setUnit((String) body.get("unit"));
            if (body.get("preparedAt") != null)
                donation.setPreparedAt(LocalDateTime.parse(body.get("preparedAt").toString()));
            if (body.get("safeUntil") != null)
                donation.setSafeUntil(LocalDateTime.parse(body.get("safeUntil").toString()));
            donation.setPickupAddress((String) body.get("pickupAddress"));
            donation.setStorageNotes((String) body.get("storageNotes"));

            FoodDonation saved = donationService.createDonation(donation);
            res.setStatus(HttpServletResponse.SC_CREATED);
            res.getWriter().write(JsonUtil.getMapper().writeValueAsString(saved));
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

            if ("withdraw".equals(action)) {
                donationService.withdrawDonation(id, userId);
                res.getWriter().write("{\"message\": \"Donation withdrawn successfully\"}");
            } else {
                Map<String, Object> body = readJsonBody(req);
                FoodDonation updated = new FoodDonation();
                if (body.containsKey("foodName")) updated.setFoodName((String) body.get("foodName"));
                if (body.containsKey("category")) updated.setCategory((String) body.get("category"));
                if (body.containsKey("description")) updated.setDescription((String) body.get("description"));
                if (body.containsKey("quantity")) updated.setQuantity(new BigDecimal(body.get("quantity").toString()));
                if (body.containsKey("unit")) updated.setUnit((String) body.get("unit"));
                if (body.containsKey("preparedAt")) updated.setPreparedAt(LocalDateTime.parse(body.get("preparedAt").toString()));
                if (body.containsKey("safeUntil")) updated.setSafeUntil(LocalDateTime.parse(body.get("safeUntil").toString()));
                if (body.containsKey("pickupAddress")) updated.setPickupAddress((String) body.get("pickupAddress"));
                if (body.containsKey("storageNotes")) updated.setStorageNotes((String) body.get("storageNotes"));

                FoodDonation result = donationService.updateDonation(id, userId, updated);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(result));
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
            donationService.deleteDonation(id, userId);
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
