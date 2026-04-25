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
public class InventoryCheckItem {
    private Long id;
    private Long checkId;
    private Long warehouseId;
    private Long productId;
    private BigDecimal systemQty;
    private BigDecimal actualQty;
    private BigDecimal difference;
    private String differenceType;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
