
package com.uniasset.service;

import com.uniasset.entity.Asset;
import com.uniasset.entity.AssetTransfer;
import com.uniasset.repository.AssetRepository;
import com.uniasset.repository.AssetTransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AssetTransferService {

    private final AssetRepository assetRepository;
    private final AssetTransferRepository transferRepository;

    public AssetTransferService(AssetRepository assetRepository,
                                AssetTransferRepository transferRepository) {
        this.assetRepository = assetRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public AssetTransfer transferAsset(int assetId, AssetTransfer transfer) {

        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        if ("Retired".equalsIgnoreCase(asset.getStatus())) {
            throw new RuntimeException("Retired assets cannot be transferred");
        }

        if (transfer.getToDepartment() == null
                || transfer.getToDepartment().isBlank()) {
            throw new IllegalArgumentException("Destination department is required");
        }

        if (transfer.getToLocation() == null
                || transfer.getToLocation().isBlank()) {
            throw new IllegalArgumentException("Destination location is required");
        }

        transfer.setAssetId(assetId);
        transfer.setFromDepartment(asset.getDepartment());
        transfer.setFromLocation(asset.getLocation());

        if (transfer.getTransferDate() == null) {
            transfer.setTransferDate(LocalDateTime.now());
        }

        asset.setDepartment(transfer.getToDepartment());
        asset.setLocation(transfer.getToLocation());

        transferRepository.save(transfer);
        assetRepository.save(asset);

        return transfer;
    }
}
