package com.warrantytracker;

import java.sql.SQLException;
import java.time.LocalDate;

/** Claim creation, legal status transitions and service/replacement rules. */
public class ClaimService {
    private final ClaimRepository claims;
    private final ServiceRepository services;
    private final ReplacementRepository replacements;
    private final WarrantyService warranty;

    public ClaimService(ClaimRepository claims, ServiceRepository services,
                        ReplacementRepository replacements, WarrantyService warranty) {
        this.claims = claims;
        this.services = services;
        this.replacements = replacements;
        this.warranty = warranty;
    }

    public WarrantyClaim submit(int productId, LocalDate date, String issue)
            throws SQLException {
        if (issue == null || issue.trim().isEmpty()) {
            throw new IllegalArgumentException("Issue description cannot be empty.");
        }
        warranty.validateClaim(productId, date);
        return claims.save(productId, date, issue.trim());
    }

    public WarrantyClaim changeStatus(int claimId, ClaimStatus newStatus, String details)
            throws SQLException {
        WarrantyClaim claim = getClaim(claimId);
        if (!claim.getStatus().canMoveTo(newStatus)) {
            throw new IllegalArgumentException("Invalid change: " +
                    claim.getStatus().getLabel() + " to " + newStatus.getLabel());
        }
        String message = details == null ? "" : details.trim();
        if ((newStatus == ClaimStatus.RESOLVED || newStatus == ClaimStatus.REJECTED)
                && message.isEmpty()) {
            throw new IllegalArgumentException("Enter a resolution or rejection reason.");
        }
        claims.updateStatus(claimId, newStatus, message);
        return claims.findById(claimId);
    }

    public ServiceAction addService(int claimId, LocalDate date, String details)
            throws SQLException {
        WarrantyClaim claim = requireApprovedClaim(claimId);
        validateActionDate(claim, date);
        if (details == null || details.trim().isEmpty()) {
            throw new IllegalArgumentException("Service details cannot be empty.");
        }
        return services.save(claimId, date, details.trim());
    }

    public Replacement addReplacement(int claimId, LocalDate date, String item,
                                      String notes) throws SQLException {
        WarrantyClaim claim = requireApprovedClaim(claimId);
        validateActionDate(claim, date);
        if (item == null || item.trim().isEmpty()) {
            throw new IllegalArgumentException("Replacement item cannot be empty.");
        }
        return replacements.save(claimId, date, item.trim(), notes == null ? "" : notes.trim());
    }

    private WarrantyClaim getClaim(int claimId) throws SQLException {
        WarrantyClaim claim = claims.findById(claimId);
        if (claim == null) throw new IllegalArgumentException("Claim ID not found.");
        return claim;
    }

    private WarrantyClaim requireApprovedClaim(int id) throws SQLException {
        WarrantyClaim claim = getClaim(id);
        if (claim.getStatus() != ClaimStatus.APPROVED &&
                claim.getStatus() != ClaimStatus.RESOLVED) {
            throw new IllegalArgumentException(
                    "Service and replacements require an approved or resolved claim.");
        }
        return claim;
    }

    private void validateActionDate(WarrantyClaim claim, LocalDate date) {
        if (date == null || date.isBefore(claim.getClaimDate()) ||
                date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Service date must be between the claim date and today.");
        }
    }
}
