package com.zbc.service.backstage.aggregation.service.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.zbc.service.user.domain.dto.SysMenuDTO;
import com.zbc.service.user.service.RolesAndPermissionInterface;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Configuration
@Slf4j
public class MenuConfigServiceImpl implements InitializingBean {

    @Autowired
    @Qualifier("menuCache")
    private Cache<String, SysMenuDTO> menuCache;
    @DubboReference
    private RolesAndPermissionInterface rolesAndPermissionInterface;

    @Override
    public void afterPropertiesSet() throws Exception {
//        init();
    }

    public void init() {
        log.info("开始：创建菜单缓存");
        List<SysMenuDTO> sysMenuDTOS = rolesAndPermissionInterface.getAllMenu().get();
        Map<String, SysMenuDTO> map = new HashMap<>();
        if (!CollectionUtils.isEmpty(sysMenuDTOS)) {
            sysMenuDTOS = sysMenuDTOS.stream().filter(sysMenuDTO -> StringUtils.isNotBlank(sysMenuDTO.getAuthMethod())).collect(Collectors.toList());
            for (SysMenuDTO sysMenuDTO : sysMenuDTOS) {
                map.put(sysMenuDTO.getAuthMethod(), sysMenuDTO);
            }
        }
        //初始化
        menuCache.cleanUp();
        menuCache.putAll(map);
        log.info("结束：创建菜单缓存");
    }
}
