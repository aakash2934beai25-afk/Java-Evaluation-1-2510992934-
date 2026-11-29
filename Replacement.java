package com.warrantytracker;

import java.time.LocalDate;

/** Record of an item replaced while servicing a claim. */
public class Replacement {
    private final int id;
    private final int claimId;
    private final LocalDate replacementDate;
    private final String itemName;
    private final String notes;

    public Replacement(int id, int claimId, LocalDate replacementDate,
                       String itemName, String notes) {
        this.id = id;
        this.claimId = claimId;
        this.replacementDate = replacementDate;
        this.itemName = itemName;
        this.notes = notes;
    }

    public int getId() { return id; }
    public int getClaimId() { return claimId; }
    public LocalDate getReplacementDate() { return replacementDate; }
    public String getItemName() { return itemName; }
    public String getNotes() { return notes; }
}
