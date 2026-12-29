
package com.uniasset.service;

import com.uniasset.entity.Asset;
import com.uniasset.entity.AssetMaintenance;
import com.uniasset.repository.AssetRepository;
import com.uniasset.repository.AssetMaintenanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssetMaintenanceService {

    private final AssetMaintenanceRepository maintenanceRepository;
    private final AssetRepository assetRepository;

    public AssetMaintenanceService(
            AssetMaintenanceRepository maintenanceRepository,
            AssetRepository assetRepository) {

        this.maintenanceRepository = maintenanceRepository;
        this.assetRepository = assetRepository;
    }


    // Record maintenance
    @Transactional
    public AssetMaintenance addMaintenance(
            int assetId, AssetMaintenance maintenance) {

        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() ->
                        new RuntimeException("Asset not found"));

        if ("Retired".equalsIgnoreCase(asset.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot record maintenance for retired assets");
        }

        maintenance.setAssetId(assetId);

        if (maintenance.getMaintenanceDate() == null) {
            maintenance.setMaintenanceDate(
                    java.time.LocalDate.now());
        }

        asset.setStatus("Under Maintenance");
        assetRepository.save(asset);

        return maintenanceRepository.save(maintenance);
    }

    // View all maintenance records
    public List<AssetMaintenance> getAllMaintenance() {
        return maintenanceRepository.findAll();
    }

    // View maintenance history for one asset
    public List<AssetMaintenance> getMaintenanceByAssetId(int assetId) {
        return maintenanceRepository.findByAssetId(assetId);
    }

    @Transactional
    public AssetMaintenance completeMaintenance(int maintenanceId) {

        AssetMaintenance maintenance = maintenanceRepository.findById(maintenanceId)
                .orElseThrow(() -> new RuntimeException("Maintenance record not found"));

        Asset asset = assetRepository.findById(maintenance.getAssetId())
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        if ("Retired".equalsIgnoreCase(asset.getStatus())) {
            throw new IllegalArgumentException(
                    "Retired assets cannot be returned to Available");
        }

        maintenance.setMaintenanceStatus("Completed");
        asset.setStatus("Available");

        maintenanceRepository.save(maintenance);
        assetRepository.save(asset);

        return maintenance;
    }
}
