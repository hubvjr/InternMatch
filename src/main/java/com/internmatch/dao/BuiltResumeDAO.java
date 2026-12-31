package com.internmatch.dao;

import com.internmatch.model.BuiltResume;
import com.internmatch.util.DBConnection;

import java.sql.*;

public class BuiltResumeDAO {

    public BuiltResume findByStudentId(int studentId) throws SQLException {
        String sql = "SELECT * FROM built_resumes WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** FR-RES-01, FR-RES-03: creates the built resume, or updates it if it exists. The photo is saved separately. */
    public void save(BuiltResume r) throws SQLException {
        String sql = "INSERT INTO built_resumes (student_id, template_name, full_name, headline, email, phone, address, "
                   + "summary, education, skills, experience, projects, achievements, languages) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE template_name = VALUES(template_name), full_name = VALUES(full_name), "
                   + "headline = VALUES(headline), email = VALUES(email), phone = VALUES(phone), address = VALUES(address), "
                   + "summary = VALUES(summary), education = VALUES(education), skills = VALUES(skills), "
                   + "experience = VALUES(experience), projects = VALUES(projects), "
                   + "achievements = VALUES(achievements), languages = VALUES(languages)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getStudentId());
            ps.setString(2, r.getTemplateName());
            ps.setString(3, r.getFullName());
            ps.setString(4, r.getHeadline());
            ps.setString(5, r.getEmail());
            ps.setString(6, r.getPhone());
            ps.setString(7, r.getAddress());
            ps.setString(8, r.getSummary());
            ps.setString(9, r.getEducation());
            ps.setString(10, r.getSkills());
            ps.setString(11, r.getExperience());
            ps.setString(12, r.getProjects());
            ps.setString(13, r.getAchievements());
            ps.setString(14, r.getLanguages());
            ps.executeUpdate();
        }
    }

    /** Saves the processed photo (PNG bytes), or removes it when photo is null. */
    public void updatePhoto(int studentId, byte[] photo) throws SQLException {
        String sql = "UPDATE built_resumes SET photo = ? WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (photo == null) ps.setNull(1, Types.BLOB); else ps.setBytes(1, photo);
            ps.setInt(2, studentId);
            ps.executeUpdate();
        }
    }

    /** FR-RES-02: switch template without changing the content. */
    public void updateTemplate(int studentId, String template) throws SQLException {
        String sql = "UPDATE built_resumes SET template_name = ? WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, template);
            ps.setInt(2, studentId);
            ps.executeUpdate();
        }
    }

    /** FR-RES-04 */
    public void delete(int studentId) throws SQLException {
        String sql = "DELETE FROM built_resumes WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.executeUpdate();
        }
    }

    private BuiltResume map(ResultSet rs) throws SQLException {
        BuiltResume r = new BuiltResume();
        r.setBuiltResumeId(rs.getInt("built_resume_id"));
        r.setStudentId(rs.getInt("student_id"));
        r.setTemplateName(rs.getString("template_name"));
        r.setFullName(rs.getString("full_name"));
        r.setHeadline(rs.getString("headline"));
        r.setEmail(rs.getString("email"));
        r.setPhone(rs.getString("phone"));
        r.setAddress(rs.getString("address"));
        r.setSummary(rs.getString("summary"));
        r.setEducation(rs.getString("education"));
        r.setSkills(rs.getString("skills"));
        r.setExperience(rs.getString("experience"));
        r.setProjects(rs.getString("projects"));
        r.setAchievements(rs.getString("achievements"));
        r.setLanguages(rs.getString("languages"));
        r.setPhoto(rs.getBytes("photo"));
        r.setLastUpdated(rs.getTimestamp("last_updated"));
        return r;
    }
}
