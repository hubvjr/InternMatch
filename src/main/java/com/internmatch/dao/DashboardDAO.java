package com.internmatch.dao;

import com.internmatch.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Summary counts for the coordinator dashboard. Each count returns -1 if its query fails (for example, a table not created yet). */
public class DashboardDAO {

    private int count(String sql) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            return -1;
        }
    }

    public int totalStudents()    { return count("SELECT COUNT(*) FROM users WHERE role = 'STUDENT'"); }
    public int confirmedResumes() { return count("SELECT COUNT(*) FROM resumes WHERE resume_status = 'CONFIRMED'"); }
    public int pendingResumes()   { return count("SELECT COUNT(*) FROM resumes WHERE resume_status = 'UPLOADED'"); }
    public int companies()        { return count("SELECT COUNT(*) FROM companies"); }
    public int openVacancies()    { return count("SELECT COUNT(*) FROM internship_vacancies WHERE status = 'OPEN' "
                                               + "AND (deadline IS NULL OR deadline >= CURDATE())"); }
    public int closedVacancies()  { return count("SELECT COUNT(*) FROM internship_vacancies WHERE status = 'CLOSED' "
                                               + "OR deadline < CURDATE()"); }
}