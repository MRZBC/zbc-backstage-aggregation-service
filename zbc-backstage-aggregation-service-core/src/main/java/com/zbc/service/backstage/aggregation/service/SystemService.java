package com.zbc.service.backstage.aggregation.service;

import com.zbc.service.backstage.aggregation.domain.request.DeleteRoleRequest;
import com.zbc.service.backstage.aggregation.domain.vo.ButtonVO;
import com.zbc.service.backstage.aggregation.domain.vo.DepartmentTreeVO;
import com.zbc.service.backstage.aggregation.domain.vo.MenuVO;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.domain.base.PageResult;
import com.zbc.service.user.common.domain.base.ResultStatus;
import com.zbc.service.user.domain.dto.DepartmentDTO;
import com.zbc.service.user.domain.dto.RoleInfoDTO;
import com.zbc.service.user.domain.dto.SysMenuDTO;
import com.zbc.service.user.domain.dto.SysRoleDTO;
import com.zbc.service.user.domain.request.*;

import java.util.List;

public interface SystemService {

    /**
     * 查找所有部门
     *
     * @return {@link APIResponse }<{@link List }<{@link DepartmentDTO }>>
     */
    APIResponse<List<DepartmentTreeVO>> departmentTree();

    /**
     * 部门创建
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> departmentCreate(AddDepartmentRequest request);

    /**
     * 部门更新
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> departmentUpdate(UpdateDepartmentRequest request);

    /**
     * 部门删除
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> departmentDelete(DeleteDepartmentRequest request);

    /**
     * 部门页面
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link List }<{@link DepartmentTreeVO }>>
     */
    APIResponse<List<DepartmentTreeVO>> departmentPage(DepartmentPageRequest request);

    /**
     * 按父 ID 查询菜单
     *
     * @param parentId 父 ID
     * @return {@link APIResponse }<{@link List }<{@link SysMenuDTO }>>
     */
    APIResponse<List<MenuVO>> findMenuByParentId(String parentId);

    /**
     * “查找全部”菜单
     *
     * @return {@link APIResponse }<{@link List }<{@link MenuVO }>>
     */
    APIResponse<List<MenuVO>> findAllMenu();

    /**
     * 按菜单编号查找按钮
     *
     * @param menuNoList 菜单编号列表
     * @return {@link APIResponse }<{@link List }<{@link MenuVO }>>
     */
    APIResponse<List<ButtonVO>> findButtonByMenuNoList(List<String> menuNoList);

    /**
     * 添加角色
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> addRole(AddRoleRequest request);

    /**
     * 角色信息
     *
     * @param roleNo 角色编号
     * @return {@link APIResponse }<{@link RoleInfoDTO }>
     */
    APIResponse<RoleInfoDTO> roleInfo(String roleNo);

    /**
     * 更新角色
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> updateRole(UpdateRoleRequest request);

    /**
     * 更新角色启用状态
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> updateRoleEnableStatus(UpdateRoleEnableStatusRequest request);

    /**
     * 删除角色
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> deleteRole(DeleteRoleRequest request);

    /**
     * 获取所有角色
     *
     * @return {@link APIResponse }<{@link List }<{@link SysRoleDTO }>>
     */
    APIResponse<List<SysRoleDTO>> getAllRole();

    /**
     * 角色页面
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link PageResult }<{@link SysRoleDTO }>>
     */
    APIResponse<PageResult<SysRoleDTO>> rolePage(RolePageRequest request);

    /**
     * 获取全部菜单
     *
     * @return {@link APIResponse }<{@link List }<{@link SysMenuDTO }>>
     */
    APIResponse<List<SysMenuDTO>> getAllMenu();

    /**
     * 按角色编号获取角色菜单
     *
     * @return {@link APIResponse }<{@link List }<{@link SysMenuDTO }>>
     */
    APIResponse<List<SysMenuDTO>> getRoleMenusByRoleNo(String roleNo);
}
