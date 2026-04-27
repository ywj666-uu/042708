package com.logistics.warehouse.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class ReplenishmentPlanDTO {

    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @NotNull(message = "计划数量不能为空")
    private Integer planQuantity;

    private LocalDate planDate;
    private LocalDate expectedArrivalDate;
    private Long supplierId;
    private String supplierName;
    private String remarks;
    private Integer priority;
}
