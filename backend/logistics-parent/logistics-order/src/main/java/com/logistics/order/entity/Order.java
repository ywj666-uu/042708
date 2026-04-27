package com.logistics.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_order")
public class Order extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String orderNo;
    private Long tenantId;
    private Long userId;
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Long warehouseId;
    private Integer orderType;
    private Integer orderStatus;
    private Integer deliveryStatus;
    private BigDecimal totalQuantity;
    private BigDecimal totalWeight;
    private BigDecimal totalVolume;
    private BigDecimal totalAmount;
    private BigDecimal freightFee;
    private BigDecimal discountAmount;
    private BigDecimal payableAmount;
    private LocalDateTime expectDeliveryTime;
    private LocalDateTime actualDeliveryTime;
    private Long deliveryId;
    private Long driverId;
    private String driverName;
    private String driverPhone;
    private Long vehicleId;
    private String vehicleNo;
    private String remark;
}
