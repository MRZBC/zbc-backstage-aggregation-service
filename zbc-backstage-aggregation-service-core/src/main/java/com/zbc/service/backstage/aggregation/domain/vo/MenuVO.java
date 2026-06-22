package com.zbc.service.backstage.aggregation.domain.vo;

import com.zbc.service.backstage.aggregation.domain.model.Meta;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MenuVO {

    /**
     * 菜单信息
     */
    private Meta meta;

    /**
     * 页面跳转路径
     */
    private String path;

    /**
     * 页面存放路径
     */
    private String component;

    /**
     * 路由
     */
    private String name;

    /**
     * 父菜单ID
     */
    private String parentId;

    /**
     * 显示顺序
     */
    private Integer sort;

    /**
     * BUTTON-按钮 CATALOGUE-目录 MENU-菜单
     */
    private String menuType;

    /**
     * 备注
     */
    private String remark;

    /**
     * 菜单列表
     */
    private List<MenuVO> children = new ArrayList<>();  // 用于挂载子节点

}
