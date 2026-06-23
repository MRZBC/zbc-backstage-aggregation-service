package com.zbc.service.backstage.aggregation.configurer;

import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.spring.ReferenceBean;
import org.apache.dubbo.rpc.service.EchoService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 启动时检查 Dubbo 服务是否可用，明确提示哪些服务未注册
 */
@Slf4j
@Component
public class DubboServiceChecker implements ApplicationRunner {

    @Resource
    private ApplicationContext applicationContext;

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void run(ApplicationArguments args) {
        Map<String, ReferenceBean> referenceBeans = applicationContext.getBeansOfType(ReferenceBean.class);
        if (referenceBeans.isEmpty()) {
            return;
        }

        List<String> unavailableInterfaces = new ArrayList<>();
        for (ReferenceBean ref : referenceBeans.values()) {
            try {
                Object stub = ref.getObject();
                if (stub instanceof EchoService) {
                    ((EchoService) stub).$echo("ping");
                }
            } catch (Exception e) {
                unavailableInterfaces.add(ref.getObjectType().getCanonicalName());
            }
        }

        if (!unavailableInterfaces.isEmpty()) {
            // 将接口按所属服务分组，如 com.zbc.user.api.service.* → zbc-user
            java.util.Map<String, List<String>> services = new java.util.LinkedHashMap<>();
            for (String iface : unavailableInterfaces) {
                String svc = extractServiceName(iface);
                services.computeIfAbsent(svc, k -> new ArrayList<>()).add(iface);
            }

            log.warn("══════════════════════════════════════════════════════════");
            log.warn("  以下 {} 个Dubbo 服务暂不可用，请检查并启动对应服务:", services.size());
            for (java.util.Map.Entry<String, List<String>> entry : services.entrySet()) {
                log.warn("    - {}", entry.getKey());
                if (entry.getValue().size() > 1) {
                    log.warn("      （涉及 {} 个接口）", entry.getValue().size());
                }
            }
            log.warn("══════════════════════════════════════════════════════════");
        }
    }

    /**
     * 从接口全限定名中提取服务名称，例如 com.zbc.user.api.service.XXX → zbc-user
     */
    static String extractServiceName(String interfaceName) {
        // 取第二、三级包名作为服务标识，如 com.zbc.user → zbc-user
        String[] parts = interfaceName.split("\\.");
        if (parts.length >= 3) {
            return parts[1] + "-" + parts[2];
        }
        return interfaceName;
    }
}
