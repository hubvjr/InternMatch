package com.internmatch.servlet;

import com.internmatch.dao.ActivityLogDAO;
import com.internmatch.dao.UserDAO;
import com.internmatch.model.User;
import com.internmatch.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final ActivityLogDAO logDAO = new ActivityLogDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("user") != null) {     // already logged in
            User u = (User) s.getAttribute("user");
            resp.sendRedirect(req.getContextPath() + dashboardFor(u.getRole()));
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String password = req.getParameter("password");

        // FR-AUTH-01: both fields required
        if (username.isEmpty() || password == null || password.isEmpty()) {
            fail(req, resp, username, "Please enter both username and password.");
            return;
        }

        try {
            User user = userDAO.findByUsername(username);

            // FR-AUTH-02: same message for unknown user or wrong password
            if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
                fail(req, resp, username, "Invalid username or password.");
                return;
            }
            // FR-ADMIN-02: deactivated accounts cannot log in
            if (!user.isActive()) {
                fail(req, resp, username, "Your account has been deactivated. Please contact the Admin (PPPA).");
                return;
            }

            // New session (prevents session fixation)
            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();
            HttpSession session = req.getSession(true);
            session.setMaxInactiveInterval(30 * 60);            // 30 minutes
            user.setPasswordHash(null);                          // never keep the hash in the session
            session.setAttribute("user", user);

            logDAO.log(user.getUserId(), "LOGIN", user.getUsername() + " logged in");
            resp.sendRedirect(req.getContextPath() + dashboardFor(user.getRole()));

        } catch (Exception e) {
            log("Login error", e);
            fail(req, resp, username, "A system error occurred. Please try again later.");
        }
    }

    public static String dashboardFor(String role) {
        switch (role) {
            case "ADMIN":       return "/admin/dashboard";
            case "COORDINATOR": return "/coordinator/dashboard";
            default:            return "/student/dashboard";
        }
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp, String username, String msg)
            throws ServletException, IOException {
        req.setAttribute("error", msg);
        req.setAttribute("username", username);
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    private String trim(String s) { return s == null ? "" : s.trim(); }
}