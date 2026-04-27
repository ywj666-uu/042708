package com.logistics.delivery.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dl_vehicle")
public class Vehicle extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long tenantId;
    private String vehicleNo;
    private String vehicleName;
    private String vehicleType;
    private BigDecimal maxWeight;
    private BigDecimal maxVolume;
    private Integer maxOrderCount;
    private String driverId;
    private String driverName;
    private String driverPhone;
    private Integer status;
    private BigDecimal currentLatitude;
    private BigDecimal currentLongitude;
    private String location;
    private String remark;
}
