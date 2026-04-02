package com.base.modules.feign.fallback;

import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import com.base.modules.api.entity.*;
import com.base.modules.feign.SysRemoteApi;
import com.base.modules.lwwms.document.entity.ApiPDPostPage;
import com.base.modules.lwwms.document.entity.BusiStock;
import com.base.modules.lwwms.document.entity.LwDocument;
import com.base.modules.lwwms.document.entity.vo.BusiOmPage;
import com.base.modules.lwwms.document.entity.vo.BusiStockFreezeVo;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;

@Component
public class SysRemoteApiFallback implements SysRemoteApi {
    private  final Logger log = LoggerFactory.getLogger(SysRemoteApi.class);
    @Setter
    private Throwable cause;
    @Override
    public Result<?> postBusiwork(@RequestBody BusiWorkVo busiWorkVo) {
        log.info("--调用 postBusiwork 错误", cause);
        return null;
    }
    @Override
    public Result<?> postBusiIm(LwDocument obj) {
        log.info("--调用 postBusiIm 错误", cause);
        return null;
    }
    @GetMapping("/base/baseGoods/queryByGoodsNo")
    @Override
    public Result<?> queryByGoodsNo(String GoodsNo) {
        log.info("--调用 queryByGoodsNo 错误", cause);
        return null;
    }

    @Override
    public Result<?> checkImBatchNoStatusTwo(String stackNo) {
        return null;
    }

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
    public Result<?> getStockWvListPage(String materialCode,
                                        String imBatchNo,
                                        String supplierCode,
                                        String storTypeNo,
                                        String barCode,
                                        String zeroBoxNum,
                                        String storageCode,
                                        String useType,
                                        String warehouseCode) {
        return null;
    }

    @Override
    public Result<?> getStockWvList(BusiStockWv busiStockWv) {
        return null;
    }

    @Override
    public Result<?> postpddata(ApiPDPostPage apiPDPostPage) {
        return null;
    }

    @Override
    public Result<?> addZTyiku( String stackNo, String binNo,String type,String useType,String warehouseCode) {
        return null;
    }


    @Override
    public Result<?> UpdataTaskrw(ApiPDPostPage apiPDPostPage) {
        return null;
    }

    @Override
    public Result<?> addAndInfo(BusiOmPage busiOmPage) {
        return null;
    }
    @Override
    public Result<?> addBFyiku(BusiStock busiStock) {
        return null;
    }

    @Override
    public Result<?> wodexiaoxi(ApiPDPostPage apiPDPostPage) {
        return null;
    }

}
