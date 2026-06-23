package com.zbc.service.backstage.aggregation.service;


import com.zbc.service.backstage.aggregation.domain.request.APIUserLoginRequest;
import com.zbc.service.backstage.aggregation.domain.request.DeleteManagerRequest;
import com.zbc.service.backstage.aggregation.domain.vo.ManagerVO;
import com.zbc.service.backstage.aggregation.domain.vo.MenuVO;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.domain.base.PageResult;
import com.zbc.service.user.common.domain.base.ResultStatus;
import com.zbc.service.user.domain.dto.ManagerDTO;
import com.zbc.service.user.domain.dto.ManagerDetailDTO;
import com.zbc.service.user.domain.request.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

public interface ManagerService {
    /**
     * 登录
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ManagerVO> login(APIUserLoginRequest request);

    /**
     * 登录-滑动验证
     *
     * @param request            请求
     * @param httpServletRequest HTTP Servlet 请求
     * @return {@link APIResponse }<{@link ManagerVO }>
     */
    APIResponse<ManagerVO> verifyLogin(APIUserLoginRequest request, HttpServletRequest httpServletRequest);

    /**
     * 查找所有业务经理列表
     *
     * @return 业务经理列表
     */
    APIResponse<List<ManagerDTO>> findAllManager();

    /**
     * 查找全部菜单
     *
     * @return {@link APIResponse }<{@link List }<{@link MenuVO }>>
     */
    APIResponse<List<MenuVO>> findAllMenu();

    /**
     * 按菜单查找菜单编号
     *
     * @param menuNo 菜单编号
     * @return {@link APIResponse }<{@link List }<{@link MenuVO }>>
     */
    APIResponse<List<String>> findButtonByMenuNo(String menuNo);

    /**
     * 添加后台用户
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> addManager(AddManagerRequest request);

    /**
     * 启用或禁用后台用户
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> enableOrDisableManager(EnableOrDisableManagerRequest request);

    /**
     * 删除后台用户
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> deleteManager(DeleteManagerRequest request);

    /**
     * 后台用户详细信息
     *
     * @param managerNo 经理 No
     * @return {@link APIResponse }<{@link ManagerDetailDTO }>
     */
    APIResponse<ManagerDetailDTO> managerDetail(String managerNo);

    /**
     * 更新后台用户
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> updateManager(UpdateManagerRequest request);

    /**
     * 更新密码
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> updatePassword(UpdatePasswordRequest request);

    /**
     * 后台用户页面
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link PageResult }<{@link ManagerDTO }>>
     */
    APIResponse<PageResult<ManagerDTO>> managerPage(ManagerPageRequest request);
}
