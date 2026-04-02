package com.base.boot.basecloud.wms.basic;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * WMS 基础数据服务启动类
 * 
 * @author jixiwmes
 * @since 2026-03-29
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"com.base.boot.feign.client"})
@ComponentScan(basePackages = {"com.base.boot.basecloud.wms.basic", "com.base.common"})
@MapperScan("com.base.boot.basecloud.wms.basic.mapper")
public class WmsBasicServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(WmsBasicServiceApplication.class, args);
        System.out.println("========================================");
        System.out.println("WMS 基础数据服务启动成功！");
        System.out.println("Swagger UI: http://localhost:8081/doc.html");
        System.out.println("========================================");
    }
}
