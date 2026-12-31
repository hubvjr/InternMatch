package com.internmatch.dao;

import com.internmatch.util.DBConnection;
import java.sql.*;

public class PasswordResetDAO {

    public static class ResetRecord {
        public int resetId;
        public String otpHash;
        public int attempts;
        public boolean expired;
    }

    /** Cancels any OTP that has not been used yet for this user. */
    public void invalidateAll(int userId) throws SQLException {
        String sql = "UPDATE password_resets SET used = 1 WHERE user_id = ? AND used = 0";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public void create(int userId, String otpHash, int expiryMinutes) throws SQLException {
        String sql = "INSERT INTO password_resets (user_id, otp_hash, expires_at) "
                   + "VALUES (?, ?, DATE_ADD(NOW(), INTERVAL ? MINUTE))";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, otpHash);
            ps.setInt(3, expiryMinutes);
            ps.executeUpdate();
        }
    }

    /** Latest unused OTP for the user, or null if none. */
    public ResetRecord findActive(int userId) throws SQLException {
        String sql = "SELECT reset_id, otp_hash, attempts, (expires_at < NOW()) AS expired "
                   + "FROM password_resets WHERE user_id = ? AND used = 0 "
                   + "ORDER BY reset_id DESC LIMIT 1";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                ResetRecord r = new ResetRecord();
                r.resetId = rs.getInt("reset_id");
                r.otpHash = rs.getString("otp_hash");
                r.attempts = rs.getInt("attempts");
                r.expired = rs.getBoolean("expired");
                return r;
            }
        }
    }

    /** Adds one failed attempt and returns the new total. */
    public int incrementAttempts(int resetId) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE password_resets SET attempts = attempts + 1 WHERE reset_id = ?")) {
                ps.setInt(1, resetId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT attempts FROM password_resets WHERE reset_id = ?")) {
                ps.setInt(1, resetId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : Integer.MAX_VALUE;
                }
            }
        }
    }

    public void markUsed(int resetId) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE password_resets SET used = 1 WHERE reset_id = ?")) {
            ps.setInt(1, resetId);
            ps.executeUpdate();
        }
    }
}