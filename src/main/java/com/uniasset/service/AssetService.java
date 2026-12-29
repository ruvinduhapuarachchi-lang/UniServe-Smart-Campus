
package com.uniasset.service;

import com.uniasset.entity.Asset;
import com.uniasset.repository.AssetRepository;
import com.uniasset.repository.AssetCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class AssetService {

    private final AssetRepository assetRepository;
    private final AssetCategoryRepository categoryRepository;

    public AssetService(AssetRepository assetRepository,
                        AssetCategoryRepository categoryRepository) {
        this.assetRepository = assetRepository;
        this.categoryRepository = categoryRepository;
    }

    // Get all assets
    public List<Asset> getAllAssets() {
        return assetRepository.findAll();
    }

    // Get assets by status
    public List<Asset> getAssetsByStatus(String status) {
        return assetRepository.findByStatus(status);
    }

    // Get assets by category
    public List<Asset> getAssetsByCategory(int categoryId) {
        return assetRepository.findByCategoryId(categoryId);
    }

    // Get assets by department
    public List<Asset> getAssetsByDepartment(String department) {
        return assetRepository.findByDepartment(department);
    }

    // Register a new asset
    public Asset addAsset(Asset asset) {

        if (!categoryRepository.existsById(asset.getCategoryId())) {
            throw new IllegalArgumentException("Invalid category ID");
        }

        if (assetRepository.existsByAssetTag(asset.getAssetTag())) {
            throw new IllegalArgumentException("Asset tag already exists");
        }

        if ("Assigned".equalsIgnoreCase(asset.getStatus())
                && (asset.getDepartment() == null
                || asset.getDepartment().isBlank())) {
            throw new IllegalArgumentException(
                    "Department is required for assigned assets");
        }

        return assetRepository.save(asset);
    }

    // Update an existing asset (Partial PATCH)
    public Asset updateAsset(int id, Asset updatedAsset) {

        Asset existingAsset = assetRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Asset not found"));

        // Validate fields provided in PATCH request
        if (updatedAsset.getAssetTag() != null
                && updatedAsset.getAssetTag().isBlank()) {
            throw new IllegalArgumentException(
                    "Asset tag cannot be empty");
        }

        if (updatedAsset.getAssetName() != null
                && updatedAsset.getAssetName().isBlank()) {
            throw new IllegalArgumentException(
                    "Asset name cannot be empty");
        }

        if (updatedAsset.getLocation() != null
                && updatedAsset.getLocation().isBlank()) {
            throw new IllegalArgumentException(
                    "Asset location cannot be empty");
        }

        if (updatedAsset.getDepartment() != null
                && updatedAsset.getDepartment().isBlank()) {
            throw new IllegalArgumentException(
                    "Department cannot be empty");
        }

        if (updatedAsset.getStatus() != null
                && !updatedAsset.getStatus().matches(
                "(?i)^(Available|Assigned|Under Maintenance|Retired)$")) {
            throw new IllegalArgumentException("Invalid asset status");
        }

        if (updatedAsset.getCurrentCondition() != null
                && !updatedAsset.getCurrentCondition().matches(
                "(?i)^(Excellent|Good|Fair|Poor)$")) {
            throw new IllegalArgumentException("Invalid asset condition");
        }

        // Prevent retired assets from being reactivated
        if ("Retired".equalsIgnoreCase(existingAsset.getStatus())
                && updatedAsset.getStatus() != null
                && !"Retired".equalsIgnoreCase(updatedAsset.getStatus())) {
            throw new IllegalArgumentException(
                    "Retired assets cannot be reactivated");
        }

        // Update asset tag
        if (updatedAsset.getAssetTag() != null) {

            if (assetRepository.existsByAssetTagAndAssetIdNot(
                    updatedAsset.getAssetTag(), id)) {
                throw new IllegalArgumentException(
                        "Asset tag already exists");
            }

            existingAsset.setAssetTag(updatedAsset.getAssetTag());
        }

        // Update asset name
        if (updatedAsset.getAssetName() != null) {
            existingAsset.setAssetName(updatedAsset.getAssetName());
        }

        // Update category
        if (updatedAsset.getCategoryId() != null) {

            if (!categoryRepository.existsById(
                    updatedAsset.getCategoryId())) {
                throw new IllegalArgumentException("Invalid category ID");
            }

            existingAsset.setCategoryId(updatedAsset.getCategoryId());
        }

        // Update serial number
        if (updatedAsset.getSerialNumber() != null) {
            existingAsset.setSerialNumber(updatedAsset.getSerialNumber());
        }

        // Update location
        if (updatedAsset.getLocation() != null) {
            existingAsset.setLocation(updatedAsset.getLocation());
        }

        // Update department
        if (updatedAsset.getDepartment() != null) {
            existingAsset.setDepartment(updatedAsset.getDepartment());
        }

        // Update purchase date
        if (updatedAsset.getPurchaseDate() != null) {
            existingAsset.setPurchaseDate(updatedAsset.getPurchaseDate());
        }

        // Update purchase price
        if (updatedAsset.getPurchasePrice() != null) {

            if (updatedAsset.getPurchasePrice() < 0) {
                throw new IllegalArgumentException(
                        "Purchase price cannot be negative");
            }

            existingAsset.setPurchasePrice(
                    updatedAsset.getPurchasePrice());
        }

        // Update current condition
        if (updatedAsset.getCurrentCondition() != null) {
            existingAsset.setCurrentCondition(
                    updatedAsset.getCurrentCondition());
        }

        // Update status
        if (updatedAsset.getStatus() != null) {
            existingAsset.setStatus(updatedAsset.getStatus());
        }

        // Assigned assets must have a department
        if ("Assigned".equalsIgnoreCase(existingAsset.getStatus())
                && (existingAsset.getDepartment() == null
                || existingAsset.getDepartment().isBlank())) {
            throw new IllegalArgumentException(
                    "Department is required for assigned assets");
        }

        return assetRepository.save(existingAsset);
    }

    // Get asset summary report
    public Map<String, Object> getAssetSummary() {

        Map<String, Object> summary = new HashMap<>();

        List<Asset> assets = assetRepository.findAll();

        double totalValue = assets.stream()
                .mapToDouble(asset ->
                        asset.getPurchasePrice() == null
                                ? 0.0
                                : asset.getPurchasePrice())
                .sum();

        summary.put("totalAssets", assetRepository.count());
        summary.put("availableAssets",
                assetRepository.countByStatus("Available"));
        summary.put("assignedAssets",
                assetRepository.countByStatus("Assigned"));
        summary.put("maintenanceAssets",
                assetRepository.countByStatus("Under Maintenance"));
        summary.put("retiredAssets",
                assetRepository.countByStatus("Retired"));
        summary.put("totalPurchaseValue", totalValue);

        return summary;
    }
}
