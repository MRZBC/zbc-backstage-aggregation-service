package com.zbc.service.backstage.aggregation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.core.env.AbstractEnvironment;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@EnableScheduling
@EnableAspectJAutoProxy
public class Main {
    public static void main(String[] args) {
        String activeProfile = System.getProperty(AbstractEnvironment.ACTIVE_PROFILES_PROPERTY_NAME);

        if (activeProfile == null || activeProfile.isEmpty()) {
            // 如果没有设置，则默认使用 "develop" 配置
            System.setProperty(AbstractEnvironment.ACTIVE_PROFILES_PROPERTY_NAME, "localhost");
        }
        SpringApplication.run(Main.class, args);
    }
}
