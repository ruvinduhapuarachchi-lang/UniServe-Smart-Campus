
package com.uniasset.controller;

import com.uniasset.entity.AssetTransfer;
import com.uniasset.service.AssetTransferService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/assets")
@CrossOrigin(origins = "*")
public class AssetTransferController {

    private final AssetTransferService transferService;

    public AssetTransferController(AssetTransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/{id}/transfer")
    public AssetTransfer transferAsset(
            @PathVariable int id,
            @RequestBody AssetTransfer transfer) {

        return transferService.transferAsset(id, transfer);
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleTransferException(RuntimeException exception) {
        return exception.getMessage();
    }
}
