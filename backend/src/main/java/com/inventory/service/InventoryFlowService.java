package com.inventory.service;

import com.inventory.model.InventoryFlow;
import com.inventory.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class InventoryFlowService {

    @Autowired
    private DataStore dataStore;

    public List<InventoryFlow> findAll() {
        return new ArrayList<>(dataStore.getFlowList());
    }

    public List<InventoryFlow> findByWarehouseId(Long warehouseId) {
        List<InventoryFlow> result = new ArrayList<>();
        for (InventoryFlow flow : dataStore.getFlowList()) {
            if (warehouseId.equals(flow.getWarehouseId())) {
                result.add(flow);
            }
        }
        return result;
    }

    public List<InventoryFlow> findByProductId(Long productId) {
        List<InventoryFlow> result = new ArrayList<>();
        for (InventoryFlow flow : dataStore.getFlowList()) {
            if (productId.equals(flow.getProductId())) {
                result.add(flow);
            }
        }
        return result;
    }

    public List<InventoryFlow> findByWarehouseAndProduct(Long warehouseId, Long productId) {
        List<InventoryFlow> result = new ArrayList<>();
        for (InventoryFlow flow : dataStore.getFlowList()) {
            if (warehouseId.equals(flow.getWarehouseId()) && productId.equals(flow.getProductId())) {
                result.add(flow);
            }
        }
        return result;
    }

    public InventoryFlow findById(Long id) {
        return dataStore.getFlows().get(id);
    }

    public InventoryFlow createFlow(
            Long warehouseId,
            Long productId,
            Long checkId,
            String flowType,
            BigDecimal beforeQty,
            BigDecimal afterQty,
            BigDecimal changeQty,
            String remark,
            String operator
    ) {
        InventoryFlow flow = InventoryFlow.builder()
                .id(dataStore.nextFlowId())
                .flowNo(dataStore.generateFlowNo())
                .warehouseId(warehouseId)
                .productId(productId)
                .checkId(checkId)
                .flowType(flowType)
                .beforeQty(beforeQty)
                .afterQty(afterQty)
                .changeQty(changeQty)
                .remark(remark)
                .operator(operator)
                .createTime(LocalDateTime.now())
                .build();

        dataStore.getFlows().put(flow.getId(), flow);
        dataStore.getFlowList().add(0, flow);
        return flow;
    }
}
