package com.zbc.service.backstage.aggregation.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManagerVO {

    /**
     * 客户经理编号
     */
    private String managerNo;

    /**
     * 用户名
     */
    private String username;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 客户经理邀请码
     */
    private String managerInviteCode;

    /**
     * 令牌名称
     */
    private String tokenName;

    /**
     * 令牌
     */
    private String token;
}
