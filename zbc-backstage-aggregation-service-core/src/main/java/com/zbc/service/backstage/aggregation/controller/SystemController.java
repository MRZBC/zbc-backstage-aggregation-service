package com.zbc.service.backstage.aggregation.controller;


import com.zbc.service.backstage.aggregation.domain.request.DeleteRoleRequest;
import com.zbc.service.backstage.aggregation.domain.vo.ButtonVO;
import com.zbc.service.backstage.aggregation.domain.vo.DepartmentTreeVO;
import com.zbc.service.backstage.aggregation.domain.vo.MenuVO;
import com.zbc.service.backstage.aggregation.service.SystemService;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.domain.base.PageResult;
import com.zbc.service.user.common.domain.base.ResultStatus;
import com.zbc.service.user.domain.dto.DepartmentDTO;
import com.zbc.service.user.domain.dto.RoleInfoDTO;
import com.zbc.service.user.domain.dto.SysMenuDTO;
import com.zbc.service.user.domain.dto.SysRoleDTO;
import com.zbc.service.user.domain.request.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController()
@RequestMapping("/back-api/v1/system")
public class SystemController {

    @Autowired
    private SystemService systemService;

    /**
     * 部门树
     *
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link List }<{@link DepartmentDTO }>>>
     */
    @GetMapping("/department/tree")
    public ResponseEntity<APIResponse<List<DepartmentTreeVO>>> departmentTree() {
        APIResponse<List<DepartmentTreeVO>> result = systemService.departmentTree();
        return ResponseEntity.ok(result);
    }

    /**
     * 部门创建
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/department/create")
    public ResponseEntity<APIResponse<ResultStatus>> departmentCreate(@RequestBody AddDepartmentRequest request) {
        APIResponse<ResultStatus> result = systemService.departmentCreate(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 部门更新
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/department/update")
    public ResponseEntity<APIResponse<ResultStatus>> departmentUpdate(@RequestBody UpdateDepartmentRequest request) {
        APIResponse<ResultStatus> result = systemService.departmentUpdate(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 部门删除
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/department/delete")
    public ResponseEntity<APIResponse<ResultStatus>> departmentDelete(@RequestBody DeleteDepartmentRequest request) {
        APIResponse<ResultStatus> result = systemService.departmentDelete(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 部门页面
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link List }<{@link DepartmentTreeVO }>>>
     */
    @PostMapping("/department/page")
    public ResponseEntity<APIResponse<List<DepartmentTreeVO>>> departmentPage(@RequestBody DepartmentPageRequest request) {
        APIResponse<List<DepartmentTreeVO>> result = systemService.departmentPage(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 按parentId查找菜单
     *
     * @param parentId 父 ID
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link List }<{@link SysMenuDTO }>>>
     */
    //@GetMapping("/role/menu/{parentId}")
    public ResponseEntity<APIResponse<List<MenuVO>>> findMenuByParentId(@PathVariable("parentId") String parentId) {
        APIResponse<List<MenuVO>> result = systemService.findMenuByParentId(parentId);
        return ResponseEntity.ok(result);
    }

    /**
     * “查找全部”菜单
     * 角色配置-菜单
     *
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link List }<{@link MenuVO }>>>
     */
    @GetMapping("/role/menu/tree")
    public ResponseEntity<APIResponse<List<MenuVO>>> findAllMenu() {
        APIResponse<List<MenuVO>> result = systemService.findAllMenu();
        return ResponseEntity.ok(result);
    }

    /**
     * 按菜单编号查找按钮
     * 角色配置-按钮
     *
     * @param menuNoList 菜单编号列表
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link List }<{@link MenuVO }>>>
     */
    @PostMapping("/role/button")
    public ResponseEntity<APIResponse<List<ButtonVO>>> findButtonByMenuNo(@RequestBody List<String> menuNoList) {
        APIResponse<List<ButtonVO>> result = systemService.findButtonByMenuNoList(menuNoList);
        return ResponseEntity.ok(result);
    }

    /**
     * 添加角色
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/role/create")
    public ResponseEntity<APIResponse<ResultStatus>> addRole(@RequestBody AddRoleRequest request) {
        APIResponse<ResultStatus> result = systemService.addRole(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 角色信息
     *
     * @param roleNo 角色编号
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link RoleInfoDTO }>>
     */
    @GetMapping("/role/info/{roleNo}")
    public ResponseEntity<APIResponse<RoleInfoDTO>> roleInfo(@PathVariable("roleNo") String roleNo) {
        APIResponse<RoleInfoDTO> result = systemService.roleInfo(roleNo);
        return ResponseEntity.ok(result);
    }

    /**
     * 更新角色
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/role/update")
    public ResponseEntity<APIResponse<ResultStatus>> updateRole(@RequestBody UpdateRoleRequest request) {
        APIResponse<ResultStatus> result = systemService.updateRole(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 更新角色启用状态
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/role/enable-status/update")
    public ResponseEntity<APIResponse<ResultStatus>> updateRoleEnableStatus(@RequestBody UpdateRoleEnableStatusRequest request) {
        APIResponse<ResultStatus> result = systemService.updateRoleEnableStatus(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 删除角色
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/role/delete")
    public ResponseEntity<APIResponse<ResultStatus>> deleteRole(@RequestBody DeleteRoleRequest request) {
        APIResponse<ResultStatus> result = systemService.deleteRole(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取所有角色
     *
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link List }<{@link SysRoleDTO }>>>
     */
    @GetMapping("/role/list")
    public ResponseEntity<APIResponse<List<SysRoleDTO>>> getAllRole() {
        APIResponse<List<SysRoleDTO>> result = systemService.getAllRole();
        return ResponseEntity.ok(result);
    }

    /**
     * 角色页面
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link PageResult }<{@link SysRoleDTO }>>>
     */
    @PostMapping("/role/page")
    public ResponseEntity<APIResponse<PageResult<SysRoleDTO>>> rolePage(@RequestBody RolePageRequest request) {
        APIResponse<PageResult<SysRoleDTO>> result = systemService.rolePage(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取全部菜单
     *
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link List }<{@link SysMenuDTO }>>>
     */
    @GetMapping("/menu/list")
    public ResponseEntity<APIResponse<List<SysMenuDTO>>> getAllMenu() {
        APIResponse<List<SysMenuDTO>> result = systemService.getAllMenu();
        return ResponseEntity.ok(result);
    }

    /**
     * 按角色编号获取角色菜单
     *
     * @param roleNo 角色编号
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link List }<{@link SysMenuDTO }>>>
     */
    @GetMapping("/role-menu/list/{roleNo}")
    public ResponseEntity<APIResponse<List<SysMenuDTO>>> getRoleMenusByRoleNo(@PathVariable("roleNo") String roleNo) {
        APIResponse<List<SysMenuDTO>> result = systemService.getRoleMenusByRoleNo(roleNo);
        return ResponseEntity.ok(result);
    }

}
