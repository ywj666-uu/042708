package com.logistics.order.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderCreateDTO {

    @NotBlank(message = "客户名称不能为空")
    private String customerName;

    @NotBlank(message = "客户电话不能为空")
    private String customerPhone;

    @NotBlank(message = "客户地址不能为空")
    private String customerAddress;

    private BigDecimal longitude;
    private BigDecimal latitude;

    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    private Integer orderType;
    private LocalDateTime expectDeliveryTime;

    private BigDecimal freightFee;
    private BigDecimal discountAmount;

    @NotEmpty(message = "订单明细不能为空")
    private List<OrderItemDTO> items;

    private String remark;
}
