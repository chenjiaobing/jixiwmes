package com.base.boot.basecloud.wms.inventory.util;

import com.base.boot.basecloud.wms.busi.entity.BusiStock;
import com.base.boot.basecloud.wms.busi.entity.BusiStockWv;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * WMS Stock Feign Client - 供其他服务调用库存服务
 */
@FeignClient(name = "wms-inventory", url = "${feign.client.wms-inventory:}")
public interface WmsStockFeignClient {
    
    /**
     * 查询库存
     * @param warehouseCode 仓库编号
     * @param binNo 库位编号
     * @return 库存列表
     */
    @GetMapping("/api/stock/query")
    List<BusiStockWv> getStock(
        @RequestParam("warehouseCode") String warehouseCode,
        @RequestParam("binNo") String binNo
    );
    
    /**
     * 根据唯一号查询库存
     * @param uniqueNo 唯一号
     * @return 库存对象
     */
    @GetMapping("/api/stock/getByUniqueNo")
    BusiStockWv getByUniqueNo(@RequestParam("uniqueNo") String uniqueNo);
}
