package com.warrantytracker;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC operations for warranty claims only. */
public class ClaimRepository {
    public WarrantyClaim save(int productId, java.time.LocalDate date, String issue)
            throws SQLException {
        int id = DatabaseManager.nextId("claims", "claim_id");
        String sql = "INSERT INTO claims (claim_id, product_id, claim_date, issue_text, " +
                "status, resolution) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, productId);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, issue);
            ps.setString(5, ClaimStatus.SUBMITTED.name());
            ps.setString(6, "");
            ps.executeUpdate();
        }
        return new WarrantyClaim(id, productId, date, issue, ClaimStatus.SUBMITTED, "");
    }

    public WarrantyClaim findById(int id) throws SQLException {
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(
                     "SELECT * FROM claims WHERE claim_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? read(rs) : null;
            }
        }
    }

    public void updateStatus(int id, ClaimStatus status, String resolution)
            throws SQLException {
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(
                     "UPDATE claims SET status = ?, resolution = ? WHERE claim_id = ?")) {
            ps.setString(1, status.name());
            ps.setString(2, resolution);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public List<WarrantyClaim> findAll() throws SQLException {
        List<WarrantyClaim> claims = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(
                     "SELECT * FROM claims ORDER BY claim_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) claims.add(read(rs));
        }
        return claims;
    }

    private WarrantyClaim read(ResultSet rs) throws SQLException {
        return new WarrantyClaim(rs.getInt("claim_id"), rs.getInt("product_id"),
                rs.getDate("claim_date").toLocalDate(), rs.getString("issue_text"),
                ClaimStatus.valueOf(rs.getString("status")), rs.getString("resolution"));
    }
}
