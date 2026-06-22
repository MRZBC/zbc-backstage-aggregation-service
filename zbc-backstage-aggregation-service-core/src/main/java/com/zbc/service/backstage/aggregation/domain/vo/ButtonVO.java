package com.zbc.service.backstage.aggregation.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class ButtonVO {

    /**
     * 菜单编号
     */
    private String menuNo;

    /**
     * 名称
     */
    private String title;

    /**
     * 子
     */
    private List<ButtonVO> children;
}
