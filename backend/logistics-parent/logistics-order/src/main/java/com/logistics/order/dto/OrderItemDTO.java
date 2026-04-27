package com.logistics.order.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class OrderItemDTO {

    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @NotBlank(message = "商品编码不能为空")
    private String productCode;

    @NotBlank(message = "商品名称不能为空")
    private String productName;

    private String specification;

    @NotBlank(message = "单位不能为空")
    private String unit;

    @NotNull(message = "数量不能为空")
    private BigDecimal quantity;

    private BigDecimal unitPrice;
    private BigDecimal weight;
    private BigDecimal volume;
    private String batchNo;
    private String remark;
}
