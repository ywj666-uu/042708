package com.logistics.warehouse.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wh_shelf")
public class Shelf extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long warehouseId;
    private String shelfCode;
    private String shelfName;
    private Integer shelfType;
    private Integer rows;
    private Integer columns;
    private Integer totalLocations;
    private Integer usedLocations;
    private Integer zone;
    private Integer status;
    private String description;
}
