package com.internmatch.dao;

import com.internmatch.model.Company;
import com.internmatch.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompanyDAO {

    private static final String SELECT =
        "SELECT c.*, (SELECT COUNT(*) FROM internship_vacancies v WHERE v.company_id = c.company_id) AS vacancy_count "
      + "FROM companies c ";

    /** FR-COORD-02: all companies, optionally filtered by name or industry, A to Z. */
    public List<Company> findAll(String search) throws SQLException {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = SELECT + (hasSearch ? "WHERE c.company_name LIKE ? OR c.industry LIKE ? " : "")
                   + "ORDER BY c.company_name";
        List<Company> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (hasSearch) {
                String like = "%" + search.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Company findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE c.company_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** True if another company already uses this name (case-insensitive). */
    public boolean nameExists(String name, int exceptId) throws SQLException {
        String sql = "SELECT 1 FROM companies WHERE LOWER(company_name) = LOWER(?) AND company_id <> ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, exceptId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** FR-COORD-01 */
    public void create(Company c) throws SQLException {
        String sql = "INSERT INTO companies (company_name, industry, address, contact_number, email, website) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, c);
            ps.executeUpdate();
        }
    }

    /** FR-COORD-03 */
    public void update(Company c) throws SQLException {
        String sql = "UPDATE companies SET company_name = ?, industry = ?, address = ?, contact_number = ?, "
                   + "email = ?, website = ? WHERE company_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, c);
            ps.setInt(7, c.getCompanyId());
            ps.executeUpdate();
        }
    }

    /** FR-COORD-04: deletes the company only if it has no vacancies. Returns false if it still has vacancies. */
    public boolean delete(int id) throws SQLException {
        Company c = findById(id);
        if (c == null) return true;
        if (c.getVacancyCount() > 0) return false;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM companies WHERE company_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;   // a vacancy was added at the same moment; the foreign key protects the data
        }
    }

    private void fill(PreparedStatement ps, Company c) throws SQLException {
        ps.setString(1, c.getCompanyName());
        ps.setString(2, c.getIndustry());
        ps.setString(3, c.getAddress());
        ps.setString(4, c.getContactNumber());
        ps.setString(5, c.getEmail());
        ps.setString(6, c.getWebsite());
    }

    private Company map(ResultSet rs) throws SQLException {
        Company c = new Company();
        c.setCompanyId(rs.getInt("company_id"));
        c.setCompanyName(rs.getString("company_name"));
        c.setIndustry(rs.getString("industry"));
        c.setAddress(rs.getString("address"));
        c.setContactNumber(rs.getString("contact_number"));
        c.setEmail(rs.getString("email"));
        c.setWebsite(rs.getString("website"));
        c.setVacancyCount(rs.getInt("vacancy_count"));
        return c;
    }
}
