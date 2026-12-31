package com.internmatch.servlet;

import com.internmatch.dao.ResumeDAO;
import com.internmatch.dao.VacancyDAO;
import com.internmatch.model.User;
import com.internmatch.model.Vacancy;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.TreeSet;

/**
 * UC-03 Sub-flow B: all students (with or without a resume) browse, search and filter open vacancies,
 * and view a vacancy's details with its external application link.
 *   /student/vacancies              list with keyword and location filters  (FR-MATCH-07)
 *   /student/vacancies/view?id=N    vacancy details                        (FR-APP-01)
 */
@WebServlet({"/student/vacancies", "/student/vacancies/view"})
public class StudentVacancyServlet extends HttpServlet {

    private final VacancyDAO vacancyDao = new VacancyDAO();
    private final ResumeDAO resumeDao = new ResumeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        try {
            req.setAttribute("resumeConfirmed", resumeDao.hasConfirmedResume(user.getUserId()));

            if (req.getServletPath().endsWith("/view")) {
                Vacancy v = vacancyDao.findById(parseId(req.getParameter("id")));
                if (v == null || !v.isAcceptingApplications()) {
                    req.getSession().setAttribute("flashError", "This vacancy is no longer open for applications.");
                    resp.sendRedirect(req.getContextPath() + "/student/vacancies");
                    return;
                }
                req.setAttribute("vacancy", v);
                req.getRequestDispatcher("/WEB-INF/views/student/vacancy-view.jsp").forward(req, resp);
                return;
            }

            Object flashError = req.getSession().getAttribute("flashError");
            if (flashError != null) { req.setAttribute("error", flashError); req.getSession().removeAttribute("flashError"); }

            String q = req.getParameter("q");
            String location = req.getParameter("location");
            List<Vacancy> all = vacancyDao.findOpen("", "");

            // Locations for the filter, taken from the open vacancies
            TreeSet<String> locations = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            for (Vacancy v : all) if (v.getLocation() != null && !v.getLocation().trim().isEmpty()) locations.add(v.getLocation().trim());

            boolean filtered = (q != null && !q.trim().isEmpty()) || (location != null && !location.trim().isEmpty());
            req.setAttribute("q", q == null ? "" : q.trim());
            req.setAttribute("location", location == null ? "" : location.trim());
            req.setAttribute("locations", locations);
            req.setAttribute("totalOpen", all.size());
            req.setAttribute("filtered", filtered);
            req.setAttribute("vacancies", filtered ? vacancyDao.findOpen(q, location) : all);
            req.getRequestDispatcher("/WEB-INF/views/student/vacancies.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private static int parseId(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }
}