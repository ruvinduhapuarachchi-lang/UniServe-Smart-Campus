package com.uniserve.maintenance;

import java.time.Instant;
import java.util.List;

/** API ekata ena saha yana JSON data. */
public final class Dtos {
    private Dtos() { }

    public record CreateRequest(String category, String location, String assetId,
                                String description, String image) { }

    public record AssignRequest(String technicianId) { }

    public record StatusRequest(String status, String note) { }

    public record RequestView(String requestRef, String userId, String category, String location,
                              String assetId, String description, String imagePath, String status,
                              String assignedTo, String technicianName, Instant submittedAt,
                              List<HistoryEntry> history) { }

    public record TechnicianView(String userId, String fullName, List<String> specialties,
                                 boolean available, long activeTasks) { }
}
