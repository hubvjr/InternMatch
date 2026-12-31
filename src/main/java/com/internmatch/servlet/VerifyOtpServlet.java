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

@WebServlet("/verify-otp")
public class VerifyOtpServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/verify-otp.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getSession().getAttribute("resetEmail") == null) {
            resp.sendRedirect(req.getContextPath() + "/forgot-password");
            return;
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        String email = (String) session.getAttribute("resetEmail");
        if (email == null) {
            resp.sendRedirect(req.getContextPath() + "/forgot-password");
            return;
        }
        try {
            Integer userId = new UserDAO().findUserIdByEmail(email);

            if ("resend".equals(req.getParameter("action"))) {
                Long sentAt = (Long) session.getAttribute("otpSentAt");
                long waited = sentAt == null ? Long.MAX_VALUE : (System.currentTimeMillis() - sentAt) / 1000;
                if (waited < OtpService.RESEND_SECONDS) {
                    req.setAttribute("error", "Please wait " + (OtpService.RESEND_SECONDS - waited)
                            + " seconds before requesting a new code.");
                } else {
                    if (userId != null) OtpService.createAndSend(userId, email, getServletContext());
                    session.setAttribute("otpSentAt", System.currentTimeMillis());
                    req.setAttribute("success", "A new code has been sent if the email is registered.");
                }
                req.getRequestDispatcher(VIEW).forward(req, resp);
                return;
            }

            String otp = req.getParameter("otp") == null ? "" : req.getParameter("otp").trim();
            if (!otp.matches("\\d{6}")) {
                req.setAttribute("error", "Please enter the 6-digit code.");
                req.getRequestDispatcher(VIEW).forward(req, resp);
                return;
            }

            PasswordResetDAO dao = new PasswordResetDAO();
            PasswordResetDAO.ResetRecord rec = (userId == null) ? null : dao.findActive(userId);
            if (rec == null || rec.expired) {
                req.setAttribute("error", "This code is invalid or has expired. Please request a new code.");
            } else if (BCrypt.checkpw(otp, rec.otpHash)) {
                session.setAttribute("resetUserId", userId);
                session.setAttribute("resetId", rec.resetId);
                session.setAttribute("resetVerifiedAt", System.currentTimeMillis());
                resp.sendRedirect(req.getContextPath() + "/reset-password");
                return;
            } else {
                int attempts = dao.incrementAttempts(rec.resetId);
                int left = OtpService.MAX_ATTEMPTS - attempts;
                if (left <= 0) {
                    dao.markUsed(rec.resetId);
                    req.setAttribute("error", "Too many incorrect attempts. Please request a new code.");
                } else {
                    req.setAttribute("error", "Incorrect code. " + left + " attempt(s) remaining.");
                }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}