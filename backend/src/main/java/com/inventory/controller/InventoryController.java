package com.inventory.controller;

import com.inventory.dto.Result;
import com.inventory.model.Inventory;
import com.inventory.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventories")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping
    public Result<List<Inventory>> findAll(
            @RequestParam(required = false) Long warehouseId
    ) {
        List<Inventory> inventories;
        if (warehouseId != null) {
            inventories = inventoryService.findByWarehouseId(warehouseId);
        } else {
            inventories = inventoryService.findAll();
        }
        return Result.success(inventories);
    }

    @GetMapping("/{id}")
    public Result<Inventory> findById(@PathVariable Long id) {
        Inventory inventory = inventoryService.findById(id);
        if (inventory == null) {
            return Result.error(404, "库存不存在");
        }
        return Result.success(inventory);
    }

    @GetMapping("/warehouse/{warehouseId}/product/{productId}")
    public Result<Inventory> findByWarehouseAndProduct(
            @PathVariable Long warehouseId,
            @PathVariable Long productId
    ) {
        Inventory inventory = inventoryService.findByWarehouseAndProduct(warehouseId, productId);
        if (inventory == null) {
            return Result.error(404, "库存不存在");
        }
        return Result.success(inventory);
    }

    @PostMapping
    public Result<Inventory> create(@RequestBody Inventory inventory) {
        Inventory created = inventoryService.create(inventory);
        if (created == null) {
            return Result.error("该仓库商品库存已存在");
        }
        return Result.success(created);
    }
}
