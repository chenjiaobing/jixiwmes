package com.base.modules.feign.fallback;

import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;

import com.base.modules.feign.SysRemoteApi;

import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;

@Component
public class SysRemoteApiFallback implements SysRemoteApi {

    private  final Logger log = LoggerFactory.getLogger(SysRemoteApi.class);

    @Setter
    private Throwable cause;
    @PostMapping("/base/lwebapi/generateInOutbyId")
    @Override
    public Result<?> generateInOutbyId(String ordercode) {
        log.info("--调用 generateInOutbyId 错误", cause);
        return null;
    }
    @Override
    public Result<?> saveBusiImBox(JSONObject obj) {
        log.info("--调用 saveBusiImBox 错误", cause);
        return null;
    }
    @Override
    public Result<?> saveBusiImBoxList(JSONObject obj) {
        log.info("--调用 saveBusiImBoxList 错误", cause);
        return null;
    }

    @Override
    public Result<?> queryBusiImBox(JSONObject obj) {
        log.info("--调用 queryBusiImBox 错误", cause);
        return null;
    }
    @Override
    public Result<?> queryListBusiImBox(JSONObject obj) {
        log.info("--调用 queryListBusiImBox 错误", cause);
        return null;
    }
    @Override
    public Result<?> getStockWvListPage(String materialCode, String imBatchNo, String supplierCode, String storTypeNo, String barCode, String zeroBoxNum, String storageCode) {
        return null;
    }
}
