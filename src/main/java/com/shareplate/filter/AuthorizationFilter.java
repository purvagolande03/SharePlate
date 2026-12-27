package com.shareplate.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter("/api/*")
public class AuthorizationFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        HttpSession session = request.getSession(false);
        String role = (session != null) ? (String) session.getAttribute("userRole") : null;

        // Admin operations
        if (path.matches("/api/ngos/\\d+/approval")) {
            if (!"ADMIN".equals(role)) {
                sendForbidden(response);
                return;
            }
        }
        
        // Donor creating donations
        if (path.equals("/api/donations") || path.equals("/api/donations/")) {
            if ("POST".equalsIgnoreCase(request.getMethod()) && !"DONOR".equals(role)) {
                sendForbidden(response);
                return;
            }
        }
        
        // NGO creating requests
        if (path.equals("/api/requests") || path.equals("/api/requests/")) {
            if ("POST".equalsIgnoreCase(request.getMethod()) && !"NGO".equals(role)) {
                sendForbidden(response);
                return;
            }
        }
        
        // Volunteer updates
        if (path.matches("/api/deliveries/\\d+/(accept|decline|pickup|complete|fail)")) {
            if (!"VOLUNTEER".equals(role)) {
                sendForbidden(response);
                return;
            }
        }
        
        chain.doFilter(req, res);
    }
    
    private void sendForbidden(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\": \"Forbidden. Insufficient permissions.\"}");
    }
}
