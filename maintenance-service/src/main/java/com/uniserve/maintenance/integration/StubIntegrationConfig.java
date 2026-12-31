package com.uniserve.maintenance.integration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** Anith members lage code enakan thawakalika implementations. Merge kaddi ain karanna. */
@Configuration
public class StubIntegrationConfig {

    @Bean
    public TechnicianDirectory technicianDirectory() {
        return () -> List.of(
                new Technician("U004", "Sunil Bandara", List.of("Electrical", "Network & IT"), true),
                new Technician("U007", "Kamal Dissanayake",
                        List.of("Plumbing", "Furniture/Equipment Damage"), true),
                new Technician("U008", "Priyantha Kumara", List.of("Building Maintenance"), false));
    }

    @Bean
    public NotificationPort notificationPort() {
        return new NotificationPort() {
            @Override
            public void notifyUser(String userId, String message) {
                System.out.println("[NOTIFY " + userId + "] " + message);
            }

            @Override
            public void notifyRole(Role role, String message) {
                System.out.println("[NOTIFY " + role + "] " + message);
            }
        };
    }

    @Bean
    public AuditPort auditPort() {
        return (userId, action, target) ->
                System.out.println("[AUDIT] " + userId + " " + action + " " + target);
    }
}
