package com.uniserve.maintenance.integration;

import java.util.List;

public record Technician(String userId, String fullName, List<String> specialties, boolean available) {
}
