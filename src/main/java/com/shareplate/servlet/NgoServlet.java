package com.shareplate.servlet;

import com.shareplate.model.Ngo;
import com.shareplate.service.NgoService;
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

@WebServlet("/api/ngos/*")
public class NgoServlet extends HttpServlet {
    private NgoService ngoService;

    @Override
    public void init() throws ServletException {
        this.ngoService = new NgoService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        String pathInfo = req.getPathInfo();
        String status = req.getParameter("status");
        
        try {
            int id = extractId(pathInfo);
            if (id > 0) {
                Ngo ngo = ngoService.getNgoById(id);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(ngo));
            } else {
                List<Ngo> ngos = ngoService.getAllNgos(status);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(ngos));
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
            Ngo ngo = ngoService.createNgo(body);
            res.setStatus(HttpServletResponse.SC_CREATED);
            res.getWriter().write(JsonUtil.getMapper().writeValueAsString(ngo));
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
            Map<String, Object> body = readJsonBody(req);

            if ("approval".equals(action)) {
                String status = (String) body.get("status");
                Ngo ngo = ngoService.approveRejectNgo(id, status);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(ngo));
            } else {
                Ngo ngo = ngoService.updateNgo(id, body);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(ngo));
            }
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
            
            ngoService.deleteNgo(id);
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
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return JsonUtil.getMapper().readValue(sb.toString(), new TypeReference<Map<String, Object>>() {});
    }
}
