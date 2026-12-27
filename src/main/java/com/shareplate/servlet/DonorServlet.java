package com.shareplate.servlet;

import com.shareplate.model.Donor;
import com.shareplate.service.DonorService;
import com.shareplate.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/donors/*")
public class DonorServlet extends HttpServlet {
    private DonorService donorService;

    @Override
    public void init() throws ServletException {
        this.donorService = new DonorService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        String pathInfo = req.getPathInfo();
        
        try {
            int id = extractId(pathInfo);
            if (id > 0) {
                Donor donor = donorService.getDonorById(id);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(donor));
            } else {
                List<Donor> donors = donorService.getAllDonors();
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(donors));
            }
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        try {
            Map<String, Object> body = readJsonBody(req);
            Donor donor = donorService.createDonor(body);
            res.setStatus(HttpServletResponse.SC_CREATED);
            res.getWriter().write(JsonUtil.getMapper().writeValueAsString(donor));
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
            
            Map<String, Object> body = readJsonBody(req);
            Donor donor = donorService.updateDonor(id, body);
            res.getWriter().write(JsonUtil.getMapper().writeValueAsString(donor));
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
            
            donorService.deleteDonor(id);
            res.getWriter().write("{\"message\": \"Deleted successfully\"}");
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

    private Map<String, Object> readJsonBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return JsonUtil.getMapper().readValue(sb.toString(), new TypeReference<Map<String, Object>>() {});
    }
}
