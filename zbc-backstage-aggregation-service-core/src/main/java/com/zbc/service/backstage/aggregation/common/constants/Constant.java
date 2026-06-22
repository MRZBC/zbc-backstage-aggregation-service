package com.zbc.service.backstage.aggregation.common.constants;

/**
 * 全局常量
 */
public class Constant {

    /**
     * 超级管理员角色
     */
    public static final String SUPER_ADMIN_ROLE = "super";

    /**
     * 错误定义
     */
    public static class ErrorCode {
        public static class Mould {
            /**
             * 系统级
             */
            public static final String SYSTEM = "000";
            /**
             * 通用级
             */
            public static final String COMMON = "001";
        }

        public static class Rank {
            /**
             * 系统
             */
            public static final String SYSTEM = "01";
            /**
             * 网络
             */
            public static final String NETWORK = "02";
            /**
             * 业务
             */
            public static final String BUSINESS = "03";
        }
    }


}
