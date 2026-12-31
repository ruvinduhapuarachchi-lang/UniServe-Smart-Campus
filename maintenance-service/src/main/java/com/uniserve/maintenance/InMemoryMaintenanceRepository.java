package com.uniserve.maintenance;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Thawakalika storage: application eka restart kalama data nathi wenawa. */
@Repository
public class InMemoryMaintenanceRepository implements MaintenanceRepository {
    private final Map<String, MaintenanceRequest> data = new ConcurrentHashMap<>();

    @Override
    public MaintenanceRequest save(MaintenanceRequest request) {
        data.put(request.getRequestRef(), request);
        return request;
    }

    @Override
    public Optional<MaintenanceRequest> findByRef(String requestRef) {
        return Optional.ofNullable(data.get(requestRef));
    }

    @Override
    public List<MaintenanceRequest> findAll() {
        return List.copyOf(data.values());
    }
}
