package com.internmatch.servlet;

import com.internmatch.dao.CompanyDAO;
import com.internmatch.dao.VacancyDAO;
import com.internmatch.model.Vacancy;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * UC-03 Sub-flow A (FR-COORD-05 to FR-COORD-08): the coordinator manages internship vacancies.
 *   GET  /coordinator/vacancies                      list with search and filters
 *   GET  /coordinator/vacancies?action=new           empty form
 *   GET  /coordinator/vacancies?action=edit&id=N
 *   POST action=save (add or update) | action=delete
 */
@WebServlet("/coordinator/vacancies")
public class VacancyServlet extends HttpServlet {

    private static final String LIST = "/WEB-INF/views/coordinator/vacancies.jsp";
    private static final String FORM = "/WEB-INF/views/coordinator/vacancy-form.jsp";
    private final VacancyDAO dao = new VacancyDAO();
    private final CompanyDAO companyDao = new CompanyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if ("new".equals(action) || "edit".equals(action)) {
                Vacancy v;
                if ("edit".equals(action)) {
                    v = dao.findById(parseId(req.getParameter("id")));
                    if (v == null) {
                        req.getSession().setAttribute("flashError", "That vacancy no longer exists.");
                        resp.sendRedirect(req.getContextPath() + "/coordinator/vacancies");
                        return;
                    }
                } else {
                    v = new Vacancy();
                    v.setStatus("OPEN");
                    v.setCompanyId(parseId(req.getParameter("companyId")));   // pre-select when coming from a company
                }
                showForm(req, resp, v);
                return;
            }
            moveFlash(req);
            String q = req.getParameter("q");
            int companyId = parseId(req.getParameter("companyId"));
            String status = req.getParameter("status");
            req.setAttribute("q", q == null ? "" : q.trim());
            req.setAttribute("companyId", companyId);
            req.setAttribute("status", status == null ? "" : status);
            req.setAttribute("companies", companyDao.findAll(null));
            req.setAttribute("vacancies", dao.findAll(q, companyId, status));
            req.getRequestDispatcher(LIST).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        try {
            if ("delete".equals(req.getParameter("action"))) {                // FR-COORD-08, A2a
                if (dao.delete(parseId(req.getParameter("id")))) {
                    session.setAttribute("flash", "The vacancy has been deleted.");
                } else {
                    session.setAttribute("flashError", "Students have already recorded applications for this vacancy, "
                        + "so it cannot be deleted. Set its status to Closed instead.");
                }
                resp.sendRedirect(req.getContextPath() + "/coordinator/vacancies");
                return;
            }

            Vacancy v = fromForm(req);
            String error = validate(v, req.getParameter("deadline"));
            if (error == null && companyDao.findById(v.getCompanyId()) == null) error = "Please choose a company.";
            if (error != null) {                                               // A3a
                req.setAttribute("error", error);
                showForm(req, resp, v);
                return;
            }
            if (v.getVacancyId() > 0) {
                dao.update(v);
                session.setAttribute("flash", "\"" + v.getJobTitle() + "\" has been updated.");
            } else {
                dao.create(v);
                session.setAttribute("flash", "\"" + v.getJobTitle() + "\" has been added.");
            }
            resp.sendRedirect(req.getContextPath() + "/coordinator/vacancies");
        } catch (SQLException e) {                                             // A4a
            getServletContext().log("Vacancy save failed", e);
            req.setAttribute("error", "The vacancy could not be saved. Please try again.");
            try { showForm(req, resp, fromForm(req)); } catch (SQLException ex) { throw new ServletException(ex); }
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, Vacancy v)
            throws SQLException, ServletException, IOException {
        req.setAttribute("vacancy", v);
        req.setAttribute("companies", companyDao.findAll(null));
        req.getRequestDispatcher(FORM).forward(req, resp);
    }

    private Vacancy fromForm(HttpServletRequest req) {
        Vacancy v = new Vacancy();
        v.setVacancyId(parseId(req.getParameter("vacancyId")));
        v.setCompanyId(parseId(req.getParameter("companyId")));
        v.setJobTitle(clean(req.getParameter("jobTitle")));
        v.setJobDescription(clean(req.getParameter("jobDescription")));
        v.setRequiredSkills(clean(req.getParameter("requiredSkills")));
        v.setQualifications(clean(req.getParameter("qualifications")));
        v.setLocation(clean(req.getParameter("location")));
        v.setDuration(clean(req.getParameter("duration")));
        v.setAllowance(clean(req.getParameter("allowance")));
        String link = clean(req.getParameter("applicationLink"));
        if (link != null && !link.matches("(?i)^https?://.*")) link = "https://" + link;
        v.setApplicationLink(link);
        try {
            String d = clean(req.getParameter("deadline"));
            v.setDeadline(d == null ? null : Date.valueOf(LocalDate.parse(d)));
        } catch (Exception e) {
            v.setDeadline(null);
        }
        String st = req.getParameter("status");
        v.setStatus("CLOSED".equals(st) ? "CLOSED" : "OPEN");
        return v;
    }

    private String validate(Vacancy v, String rawDeadline) {
        if (v.getCompanyId() <= 0) return "Please choose a company.";
        if (v.getJobTitle() == null) return "Please enter the job title.";
        if (v.getJobTitle().length() > 150) return "The job title must be 150 characters or fewer.";
        if (v.getJobDescription() == null) return "Please enter the job description.";
        if (v.getApplicationLink() == null) return "Please enter the external application link.";
        if (v.getApplicationLink().length() > 500 || !v.getApplicationLink().matches("(?i)^https?://[^\\s.]+\\.[^\\s]+$")) {
            return "Please enter a valid application link, for example https://careers.company.com/apply.";
        }
        if (v.getLocation() != null && v.getLocation().length() > 100) return "The location must be 100 characters or fewer.";
        if (v.getDuration() != null && v.getDuration().length() > 50) return "The duration must be 50 characters or fewer.";
        if (v.getAllowance() != null && v.getAllowance().length() > 50) return "The allowance must be 50 characters or fewer.";
        if (clean(rawDeadline) != null && v.getDeadline() == null) return "Please enter a valid deadline date.";
        if (v.getVacancyId() == 0 && v.getDeadline() != null && v.getDeadline().toLocalDate().isBefore(LocalDate.now())) {
            return "The deadline for a new vacancy cannot be in the past.";
        }
        return null;
    }

    private void moveFlash(HttpServletRequest req) {
        HttpSession s = req.getSession();
        for (String[] k : new String[][]{{"flash", "success"}, {"flashError", "error"}}) {
            Object val = s.getAttribute(k[0]);
            if (val != null) { req.setAttribute(k[1], val); s.removeAttribute(k[0]); }
        }
    }

    private static String clean(String s) {
        if (s == null) return null;
        s = s.trim();
        return s.isEmpty() ? null : s;
    }

    private static int parseId(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }
}
