package com.internmatch.servlet;

import com.internmatch.dao.PasswordResetDAO;
import com.internmatch.dao.UserDAO;
import com.internmatch.util.OtpService;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/reset-password.jsp";

    private boolean verified(HttpSession s) {
        Long at = (Long) s.getAttribute("resetVerifiedAt");
        return s.getAttribute("resetUserId") != null && at != null
                && System.currentTimeMillis() - at < OtpService.EXPIRY_MINUTES * 60_000L;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!verified(req.getSession())) {
            resp.sendRedirect(req.getContextPath() + "/forgot-password");
            return;
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        if (!verified(session)) {
            resp.sendRedirect(req.getContextPath() + "/forgot-password");
            return;
        }
        String pw = req.getParameter("newPassword") == null ? "" : req.getParameter("newPassword");
        String confirm = req.getParameter("confirmPassword") == null ? "" : req.getParameter("confirmPassword");

        String error = null;
        if (pw.length() < 8 || !pw.matches(".*[A-Za-z].*") || !pw.matches(".*\\d.*")) {
            error = "Password must be at least 8 characters and contain both letters and numbers.";
        } else if (!pw.equals(confirm)) {
            error = "The passwords do not match.";
        }
        if (error != null) {
            req.setAttribute("error", error);
            req.getRequestDispatcher(VIEW).forward(req, resp);
            return;
        }

        int userId = (Integer) session.getAttribute("resetUserId");
        try {
            new UserDAO().updatePassword(userId, BCrypt.hashpw(pw, BCrypt.gensalt(12)));
            new PasswordResetDAO().invalidateAll(userId);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        session.removeAttribute("resetUserId");
        session.removeAttribute("resetId");
        session.removeAttribute("resetVerifiedAt");
        session.removeAttribute("resetEmail");
        session.removeAttribute("otpSentAt");
        resp.sendRedirect(req.getContextPath() + "/login?reset=1");
    }
}