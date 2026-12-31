package com.uniserve.maintenance;

import java.util.Arrays;
import java.util.Optional;

public enum Category {
    ELECTRICAL("Electrical"),
    PLUMBING("Plumbing"),
    NETWORK_IT("Network & IT"),
    FURNITURE_EQUIPMENT("Furniture/Equipment Damage"),
    BUILDING("Building Maintenance");

    private final String label;

    Category(String label) { this.label = label; }

    public String label() { return label; }

    public static Optional<Category> fromLabel(String value) {
        return Arrays.stream(values()).filter(c -> c.label.equals(value)).findFirst();
    }
}
