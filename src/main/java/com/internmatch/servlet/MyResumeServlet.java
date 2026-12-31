package com.internmatch.servlet;

import com.internmatch.dao.ResumeDAO;
import com.internmatch.model.Resume;
import com.internmatch.model.ResumeAnalysis;
import com.internmatch.model.User;
import com.internmatch.util.ResumeAiService;
import com.internmatch.util.ResumeNlp;
import com.internmatch.util.TextExtractor;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.sql.SQLException;

/** UC-02 Sub-flows B, C and D: upload, analyse, confirm, view and delete the student's resume. */
@WebServlet("/student/resume")
@MultipartConfig(maxFileSize = 6 * 1024 * 1024, maxRequestSize = 7 * 1024 * 1024)
public class MyResumeServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/student/my-resume.jsp";
    private static final long MAX_BYTES = 5L * 1024 * 1024;   // 5 MB (FR-RES-07)
    private static final int MIN_TEXT_LENGTH = 50;             // less than this = no readable text

    /** Uploaded resumes are stored outside the web app, so rebuilding the project never deletes them. */
    static Path uploadDir() throws IOException {
        Path dir = Paths.get(System.getProperty("user.home"), "internmatch-uploads", "resumes");
        Files.createDirectories(dir);
        return dir;
    }

    private static final String AI_UNAVAILABLE = "The quality score, strengths and suggestions are currently "
        + "unavailable. Your resume and its analysis are saved. Please try again later with Generate AI Analysis.";

    private final ResumeDAO dao = new ResumeDAO();

    /** Calls the external AI API and saves the result. Returns false if the AI service failed (Alternative Flow B6a). */
    private boolean runAi(Resume r, String fullName) {
        try {
            ResumeAiService.AiResult ai = ResumeAiService.analyse(r.getExtractedText(), fullName);
            dao.updateAiResult(r.getResumeId(), ai.score,
                    String.join("\n", ai.strengths), String.join("\n", ai.suggestions));
            return true;
        } catch (Exception e) {
            getServletContext().log("AI resume analysis failed for resume " + r.getResumeId() + ": " + e.getMessage());
            return false;
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        try {
            Resume resume = dao.findByStudentId(user.getUserId());

            // ?file=1 -> open the student's own uploaded file
            if (req.getParameter("file") != null) {
                sendFile(resume, resp);
                return;
            }

            HttpSession session = req.getSession();
            Object flash = session.getAttribute("flash");
            if (flash != null) { req.setAttribute("success", flash); session.removeAttribute("flash"); }
            Object flashError = session.getAttribute("flashError");
            if (flashError != null) { req.setAttribute("error", flashError); session.removeAttribute("flashError"); }

            req.setAttribute("resume", resume);
            if (resume != null) req.setAttribute("analysis", dao.findAnalysis(resume.getResumeId()));
            req.getRequestDispatcher(VIEW).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        int studentId = user.getUserId();
        try {
            String action = req.getParameter("action");
            if ("confirm".equals(action)) {                                   // FR-RES-11
                if (dao.confirm(studentId)) {
                    session.setAttribute("flash", "Your resume is confirmed. It is now visible to the coordinator, and "
                        + "recommended vacancies, the AI mock interview and application recording are unlocked.");
                }
            } else if ("analyse".equals(action)) {                            // FR-RES-09 retry (Alternative Flow B6a)
                Resume r = dao.findByStudentId(studentId);
                if (r != null) {
                    if (runAi(r, user.getFullName())) session.setAttribute("flash", "The AI analysis has been generated.");
                    else session.setAttribute("flashError", AI_UNAVAILABLE);
                }
            } else if ("delete".equals(action)) {                             // FR-RES-12
                String path = dao.delete(studentId);
                if (path != null) Files.deleteIfExists(Paths.get(path));
                session.setAttribute("flash", "Your resume and its analysis have been deleted. You can now upload a new resume.");
            } else {
                String error = upload(req, studentId);
                if (error != null) {
                    session.setAttribute("flashError", error);
                } else {
                    Resume r = dao.findByStudentId(studentId);
                    if (runAi(r, user.getFullName())) {
                        session.setAttribute("flash", "Your resume has been uploaded and analysed. Review the results, "
                            + "then confirm your resume.");
                    } else {
                        session.setAttribute("flash", "Your resume has been uploaded and the skills, education and "
                            + "experience were identified.");
                        session.setAttribute("flashError", AI_UNAVAILABLE);
                    }
                }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        } catch (IllegalStateException e) {                                   // request larger than the limit
            session.setAttribute("flashError", "The file is larger than 5 MB. Please upload a smaller file.");
        }
        resp.sendRedirect(req.getContextPath() + "/student/resume");
    }

    /** FR-RES-06 to FR-RES-08, FR-RES-10. Returns an error message, or null on success. */
    private String upload(HttpServletRequest req, int studentId) throws IOException, ServletException, SQLException {
        if (dao.findByStudentId(studentId) != null) {                          // Alternative Flow B2a
            return "You already have an uploaded resume. Delete it first to upload a new one.";
        }
        Part part = req.getPart("resumeFile");
        if (part == null || part.getSize() == 0) return "Please select a resume file to upload.";   // B3a
        if (part.getSize() > MAX_BYTES) return "The file is larger than 5 MB. Please upload a smaller file.";

        String original = Paths.get(part.getSubmittedFileName() == null ? "resume" : part.getSubmittedFileName())
                               .getFileName().toString();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase() : "";
        if (!ext.equals("pdf") && !ext.equals("docx")) return "Only PDF or DOCX files are accepted.";   // B4a

        byte[] data;
        try (InputStream in = part.getInputStream()) {
            data = in.readAllBytes();
        }
        String type = TextExtractor.detectType(data);
        if (type == null || !type.equalsIgnoreCase(ext)) return "The file is not a valid PDF or DOCX document.";

        // Text extraction (Exception Flow B5a)
        String text;
        try {
            text = TextExtractor.extract(data, type);
        } catch (IOException e) {
            return "The resume could not be read: " + e.getMessage();
        }
        if (text.length() < MIN_TEXT_LENGTH) {
            return "No readable text was found in this file. It may be a scanned image. "
                 + "Please upload a resume with selectable text.";
        }

        // NLP analysis (FR-RES-08)
        ResumeNlp.Result nlp = ResumeNlp.analyse(text);
        ResumeAnalysis a = new ResumeAnalysis();
        a.setExtractedSkills(String.join(", ", nlp.skills));
        a.setKeywords(String.join(", ", nlp.keywords));
        a.setExtractedEducation(String.join("\n", nlp.education));
        a.setExtractedExperience(String.join("\n", nlp.experience));

        // Save the file, then the database records
        Path file = uploadDir().resolve("student_" + studentId + "_" + System.currentTimeMillis() + "." + ext);
        Files.write(file, data);

        Resume r = new Resume();
        r.setStudentId(studentId);
        r.setFileName(original.length() > 255 ? original.substring(0, 255) : original);
        r.setFileType(type);
        r.setFilePath(file.toString());
        r.setExtractedText(text);
        try {
            dao.create(r, a);
        } catch (SQLException e) {
            Files.deleteIfExists(file);   // do not leave an orphan file
            throw e;
        }
        return null;
    }

    private void sendFile(Resume resume, HttpServletResponse resp) throws IOException {
        if (resume == null || resume.getFilePath() == null || !Files.exists(Paths.get(resume.getFilePath()))) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Resume file not found.");
            return;
        }
        Path p = Paths.get(resume.getFilePath());
        resp.setContentType("PDF".equals(resume.getFileType()) ? "application/pdf"
                : "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        String safeName = resume.getFileName().replaceAll("[^A-Za-z0-9._ -]", "_");
        resp.setHeader("Content-Disposition",
                ("PDF".equals(resume.getFileType()) ? "inline" : "attachment") + "; filename=\"" + safeName + "\"");
        resp.setContentLengthLong(Files.size(p));
        Files.copy(p, resp.getOutputStream());
    }
}
