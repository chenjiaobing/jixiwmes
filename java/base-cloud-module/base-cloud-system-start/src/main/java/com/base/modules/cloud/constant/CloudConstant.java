package com.base.modules.cloud.constant;

/**
 * 微服务单元测试常量定义
 */
public interface CloudConstant {

    /**
     * 微服务名【对应模块base-boot-module-demo】
     */
    String SERVER_NAME_BASEDEMO = "base-demo";
    String SERVER_NAME_CFCA = "base-cfca";

    /**
     * MQ测试队列名字
     */
    String MQ_BASE_PLACE_ORDER = "base_place_order";
    String MQ_BASE_PLACE_ORDER_TIME = "base_place_order_time";

    /**
     * MQ测试消息总线
     */
    String MQ_DEMO_BUS_EVENT = "demoBusEvent";

    /**
     * 分布式锁lock key
     */
    String REDISSON_DEMO_LOCK_KEY1 = "demoLockKey1";
    String REDISSON_DEMO_LOCK_KEY2 = "demoLockKey2";

}
