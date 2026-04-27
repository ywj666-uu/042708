package com.logistics.delivery.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dl_delivery_task")
public class DeliveryTask extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long tenantId;
    private String taskNo;
    private Long orderId;
    private String orderNo;
    private Long warehouseId;
    private Long vehicleId;
    private String vehicleNo;
    private Long driverId;
    private String driverName;
    private String driverPhone;
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private BigDecimal totalWeight;
    private BigDecimal totalVolume;
    private Integer priority;
    private Integer status;
    private LocalDateTime planDeliveryTime;
    private LocalDateTime actualDepartureTime;
    private LocalDateTime actualArrivalTime;
    private LocalDateTime signTime;
    private Integer routeOrder;
    private Double distance;
    private String remark;
}
