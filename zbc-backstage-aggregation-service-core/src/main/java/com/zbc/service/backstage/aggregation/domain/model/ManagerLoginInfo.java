package com.zbc.service.backstage.aggregation.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManagerLoginInfo {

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
}
