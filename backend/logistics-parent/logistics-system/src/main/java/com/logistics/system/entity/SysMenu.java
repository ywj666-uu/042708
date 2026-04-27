package com.logistics.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.logistics.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String menuName;
    private String menuCode;
    private Long parentId;
    private String path;
    private String component;
    private String icon;
    private Integer menuType;
    private Integer sort;
    private Integer status;
    private String permission;
    private Integer visible;
}
