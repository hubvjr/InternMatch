package com.internmatch.servlet;

import com.internmatch.dao.UserDAO;
import com.internmatch.util.OtpService;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(req, resp);
    }

       @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email") == null ? "" : req.getParameter("email").trim();
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            req.setAttribute("error", "Please enter a valid email address.");
            req.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(req, resp);
            return;
        }
        try {
            Integer userId = new UserDAO().findUserIdByEmail(email);
            if (userId == null) {
                req.setAttribute("error", "No active account is registered with this email address.");
                req.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(req, resp);
                return;
            }
            OtpService.createAndSend(userId, email, getServletContext());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        HttpSession session = req.getSession();
        session.setAttribute("resetEmail", email);
        session.setAttribute("otpSentAt", System.currentTimeMillis());
        session.removeAttribute("resetUserId");
        resp.sendRedirect(req.getContextPath() + "/verify-otp");
    }
}