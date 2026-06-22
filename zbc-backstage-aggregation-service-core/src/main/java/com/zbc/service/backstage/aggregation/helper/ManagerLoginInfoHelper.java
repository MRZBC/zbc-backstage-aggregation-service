package com.zbc.service.backstage.aggregation.helper;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import com.zbc.service.backstage.aggregation.domain.model.ManagerLoginInfo;
import com.zbc.service.user.domain.dto.ManagerDTO;

/**
 * Manager登录信息助手
 *
 * @author admin
 * @date 2025/02/19
 */
public class ManagerLoginInfoHelper {

    /**
     * 获取登录者信息
     *
     * @return {@link ManagerDTO }
     */
    public static ManagerLoginInfo get() {
        SaSession session = StpUtil.getSession();
        String managerNo = session.getLoginId().toString();
        return (ManagerLoginInfo) StpUtil.getSession().get(managerNo);
    }

    /**
     * 获取登录者id
     *
     * @return {@link String }
     */
    public static String getManagerNo() {
        SaSession session = StpUtil.getSession();
        return session.getLoginId().toString();
    }
}
