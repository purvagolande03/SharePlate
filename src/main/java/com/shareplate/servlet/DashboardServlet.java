package com.shareplate.servlet;

import com.shareplate.service.DashboardService;
import com.shareplate.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/dashboard/*")
public class DashboardServlet extends HttpServlet {
    private DashboardService dashboardService;

    @Override
    public void init() throws ServletException {
        this.dashboardService = new DashboardService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        String pathInfo = req.getPathInfo();
        
        try {
            if ("/stats".equals(pathInfo)) {
                Object stats = dashboardService.getStats();
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(stats));
            } else if ("/recent-activity".equals(pathInfo)) {
                Object recentActivity = dashboardService.getRecentActivity(20);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(recentActivity));
            } else {
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                res.getWriter().write("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
