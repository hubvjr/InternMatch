package com.internmatch.filter;

import com.internmatch.dao.ResumeDAO;
import com.internmatch.model.User;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * FR-RES-14: recommended vacancies, the AI mock interview and the application functions
 * (recording, status updates and placement document uploads) need a confirmed resume.
 * Other students are sent to My Resume with a message.
 */
@WebFilter(urlPatterns = {
        "/student/recommendations", "/student/recommendations/*",
        "/student/interview", "/student/interview/*",
        "/student/applications", "/student/applications/*"})
public class ConfirmedResumeFilter implements Filter {

    private final ResumeDAO resumeDAO = new ResumeDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("user");

        // Not logged in or not a student: AuthFilter handles login and roles.
        if (user == null || !"STUDENT".equals(user.getRole())) {
            chain.doFilter(request, response);
            return;
        }
        try {
            if (!resumeDAO.hasConfirmedResume(user.getUserId())) {
                session.setAttribute("flashError",
                        "Please upload and confirm your resume to use this feature.");
                resp.sendRedirect(req.getContextPath() + "/student/resume");
                return;
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        chain.doFilter(request, response);
    }
}
