package com.internmatch.servlet;

import com.internmatch.dao.CompanyDAO;
import com.internmatch.model.Company;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/**
 * UC-03 Sub-flow A (FR-COORD-01 to FR-COORD-04): the coordinator manages company information.
 *   GET  /coordinator/companies              list (with search)
 *   GET  /coordinator/companies?action=new   empty form
 *   GET  /coordinator/companies?action=edit&id=N
 *   POST action=save (add or update) | action=delete
 */
@WebServlet("/coordinator/companies")
public class CompanyServlet extends HttpServlet {

    private static final String LIST = "/WEB-INF/views/coordinator/companies.jsp";
    private static final String FORM = "/WEB-INF/views/coordinator/company-form.jsp";
    private final CompanyDAO dao = new CompanyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if ("new".equals(action)) {
                req.setAttribute("company", new Company());
                req.getRequestDispatcher(FORM).forward(req, resp);
                return;
            }
            if ("edit".equals(action)) {
                Company c = dao.findById(parseId(req.getParameter("id")));
                if (c == null) {
                    req.getSession().setAttribute("flashError", "That company no longer exists.");
                    resp.sendRedirect(req.getContextPath() + "/coordinator/companies");
                    return;
                }
                req.setAttribute("company", c);
                req.getRequestDispatcher(FORM).forward(req, resp);
                return;
            }
            moveFlash(req);
            String q = req.getParameter("q");
            req.setAttribute("q", q == null ? "" : q.trim());
            req.setAttribute("companies", dao.findAll(q));
            req.getRequestDispatcher(LIST).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String action = req.getParameter("action");
        try {
            if ("delete".equals(action)) {                                   // FR-COORD-04, A2a, A2b
                int id = parseId(req.getParameter("id"));
                if (dao.delete(id)) {
                    session.setAttribute("flash", "The company has been deleted.");
                } else {
                    session.setAttribute("flashError",
                        "This company still has internship vacancies. Delete its vacancies first, then delete the company.");
                }
                resp.sendRedirect(req.getContextPath() + "/coordinator/companies");
                return;
            }

            // save: add (FR-COORD-01) or update (FR-COORD-03)
            Company c = fromForm(req);
            String error = validate(c);
            if (error == null && dao.nameExists(c.getCompanyName(), c.getCompanyId())) {
                error = "A company with this name already exists.";
            }
            if (error != null) {                                              // A3a
                req.setAttribute("error", error);
                req.setAttribute("company", c);
                req.getRequestDispatcher(FORM).forward(req, resp);
                return;
            }
            if (c.getCompanyId() > 0) {
                dao.update(c);
                session.setAttribute("flash", "\"" + c.getCompanyName() + "\" has been updated.");
            } else {
                dao.create(c);
                session.setAttribute("flash", "\"" + c.getCompanyName() + "\" has been added.");
            }
            resp.sendRedirect(req.getContextPath() + "/coordinator/companies");
        } catch (SQLException e) {                                            // A4a
            getServletContext().log("Company save failed", e);
            req.setAttribute("error", "The company could not be saved. Please try again.");
            req.setAttribute("company", fromForm(req));
            req.getRequestDispatcher(FORM).forward(req, resp);
        }
    }

    private Company fromForm(HttpServletRequest req) {
        Company c = new Company();
        c.setCompanyId(parseId(req.getParameter("companyId")));
        c.setCompanyName(clean(req.getParameter("companyName")));
        c.setIndustry(clean(req.getParameter("industry")));
        c.setAddress(clean(req.getParameter("address")));
        c.setContactNumber(clean(req.getParameter("contactNumber")));
        c.setEmail(clean(req.getParameter("email")));
        String web = clean(req.getParameter("website"));
        if (web != null && !web.matches("(?i)^https?://.*")) web = "https://" + web;   // allow "www.company.com"
        c.setWebsite(web);
        return c;
    }

    private String validate(Company c) {
        if (c.getCompanyName() == null) return "Please enter the company name.";
        if (c.getCompanyName().length() > 150) return "The company name must be 150 characters or fewer.";
        if (c.getIndustry() != null && c.getIndustry().length() > 100) return "The industry must be 100 characters or fewer.";
        if (c.getAddress() != null && c.getAddress().length() > 255) return "The address must be 255 characters or fewer.";
        if (c.getContactNumber() != null && !c.getContactNumber().matches("^\\+?[0-9][0-9 \\-]{6,18}$")) {
            return "Please enter a valid contact number, for example 03-1234 5678 or +60123456789.";
        }
        if (c.getEmail() != null && (c.getEmail().length() > 100 || !c.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) {
            return "Please enter a valid email address.";
        }
        if (c.getWebsite() != null && (c.getWebsite().length() > 255 || !c.getWebsite().matches("(?i)^https?://[^\\s.]+\\.[^\\s]+$"))) {
            return "Please enter a valid website, for example https://www.company.com.";
        }
        return null;
    }

    private void moveFlash(HttpServletRequest req) {
        HttpSession s = req.getSession();
        for (String[] k : new String[][]{{"flash", "success"}, {"flashError", "error"}}) {
            Object v = s.getAttribute(k[0]);
            if (v != null) { req.setAttribute(k[1], v); s.removeAttribute(k[0]); }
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
