package com.uniserve.maintenance;

public enum Status {
    SUBMITTED("SUBMITTED"),
    ASSIGNED("ASSIGNED"),
    IN_PROGRESS("IN PROGRESS"),
    COMPLETED("COMPLETED");

    private final String label;

    Status(String label) { this.label = label; }

    public String label() { return label; }

    /** Technician ta yanna puluwan eelanga status eka. Nathnam null. */
    public Status next() {
        return switch (this) {
            case ASSIGNED -> IN_PROGRESS;
            case IN_PROGRESS -> COMPLETED;
            default -> null;
        };
    }
}
