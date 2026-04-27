package com.logistics.warehouse.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReplenishmentSuggestionVO {
    private Long productId;
    private String productCode;
    private String productName;
    private Integer currentQuantity;
    private Integer minStock;
    private Integer safetyStock;
    private Integer replenishThreshold;
    private Integer suggestedQuantity;
    private Integer priority;
    private Integer abcCategory;
    private Integer turnoverLevel;
    private Long warehouseId;
    private LocalDateTime generateTime;
}
