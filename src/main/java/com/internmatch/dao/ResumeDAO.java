package com.internmatch.dao;

import com.internmatch.model.Resume;
import com.internmatch.model.ResumeAnalysis;
import com.internmatch.util.DBConnection;

import java.sql.*;

public class ResumeDAO {

    public Resume findByStudentId(int studentId) throws SQLException {
        String sql = "SELECT * FROM resumes WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResume(rs) : null;
            }
        }
    }

    public ResumeAnalysis findAnalysis(int resumeId) throws SQLException {
        String sql = "SELECT * FROM resume_analyses WHERE resume_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, resumeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapAnalysis(rs) : null;
            }
        }
    }

    /** FR-RES-10: saves the resume (status UPLOADED) and its NLP analysis together. Returns the new resume_id. */
    public int create(Resume r, ResumeAnalysis a) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int resumeId;
                String sql1 = "INSERT INTO resumes (student_id, file_name, file_type, file_path, extracted_text, resume_status) "
                            + "VALUES (?, ?, ?, ?, ?, 'UPLOADED')";
                try (PreparedStatement ps = con.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, r.getStudentId());
                    ps.setString(2, r.getFileName());
                    ps.setString(3, r.getFileType());
                    ps.setString(4, r.getFilePath());
                    ps.setString(5, r.getExtractedText());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        resumeId = keys.getInt(1);
                    }
                }
                String sql2 = "INSERT INTO resume_analyses (resume_id, extracted_skills, keywords, "
                            + "extracted_education, extracted_experience) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql2)) {
                    ps.setInt(1, resumeId);
                    ps.setString(2, a.getExtractedSkills());
                    ps.setString(3, a.getKeywords());
                    ps.setString(4, a.getExtractedEducation());
                    ps.setString(5, a.getExtractedExperience());
                    ps.executeUpdate();
                }
                con.commit();
                return resumeId;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** FR-RES-09: saves the AI score, strengths and suggestions (one item per line). */
    public void updateAiResult(int resumeId, int score, String strengths, String suggestions) throws SQLException {
        String sql = "UPDATE resume_analyses SET quality_score = ?, strengths = ?, suggestions = ?, "
                   + "analysed_date = CURRENT_TIMESTAMP WHERE resume_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, score);
            ps.setString(2, strengths);
            ps.setString(3, suggestions);
            ps.setInt(4, resumeId);
            ps.executeUpdate();
        }
    }

    /** FR-RES-11: changes the status from UPLOADED to CONFIRMED. Returns true if a resume was confirmed. */
    public boolean confirm(int studentId) throws SQLException {
        String sql = "UPDATE resumes SET resume_status = 'CONFIRMED', confirmed_date = CURRENT_TIMESTAMP "
                   + "WHERE student_id = ? AND resume_status = 'UPLOADED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() == 1;
        }
    }

    /** FR-RES-14: true if the student has a confirmed resume. */
    public boolean hasConfirmedResume(int studentId) throws SQLException {
        String sql = "SELECT 1 FROM resumes WHERE student_id = ? AND resume_status = 'CONFIRMED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** FR-RES-12: deletes the resume row (its analysis is deleted by ON DELETE CASCADE). Returns the file path, or null. */
    public String delete(int studentId) throws SQLException {
        Resume r = findByStudentId(studentId);
        if (r == null) return null;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM resumes WHERE resume_id = ?")) {
            ps.setInt(1, r.getResumeId());
            ps.executeUpdate();
        }
        return r.getFilePath();
    }

    private Resume mapResume(ResultSet rs) throws SQLException {
        Resume r = new Resume();
        r.setResumeId(rs.getInt("resume_id"));
        r.setStudentId(rs.getInt("student_id"));
        r.setFileName(rs.getString("file_name"));
        r.setFileType(rs.getString("file_type"));
        r.setFilePath(rs.getString("file_path"));
        r.setExtractedText(rs.getString("extracted_text"));
        r.setUploadDate(rs.getTimestamp("upload_date"));
        r.setResumeStatus(rs.getString("resume_status"));
        r.setConfirmedDate(rs.getTimestamp("confirmed_date"));
        return r;
    }

    private ResumeAnalysis mapAnalysis(ResultSet rs) throws SQLException {
        ResumeAnalysis a = new ResumeAnalysis();
        a.setAnalysisId(rs.getInt("analysis_id"));
        a.setResumeId(rs.getInt("resume_id"));
        a.setExtractedSkills(rs.getString("extracted_skills"));
        a.setKeywords(rs.getString("keywords"));
        a.setExtractedEducation(rs.getString("extracted_education"));
        a.setExtractedExperience(rs.getString("extracted_experience"));
        int score = rs.getInt("quality_score");
        a.setQualityScore(rs.wasNull() ? null : score);
        a.setStrengths(rs.getString("strengths"));
        a.setSuggestions(rs.getString("suggestions"));
        a.setAnalysedDate(rs.getTimestamp("analysed_date"));
        return a;
    }
}
