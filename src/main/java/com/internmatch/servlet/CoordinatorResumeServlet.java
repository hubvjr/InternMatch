package com.internmatch.servlet;

import com.internmatch.dao.CoordinatorResumeDAO;
import com.internmatch.dao.ResumeDAO;
import com.internmatch.model.Resume;
import com.internmatch.model.ResumeSummary;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;

/**
 * UC-02 Sub-flow E (FR-RES-13): the coordinator views students' confirmed resumes in read-only mode.
 *   /coordinator/resumes                 list with search and sort
 *   /coordinator/resumes/view?id=N       one student's resume and analysis
 *   /coordinator/resumes/file?id=N       open the uploaded file
 * AuthFilter already limits /coordinator/* to the COORDINATOR role. There is no doPost: nothing can be changed here.
 */
@WebServlet({"/coordinator/resumes", "/coordinator/resumes/view", "/coordinator/resumes/file"})
public class CoordinatorResumeServlet extends HttpServlet {

    private final CoordinatorResumeDAO coordDao = new CoordinatorResumeDAO();
    private final ResumeDAO resumeDao = new ResumeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            if (path.endsWith("/view")) {
                showOne(req, resp);
            } else if (path.endsWith("/file")) {
                sendFile(req, resp);
            } else {
                String q = req.getParameter("q");
                String sort = req.getParameter("sort");
                req.setAttribute("q", q == null ? "" : q.trim());
                req.setAttribute("sort", sort == null ? "score" : sort);
                req.setAttribute("students", coordDao.listConfirmed(q, sort));
                req.getRequestDispatcher("/WEB-INF/views/coordinator/resumes.jsp").forward(req, resp);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void showOne(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        Integer id = parseId(req);
        ResumeSummary student = (id == null) ? null : coordDao.findConfirmed(id);
        if (student == null) {   // not found or not confirmed: the coordinator may not see it
            resp.sendRedirect(req.getContextPath() + "/coordinator/resumes");
            return;
        }
        Resume resume = resumeDao.findByStudentId(id);
        req.setAttribute("student", student);
        req.setAttribute("resume", resume);
        req.setAttribute("analysis", resumeDao.findAnalysis(resume.getResumeId()));
        req.getRequestDispatcher("/WEB-INF/views/coordinator/resume-view.jsp").forward(req, resp);
    }

    private void sendFile(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        Integer id = parseId(req);
        Resume r = (id == null) ? null : resumeDao.findByStudentId(id);
        if (r == null || !r.isConfirmed() || r.getFilePath() == null || !Files.exists(Paths.get(r.getFilePath()))) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Resume file not found.");
            return;
        }
        Path p = Paths.get(r.getFilePath());
        boolean pdf = "PDF".equals(r.getFileType());
        resp.setContentType(pdf ? "application/pdf"
                : "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        String safeName = r.getFileName().replaceAll("[^A-Za-z0-9._ -]", "_");
        resp.setHeader("Content-Disposition", (pdf ? "inline" : "attachment") + "; filename=\"" + safeName + "\"");
        resp.setContentLengthLong(Files.size(p));
        Files.copy(p, resp.getOutputStream());
    }

    private Integer parseId(HttpServletRequest req) {
        try {
            return Integer.valueOf(req.getParameter("id"));
        } catch (Exception e) {
            return null;
        }
    }
}
