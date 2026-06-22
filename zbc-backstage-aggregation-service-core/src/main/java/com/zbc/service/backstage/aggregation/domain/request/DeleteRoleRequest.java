package com.zbc.service.backstage.aggregation.domain.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class DeleteRoleRequest implements Serializable {

    /**
     * 角色编号
     */
    private String roleNo;

}
