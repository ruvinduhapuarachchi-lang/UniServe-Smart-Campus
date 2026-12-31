package com.uniserve.maintenance;

import java.time.Instant;

public record HistoryEntry(String status, Instant at, String by, String note) {
}
