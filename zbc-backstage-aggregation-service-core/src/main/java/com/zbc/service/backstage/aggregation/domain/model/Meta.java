package com.zbc.service.backstage.aggregation.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Meta {

    /**
     * 菜单编号
     */
    private String menuNo;

    /**
     * 名称
     */
    private String title;

    /**
     * 图标
     */
    private String icon;

}
