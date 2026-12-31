package com.internmatch.dao;

import com.internmatch.model.Vacancy;
import com.internmatch.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VacancyDAO {

    private static final String SELECT =
        "SELECT v.vacancy_id, v.company_id, v.job_title, v.job_description, v.required_skills, v.qualifications, "
      + "       v.location, v.duration, v.allowance, v.application_link, v.deadline, v.status, "
      + "       c.company_name, c.industry "
      + "FROM internship_vacancies v JOIN companies c ON c.company_id = v.company_id ";

    /**
     * FR-COORD-06: vacancies for the coordinator.
     * @param search part of the job title, company, location or skills (may be empty)
     * @param companyId 0 for all companies
     * @param status "OPEN", "CLOSED" or empty for both
     */
    public List<Vacancy> findAll(String search, int companyId, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (v.job_title LIKE ? OR c.company_name LIKE ? OR v.location LIKE ? OR v.required_skills LIKE ?) ");
            String like = "%" + search.trim() + "%";
            for (int i = 0; i < 4; i++) params.add(like);
        }
        if (companyId > 0) { sql.append("AND v.company_id = ? "); params.add(companyId); }
        if ("OPEN".equals(status) || "CLOSED".equals(status)) { sql.append("AND v.status = ? "); params.add(status); }
        sql.append("ORDER BY v.status DESC, v.deadline IS NULL, v.deadline, v.job_title");
        return query(sql.toString(), params);
    }

    /** For students (FR-MATCH-07): OPEN vacancies whose deadline has not passed. */
    public List<Vacancy> findOpen(String search, String location) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT)
            .append("WHERE v.status = 'OPEN' AND (v.deadline IS NULL OR v.deadline >= CURDATE()) ");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (v.job_title LIKE ? OR c.company_name LIKE ? OR v.required_skills LIKE ? OR v.job_description LIKE ?) ");
            String like = "%" + search.trim() + "%";
            for (int i = 0; i < 4; i++) params.add(like);
        }
        if (location != null && !location.trim().isEmpty()) {
            sql.append("AND v.location LIKE ? ");
            params.add("%" + location.trim() + "%");
        }
        sql.append("ORDER BY v.deadline IS NULL, v.deadline, v.job_title");
        return query(sql.toString(), params);
    }

    public Vacancy findById(int id) throws SQLException {
        List<Vacancy> list = query(SELECT + "WHERE v.vacancy_id = ?", java.util.Collections.singletonList(id));
        return list.isEmpty() ? null : list.get(0);
    }

    /** FR-COORD-05 */
    public void create(Vacancy v) throws SQLException {
        String sql = "INSERT INTO internship_vacancies (company_id, job_title, job_description, required_skills, "
                   + "qualifications, location, duration, allowance, application_link, deadline, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, v);
            ps.executeUpdate();
        }
    }

    /** FR-COORD-07 */
    public void update(Vacancy v) throws SQLException {
        String sql = "UPDATE internship_vacancies SET company_id = ?, job_title = ?, job_description = ?, "
                   + "required_skills = ?, qualifications = ?, location = ?, duration = ?, allowance = ?, "
                   + "application_link = ?, deadline = ?, status = ? WHERE vacancy_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, v);
            ps.setInt(12, v.getVacancyId());
            ps.executeUpdate();
        }
    }

    /** FR-COORD-08. Returns false if students have already recorded applications for this vacancy. */
    public boolean delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM internship_vacancies WHERE vacancy_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    private void fill(PreparedStatement ps, Vacancy v) throws SQLException {
        ps.setInt(1, v.getCompanyId());
        ps.setString(2, v.getJobTitle());
        ps.setString(3, v.getJobDescription());
        ps.setString(4, v.getRequiredSkills());
        ps.setString(5, v.getQualifications());
        ps.setString(6, v.getLocation());
        ps.setString(7, v.getDuration());
        ps.setString(8, v.getAllowance());
        ps.setString(9, v.getApplicationLink());
        if (v.getDeadline() == null) ps.setNull(10, Types.DATE); else ps.setDate(10, v.getDeadline());
        ps.setString(11, v.getStatus());
    }

    private List<Vacancy> query(String sql, List<Object> params) throws SQLException {
        List<Vacancy> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private Vacancy map(ResultSet rs) throws SQLException {
        Vacancy v = new Vacancy();
        v.setVacancyId(rs.getInt("vacancy_id"));
        v.setCompanyId(rs.getInt("company_id"));
        v.setCompanyName(rs.getString("company_name"));
        v.setIndustry(rs.getString("industry"));
        v.setJobTitle(rs.getString("job_title"));
        v.setJobDescription(rs.getString("job_description"));
        v.setRequiredSkills(rs.getString("required_skills"));
        v.setQualifications(rs.getString("qualifications"));
        v.setLocation(rs.getString("location"));
        v.setDuration(rs.getString("duration"));
        v.setAllowance(rs.getString("allowance"));
        v.setApplicationLink(rs.getString("application_link"));
        v.setDeadline(rs.getDate("deadline"));
        v.setStatus(rs.getString("status"));
        return v;
    }
}
