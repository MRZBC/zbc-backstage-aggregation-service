package com.zbc.service.backstage.aggregation.controller;

import com.zbc.service.backstage.aggregation.service.impl.MenuConfigServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController()
@RequestMapping("/back-api/v1/cache")
public class CacheController {

    @Autowired
    private MenuConfigServiceImpl menuConfigService;

    /**
     * 刷新菜单缓存
     *
     * @return {@link String }
     */
    @GetMapping("/refresh/menus")
    public String refreshMenus() {
        try {
            menuConfigService.afterPropertiesSet();
        } catch (Exception e) {
            return "菜单缓存刷新失败";
        }
        return "菜单缓存已刷新";
    }

}
