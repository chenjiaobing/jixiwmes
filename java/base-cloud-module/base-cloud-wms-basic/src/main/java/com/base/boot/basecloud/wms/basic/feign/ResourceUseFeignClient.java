package com.base.boot.basecloud.wms.basic.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 资源使用服务 Feign Client
 * 用于调用外部资源使用相关功能
 */
@FeignClient(name = "base-cloud-resource", contextId = "resourceUseClient")
public interface ResourceUseFeignClient {

    /**
     * 检查资源是否可用
     * @param resourceCode 资源编码
     * @return true-可用，false-不可用
     */
    @GetMapping("/api/resource/check")
    Boolean checkResource(@RequestParam("resourceCode") String resourceCode);
}
