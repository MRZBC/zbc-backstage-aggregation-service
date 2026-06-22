package com.zbc.service.backstage.aggregation.domain.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class APIUserLoginRequest implements Serializable {

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 密码
     */
    private String password;

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 签名串
     */
    private String sig;

    /**
     * 请求唯一标识
     */
    private String token;

    /**
     * 场景标识
     */
    private String scene;
}
