package com.uniserve.maintenance;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** maintenance_requests table eke eka row ekak. */
public class MaintenanceRequest {
    private final String requestRef;
    private final String userId;
    private final Category category;
    private final String location;
    private final String assetId;
    private final String description;
    private final String imagePath;
    private final Instant submittedAt = Instant.now();
    private final List<HistoryEntry> history = new ArrayList<>();
    private Status status;
    private String assignedTo;

    public MaintenanceRequest(String requestRef, String userId, Category category, String location,
                              String assetId, String description, String imagePath) {
        this.requestRef = requestRef;
        this.userId = userId;
        this.category = category;
        this.location = location;
        this.assetId = assetId;
        this.description = description;
        this.imagePath = imagePath;
        changeStatus(Status.SUBMITTED, userId, "");
    }

    public void changeStatus(Status newStatus, String by, String note) {
        this.status = newStatus;
        history.add(new HistoryEntry(newStatus.label(), Instant.now(), by, note));
    }

    public void assign(String technicianId, String by) {
        this.assignedTo = technicianId;
        changeStatus(Status.ASSIGNED, by, "");
    }

    public String getRequestRef() { return requestRef; }
    public String getUserId() { return userId; }
    public Category getCategory() { return category; }
    public String getLocation() { return location; }
    public String getAssetId() { return assetId; }
    public String getDescription() { return description; }
    public String getImagePath() { return imagePath; }
    public Instant getSubmittedAt() { return submittedAt; }
    public List<HistoryEntry> getHistory() { return List.copyOf(history); }
    public Status getStatus() { return status; }
    public String getAssignedTo() { return assignedTo; }
}
