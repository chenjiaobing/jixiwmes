package com.base.modules.feign;

import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import com.base.modules.api.entity.*;
import com.base.modules.feign.factory.SysRemoteApiFallbackFactory;
import com.base.modules.lwwms.document.entity.ApiPDPostPage;
import com.base.modules.lwwms.document.entity.BusiStock;
import com.base.modules.lwwms.document.entity.LwDocument;
import com.base.modules.lwwms.document.entity.vo.BusiOmPage;
import com.base.modules.lwwms.document.entity.vo.BusiStockFreezeVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Component
@FeignClient(contextId = "SysRemoteApi", value = "base-system", fallbackFactory = SysRemoteApiFallbackFactory.class)
public interface SysRemoteApi {
    @PostMapping("/busi/busiWork/apiimport")
    Result<?> postBusiwork(@RequestBody BusiWorkVo busiWorkVo);

    @PostMapping("/base/lwebapi/postBusiIm")
    Result<?> postBusiIm(LwDocument obj);

    @GetMapping("/base/baseGoods/queryByGoodsNo")
    Result<?> queryByGoodsNo(@RequestParam(name = "GoodsNo") String GoodsNo);

    @GetMapping("/busi/busiStockFreeze/checkImBatchNoStatusTwo")
    Result<?> checkImBatchNoStatusTwo(@RequestParam(name = "stackNo") String stackNo);

    @PostMapping("/base/lwebapi/generateInOutbyId")
    Result<?> generateInOutbyId(@RequestParam(name = "ordercode") String ordercode);

    @PostMapping("/busi/busiIm/saveBusiImBox")
    Result<?> saveBusiImBox(JSONObject obj);

    @PostMapping("/busi/busiIm/saveBusiImBoxList")
    Result<?> saveBusiImBoxList(JSONObject obj);

    @PostMapping("/busi/busiIm/queryBusiImBox")
    Result<?> queryBusiImBox(JSONObject obj);

    @PostMapping("/busi/busiIm/queryListBusiImBox")
    Result<?> queryListBusiImBox(JSONObject obj);

    @GetMapping("/base/lwebapi/getStockWvListPage")
    Result<?> getStockWvListPage(@RequestParam(name = "materialCode") String materialCode,
                                 @RequestParam(name = "imBatchNo") String imBatchNo,
                                 @RequestParam(name = "supplierCode") String supplierCode,
                                 @RequestParam(name = "storTypeNo") String storTypeNo,
                                 @RequestParam(name = "barCode") String barCode,
                                 @RequestParam(name = "zeroBoxNum") String zeroBoxNum,
                                 @RequestParam(name = "storageCode") String storageCode,
                                 @RequestParam(name = "useType") String useType,
                                 @RequestParam(name = "warehouseCode") String warehouseCode);

    @RequestMapping("/base/lwebapi/getStockWvList")
    Result<?> getStockWvList(BusiStockWv busiStockWv);

    @PostMapping("/base/webPapi/postpddata")
    Result<?> postpddata(@RequestBody ApiPDPostPage apiPDPostPage);

    @GetMapping("/base/webPapi/addZTyiku")
    Result<?> addZTyiku(@RequestParam(name = "stackNo") String stackNo,
                        @RequestParam(name = "binNo") String binNo,
                        @RequestParam(name = "type") String type,
                        @RequestParam(name = "useType") String useType,
                        @RequestParam(name = "warehouseCode") String warehouseCode
    );


    @PostMapping("/pda/pdaPost/UpdataTaskrw")
    Result<?> UpdataTaskrw(@RequestBody ApiPDPostPage apiPDPostPage
    );

    @PostMapping("/busi/busiOm/addAndInfo")
    Result<?> addAndInfo(@RequestBody BusiOmPage busiOmPage);


    @PostMapping("/base/webPapi/addBFyiku")
    Result<?> addBFyiku(@RequestBody BusiStock busiStock);


    @PostMapping("/pda/pdaPost/wodexiaoxi")
    Result<?> wodexiaoxi(@RequestBody ApiPDPostPage apiPDPostPage
    );

}
