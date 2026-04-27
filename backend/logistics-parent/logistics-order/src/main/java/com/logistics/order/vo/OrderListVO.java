package com.logistics.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderListVO {
    private Long id;
    private String orderNo;
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private Integer orderType;
    private Integer orderStatus;
    private Integer deliveryStatus;
    private BigDecimal totalQuantity;
    private BigDecimal totalAmount;
    private BigDecimal freightFee;
    private BigDecimal discountAmount;
    private BigDecimal payableAmount;
    private LocalDateTime expectDeliveryTime;
    private LocalDateTime actualDeliveryTime;
    private String driverName;
    private String driverPhone;
    private String vehicleNo;
    private LocalDateTime createTime;
    private String remark;
}
