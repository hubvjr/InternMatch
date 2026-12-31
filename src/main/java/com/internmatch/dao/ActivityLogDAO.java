package com.internmatch.dao;

import com.internmatch.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Types;

public class ActivityLogDAO {

    /** Never throws: a logging failure must not break the user's action. */
    public void log(Integer userId, String action, String details) {
        String sql = "INSERT INTO activity_logs (user_id, action, details) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (userId == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, userId);
            ps.setString(2, action);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Activity log failed: " + e.getMessage());
        }
    }
}