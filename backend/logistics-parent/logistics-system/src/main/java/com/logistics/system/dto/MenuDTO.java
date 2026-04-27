package com.logistics.system.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class MenuDTO {

    @NotBlank(message = "菜单名称不能为空")
    private String menuName;

    @NotBlank(message = "菜单编码不能为空")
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
