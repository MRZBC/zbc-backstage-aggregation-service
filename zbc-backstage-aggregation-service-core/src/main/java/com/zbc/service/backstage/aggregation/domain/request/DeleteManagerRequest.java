package com.zbc.service.backstage.aggregation.domain.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class DeleteManagerRequest implements Serializable {

    /**
     * 后台用户编号
     */
    private String managerNo;

}
