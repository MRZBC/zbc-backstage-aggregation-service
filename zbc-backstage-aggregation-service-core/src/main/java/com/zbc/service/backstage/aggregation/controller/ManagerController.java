package com.zbc.service.backstage.aggregation.controller;


import com.zbc.service.backstage.aggregation.domain.request.APIUserLoginRequest;
import com.zbc.service.backstage.aggregation.domain.request.DeleteManagerRequest;
import com.zbc.service.backstage.aggregation.domain.vo.ManagerVO;
import com.zbc.service.backstage.aggregation.domain.vo.MenuVO;
import com.zbc.service.backstage.aggregation.service.ManagerService;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.domain.base.PageResult;
import com.zbc.service.user.common.domain.base.ResultStatus;
import com.zbc.service.user.domain.dto.ManagerDTO;
import com.zbc.service.user.domain.dto.ManagerDetailDTO;
import com.zbc.service.user.domain.request.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController()
@RequestMapping("/back-api/v1/manager")
public class ManagerController {
    @Autowired
    private ManagerService managerService;


    /**
     * 查找所有业务经理列表
     *
     * @return 业务经理列表
     */
    @GetMapping("/list")
    public ResponseEntity<APIResponse<List<ManagerDTO>>> findAllManager() {
        APIResponse<List<ManagerDTO>> result = managerService.findAllManager();
        return ResponseEntity.ok(result);
    }

    /**
     * 登录
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/login")
    public ResponseEntity<APIResponse<ManagerVO>> login(@RequestBody APIUserLoginRequest request) {
        APIResponse<ManagerVO> result = managerService.login(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 登录-滑动验证
     *
     * @param request            请求
     * @param httpServletRequest HTTP Servlet 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ManagerVO }>>
     */
    @PostMapping("/verify/login")
    public ResponseEntity<APIResponse<ManagerVO>> verifyLogin(@RequestBody APIUserLoginRequest request, HttpServletRequest httpServletRequest) {
        APIResponse<ManagerVO> result = managerService.verifyLogin(request, httpServletRequest);
        return ResponseEntity.ok(result);
    }

    /**
     * 查找全部菜单
     * 用户拥有的菜单
     *
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link List }<{@link MenuVO }>>>
     */
    @GetMapping("/menu/find")
    public ResponseEntity<APIResponse<List<MenuVO>>> findAllMenu() {
        APIResponse<List<MenuVO>> result = managerService.findAllMenu();
        return ResponseEntity.ok(result);
    }

    /**
     * 按菜单查找菜单编号
     * 用户拥有的按钮
     *
     * @param menuNo 菜单编号
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link List }<{@link String }>>>
     */
    @PostMapping("/button/find")
    public ResponseEntity<APIResponse<List<String>>> findButtonByMenuNo(@RequestBody String menuNo) {
        APIResponse<List<String>> result = managerService.findButtonByMenuNo(menuNo);
        return ResponseEntity.ok(result);
    }

    /**
     * 添加后台用户
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/create")
    public ResponseEntity<APIResponse<ResultStatus>> addManager(@RequestBody AddManagerRequest request) {
        APIResponse<ResultStatus> result = managerService.addManager(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 启用或禁用后台用户
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/enable-status/update")
    public ResponseEntity<APIResponse<ResultStatus>> enableOrDisableManager(@RequestBody EnableOrDisableManagerRequest request) {
        APIResponse<ResultStatus> result = managerService.enableOrDisableManager(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 删除后台用户
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/delete")
    public ResponseEntity<APIResponse<ResultStatus>> deleteManager(@RequestBody DeleteManagerRequest request) {
        APIResponse<ResultStatus> result = managerService.deleteManager(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 后台用户详细信息
     *
     * @param managerNo 经理 No
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ManagerDetailDTO }>>
     */
    @GetMapping("/detail/{managerNo}")
    public ResponseEntity<APIResponse<ManagerDetailDTO>> managerDetail(@PathVariable("managerNo") String managerNo) {
        APIResponse<ManagerDetailDTO> result = managerService.managerDetail(managerNo);
        return ResponseEntity.ok(result);
    }

    /**
     * 更新后台用户
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/update")
    public ResponseEntity<APIResponse<ResultStatus>> updateManager(@RequestBody UpdateManagerRequest request) {
        APIResponse<ResultStatus> result = managerService.updateManager(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 更新密码
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/password/update")
    public ResponseEntity<APIResponse<ResultStatus>> updatePassword(@RequestBody UpdatePasswordRequest request) {
        APIResponse<ResultStatus> result = managerService.updatePassword(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 后台用户页面
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link PageResult }<{@link ManagerDTO }>>>
     */
    @PostMapping("/page")
    public ResponseEntity<APIResponse<PageResult<ManagerDTO>>> managerPage(@RequestBody ManagerPageRequest request) {
        APIResponse<PageResult<ManagerDTO>> result = managerService.managerPage(request);
        return ResponseEntity.ok(result);
    }
}
