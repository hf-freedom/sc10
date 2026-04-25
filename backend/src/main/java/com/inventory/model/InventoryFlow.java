package com.inventory.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryFlow {
    private Long id;
    private String flowNo;
    private Long warehouseId;
    private Long productId;
    private Long checkId;
    private String flowType;
    private BigDecimal beforeQty;
    private BigDecimal afterQty;
    private BigDecimal changeQty;
    private String remark;
    private String operator;
    private LocalDateTime createTime;
}
