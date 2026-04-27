package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wh_location")
public class Location extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long warehouseId;
    private Long shelfId;
    private String locationCode;
    private Integer rowNum;
    private Integer colNum;
    private Integer locationType;
    private Integer maxCapacity;
    private Integer currentCapacity;
    private Integer status;
    private Double priority;
    private Double accessibility;
}
