package com.internmatch.servlet;

import com.internmatch.dao.ActivityLogDAO;
import com.internmatch.model.User;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            User u = (User) session.getAttribute("user");
            if (u != null) new ActivityLogDAO().log(u.getUserId(), "LOGOUT", u.getUsername() + " logged out");
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login?logout=1");
    }
}