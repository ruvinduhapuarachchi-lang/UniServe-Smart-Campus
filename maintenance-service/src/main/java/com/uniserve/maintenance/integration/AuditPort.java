package com.uniserve.maintenance.integration;

/** Member 1 ge audit log eka connect karana thana. */
public interface AuditPort {
    void record(String userId, String action, String target);
}
