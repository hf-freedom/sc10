package com.inventory.controller;

import com.inventory.dto.Result;
import com.inventory.model.InventoryFlow;
import com.inventory.service.InventoryFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flows")
public class InventoryFlowController {

    @Autowired
    private InventoryFlowService inventoryFlowService;

    @GetMapping
    public Result<List<InventoryFlow>> findAll(
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId
    ) {
        List<InventoryFlow> flows;
        if (warehouseId != null && productId != null) {
            flows = inventoryFlowService.findByWarehouseAndProduct(warehouseId, productId);
        } else if (warehouseId != null) {
            flows = inventoryFlowService.findByWarehouseId(warehouseId);
        } else if (productId != null) {
            flows = inventoryFlowService.findByProductId(productId);
        } else {
            flows = inventoryFlowService.findAll();
        }
        return Result.success(flows);
    }

    @GetMapping("/{id}")
    public Result<InventoryFlow> findById(@PathVariable Long id) {
        InventoryFlow flow = inventoryFlowService.findById(id);
        if (flow == null) {
            return Result.error(404, "库存流水不存在");
        }
        return Result.success(flow);
    }
}
