package com.zbc.service.backstage.aggregation.satoken;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.jwt.StpLogicJwtForSimple;
import cn.dev33.satoken.router.SaHttpMethod;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.strategy.SaAnnotationStrategy;
import cn.dev33.satoken.util.SaResult;
import com.github.benmanes.caffeine.cache.Cache;
import com.zbc.service.backstage.aggregation.common.enums.ErrorEnum;
import com.zbc.service.backstage.aggregation.configurer.IgnoreUrlsConfig;
import com.zbc.service.backstage.aggregation.exception.BlException;
import com.zbc.service.backstage.aggregation.filter.RequestLogFilter;
import com.zbc.service.user.domain.dto.SysMenuDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;

/**
 * [Sa-Token 权限认证] 配置类
 *
 * @author click33
 *
 */
@Slf4j
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    @Resource
    private IgnoreUrlsConfig ignoreUrlsConfig;
    @Autowired
    @Qualifier("menuCache")
    private Cache<String, SysMenuDTO> menuCache;

    // Sa-Token 整合 jwt (Simple 简单模式)
    @Bean
    public StpLogic getStpLogicJwt() {
        return new StpLogicJwtForSimple();
    }

    /**
     * 注册 Sa-Token 拦截器打开注解鉴权功能
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 拦截器打开注解鉴权功能
        registry.addInterceptor(new SaInterceptor(handle -> {
            String requestPath = SaHolder.getRequest().getRequestPath();
            log.info("----- 请求path={}  提交token={}  token剩余有效时间={} 秒", requestPath, StpUtil.getTokenValue(), StpUtil.getTokenTimeout());

            // 指定一条 match 规则
            SaRouter.match("/**")    // 拦截的 path 列表，可以写多个
                    .notMatch(ignoreUrlsConfig.getUrls())     // 排除掉的 path 列表，可以写多个
                    .check(r -> {
                        if (!StpUtil.isLogin()) {
                            throw new BlException(ErrorEnum.MANAGER_ERROR_10001);
                        }
                    });

            // 配置权限验证
            SaRouter.match("/**", r -> {
                SysMenuDTO sysMenuDTO = menuCache.asMap().get(requestPath);
                if (sysMenuDTO != null) {
                    String permCode = sysMenuDTO.getPermCode();
                    StpUtil.checkPermission(permCode);
                }
            });
        })).addPathPatterns("/**");

    }

    /**
     * 注册 [Sa-Token 全局过滤器]
     */
    @Bean
    public SaServletFilter getSaServletFilter() {
        return new SaServletFilter()

                // 指定 [拦截路由] 与 [放行路由]
                .addInclude("/**")// .addExclude("/favicon.ico")

                // 异常处理函数：每次认证函数发生异常时执行此函数
                .setError(e -> SaResult.error(e.getMessage()))

                // 前置函数：在每次认证函数之前执行（BeforeAuth 不受 includeList 与 excludeList 的限制，所有请求都会进入）
                .setBeforeAuth(r -> {
                    // ---------- 设置一些安全响应头 ----------
                    SaHolder.getResponse()
                            // ---------- 设置跨域响应头 ----------
                            // 是否启用浏览器默认XSS防护： 0=禁用 | 1=启用 | 1; mode=block 启用, 并在检查到XSS攻击时，停止渲染页面
                            .setHeader("X-XSS-Protection", "1; mode=block")
                            // 禁用浏览器内容嗅探
                            .setHeader("X-Content-Type-Options", "nosniff")
                            // 允许指定域访问跨域资源
                            .setHeader("Access-Control-Allow-Origin", "*")
                            // 允许所有请求方式
                            .setHeader("Access-Control-Allow-Methods", "*")
                            // 允许的header参数
                            .setHeader("Access-Control-Allow-Headers", "*")
                            // 有效时间
                            .setHeader("Access-Control-Max-Age", "3600")
                    ;

                    // 如果是预检请求，则立即返回到前端
                    SaRouter.match(SaHttpMethod.OPTIONS)
                            .free(e -> log.info("--------OPTIONS预检请求，不做处理"))
                            .back();
                });
    }

    /**
     * 重写 Sa-Token 框架内部算法策略
     */
    @PostConstruct
    public void rewriteSaStrategy() {
        // 重写Sa-Token的注解处理器，增加注解合并功能
        SaAnnotationStrategy.instance.getAnnotation = AnnotatedElementUtils::getMergedAnnotation;
    }

    @Bean
    public FilterRegistrationBean<RequestLogFilter> requestLogFilter() {
        FilterRegistrationBean<RequestLogFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RequestLogFilter());
        // 拦截 "/api" 开头的请求
        registrationBean.addUrlPatterns("/*");
        // 执行顺序最靠前
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registrationBean;
    }
}
