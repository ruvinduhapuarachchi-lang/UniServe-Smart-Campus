
package com.uniasset.repository;

import com.uniasset.entity.AssetMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetMaintenanceRepository
        extends JpaRepository<AssetMaintenance, Integer> {

    List<AssetMaintenance> findByAssetId(int assetId);

}
