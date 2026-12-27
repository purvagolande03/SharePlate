package com.shareplate.servlet;

import com.shareplate.service.ActivityLogService;
import com.shareplate.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/activity-logs")
public class ActivityLogServlet extends HttpServlet {
    private ActivityLogService activityLogService;

    @Override
    public void init() throws ServletException {
        this.activityLogService = new ActivityLogService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json");
        
        try {
            String role = (String) req.getSession().getAttribute("userRole");
            if (!"ADMIN".equals(role)) {
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                res.getWriter().write("{\"error\": \"Admin access required\"}");
                return;
            }

            Object logs = activityLogService.getAllLogs();
            res.getWriter().write(JsonUtil.getMapper().writeValueAsString(logs));
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
