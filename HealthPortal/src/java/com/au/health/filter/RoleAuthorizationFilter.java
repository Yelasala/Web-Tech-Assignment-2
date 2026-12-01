package com.au.health.filter;

import com.au.health.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(filterName = "RoleAuthorizationFilter", urlPatterns = {"/staff_portal.jsp", "/patient_dashboard.jsp"})
public class RoleAuthorizationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("authenticatedUser") : null;
        if (user == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String path = req.getServletPath();
        String role = user.getRole();

        if ("/staff_portal.jsp".equals(path) && !"STAFF".equals(role)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Access Denied: You are not authorized to view the Staff Portal.");
            return;
        }

        if ("/patient_dashboard.jsp".equals(path) && !"PATIENT".equals(role)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Access Denied: You are not authorized to view the Patient Dashboard.");
            return;
        }

        res.sendRedirect(req.getContextPath() + "/AppointmentServlet");
    }
}