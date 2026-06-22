package com.zbc.service.backstage.aggregation.configurer;


import cn.dev33.satoken.stp.StpInterface;
import com.github.benmanes.caffeine.cache.Cache;
import com.zbc.service.user.domain.dto.SysMenuDTO;
import com.zbc.service.user.domain.dto.SysRoleDTO;
import com.zbc.service.user.service.RolesAndPermissionInterface;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class UserAuthConfig implements StpInterface {

    @DubboReference
    private RolesAndPermissionInterface rolesAndPermissionInterface;
    @Autowired
    @Qualifier("permissionCache")
    private Cache<String, List<String>> permissionCache;
    @Autowired
    @Qualifier("roleCache")
    private Cache<String, List<String>> roleCache;

    /**
     * 获取用户的权限
     *
     * @param loginId   用户ID
     * @param loginType 登录类型
     * @return 权限列表
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        List<String> permCodeList = permissionCache.asMap().get(String.valueOf(loginId));
        if (CollectionUtils.isEmpty(permCodeList)) {
            List<SysMenuDTO> sysMenuDTOS = rolesAndPermissionInterface.getRoleMenusByManagerNo(String.valueOf(loginId)).get();
            permCodeList = sysMenuDTOS.stream().map(SysMenuDTO::getPermCode).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
            permissionCache.put(String.valueOf(loginId), permCodeList);
        }
        log.info("用户：{} ===》 权限：{} ", loginId, permCodeList);
        return permCodeList;
    }

    /**
     * 获取用户的角色
     *
     * @param loginId   用户ID
     * @param loginType 登录类型
     * @return 角色列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<String> roleCodeList = roleCache.asMap().get(String.valueOf(loginId));
        if (CollectionUtils.isEmpty(roleCodeList)) {
            List<SysRoleDTO> sysRoleDTOS = rolesAndPermissionInterface.getRolesByManagerNo(String.valueOf(loginId)).get();
            roleCodeList = sysRoleDTOS.stream().map(SysRoleDTO::getRoleCode).distinct().collect(Collectors.toList());
            roleCache.put(String.valueOf(loginId), roleCodeList);
        }
        log.info("用户：{} ===》 角色：{} ", loginId, roleCodeList);
        return roleCodeList;
    }
}
