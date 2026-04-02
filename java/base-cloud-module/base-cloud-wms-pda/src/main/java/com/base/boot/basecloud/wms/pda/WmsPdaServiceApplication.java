package com.base.boot.basecloud.wms.pda;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * WMS PDA 服务启动类
 * 
 * @author jixiwmes
 * @since 2026-03-29
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"com.base.boot.feign.client"})
@ComponentScan(basePackages = {"com.base.boot.basecloud.wms.pda", "com.base.common"})
@MapperScan("com.base.boot.basecloud.wms.pda.mapper")
public class WmsPdaServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(WmsPdaServiceApplication.class, args);
        System.out.println("========================================");
        System.out.println("WMS PDA 服务启动成功！");
        System.out.println("Swagger UI: http://localhost:8085/doc.html");
        System.out.println("========================================");
    }
}
