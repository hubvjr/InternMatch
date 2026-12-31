package com.internmatch.servlet;

import com.internmatch.dao.BuiltResumeDAO;
import com.internmatch.model.BuiltResume;
import com.internmatch.model.User;
import com.internmatch.util.PhotoUtil;
import com.internmatch.util.ResumeRenderer;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;

@WebServlet("/student/resume-builder")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class ResumeBuilderServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/student/resume-builder.jsp";
    private static final long MAX_PHOTO_BYTES = 2L * 1024 * 1024;   // 2 MB
    private final BuiltResumeDAO dao = new BuiltResumeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        try {
            BuiltResume r = dao.findByStudentId(user.getUserId());
            boolean exists = (r != null);
            if (!exists) {                       // new resume: pre-fill name and email from the account
                r = new BuiltResume();
                r.setFullName(user.getFullName());
                r.setEmail(user.getEmail());
            }
            show(req, resp, r, exists);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        int studentId = user.getUserId();
        String action = req.getParameter("action");
        try {
            if ("delete".equals(action)) {                                   // FR-RES-04
                dao.delete(studentId);
                session.setAttribute("flash", "Your created resume has been deleted.");

            } else if ("template".equals(action)) {                          // FR-RES-02
                String t = req.getParameter("template");
                if (ResumeRenderer.isValidTemplate(t) && dao.findByStudentId(studentId) != null) {
                    dao.updateTemplate(studentId, t);
                }

            } else {                                                          // save: FR-RES-01, FR-RES-03
                BuiltResume existing = dao.findByStudentId(studentId);
                BuiltResume r = fromForm(req, studentId);
                if (existing != null) r.setPhoto(existing.getPhoto());       // keep the photo in the preview on errors

                String error = validate(r);
                byte[] newPhoto = null;
                if (error == null) {
                    try {
                        newPhoto = readPhoto(req);
                    } catch (IOException ex) {
                        error = ex.getMessage();
                    }
                }
                if (error != null) {
                    req.setAttribute("error", error);
                    show(req, resp, r, existing != null);
                    return;
                }

                dao.save(r);
                if (newPhoto != null) {
                    dao.updatePhoto(studentId, newPhoto);
                } else if ("on".equals(req.getParameter("removePhoto"))) {
                    dao.updatePhoto(studentId, null);
                }
                session.setAttribute("flash", "Your resume has been saved.");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        } catch (IllegalStateException e) {                                  // request larger than the limit
            session.setAttribute("flash", "The photo is too large. Please upload a JPG or PNG file of up to 2 MB.");
        }
        resp.sendRedirect(req.getContextPath() + "/student/resume-builder");
    }

    /** Returns the processed photo, null if no file was chosen, or throws IOException with a message for the user. */
    private byte[] readPhoto(HttpServletRequest req) throws IOException, ServletException {
        Part part = req.getPart("photo");
        if (part == null || part.getSize() == 0) return null;
        String type = part.getContentType() == null ? "" : part.getContentType().toLowerCase();
        if (!type.equals("image/jpeg") && !type.equals("image/png")) {
            throw new IOException("The photo must be a JPG or PNG image.");
        }
        if (part.getSize() > MAX_PHOTO_BYTES) {
            throw new IOException("The photo must be 2 MB or smaller.");
        }
        try (InputStream in = part.getInputStream()) {
            return PhotoUtil.toResumePhoto(in);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, BuiltResume r, boolean exists)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        Object flash = session.getAttribute("flash");
        if (flash != null) {
            req.setAttribute("success", flash);
            session.removeAttribute("flash");
        }
        req.setAttribute("resume", r);
        req.setAttribute("exists", exists);
        req.setAttribute("templates", ResumeRenderer.TEMPLATES);
        if (exists) {
            String t = ResumeRenderer.isValidTemplate(r.getTemplateName()) ? r.getTemplateName() : "SIDEBAR";
            req.setAttribute("previewHtml", "<style>" + ResumeRenderer.css(t) + "</style>" + ResumeRenderer.body(r));
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    private BuiltResume fromForm(HttpServletRequest req, int studentId) {
        BuiltResume r = new BuiltResume();
        r.setStudentId(studentId);
        String t = req.getParameter("templateName");
        r.setTemplateName(ResumeRenderer.isValidTemplate(t) ? t : "SIDEBAR");
        r.setFullName(trim(req.getParameter("fullName")));
        r.setHeadline(trim(req.getParameter("headline")));
        r.setEmail(trim(req.getParameter("email")));
        r.setPhone(trim(req.getParameter("phone")));
        r.setAddress(trim(req.getParameter("address")));
        r.setSummary(trim(req.getParameter("summary")));
        r.setEducation(trim(req.getParameter("education")));
        r.setSkills(trim(req.getParameter("skills")));
        r.setExperience(trim(req.getParameter("experience")));
        r.setProjects(trim(req.getParameter("projects")));
        r.setAchievements(trim(req.getParameter("achievements")));
        r.setLanguages(trim(req.getParameter("languages")));
        return r;
    }

    /** FR-RES-01 Alternative Flow A4a: required details. */
    private String validate(BuiltResume r) {
        if (isBlank(r.getFullName()) || isBlank(r.getEmail())
                || isBlank(r.getEducation()) || isBlank(r.getSkills())) {
            return "Please fill in the required fields: full name, email, education and skills.";
        }
        if (!r.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) return "Please enter a valid email address.";
        if (r.getFullName().length() > 100 || r.getEmail().length() > 100) return "Name and email must be 100 characters or fewer.";
        if (r.getHeadline() != null && r.getHeadline().length() > 150) return "Headline must be 150 characters or fewer.";
        if (r.getPhone() != null && r.getPhone().length() > 20) return "Phone number must be 20 characters or fewer.";
        if (r.getAddress() != null && r.getAddress().length() > 255) return "Address must be 255 characters or fewer.";
        return null;
    }

    private static String trim(String s) { return s == null ? null : s.trim(); }
    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}