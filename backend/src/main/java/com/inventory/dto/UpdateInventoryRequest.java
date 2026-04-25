package com.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateInventoryRequest {
    @NotNull(message = "盘点单ID不能为空")
    private Long checkId;
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    @NotNull(message = "实际库存不能为空")
    private BigDecimal actualQty;
}
