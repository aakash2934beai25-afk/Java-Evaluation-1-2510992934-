package com.warrantytracker;

import java.time.LocalDate;

/** Repair, inspection or servicing performed for an approved claim. */
public class ServiceAction {
    private final int id;
    private final int claimId;
    private final LocalDate actionDate;
    private final String details;

    public ServiceAction(int id, int claimId, LocalDate actionDate, String details) {
        this.id = id;
        this.claimId = claimId;
        this.actionDate = actionDate;
        this.details = details;
    }

    public int getId() { return id; }
    public int getClaimId() { return claimId; }
    public LocalDate getActionDate() { return actionDate; }
    public String getDetails() { return details; }
}
