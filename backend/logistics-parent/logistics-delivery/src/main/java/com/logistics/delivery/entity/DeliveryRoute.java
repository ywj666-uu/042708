package com.logistics.delivery.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dl_delivery_route")
public class DeliveryRoute extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long tenantId;
    private String routeNo;
    private LocalDate routeDate;
    private Long vehicleId;
    private String vehicleNo;
    private Long driverId;
    private String driverName;
    private String driverPhone;
    private Long warehouseId;
    private Integer totalOrderCount;
    private BigDecimal totalWeight;
    private BigDecimal totalVolume;
    private Double totalDistance;
    private Integer status;
    private LocalDateTime planDepartureTime;
    private LocalDateTime actualDepartureTime;
    private LocalDateTime actualReturnTime;
    private String remark;
}
