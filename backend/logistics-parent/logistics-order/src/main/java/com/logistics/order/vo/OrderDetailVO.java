package com.logistics.order.vo;

import com.logistics.order.entity.OrderItem;
import com.logistics.order.entity.OrderTrace;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDetailVO {
    private Long id;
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
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<OrderItem> items;
    private List<OrderTrace> traces;
}
