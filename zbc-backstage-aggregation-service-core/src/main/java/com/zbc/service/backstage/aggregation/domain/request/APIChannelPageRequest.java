package com.zbc.service.backstage.aggregation.domain.request;

import com.zbc.service.user.common.domain.base.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
public class APIChannelPageRequest extends PageRequest implements Serializable {

    /**
     * 用户名
     */
    private String username;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 分销状态 启用 ENABLE;冻结 FREEZE
     */
    private String status;
}
