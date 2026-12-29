
package com.uniasset.repository;

import com.uniasset.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AssetRepository extends JpaRepository<Asset, Integer> {

    boolean existsByAssetTag(String assetTag);
    boolean existsByAssetTagAndAssetIdNot(String assetTag, int assetId);
    List<Asset> findByStatus(String status);
    List<Asset> findByCategoryId(int categoryId);
    List<Asset> findByDepartment(String department);
    long countByStatus(String status);

}
