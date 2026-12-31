package com.internmatch.filter;

import com.internmatch.model.User;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("user");

        if (user == null) {                                   // not logged in
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!isAllowed(path, user.getRole())) {               // wrong role
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "You do not have permission to access this page.");
            return;
        }

        // Stop the browser caching protected pages (Back button after logout - FR-AUTH-04)
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        chain.doFilter(request, response);
    }

       private boolean isPublic(String path) {
        return path.equals("/") || path.equals("/index.jsp")
            || path.equals("/login") || path.equals("/register")
            || path.equals("/forgot-password")               // FR-AUTH-06
            || path.equals("/verify-otp")                    // FR-AUTH-07
            || path.equals("/reset-password")                // FR-AUTH-08
            || path.startsWith("/css/") || path.startsWith("/images/");
    }

    private boolean isAllowed(String path, String role) {
        if (path.startsWith("/student/"))     return "STUDENT".equals(role);
        if (path.startsWith("/coordinator/")) return "COORDINATOR".equals(role);
        if (path.startsWith("/admin/"))       return "ADMIN".equals(role);
        return true;   // e.g. /logout
    }
}