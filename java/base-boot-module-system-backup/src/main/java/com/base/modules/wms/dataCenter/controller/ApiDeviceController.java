package com.base.modules.wms.dataCenter.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.modules.wms.busi.entity.BusiScanLog;
import com.base.modules.wms.busi.service.IBusiScanLogService;
import com.base.modules.wms.util.WmsConstant;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

import static cn.hutool.core.date.DateTime.now;

/**
 * @Description: 对设备提供的接口
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="设备管理")
@RestController
@RequestMapping("/base/apiDevice")
@Slf4j
public class ApiDeviceController {

    @Autowired
    private IBusiScanLogService busiScanLogService;
    /**
     * 设备调用，扫描通知
     * @return
     */
    @AutoLog(value = "扫描通知-扫描通知")
    @ApiOperation(value="扫描通知-扫描通知", notes="扫描通知-扫描通知")
    @GetMapping(value = "/scanNotify")
    public Result<?> scanNotify(@RequestParam("deviceType") String deviceType,
                             @RequestParam("rfid") String rfid,
                                @RequestParam("readNum") String readNum,
                             HttpServletRequest req){
        log.info("扫描设备类型；deviceType：{},rfid:{},readNum:{}",deviceType,rfid,readNum);

        BusiScanLog busiScanLog  = new BusiScanLog();
        busiScanLog.setScanType(deviceType);
        busiScanLog.setMarkType("rfid");
        busiScanLog.setMarkNo(rfid);
        busiScanLog.setMacId(deviceType);
        busiScanLog.setCreateTime(now());
        busiScanLogService.save(busiScanLog);

        return Result.OK();
    }
    /**
     * 设备调用，扫描通知
     * @return
     */
    @AutoLog(value = "接收数据")
    @ApiOperation(value="接收数据", notes="接收数据")
    @PostMapping(value = "/dataReceive")
    public Result<?> dataReceive(@RequestBody JSONObject result,
                                HttpServletRequest req){
        log.info("数据接收；result：{},req:{}",result.toString(),req);
        String deviceno = result.getString(WmsConstant.DEVICE_TYPE_RFID_SB);
        JSONArray jsonArray = result.getJSONArray(WmsConstant.DEVICE_TYPE_RFID_TGDATA);
        for (int i=0;i<jsonArray.size();i++) {
            BusiScanLog busiScanLog  = new BusiScanLog();
            JSONObject data =  jsonArray.getJSONObject(i);
            String TagEPC = data.getString(WmsConstant.DEVICE_TYPE_RFID_TGDATA_TAGEPC);
            String Ant = data.getString(WmsConstant.DEVICE_TYPE_RFID_TGDATA_ANT);
            String ReadTime = data.getString(WmsConstant.DEVICE_TYPE_RFID_TGDATA_READTIME);
            String Count = data.getString(WmsConstant.DEVICE_TYPE_RFID_TGDATA_COUNT);
            String RSSI = data.getString(WmsConstant.DEVICE_TYPE_RFID_TGDATA_RSSI);
            busiScanLog.setScanType(WmsConstant.DEVICE_TYPE_DEVICE_TYPE);
            busiScanLog.setMarkType(WmsConstant.DEVICE_TYPE_RFID);
            busiScanLog.setMarkNo(TagEPC);
            busiScanLog.setMacId(deviceno);
            busiScanLog.setOperResult(result.toJSONString());
            busiScanLog.setRemark("");
            busiScanLog.setLinkNo("");
            busiScanLog.setLinkType("");
            busiScanLog.setLinkLineItemNo("");
            busiScanLogService.save(busiScanLog);
        }

        return Result.OK();
    }
}
