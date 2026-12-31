package com.uniserve.maintenance;

import java.util.List;
import java.util.Optional;

/** Database eka passe ekathu karaddi wenas wenne me layer eka witharai. */
public interface MaintenanceRepository {
    MaintenanceRequest save(MaintenanceRequest request);
    Optional<MaintenanceRequest> findByRef(String requestRef);
    List<MaintenanceRequest> findAll();
}
