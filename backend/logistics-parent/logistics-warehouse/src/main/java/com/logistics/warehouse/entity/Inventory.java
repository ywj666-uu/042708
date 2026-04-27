package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wh_inventory")
public class Inventory extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long warehouseId;
    private Long locationId;
    private Long productId;
    private String batchNo;
    private Integer quantity;
    private Integer lockedQuantity;
    private Integer availableQuantity;
    private BigDecimal unitCost;
    private BigDecimal totalCost;
    private LocalDateTime productionDate;
    private LocalDateTime expiryDate;
    private Integer inventoryStatus;
    private Long lastInboundId;
    private Long lastOutboundId;
    private LocalDateTime lastInboundTime;
    private LocalDateTime lastOutboundTime;
}
