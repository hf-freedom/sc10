package com.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewRequest {
    @NotNull(message = "盘点单ID不能为空")
    private Long checkId;
    @NotEmpty(message = "复核人不能为空")
    private String reviewer;
    private Boolean approved;
    private String comment;
}
