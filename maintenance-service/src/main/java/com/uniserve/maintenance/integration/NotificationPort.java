package com.uniserve.maintenance.integration;

/** Member 6 ge notification service eka connect karana thana. */
public interface NotificationPort {
    void notifyUser(String userId, String message);

    void notifyRole(Role role, String message);
}
