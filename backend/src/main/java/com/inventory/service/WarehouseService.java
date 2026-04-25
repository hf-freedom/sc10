package com.inventory.service;

import com.inventory.model.Warehouse;
import com.inventory.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class WarehouseService {

    @Autowired
    private DataStore dataStore;

    public List<Warehouse> findAll() {
        return new ArrayList<>(dataStore.getWarehouses().values());
    }

    public Warehouse findById(Long id) {
        return dataStore.getWarehouses().get(id);
    }

    public Warehouse create(Warehouse warehouse) {
        warehouse.setId(dataStore.nextWarehouseId());
        warehouse.setCreateTime(LocalDateTime.now());
        warehouse.setUpdateTime(LocalDateTime.now());
        if (warehouse.getStatus() == null) {
            warehouse.setStatus(1);
        }
        dataStore.getWarehouses().put(warehouse.getId(), warehouse);
        return warehouse;
    }

    public Warehouse update(Long id, Warehouse warehouse) {
        Warehouse existing = dataStore.getWarehouses().get(id);
        if (existing == null) {
            return null;
        }
        if (warehouse.getName() != null) {
            existing.setName(warehouse.getName());
        }
        if (warehouse.getStatus() != null) {
            existing.setStatus(warehouse.getStatus());
        }
        existing.setUpdateTime(LocalDateTime.now());
        return existing;
    }

    public boolean delete(Long id) {
        return dataStore.getWarehouses().remove(id) != null;
    }
}
