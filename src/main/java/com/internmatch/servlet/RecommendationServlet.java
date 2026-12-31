package com.internmatch.servlet;

import com.internmatch.dao.ResumeDAO;
import com.internmatch.dao.VacancyDAO;
import com.internmatch.model.RecommendedVacancy;
import com.internmatch.model.Resume;
import com.internmatch.model.ResumeAnalysis;
import com.internmatch.model.User;
import com.internmatch.model.Vacancy;
import com.internmatch.util.TfIdfMatcher;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

/**
 * UC-03 Sub-flow A: Recommended Vacancies (FR-MATCH-01 to FR-MATCH-06).
 * Compares the student's confirmed resume with every open vacancy using TF-IDF + Cosine Similarity
 * and lists the vacancies from the highest to the lowest match.
 * Protected by ConfirmedResumeFilter, so only students with a confirmed resume reach this page.
 */
@WebServlet("/student/recommendations")
public class RecommendationServlet extends HttpServlet {

    private final ResumeDAO resumeDao = new ResumeDAO();
    private final VacancyDAO vacancyDao = new VacancyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int studentId = user.getUserId();   // use the SAME line MyResumeServlet uses to get the student ID
        try {
            Resume resume = resumeDao.findByStudentId(studentId);
            if (resume == null || !"CONFIRMED".equals(resume.getResumeStatus())) {
                resp.sendRedirect(req.getContextPath() + "/student/resume");
                return;
            }

            // Resume document: full extracted text, plus the NLP skills (counted twice so skills weigh more) and keywords
            ResumeAnalysis analysis = resumeDao.findAnalysis(resume.getResumeId());
            StringBuilder rt = new StringBuilder(nz(resume.getExtractedText()));
            if (analysis != null) {
                rt.append(' ').append(nz(analysis.getExtractedSkills()))
                  .append(' ').append(nz(analysis.getExtractedSkills()))
                  .append(' ').append(nz(analysis.getKeywords()));
            }
            String resumeText = rt.toString();

            // Vacancy documents: job title and required skills counted twice, plus description and qualifications
            List<Vacancy> open = vacancyDao.findOpen("", "");
            Map<Integer, Vacancy> byId = new LinkedHashMap<>();
            Map<Integer, String> docs = new LinkedHashMap<>();
            for (Vacancy v : open) {
                byId.put(v.getVacancyId(), v);
                docs.put(v.getVacancyId(), vacancyText(v));
            }

            List<RecommendedVacancy> recommendations = new ArrayList<>();
            int noMatchCount = 0;
            for (TfIdfMatcher.Result r : TfIdfMatcher.rank(resumeText, docs)) {
                if (r.getPercent() < 1) { noMatchCount++; continue; }   // nothing in common: not recommended
                Vacancy v = byId.get(r.getId());
                recommendations.add(new RecommendedVacancy(v, r.getPercent(),
                        TfIdfMatcher.matchedSkills(v.getSkillList(), resumeText)));
            }

            req.setAttribute("recommendations", recommendations);
            req.setAttribute("totalOpen", open.size());
            req.setAttribute("noMatchCount", noMatchCount);
            req.setAttribute("resumeFileName", resume.getFileName());
            req.getRequestDispatcher("/WEB-INF/views/student/recommendations.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private static String vacancyText(Vacancy v) {
        return nz(v.getJobTitle()) + " " + nz(v.getJobTitle()) + " "
             + nz(v.getRequiredSkills()) + " " + nz(v.getRequiredSkills()) + " "
             + nz(v.getJobDescription()) + " " + nz(v.getQualifications());
    }

    private static String nz(String s) { return s == null ? "" : s; }
}