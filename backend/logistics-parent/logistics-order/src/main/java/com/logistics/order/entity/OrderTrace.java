package com.logistics.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_order_trace")
public class OrderTrace extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long orderId;
    private String orderNo;
    private Integer traceType;
    private String traceCode;
    private String traceName;
    private String description;
    private Long operatorId;
    private String operatorName;
    private LocalDateTime operateTime;
    private String location;
    private Double longitude;
    private Double latitude;
    private String remark;
}
