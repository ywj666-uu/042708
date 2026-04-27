package com.logistics.system.vo;

import lombok.Data;

import java.util.List;

@Data
public class MenuTreeVO {
    private Long id;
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
    private List<MenuTreeVO> children;
}
