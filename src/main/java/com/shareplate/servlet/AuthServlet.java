package com.shareplate.servlet;

import com.shareplate.model.User;
import com.shareplate.service.AuthService;
import com.shareplate.service.DonorService;
import com.shareplate.service.NgoService;
import com.shareplate.service.VolunteerService;
import com.shareplate.service.ServiceException;
import com.shareplate.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {
    private AuthService authService;
    private DonorService donorService;
    private NgoService ngoService;
    private VolunteerService volunteerService;

    @Override
    public void init() throws ServletException {
        this.authService = new AuthService();
        this.donorService = new DonorService();
        this.ngoService = new NgoService();
        this.volunteerService = new VolunteerService();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        res.setContentType("application/json");

        try {
            if ("/login".equals(pathInfo)) {
                Map<String, Object> body = readJsonBody(req);
                String email = (String) body.get("email");
                String password = (String) body.get("password");

                User user = authService.login(email, password);

                HttpSession session = req.getSession(true);
                session.setAttribute("userId", user.getUserId());
                session.setAttribute("userRole", user.getRole());
                session.setAttribute("userName", user.getFullName());
                session.setAttribute("userEmail", user.getEmail());

                Map<String, Object> profile = authService.getCurrentUserWithProfile(user.getUserId());
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(profile));

            } else if ("/register".equals(pathInfo)) {
                Map<String, Object> body = readJsonBody(req);
                String fullName = (String) body.get("fullName");
                String email = (String) body.get("email");
                String password = (String) body.get("password");
                String phone = (String) body.get("phone");
                String role = (String) body.get("role");

                User user = authService.register(fullName, email, password, phone, role);

                // Create role-specific profile
                switch (user.getRole()) {
                    case "DONOR":
                        donorService.createDonor(user.getUserId(),
                            (String) body.getOrDefault("organizationName", ""),
                            (String) body.getOrDefault("donorType", "OTHER"),
                            (String) body.getOrDefault("address", ""),
                            (String) body.getOrDefault("city", ""));
                        break;
                    case "NGO":
                        ngoService.createNgo(user.getUserId(),
                            (String) body.getOrDefault("organizationName", ""),
                            (String) body.getOrDefault("registrationNumber", ""),
                            (String) body.getOrDefault("serviceArea", ""));
                        break;
                    case "VOLUNTEER":
                        volunteerService.createVolunteer(user.getUserId(),
                            (String) body.getOrDefault("serviceArea", ""));
                        break;
                }

                HttpSession session = req.getSession(true);
                session.setAttribute("userId", user.getUserId());
                session.setAttribute("userRole", user.getRole());
                session.setAttribute("userName", user.getFullName());
                session.setAttribute("userEmail", user.getEmail());

                Map<String, Object> profile = authService.getCurrentUserWithProfile(user.getUserId());
                res.setStatus(HttpServletResponse.SC_CREATED);
                res.getWriter().write(JsonUtil.getMapper().writeValueAsString(profile));

            } else if ("/logout".equals(pathInfo)) {
                HttpSession session = req.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                res.getWriter().write("{\"message\": \"Logged out successfully\"}");
            } else {
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                res.getWriter().write("{\"error\": \"Endpoint not found\"}");
            }
        } catch (ServiceException e) {
            res.setStatus(e.getStatusCode() > 0 ? e.getStatusCode() : HttpServletResponse.SC_BAD_REQUEST);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            res.getWriter().write("{\"error\": \"An internal error occurred\"}");
            e.printStackTrace();
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        res.setContentType("application/json");

        if ("/me".equals(pathInfo)) {
            HttpSession session = req.getSession(false);
            if (session != null && session.getAttribute("userId") != null) {
                Integer userId = (Integer) session.getAttribute("userId");
                try {
                    Map<String, Object> profile = authService.getCurrentUserWithProfile(userId);
                    res.getWriter().write(JsonUtil.getMapper().writeValueAsString(profile));
                } catch (Exception e) {
                    res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
                }
            } else {
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                res.getWriter().write("{\"error\": \"Not authenticated\"}");
            }
        } else {
            res.setStatus(HttpServletResponse.SC_NOT_FOUND);
            res.getWriter().write("{\"error\": \"Endpoint not found\"}");
        }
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
