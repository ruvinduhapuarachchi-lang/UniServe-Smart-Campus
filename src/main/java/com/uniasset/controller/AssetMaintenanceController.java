
package com.uniasset.controller;

import com.uniasset.entity.AssetMaintenance;
import com.uniasset.service.AssetMaintenanceService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PatchMapping;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
@CrossOrigin(origins = "*")
public class AssetMaintenanceController {

    private final AssetMaintenanceService maintenanceService;

    public AssetMaintenanceController(
            AssetMaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    // Record maintenance
    @PostMapping("/{assetId}")
    public AssetMaintenance addMaintenance(
            @PathVariable int assetId,
            @Valid @RequestBody AssetMaintenance maintenance) {

        return maintenanceService.addMaintenance(assetId, maintenance);
    }

    // View all maintenance records
    @GetMapping
    public List<AssetMaintenance> getAllMaintenance() {
        return maintenanceService.getAllMaintenance();
    }

    // View maintenance history for one asset
    @GetMapping("/{assetId}")
    public List<AssetMaintenance> getMaintenanceByAssetId(
            @PathVariable int assetId) {

        return maintenanceService.getMaintenanceByAssetId(assetId);
    }

    @PatchMapping("/{maintenanceId}/complete")
    public AssetMaintenance completeMaintenance(
            @PathVariable int maintenanceId) {

        return maintenanceService.completeMaintenance(maintenanceId);
    }
}
