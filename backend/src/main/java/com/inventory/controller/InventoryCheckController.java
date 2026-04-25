package com.inventory.controller;

import com.inventory.dto.*;
import com.inventory.model.InventoryCheck;
import com.inventory.model.InventoryCheckItem;
import com.inventory.service.InventoryCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/checks")
public class InventoryCheckController {

    @Autowired
    private InventoryCheckService inventoryCheckService;

    @GetMapping
    public Result<List<InventoryCheck>> findAll() {
        return Result.success(inventoryCheckService.findAll());
    }

    @GetMapping("/{id}")
    public Result<InventoryCheck> findById(@PathVariable Long id) {
        InventoryCheck check = inventoryCheckService.findById(id);
        if (check == null) {
            return Result.error(404, "盘点单不存在");
        }
        return Result.success(check);
    }

    @GetMapping("/{id}/items")
    public Result<List<InventoryCheckItem>> findItemsByCheckId(@PathVariable Long id) {
        return Result.success(inventoryCheckService.findItemsByCheckId(id));
    }

    @PostMapping
    public Result<InventoryCheck> create(@RequestBody CreateCheckRequest request) {
        try {
            InventoryCheck check = inventoryCheckService.createCheck(request);
            return Result.success(check);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/start")
    public Result<InventoryCheck> start(@PathVariable Long id) {
        try {
            InventoryCheck check = inventoryCheckService.startCheck(id);
            return Result.success(check);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/actual-qty")
    public Result<InventoryCheckItem> updateActualQty(@RequestBody UpdateInventoryRequest request) {
        try {
            InventoryCheckItem item = inventoryCheckService.updateActualQty(request);
            return Result.success(item);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/submit")
    public Result<InventoryCheck> submit(@PathVariable Long id) {
        try {
            InventoryCheck check = inventoryCheckService.submitCheck(id);
            return Result.success(check);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/review")
    public Result<InventoryCheck> review(@RequestBody ReviewRequest request) {
        try {
            InventoryCheck check = inventoryCheckService.reviewCheck(request);
            return Result.success(check);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/cancel")
    public Result<InventoryCheck> cancel(@PathVariable Long id) {
        try {
            InventoryCheck check = inventoryCheckService.cancelCheck(id);
            return Result.success(check);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
