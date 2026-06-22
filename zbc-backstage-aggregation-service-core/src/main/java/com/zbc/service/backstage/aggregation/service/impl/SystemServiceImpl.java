package com.zbc.service.backstage.aggregation.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.zbc.service.backstage.aggregation.domain.model.Meta;
import com.zbc.service.backstage.aggregation.domain.request.DeleteRoleRequest;
import com.zbc.service.backstage.aggregation.domain.vo.ButtonVO;
import com.zbc.service.backstage.aggregation.domain.vo.DepartmentTreeVO;
import com.zbc.service.backstage.aggregation.domain.vo.MenuVO;
import com.zbc.service.backstage.aggregation.service.SystemService;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.domain.base.PageResult;
import com.zbc.service.user.common.domain.base.ResultStatus;
import com.zbc.service.user.common.utils.EntityUtils;
import com.zbc.service.user.domain.dto.DepartmentDTO;
import com.zbc.service.user.domain.dto.RoleInfoDTO;
import com.zbc.service.user.domain.dto.SysMenuDTO;
import com.zbc.service.user.domain.dto.SysRoleDTO;
import com.zbc.service.user.domain.enums.MenuTypeEnum;
import com.zbc.service.user.domain.request.*;
import com.zbc.service.user.service.DepartmentInterface;
import com.zbc.service.user.service.RolesAndPermissionInterface;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SystemServiceImpl implements SystemService {

    @DubboReference
    private RolesAndPermissionInterface rolesAndPermissionInterface;
    @DubboReference
    private DepartmentInterface departmentInterface;
    @Autowired
    @Qualifier("permissionCache")
    private Cache<String, List<String>> permissionCache;
    @Autowired
    @Qualifier("roleCache")
    private Cache<String, List<String>> roleCache;

    @Override
    public APIResponse<List<DepartmentTreeVO>> departmentTree() {
        List<DepartmentDTO> departmentDTOS = departmentInterface.findAllDepartment().get();
        List<DepartmentTreeVO> departmentTreeVOS = getDepartmentTreeVOS(departmentDTOS);
        return new APIResponse<>(departmentTreeVOS);
    }

    @Override
    public APIResponse<ResultStatus> departmentCreate(AddDepartmentRequest request) {
        return new APIResponse<>(new ResultStatus(departmentInterface.addDepartment(request).get().getStatus()));
    }

    @Override
    public APIResponse<ResultStatus> departmentUpdate(UpdateDepartmentRequest request) {
        return new APIResponse<>(new ResultStatus(departmentInterface.updateDepartment(request).get().getStatus()));
    }

    @Override
    public APIResponse<ResultStatus> departmentDelete(DeleteDepartmentRequest request) {
        return new APIResponse<>(new ResultStatus(departmentInterface.deleteDepartment(request).get().getStatus()));
    }

    @Override
    public APIResponse<List<DepartmentTreeVO>> departmentPage(DepartmentPageRequest request) {
        List<DepartmentDTO> departmentDTOS = departmentInterface.departmentPage(request).get();
        List<DepartmentTreeVO> departmentTreeVOS = getDepartmentTreeVOS(departmentDTOS);
        return new APIResponse<>(departmentTreeVOS);
    }

    @Override
    public APIResponse<List<MenuVO>> findMenuByParentId(String parentId) {
        List<SysMenuDTO> sysMenuDTOS = rolesAndPermissionInterface.findMenuByParentId(parentId).get();
        List<MenuVO> build = EntityUtils.build(sysMenuDTOS, MenuVO.class);
        return new APIResponse<>(build);
    }

    @Override
    public APIResponse<List<MenuVO>> findAllMenu() {
        List<SysMenuDTO> sysMenuDTOS = rolesAndPermissionInterface.findAllMenu().get();
        List<MenuVO> menuVOS = buildMenuTree(sysMenuDTOS);
        return new APIResponse<>(menuVOS);
    }

    @Override
    public APIResponse<List<ButtonVO>> findButtonByMenuNoList(List<String> menuNoList) {
        List<SysMenuDTO> sysMenuDTOS = rolesAndPermissionInterface.findButtonByMenuNoList(menuNoList).get();
        List<SysMenuDTO> menuList = sysMenuDTOS.stream().filter(menu -> !menu.getMenuType().equals(MenuTypeEnum.BUTTON.getCode())).collect(Collectors.toList());
        Map<String, ButtonVO> menuVOMap = sysMenuDTOS.stream()
                .collect(Collectors.toMap(
                        SysMenuDTO::getMenuNo,
                        dto -> {
                            ButtonVO vo = new ButtonVO();
                            vo.setMenuNo(dto.getMenuNo());
                            vo.setTitle(dto.getTitle());
                            vo.setChildren(new ArrayList<>());
                            return vo;
                        }
                ));

        List<ButtonVO> build = new ArrayList<>();
        for (SysMenuDTO menuDTO : sysMenuDTOS) {
            ButtonVO currentMenu = menuVOMap.get(menuDTO.getMenuNo());
            String parentId = menuDTO.getParentId();

            // 如果是根节点，直接添加到 rootMenus
            if (menuNoList.contains(menuDTO.getMenuNo())) {
                build.add(currentMenu);
            } else {
                // 否则找到父节点，并添加到父节点的 children 列表
                ButtonVO parentMenu = menuVOMap.get(parentId);
                if (parentMenu != null) {
                    parentMenu.getChildren().add(currentMenu);
                }
            }
        }

        // 过滤掉没有子节点的根节点
        build = build.stream()
                .filter(root -> !root.getChildren().isEmpty())
                .collect(Collectors.toList());
        return new APIResponse<>(build);
    }

    @Override
    public APIResponse<ResultStatus> addRole(AddRoleRequest request) {
        return new APIResponse<>(new ResultStatus(rolesAndPermissionInterface.addRole(request).get().getStatus()));
    }

    @Override
    public APIResponse<RoleInfoDTO> roleInfo(String roleNo) {
        return new APIResponse<>(rolesAndPermissionInterface.roleInfo(roleNo).get());
    }

    @Override
    public APIResponse<ResultStatus> updateRole(UpdateRoleRequest request) {
        clearUserRightsCache(request.getRoleNo());
        return new APIResponse<>(new ResultStatus(rolesAndPermissionInterface.updateRole(request).get().getStatus()));
    }

    @Override
    public APIResponse<ResultStatus> updateRoleEnableStatus(UpdateRoleEnableStatusRequest request) {
        clearUserRightsCache(request.getRoleNo());
        return new APIResponse<>(new ResultStatus(rolesAndPermissionInterface.updateRoleEnableStatus(request).get().getStatus()));
    }

    @Override
    public APIResponse<ResultStatus> deleteRole(DeleteRoleRequest request) {
        String roleNo = request.getRoleNo();
        clearUserRightsCache(roleNo);
        return new APIResponse<>(new ResultStatus(rolesAndPermissionInterface.deleteRole(roleNo).get().getStatus()));
    }

    @Override
    public APIResponse<List<SysRoleDTO>> getAllRole() {
        return new APIResponse<>(rolesAndPermissionInterface.getAllRole().get());
    }

    @Override
    public APIResponse<PageResult<SysRoleDTO>> rolePage(RolePageRequest request) {
        PageResult<SysRoleDTO> rpcResult = rolesAndPermissionInterface.rolePage(request).get();
        PageResult<SysRoleDTO> result = new PageResult<>();
        result.setBody(rpcResult.getBody());
        result.setTotal(rpcResult.getTotal());
        return new APIResponse<>(result);
    }

    @Override
    public APIResponse<List<SysMenuDTO>> getAllMenu() {
        return new APIResponse<>(rolesAndPermissionInterface.getAllMenu().get());
    }

    @Override
    public APIResponse<List<SysMenuDTO>> getRoleMenusByRoleNo(String roleNo) {
        return new APIResponse<>(rolesAndPermissionInterface.getRoleMenusByManagerNo(roleNo).get());
    }


    /************************* 内部方法 *************************/


    private static List<DepartmentTreeVO> getDepartmentTreeVOS(List<DepartmentDTO> departmentDTOS) {
        // 先把departmentDTOS转成DepartmentTreeVO的基础列表
        List<DepartmentTreeVO> tempList = departmentDTOS.stream()
                .map(dto -> {
                    DepartmentTreeVO vo = new DepartmentTreeVO();
                    vo.setDepartmentNo(dto.getDepartmentNo());
                    vo.setDepartmentName(dto.getDepartmentName());
                    vo.setParentId(dto.getParentId());
                    vo.setSort(dto.getSort());
                    vo.setCreateTime(dto.getCreateTime());
                    vo.setChildren(new ArrayList<>());
                    return vo;
                })
                .collect(Collectors.toList());

        // 建立 departmentNo -> DepartmentTreeVO 的映射
        Map<String, DepartmentTreeVO> map = tempList.stream()
                .collect(Collectors.toMap(DepartmentTreeVO::getDepartmentNo, vo -> vo));

        // 组装树结构
        List<DepartmentTreeVO> departmentTreeVOS = new ArrayList<>();

        for (DepartmentTreeVO vo : tempList) {
            if (vo.getParentId() == null || !map.containsKey(vo.getParentId())) {
                // 没有上级，作为根节点
                departmentTreeVOS.add(vo);
            } else {
                // 有上级，挂到上级的departmentList中
                DepartmentTreeVO parent = map.get(vo.getParentId());
                parent.getChildren().add(vo);
            }
        }

        // （可选）对子部门按sort排序
        for (DepartmentTreeVO vo : map.values()) {
            if (vo.getChildren() != null && !vo.getChildren().isEmpty()) {
                vo.getChildren().sort(Comparator.comparingInt(DepartmentTreeVO::getSort));
            }
        }
        return departmentTreeVOS;
    }


    public List<MenuVO> buildMenuTree(List<SysMenuDTO> sysMenuDTOS) {
        // 1. 构建 menuNo -> MenuVO 的映射
        Map<String, MenuVO> menuVOMap = sysMenuDTOS.stream()
                .collect(Collectors.toMap(
                        SysMenuDTO::getMenuNo,
                        dto -> {
                            MenuVO vo = new MenuVO();
                            Meta meta = new Meta();
                            meta.setMenuNo(dto.getMenuNo());
                            meta.setTitle(dto.getTitle());
                            meta.setIcon(dto.getIcon());
                            vo.setMeta(meta);
                            vo.setPath(dto.getPath());
                            vo.setComponent(dto.getComponent());
                            vo.setName(dto.getName());
                            vo.setParentId(dto.getParentId());
                            vo.setSort(dto.getSort());
                            vo.setMenuType(dto.getMenuType());
                            vo.setRemark(dto.getRemark());
                            vo.setChildren(new ArrayList<>());
                            return vo;
                        }
                ));

        // 2. 构建树形结构
        List<MenuVO> rootMenus = new ArrayList<>();
        for (SysMenuDTO menuDTO : sysMenuDTOS) {
            MenuVO currentMenu = menuVOMap.get(menuDTO.getMenuNo());
            String parentId = menuDTO.getParentId();

            // 如果是根节点，直接添加到 rootMenus
            if (parentId == null || parentId.isEmpty() || "0".equals(parentId)) {
                rootMenus.add(currentMenu);
            } else {
                // 否则找到父节点，并添加到父节点的 children 列表
                MenuVO parentMenu = menuVOMap.get(parentId);
                if (parentMenu != null) {
                    parentMenu.getChildren().add(currentMenu);
                }
            }
        }

        // 3. 按 sort 排序（可选）
        rootMenus.sort(Comparator.comparingInt(MenuVO::getSort));
        for (MenuVO menu : menuVOMap.values()) {
            if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                menu.getChildren().sort(Comparator.comparingInt(MenuVO::getSort));
            }
        }

        return rootMenus;
    }


    /**
     * 清除用户权限缓存
     *
     * @param roleNo 角色编号
     */
    private void clearUserRightsCache(String roleNo) {
        List<String> managerNoList = rolesAndPermissionInterface.findAllManagerByRoleNo(roleNo).get();
        for (String managerNo : managerNoList) {
            // 清除该用户缓存
            permissionCache.invalidate(managerNo);
            roleCache.invalidate(managerNo);
            // 登出该用户
            StpUtil.logout(managerNo);
        }
    }

}
