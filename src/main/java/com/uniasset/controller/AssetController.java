
package com.uniasset.controller;

import com.uniasset.entity.Asset;
import com.uniasset.service.AssetService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/assets")
@CrossOrigin(origins = "*")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    // GET: View all assets
    @GetMapping
    public List<Asset> getAllAssets() {
        return assetService.getAllAssets();
    }

    // POST: Register a new asset
    @PostMapping
    public Asset addAsset(@Valid @RequestBody Asset asset) {
        return assetService.addAsset(asset);
    }

    // PATCH: Update an existing asset
    @PatchMapping("/{id}")
    public Asset updateAsset(@PathVariable int id,
                              @RequestBody Asset asset) {
        return assetService.updateAsset(id, asset);
    }
    @GetMapping("/status/{status}")
    public List<Asset> getAssetsByStatus(@PathVariable String status) {
        return assetService.getAssetsByStatus(status);
    }

    @GetMapping("/category/{categoryId}")
    public List<Asset> getAssetsByCategory(@PathVariable int categoryId) {
        return assetService.getAssetsByCategory(categoryId);
    }

    @GetMapping("/department/{department}")
    public List<Asset> getAssetsByDepartment(
            @PathVariable String department) {
        return assetService.getAssetsByDepartment(department);
    }
    @GetMapping("/reports/summary")
    public Map<String, Object> getAssetSummary() {
        return assetService.getAssetSummary();
    }
    @GetMapping("/reports/maintenance")
    public List<Asset> getMaintenanceAssets() {
        return assetService.getAssetsByStatus("Under Maintenance");
    }
}
