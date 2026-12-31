package com.internmatch.servlet;

import com.internmatch.dao.DashboardDAO;
import com.internmatch.dao.ResumeDAO;
import com.internmatch.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet({"/student/dashboard", "/coordinator/dashboard", "/admin/dashboard"})
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String folder = req.getServletPath().split("/")[1];   // student / coordinator / admin

        if ("student".equals(folder)) {                         // FR-RES-14
            User user = (User) req.getSession().getAttribute("user");
            try {
                req.setAttribute("resumeConfirmed", new ResumeDAO().hasConfirmedResume(user.getUserId()));
            } catch (SQLException e) {
                throw new ServletException(e);
            }
                } else {                                                // coordinator and admin: overview counts              // overview counts
            DashboardDAO d = new DashboardDAO();
            int students = d.totalStudents();
            int confirmed = d.confirmedResumes();
            req.setAttribute("totalStudents", students);
            req.setAttribute("confirmedResumes", confirmed);
            req.setAttribute("pendingResumes", d.pendingResumes());
            req.setAttribute("companyCount", d.companies());
            req.setAttribute("openVacancies", d.openVacancies());
            req.setAttribute("closedVacancies", d.closedVacancies());
            req.setAttribute("resumePercent", students > 0 && confirmed >= 0 ? Math.round(confirmed * 100f / students) : 0);
        }
        req.getRequestDispatcher("/WEB-INF/views/" + folder + "/dashboard.jsp").forward(req, resp);
    }
}