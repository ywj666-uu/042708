package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wh_warehouse")
public class Warehouse extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String warehouseCode;
    private String warehouseName;
    private Long tenantId;
    private String address;
    private String province;
    private String city;
    private String district;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer totalCapacity;
    private Integer usedCapacity;
    private String contactPerson;
    private String contactPhone;
    private Integer warehouseType;
    private Integer status;
    private String description;
}
