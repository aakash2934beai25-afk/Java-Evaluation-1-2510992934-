package com.warrantytracker;

import java.time.LocalDate;

/** A customer's warranty claim. */
public class WarrantyClaim {
    private final int id;
    private final int productId;
    private final LocalDate claimDate;
    private final String issue;
    private final ClaimStatus status;
    private final String resolution;

    public WarrantyClaim(int id, int productId, LocalDate claimDate, String issue,
                         ClaimStatus status, String resolution) {
        this.id = id;
        this.productId = productId;
        this.claimDate = claimDate;
        this.issue = issue;
        this.status = status;
        this.resolution = resolution;
    }

    public int getId() { return id; }
    public int getProductId() { return productId; }
    public LocalDate getClaimDate() { return claimDate; }
    public String getIssue() { return issue; }
    public ClaimStatus getStatus() { return status; }
    public String getResolution() { return resolution; }
}
