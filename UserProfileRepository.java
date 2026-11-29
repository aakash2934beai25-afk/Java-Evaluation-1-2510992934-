package com.warrantytracker;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** SQL storage for one local user profile (ID 1). */
public class UserProfileRepository {
    public UserProfile find() throws SQLException {
        String sql = "SELECT profile_id, full_name, email, phone, city " +
                "FROM user_profiles WHERE profile_id = 1";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) return null;
            return new UserProfile(rs.getInt("profile_id"),
                    rs.getString("full_name"), rs.getString("email"),
                    rs.getString("phone"), rs.getString("city"));
        }
    }

    public UserProfile saveOrUpdate(String fullName, String email, String phone, String city)
            throws SQLException {
        boolean exists = find() != null;
        String sql = exists
                ? "UPDATE user_profiles SET full_name = ?, email = ?, phone = ?, city = ? " +
                  "WHERE profile_id = 1"
                : "INSERT INTO user_profiles (full_name, email, phone, city, profile_id) " +
                  "VALUES (?, ?, ?, ?, 1)";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, city);
            ps.executeUpdate();
        }
        return find();
    }
}
