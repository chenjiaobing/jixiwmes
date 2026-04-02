package com.base.boot.basecloud.wms.outbound;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * WMS 出库服务启动类
 * 
 * @author jixiwmes
 * @since 2026-03-29
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"com.base.boot.feign.client"})
@ComponentScan(basePackages = {"com.base.boot.basecloud.wms.outbound", "com.base.common"})
@MapperScan("com.base.boot.basecloud.wms.outbound.mapper")
public class WmsOutboundServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(WmsOutboundServiceApplication.class, args);
        System.out.println("========================================");
        System.out.println("WMS 出库服务启动成功！");
        System.out.println("Swagger UI: http://localhost:8083/doc.html");
        System.out.println("========================================");
    }
}
