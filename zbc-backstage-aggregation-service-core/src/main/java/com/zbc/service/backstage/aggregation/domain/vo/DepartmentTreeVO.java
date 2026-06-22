package com.zbc.service.backstage.aggregation.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentTreeVO {

    /**
     * 部门编号
     */
    private String departmentNo;

    /**
     * 部门名称
     */
    private String departmentName;

    /**
     * 上级部门
     */
    private String parentId;

    /**
     * 顺序
     */
    private Integer sort;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 部门列表
     */
    private List<DepartmentTreeVO> children;
}
