package com.uniserve.facility;

import java.util.List;

public record Facility(String facilityId, String name, String type, int capacity,
                       String location, List<String> features, String faculty) {
}