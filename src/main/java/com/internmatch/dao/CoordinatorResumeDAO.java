package com.internmatch.dao;

import com.internmatch.model.ResumeSummary;
import com.internmatch.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** FR-RES-13: read-only access to students' CONFIRMED resumes for the Industrial Training Coordinator. */
public class CoordinatorResumeDAO {

    private static final String BASE =
        "SELECT u.user_id, u.full_name, u.email, s.matric_no, s.programme, "
      + "       a.quality_score, r.confirmed_date, a.extracted_skills "
      + "FROM resumes r "
      + "JOIN users u ON u.user_id = r.student_id "
      + "LEFT JOIN students s ON s.user_id = r.student_id "
      + "LEFT JOIN resume_analyses a ON a.resume_id = r.resume_id "
      + "WHERE r.resume_status = 'CONFIRMED' ";

    /**
     * Lists students with a confirmed resume.
     * @param search part of a name, matric number or skill (may be empty)
     * @param sort "score" (highest first), "name" (A-Z) or "date" (newest first)
     */
    public List<ResumeSummary> listConfirmed(String search, String sort) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE);
        boolean hasSearch = search != null && !search.trim().isEmpty();
        if (hasSearch) {
            sql.append("AND (u.full_name LIKE ? OR s.matric_no LIKE ? OR a.extracted_skills LIKE ?) ");
        }
        if ("name".equals(sort)) sql.append("ORDER BY u.full_name ASC");
        else if ("date".equals(sort)) sql.append("ORDER BY r.confirmed_date DESC");
        else sql.append("ORDER BY a.quality_score IS NULL, a.quality_score DESC, u.full_name ASC");

        List<ResumeSummary> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (hasSearch) {
                String like = "%" + search.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** One student's summary, only if their resume is CONFIRMED; otherwise null. */
    public ResumeSummary findConfirmed(int studentId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(BASE + "AND r.student_id = ?")) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private ResumeSummary map(ResultSet rs) throws SQLException {
        ResumeSummary s = new ResumeSummary();
        s.setStudentId(rs.getInt("user_id"));
        s.setFullName(rs.getString("full_name"));
        s.setEmail(rs.getString("email"));
        s.setMatricNo(rs.getString("matric_no"));
        s.setProgramme(rs.getString("programme"));
        int score = rs.getInt("quality_score");
        s.setQualityScore(rs.wasNull() ? null : score);
        s.setConfirmedDate(rs.getTimestamp("confirmed_date"));
        s.setSkills(rs.getString("extracted_skills"));
        return s;
    }
}
