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
public class Inventory {
    private Long id;
    private Long warehouseId;
    private Long productId;
    private BigDecimal systemQty;
    private Boolean frozen;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
