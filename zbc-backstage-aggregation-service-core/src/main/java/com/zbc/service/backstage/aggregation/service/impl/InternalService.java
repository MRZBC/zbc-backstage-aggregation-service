package com.zbc.service.backstage.aggregation.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.zbc.service.backstage.aggregation.common.constants.Constant;
import com.zbc.service.backstage.aggregation.helper.ManagerLoginInfoHelper;
import com.zbc.service.user.common.domain.base.ResultStatus;
import com.zbc.service.user.service.ManagerInterface;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class InternalService {

    @DubboReference
    private ManagerInterface managerInterface;


    /**
     * 应应用数据隔离
     *
     * @return {@link Boolean }
     */
    public Boolean shouldApplyDataIsolation() {
        String managerNo = ManagerLoginInfoHelper.getManagerNo();
        ResultStatus rpcResult = managerInterface.isTopDepartmentPersonnel(managerNo).get();
        // 非超级管理员&非顶级部门人员
        return !StpUtil.hasRoleAnd(Constant.SUPER_ADMIN_ROLE) && !rpcResult.getStatus();
    }

    /**
     * 判断当前登录用户是否为超级管理员
     *
     * @return true: 是超级管理员; false: 不是
     */
    public Boolean isSuperAdmin() {
        // hasRole 返回 boolean，直接返回即可
        return StpUtil.hasRole(Constant.SUPER_ADMIN_ROLE);
    }

}
