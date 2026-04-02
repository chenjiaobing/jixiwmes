package com.base.boot.basecloud.wms.basic.feign;

import com.base.boot.basecloud.wms.busi.entity.BusiStock;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 库存服务 Feign Client
 * 用于调用 inventory 服务的库存相关功能
 */
@FeignClient(name = "base-cloud-wms-inventory", contextId = "stockClient")
public interface StockFeignClient {

    /**
     * 根据条件查询库存列表
     * @param whNo 仓库编号
     * @param goodsNo 物料编号
     * @return 库存列表
     */
    @GetMapping("/api/stock/list")
    List<BusiStock> getStockList(
        @RequestParam("whNo") String whNo,
        @RequestParam(value = "goodsNo", required = false) String goodsNo
    );

    /**
     * 查询库存数量
     * @param whNo 仓库编号
     * @param goodsNo 物料编号
     * @return 库存数量
     */
    @GetMapping("/api/stock/qty")
    Integer getStockQty(
        @RequestParam("whNo") String whNo,
        @RequestParam("goodsNo") String goodsNo
    );
}
