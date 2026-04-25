package com.inventory.service;

import com.inventory.dto.CreateCheckRequest;
import com.inventory.dto.ReviewRequest;
import com.inventory.dto.UpdateInventoryRequest;
import com.inventory.model.*;
import com.inventory.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InventoryCheckService {

    private static final BigDecimal DIFFERENCE_THRESHOLD = new BigDecimal("10.00");

    @Autowired
    private DataStore dataStore;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private InventoryFlowService inventoryFlowService;

    public List<InventoryCheck> findAll() {
        return new ArrayList<>(dataStore.getChecks().values());
    }

    public InventoryCheck findById(Long id) {
        return dataStore.getChecks().get(id);
    }

    public List<InventoryCheckItem> findItemsByCheckId(Long checkId) {
        List<InventoryCheckItem> items = dataStore.getCheckItems().get(checkId);
        return items != null ? items : new ArrayList<>();
    }

    public InventoryCheck createCheck(CreateCheckRequest request) {
        Warehouse warehouse = dataStore.getWarehouses().get(request.getWarehouseId());
        if (warehouse == null) {
            throw new RuntimeException("仓库不存在");
        }

        List<Long> productIds = request.getProductIds();
        if (productIds == null || productIds.isEmpty()) {
            productIds = dataStore.getProducts().keySet().stream()
                    .filter(id -> inventoryService.findByWarehouseAndProduct(request.getWarehouseId(), id) != null)
                    .collect(Collectors.toList());
        }

        if (productIds.isEmpty()) {
            throw new RuntimeException("没有可盘点的商品");
        }

        for (Long productId : productIds) {
            if (inventoryService.isFrozen(request.getWarehouseId(), productId)) {
                Product product = dataStore.getProducts().get(productId);
                throw new RuntimeException("商品[" + (product != null ? product.getName() : productId) + "]已被冻结，无法盘点");
            }
        }

        InventoryCheck check = InventoryCheck.builder()
                .id(dataStore.nextCheckId())
                .checkNo(dataStore.generateCheckNo())
                .warehouseId(request.getWarehouseId())
                .productIds(productIds)
                .creator(request.getCreator() != null ? request.getCreator() : "system")
                .status("DRAFT")
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        dataStore.getChecks().put(check.getId(), check);
        dataStore.getCheckIndex().put(check.getCheckNo(), check);

        List<InventoryCheckItem> items = new ArrayList<>();
        for (Long productId : productIds) {
            Inventory inventory = inventoryService.findByWarehouseAndProduct(request.getWarehouseId(), productId);
            InventoryCheckItem item = InventoryCheckItem.builder()
                    .id(dataStore.nextCheckItemId())
                    .checkId(check.getId())
                    .warehouseId(request.getWarehouseId())
                    .productId(productId)
                    .systemQty(inventory != null ? inventory.getSystemQty() : BigDecimal.ZERO)
                    .actualQty(null)
                    .difference(null)
                    .differenceType(null)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();
            items.add(item);
            dataStore.getCheckItemMap().put(item.getId(), item);
        }
        dataStore.getCheckItems().put(check.getId(), items);

        return check;
    }

    public InventoryCheck startCheck(Long checkId) {
        InventoryCheck check = dataStore.getChecks().get(checkId);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        if (!"DRAFT".equals(check.getStatus())) {
            throw new RuntimeException("只有草稿状态可以开始盘点");
        }

        for (Long productId : check.getProductIds()) {
            inventoryService.freezeInventory(check.getWarehouseId(), productId);
        }

        check.setStatus("IN_PROGRESS");
        check.setUpdateTime(LocalDateTime.now());
        return check;
    }

    public InventoryCheckItem updateActualQty(UpdateInventoryRequest request) {
        InventoryCheck check = dataStore.getChecks().get(request.getCheckId());
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        if (!"IN_PROGRESS".equals(check.getStatus())) {
            throw new RuntimeException("只有盘点中状态可以录入实际库存");
        }

        List<InventoryCheckItem> items = dataStore.getCheckItems().get(request.getCheckId());
        if (items == null) {
            throw new RuntimeException("盘点单明细不存在");
        }

        InventoryCheckItem targetItem = null;
        for (InventoryCheckItem item : items) {
            if (request.getProductId().equals(item.getProductId())) {
                targetItem = item;
                break;
            }
        }

        if (targetItem == null) {
            throw new RuntimeException("该商品不在当前盘点范围内");
        }

        targetItem.setActualQty(request.getActualQty());
        calculateDifference(targetItem);
        targetItem.setUpdateTime(LocalDateTime.now());

        return targetItem;
    }

    private void calculateDifference(InventoryCheckItem item) {
        if (item.getActualQty() == null) {
            item.setDifference(null);
            item.setDifferenceType(null);
            return;
        }

        BigDecimal systemQty = item.getSystemQty() != null ? item.getSystemQty() : BigDecimal.ZERO;
        BigDecimal difference = item.getActualQty().subtract(systemQty);
        item.setDifference(difference);

        if (difference.compareTo(BigDecimal.ZERO) > 0) {
            item.setDifferenceType("PROFIT");
        } else if (difference.compareTo(BigDecimal.ZERO) < 0) {
            item.setDifferenceType("LOSS");
        } else {
            item.setDifferenceType("NO_DIFFERENCE");
        }
    }

    public InventoryCheck submitCheck(Long checkId) {
        InventoryCheck check = dataStore.getChecks().get(checkId);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        if (!"IN_PROGRESS".equals(check.getStatus())) {
            throw new RuntimeException("只有盘点中状态可以提交");
        }

        List<InventoryCheckItem> items = dataStore.getCheckItems().get(checkId);
        if (items == null || items.isEmpty()) {
            throw new RuntimeException("盘点单无明细");
        }

        for (InventoryCheckItem item : items) {
            if (item.getActualQty() == null) {
                Product product = dataStore.getProducts().get(item.getProductId());
                throw new RuntimeException("商品[" + (product != null ? product.getName() : item.getProductId()) + "]未录入实际库存");
            }
        }

        boolean needReview = false;
        for (InventoryCheckItem item : items) {
            if (item.getDifference() != null && 
                item.getDifference().abs().compareTo(DIFFERENCE_THRESHOLD) > 0) {
                needReview = true;
                break;
            }
        }

        if (needReview) {
            check.setStatus("PENDING_REVIEW");
        } else {
            check.setStatus("COMPLETED");
            adjustInventoryAndGenerateFlow(check, items);
        }
        check.setUpdateTime(LocalDateTime.now());

        return check;
    }

    public InventoryCheck reviewCheck(ReviewRequest request) {
        InventoryCheck check = dataStore.getChecks().get(request.getCheckId());
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        if (!"PENDING_REVIEW".equals(check.getStatus())) {
            throw new RuntimeException("只有待复核状态可以复核");
        }

        check.setReviewer(request.getReviewer());
        check.setReviewComment(request.getComment());
        check.setReviewTime(LocalDateTime.now());

        if (Boolean.TRUE.equals(request.getApproved())) {
            check.setStatus("COMPLETED");
            List<InventoryCheckItem> items = dataStore.getCheckItems().get(check.getId());
            adjustInventoryAndGenerateFlow(check, items);
        } else {
            check.setStatus("IN_PROGRESS");
        }
        check.setUpdateTime(LocalDateTime.now());

        return check;
    }

    public InventoryCheck cancelCheck(Long checkId) {
        InventoryCheck check = dataStore.getChecks().get(checkId);
        if (check == null) {
            throw new RuntimeException("盘点单不存在");
        }
        if ("COMPLETED".equals(check.getStatus())) {
            throw new RuntimeException("已完成的盘点单无法取消");
        }
        if ("CANCELLED".equals(check.getStatus())) {
            throw new RuntimeException("盘点单已取消");
        }

        for (Long productId : check.getProductIds()) {
            inventoryService.unfreezeInventory(check.getWarehouseId(), productId);
        }

        check.setStatus("CANCELLED");
        check.setUpdateTime(LocalDateTime.now());
        return check;
    }

    private void adjustInventoryAndGenerateFlow(InventoryCheck check, List<InventoryCheckItem> items) {
        if (items == null) {
            return;
        }

        for (InventoryCheckItem item : items) {
            if (item.getDifference() == null || item.getDifference().compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }

            Inventory inventory = inventoryService.findByWarehouseAndProduct(item.getWarehouseId(), item.getProductId());
            if (inventory == null) {
                continue;
            }

            BigDecimal beforeQty = inventory.getSystemQty();
            BigDecimal afterQty = item.getActualQty();
            BigDecimal changeQty = item.getDifference();

            inventory.setSystemQty(afterQty);
            inventory.setFrozen(false);
            inventory.setUpdateTime(LocalDateTime.now());

            String flowType;
            String remark;
            if (changeQty.compareTo(BigDecimal.ZERO) > 0) {
                flowType = "CHECK_PROFIT";
                remark = "盘盈调整，盘点单号：" + check.getCheckNo();
            } else {
                flowType = "CHECK_LOSS";
                remark = "盘亏调整，盘点单号：" + check.getCheckNo();
            }

            inventoryFlowService.createFlow(
                    item.getWarehouseId(),
                    item.getProductId(),
                    check.getId(),
                    flowType,
                    beforeQty,
                    afterQty,
                    changeQty,
                    remark,
                    check.getReviewer() != null ? check.getReviewer() : check.getCreator()
            );
        }
    }
}
