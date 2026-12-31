package com.internmatch.servlet;

import com.internmatch.dao.BuiltResumeDAO;
import com.internmatch.model.BuiltResume;
import com.internmatch.model.User;
import com.internmatch.util.ResumeRenderer;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/** FR-RES-05: download the created resume as a PDF in the selected template. */
@WebServlet("/student/resume-builder/pdf")
public class ResumePdfServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        BuiltResume r;
        try {
            r = new BuiltResumeDAO().findByStudentId(user.getUserId());
        } catch (Exception e) {
            throw new ServletException(e);
        }
        if (r == null) {
            resp.sendRedirect(req.getContextPath() + "/student/resume-builder");
            return;
        }

        // Build the whole PDF in memory first, so an error never sends a broken file (Exception Flow A6a).
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        try {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(ResumeRenderer.fullDocument(r), null);
            builder.toStream(pdf);
            builder.run();
        } catch (Exception e) {
            getServletContext().log("PDF generation failed for student " + user.getUserId(), e);
            req.getSession().setAttribute("flash", "The PDF could not be generated. Please try again.");
            resp.sendRedirect(req.getContextPath() + "/student/resume-builder");
            return;
        }

        String name = (r.getFullName() == null ? "My" : r.getFullName()).replaceAll("[^A-Za-z0-9]+", "_");
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + name + "_Resume.pdf\"");
        resp.setContentLength(pdf.size());
        pdf.writeTo(resp.getOutputStream());
    }
}