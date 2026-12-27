package com.shareplate.servlet;

import com.shareplate.model.Volunteer;
import com.shareplate.service.VolunteerService;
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

@WebServlet("/api/volunteers/*")
public class VolunteerServlet extends HttpServlet {
    private VolunteerService volunteerService;

    @Override
    public void init() throws ServletException {
        this.volunteerService = new VolunteerService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        String pathInfo = req.getPathInfo();
        
        try {
            int id = extractId(pathInfo);
            if (id > 0) {
                Volunteer volunteer = volunteerService.getVolunteerById(id);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(volunteer));
            } else {
                List<Volunteer> volunteers = volunteerService.getAllVolunteers();
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(volunteers));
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
            Volunteer volunteer = volunteerService.createVolunteer(body);
            res.setStatus(HttpServletResponse.SC_CREATED);
            res.getWriter().write(JsonUtil.getMapper().writeValueAsString(volunteer));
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
            Volunteer volunteer = volunteerService.updateVolunteer(id, body);
            res.getWriter().write(JsonUtil.getMapper().writeValueAsString(volunteer));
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
            
            volunteerService.deleteVolunteer(id);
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
