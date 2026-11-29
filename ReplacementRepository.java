package com.warrantytracker;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC operations for product replacements only. */
public class ReplacementRepository {
    public Replacement save(int claimId, java.time.LocalDate date, String item, String notes)
            throws SQLException {
        int id = DatabaseManager.nextId("replacements", "replacement_id");
        String sql = "INSERT INTO replacements (replacement_id, claim_id, " +
                "replacement_date, item_name, notes) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, claimId);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, item);
            ps.setString(5, notes);
            ps.executeUpdate();
        }
        return new Replacement(id, claimId, date, item, notes);
    }

    public List<Replacement> findAll() throws SQLException {
        List<Replacement> replacements = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(
                     "SELECT * FROM replacements ORDER BY replacement_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                replacements.add(new Replacement(rs.getInt("replacement_id"),
                        rs.getInt("claim_id"), rs.getDate("replacement_date").toLocalDate(),
                        rs.getString("item_name"), rs.getString("notes")));
            }
        }
        return replacements;
    }
}
