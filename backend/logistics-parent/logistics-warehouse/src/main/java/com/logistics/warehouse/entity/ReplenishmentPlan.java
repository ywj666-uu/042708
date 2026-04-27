package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wh_replenishment_plan")
public class ReplenishmentPlan extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long warehouseId;
    private Long productId;
    private String productCode;
    private String productName;
    private Integer planQuantity;
    private Integer receivedQuantity;
    private Integer status;
    private LocalDate planDate;
    private LocalDate expectedArrivalDate;
    private Long supplierId;
    private String supplierName;
    private String remarks;
    private Integer priority;
}
