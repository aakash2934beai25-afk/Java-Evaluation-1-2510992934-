package com.warrantytracker;

/** Exactly the five claim states required by JAVA-P023. */
public enum ClaimStatus {
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under Review"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    RESOLVED("Resolved");

    private final String label;

    ClaimStatus(String label) { this.label = label; }
    public String getLabel() { return label; }

    public boolean isPending() {
        return this == SUBMITTED || this == UNDER_REVIEW || this == APPROVED;
    }

    public boolean canMoveTo(ClaimStatus next) {
        return switch (this) {
            case SUBMITTED -> next == UNDER_REVIEW || next == REJECTED;
            case UNDER_REVIEW -> next == APPROVED || next == REJECTED;
            case APPROVED -> next == RESOLVED;
            case REJECTED, RESOLVED -> false;
        };
    }
}
