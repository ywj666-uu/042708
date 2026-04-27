package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wh_product")
public class Product extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long tenantId;
    private String productCode;
    private String productName;
    private String productType;
    private String specification;
    private String unit;
    private BigDecimal weight;
    private BigDecimal volume;
    private Integer minStock;
    private Integer maxStock;
    private Integer safetyStock;
    private Integer replenishThreshold;
    private Integer replenishQuantity;
    private Integer abcCategory;
    private Integer turnoverLevel;
    private Integer status;
    private String description;
}
