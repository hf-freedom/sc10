package com.inventory.store;

import com.inventory.model.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class DataStore {
    private final AtomicLong warehouseId = new AtomicLong(1);
    private final AtomicLong productId = new AtomicLong(1);
    private final AtomicLong inventoryId = new AtomicLong(1);
    private final AtomicLong checkId = new AtomicLong(1);
    private final AtomicLong checkItemId = new AtomicLong(1);
    private final AtomicLong flowId = new AtomicLong(1);

    private final Map<Long, Warehouse> warehouses = new ConcurrentHashMap<>();
    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final Map<Long, Inventory> inventories = new ConcurrentHashMap<>();
    private final Map<String, Inventory> inventoryIndex = new ConcurrentHashMap<>();
    private final Map<Long, InventoryCheck> checks = new ConcurrentHashMap<>();
    private final Map<String, InventoryCheck> checkIndex = new ConcurrentHashMap<>();
    private final Map<Long, List<InventoryCheckItem>> checkItems = new ConcurrentHashMap<>();
    private final Map<Long, InventoryCheckItem> checkItemMap = new ConcurrentHashMap<>();
    private final Map<Long, InventoryFlow> flows = new ConcurrentHashMap<>();
    private final List<InventoryFlow> flowList = new ArrayList<>();

    public DataStore() {
        initSampleData();
    }

    private void initSampleData() {
        Warehouse w1 = Warehouse.builder()
                .id(warehouseId.getAndIncrement())
                .name("主仓库")
                .status(1)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        warehouses.put(w1.getId(), w1);

        Warehouse w2 = Warehouse.builder()
                .id(warehouseId.getAndIncrement())
                .name("备用仓库")
                .status(1)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        warehouses.put(w2.getId(), w2);

        Product p1 = Product.builder()
                .id(productId.getAndIncrement())
                .name("苹果")
                .spec("红富士")
                .unit("斤")
                .status(1)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        products.put(p1.getId(), p1);

        Product p2 = Product.builder()
                .id(productId.getAndIncrement())
                .name("香蕉")
                .spec("进口")
                .unit("斤")
                .status(1)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        products.put(p2.getId(), p2);

        Product p3 = Product.builder()
                .id(productId.getAndIncrement())
                .name("橘子")
                .spec("蜜桔")
                .unit("斤")
                .status(1)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        products.put(p3.getId(), p3);

        Inventory inv1 = Inventory.builder()
                .id(inventoryId.getAndIncrement())
                .warehouseId(w1.getId())
                .productId(p1.getId())
                .systemQty(new BigDecimal("100.00"))
                .frozen(false)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        inventories.put(inv1.getId(), inv1);
        inventoryIndex.put(w1.getId() + "_" + p1.getId(), inv1);

        Inventory inv2 = Inventory.builder()
                .id(inventoryId.getAndIncrement())
                .warehouseId(w1.getId())
                .productId(p2.getId())
                .systemQty(new BigDecimal("50.00"))
                .frozen(false)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        inventories.put(inv2.getId(), inv2);
        inventoryIndex.put(w1.getId() + "_" + p2.getId(), inv2);

        Inventory inv3 = Inventory.builder()
                .id(inventoryId.getAndIncrement())
                .warehouseId(w1.getId())
                .productId(p3.getId())
                .systemQty(new BigDecimal("80.00"))
                .frozen(false)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        inventories.put(inv3.getId(), inv3);
        inventoryIndex.put(w1.getId() + "_" + p3.getId(), inv3);
    }

    public Long nextWarehouseId() {
        return warehouseId.getAndIncrement();
    }

    public Long nextProductId() {
        return productId.getAndIncrement();
    }

    public Long nextInventoryId() {
        return inventoryId.getAndIncrement();
    }

    public Long nextCheckId() {
        return checkId.getAndIncrement();
    }

    public Long nextCheckItemId() {
        return checkItemId.getAndIncrement();
    }

    public Long nextFlowId() {
        return flowId.getAndIncrement();
    }

    public String generateCheckNo() {
        return "CK" + System.currentTimeMillis();
    }

    public String generateFlowNo() {
        return "FL" + System.currentTimeMillis();
    }

    public Map<Long, Warehouse> getWarehouses() {
        return warehouses;
    }

    public Map<Long, Product> getProducts() {
        return products;
    }

    public Map<Long, Inventory> getInventories() {
        return inventories;
    }

    public Map<String, Inventory> getInventoryIndex() {
        return inventoryIndex;
    }

    public Map<Long, InventoryCheck> getChecks() {
        return checks;
    }

    public Map<String, InventoryCheck> getCheckIndex() {
        return checkIndex;
    }

    public Map<Long, List<InventoryCheckItem>> getCheckItems() {
        return checkItems;
    }

    public Map<Long, InventoryCheckItem> getCheckItemMap() {
        return checkItemMap;
    }

    public Map<Long, InventoryFlow> getFlows() {
        return flows;
    }

    public List<InventoryFlow> getFlowList() {
        return flowList;
    }
}
