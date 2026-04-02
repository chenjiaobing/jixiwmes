package com.base.boot.basecloud.wms.basic.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 定时任务服务 Feign Client
 * 用于调用 quartz 服务的定时任务相关功能
 */
@FeignClient(name = "base-cloud-quartz", contextId = "quartzJobClient")
public interface QuartzJobFeignClient {

    /**
     * 停用定时任务
     * @param id 任务 ID
     * @return 操作结果
     */
    @GetMapping("/api/quartz/stop")
    Boolean stopJob(@RequestParam("id") String id);

    /**
     * 启动定时任务
     * @param id 任务 ID
     * @return 操作结果
     */
    @GetMapping("/api/quartz/start")
    Boolean startJob(@RequestParam("id") String id);
}
