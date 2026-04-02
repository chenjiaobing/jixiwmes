package com.base.modules.feign;

import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;

import com.base.modules.feign.factory.SysRemoteApiFallbackFactory;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Component
@FeignClient(contextId = "SysRemoteApi", value = "base-system", fallbackFactory = SysRemoteApiFallbackFactory.class)
public interface SysRemoteApi {

    @PostMapping("/base/lwebapi/generateInOutbyId")
    Result<?> generateInOutbyId(@RequestParam(name="ordercode") String ordercode);
    @PostMapping("/busi/busiIm/saveBusiImBox")
    Result<?> saveBusiImBox(JSONObject obj);
    @PostMapping("/busi/busiIm/saveBusiImBoxList")
    Result<?> saveBusiImBoxList(JSONObject obj);
    @PostMapping("/busi/busiIm/queryBusiImBox")
    Result<?> queryBusiImBox(JSONObject obj);
    @PostMapping("/busi/busiIm/queryListBusiImBox")
    Result<?> queryListBusiImBox(JSONObject obj);
    @GetMapping("/base/lwebapi/getStockWvListPage")
    Result<?> getStockWvListPage(@RequestParam(name="materialCode") String materialCode,@RequestParam(name="produceBatchNo") String produceBatchNo,@RequestParam(name="supplierCode") String supplierCode,@RequestParam(name="storTypeNo") String storTypeNo,@RequestParam(name="barCode") String barCode,@RequestParam(name="zeroBoxNum") String zeroBoxNum,@RequestParam(name="storageCode") String storageCode);

}
