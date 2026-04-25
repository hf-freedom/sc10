package com.inventory.controller;

import com.inventory.dto.Result;
import com.inventory.model.Warehouse;
import com.inventory.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {

    @Autowired
    private WarehouseService warehouseService;

    @GetMapping
    public Result<List<Warehouse>> findAll() {
        return Result.success(warehouseService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Warehouse> findById(@PathVariable Long id) {
        Warehouse warehouse = warehouseService.findById(id);
        if (warehouse == null) {
            return Result.error(404, "仓库不存在");
        }
        return Result.success(warehouse);
    }

    @PostMapping
    public Result<Warehouse> create(@RequestBody Warehouse warehouse) {
        return Result.success(warehouseService.create(warehouse));
    }

    @PutMapping("/{id}")
    public Result<Warehouse> update(@PathVariable Long id, @RequestBody Warehouse warehouse) {
        Warehouse updated = warehouseService.update(id, warehouse);
        if (updated == null) {
            return Result.error(404, "仓库不存在");
        }
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean deleted = warehouseService.delete(id);
        if (!deleted) {
            return Result.error(404, "仓库不存在");
        }
        return Result.success();
    }
}
