package com.logistics.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_tenant")
public class SysTenant extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String tenantName;
    private String tenantCode;
    private String contactPerson;
    private String contactPhone;
    private String address;
    private Integer status;
    private LocalDate expireDate;
    private Integer maxUsers;
    private Integer maxStorage;
    private String description;
}
