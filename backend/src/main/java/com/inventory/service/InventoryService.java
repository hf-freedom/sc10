package com.inventory.service;

import com.inventory.model.Inventory;
import com.inventory.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    @Autowired
    private DataStore dataStore;

    public List<Inventory> findAll() {
        return new ArrayList<>(dataStore.getInventories().values());
    }

    public List<Inventory> findByWarehouseId(Long warehouseId) {
        return dataStore.getInventories().values().stream()
                .filter(inv -> warehouseId.equals(inv.getWarehouseId()))
                .collect(Collectors.toList());
    }

    public Inventory findById(Long id) {
        return dataStore.getInventories().get(id);
    }

    public Inventory findByWarehouseAndProduct(Long warehouseId, Long productId) {
        String key = warehouseId + "_" + productId;
        return dataStore.getInventoryIndex().get(key);
    }

    public Inventory create(Inventory inventory) {
        String key = inventory.getWarehouseId() + "_" + inventory.getProductId();
        if (dataStore.getInventoryIndex().containsKey(key)) {
            return null;
        }
        inventory.setId(dataStore.nextInventoryId());
        inventory.setCreateTime(LocalDateTime.now());
        inventory.setUpdateTime(LocalDateTime.now());
        if (inventory.getFrozen() == null) {
            inventory.setFrozen(false);
        }
        if (inventory.getSystemQty() == null) {
            inventory.setSystemQty(BigDecimal.ZERO);
        }
        dataStore.getInventories().put(inventory.getId(), inventory);
        dataStore.getInventoryIndex().put(key, inventory);
        return inventory;
    }

    public Inventory updateQty(Long warehouseId, Long productId, BigDecimal qty) {
        Inventory inventory = findByWarehouseAndProduct(warehouseId, productId);
        if (inventory == null) {
            return null;
        }
        inventory.setSystemQty(qty);
        inventory.setUpdateTime(LocalDateTime.now());
        return inventory;
    }

    public boolean freezeInventory(Long warehouseId, Long productId) {
        Inventory inventory = findByWarehouseAndProduct(warehouseId, productId);
        if (inventory == null) {
            return false;
        }
        inventory.setFrozen(true);
        inventory.setUpdateTime(LocalDateTime.now());
        return true;
    }

    public boolean unfreezeInventory(Long warehouseId, Long productId) {
        Inventory inventory = findByWarehouseAndProduct(warehouseId, productId);
        if (inventory == null) {
            return false;
        }
        inventory.setFrozen(false);
        inventory.setUpdateTime(LocalDateTime.now());
        return true;
    }

    public boolean isFrozen(Long warehouseId, Long productId) {
        Inventory inventory = findByWarehouseAndProduct(warehouseId, productId);
        return inventory != null && inventory.getFrozen();
    }
}
