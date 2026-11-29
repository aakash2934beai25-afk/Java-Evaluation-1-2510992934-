package com.warrantytracker;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC operations for repair and service actions only. */
public class ServiceRepository {
    public ServiceAction save(int claimId, java.time.LocalDate date, String details)
            throws SQLException {
        int id = DatabaseManager.nextId("service_actions", "action_id");
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(
                "INSERT INTO service_actions (action_id, claim_id, action_date, details) " +
                "VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, id);
            ps.setInt(2, claimId);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, details);
            ps.executeUpdate();
        }
        return new ServiceAction(id, claimId, date, details);
    }

    public List<ServiceAction> findAll() throws SQLException {
        List<ServiceAction> actions = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(
                     "SELECT * FROM service_actions ORDER BY action_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                actions.add(new ServiceAction(rs.getInt("action_id"),
                        rs.getInt("claim_id"), rs.getDate("action_date").toLocalDate(),
                        rs.getString("details")));
            }
        }
        return actions;
    }
}
