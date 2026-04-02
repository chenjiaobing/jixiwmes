package com.base.modules.wms.sps.api;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiTaskFanbao;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiTaskFanbaoService;
import com.base.modules.wms.sps.entity.SpsAgvAddr;
import com.base.modules.wms.sps.entity.SpsBindingAgv;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.service.ISpsAgvAddrService;
import com.base.modules.wms.sps.service.ISpsBindingAgvService;
import com.base.modules.wms.sps.service.ISpsDeviceService;
import com.base.modules.wms.sps.service.ISpsTaskService;
import com.base.modules.wms.sps.util.SpsToAgvUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

@Validated
@RequestMapping("/api/AGV")
@Controller
@Slf4j
public class AgvToSpsApi {

    @Autowired
    SpsToAgvUtil spsToAgvUtil;
    @Autowired
    ISpsDeviceService spsDeviceService;
    @Autowired
    ISpsAgvAddrService spsAgvAddrService;
    @Autowired
    ISpsBindingAgvService spsBindingAgvService;
    @Autowired
    ISpsTaskService spsTaskService;
    @Autowired
    private IBusiTaskFanbaoService taskFanbaoService;
    @Autowired
    private IBusiOmService omService;

    /**
     * AGV到站接口
     * @param json
     * @return
     */
    @RequestMapping("/AGVArrived")
    @ResponseBody
    public JSONObject AGVArrived(@RequestBody JSONObject json) {
        JSONObject result = result(200, "操作成功","1");
        Object agvCode = json.get("agvCode");// 小车号
        Object productCode = json.get("productCode");// AGV绑定的产品编号
        Object productType = json.get("productType");// 产品类型
        Object stationName = json.get("stationName");// 站点编号
        Object time = json.get("time");// AGV到站时间
        try {
            LambdaQueryWrapper<SpsDevice> qwDevice = new LambdaQueryWrapper<>();
            qwDevice.eq(SpsDevice::getDeviceType, CommonConstant.SPS_DEVICE_TYPE_AGV);
            qwDevice.eq(SpsDevice::getDevicePosition, stationName);
            SpsDevice agv = spsDeviceService.getOne(qwDevice, false);
            if (agv != null) {
                agv.setDevicePosition("");
                spsDeviceService.updateById(agv);
            }
            SpsDevice device = spsDeviceService.getByAgvCode(agvCode+"");
            device.setDevicePosition(stationName+"");

            // 更新设备位置
            device.setDevicePosition(stationName+"");
            device.setIsOut("0");
            // 判断站点是否是线边起点工位
            // 是的话就做一下库存转移
            SpsAgvAddr agvAddr = spsAgvAddrService.getByStationName(stationName+"");
            if (agvAddr != null) {
                if (SPS_AGV_TASK_TYPE_ORIGIN.equals(agvAddr.getMainTaskType())) {
                    device.setProdNo("");
//                    spsTaskService.fulfilTL(agvCode+"",agvAddr.getStationArea());
                }else{
                    String stationArea = agvAddr.getStationArea();
                    // 获取当前小车绑定信息
                    LambdaQueryWrapper<SpsBindingAgv> qwBind = new LambdaQueryWrapper<>();
                    qwBind.eq(SpsBindingAgv::getStatus, CommonConstant.TASK_STATUS_WWC);
                    qwBind.eq(SpsBindingAgv::getAgvCode, agvCode);
                    List<SpsBindingAgv> list = spsBindingAgvService.list(qwBind);
                    for (SpsBindingAgv bindingAgv : list) {
                        bindingAgv.setAttr1(stationName+"");
                        spsBindingAgvService.updateById(bindingAgv);
                    }
                    List<String> omNos = list.stream().map(SpsBindingAgv::getOmNo).collect(Collectors.toList());
                    if (StringUtils.isNotBlank(stationArea) && !CollectionUtils.isEmpty(omNos)){
                        // 站点区域不为空，判断区域内分拣任务是否全部完成，调用放行接口
                        LambdaQueryWrapper<BusiTaskFanbao> qwFj = new LambdaQueryWrapper<>();
                        qwFj.in(BusiTaskFanbao::getLinkNo,omNos);
                        qwFj.in(BusiTaskFanbao::getWarehouseCode,device.getAttr1());
                        qwFj.in(BusiTaskFanbao::getSourceStorage, Arrays.asList(stationArea.split(",")));
                        qwFj.eq(BusiTaskFanbao::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
                        int count = taskFanbaoService.count(qwFj);
                        if (count == 0){
                            LambdaQueryWrapper<BusiTaskFanbao> qwFj1 = new LambdaQueryWrapper<>();
                            qwFj1.in(BusiTaskFanbao::getLinkNo,omNos);
                            qwFj1.eq(BusiTaskFanbao::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
                            int count1 = taskFanbaoService.count(qwFj1);
                            if (count1 == 0){
                                device.setProdNo("");
                                spsTaskService.fulfilTL(agvCode+"",agvAddr.getStationArea());
                            }
                            result = result(200, "操作成功","1");
                        }else {
                            result = result(200, "操作成功","0");
                        }
                    }
                }
            }
            spsDeviceService.updateById(device);
        } catch (Exception e) {
            result = result(500, e.getMessage(),"0");
        }

        spsToAgvUtil.saveMessage(result,"AGVArrived",json);
        return result;
    }
    /**
     * AGV离站接口
     * @param json
     * @return
     */
    @RequestMapping("/AGVLeaved")
    @ResponseBody
    public JSONObject AGVLeaved(@RequestBody JSONObject json) {
        JSONObject result1 = result();
        Integer agvCode = json.getInteger("agvCode");// 小车号
        String productCode = json.getString("productCode");// AGV绑定的产品编号
        Integer productType = json.getInteger("productType");// 产品类型
        String stationName = json.getString("stationName");// 站点编号
        Date time = json.getDate("time");// AGV到站时间

        try {
            SpsDevice device = spsDeviceService.getByAgvCode(agvCode+"");
            device.setDevicePosition(stationName);

            // 更新离站状态
            device.setIsOut("1");
            spsDeviceService.updateById(device);

            // 判断是否需要调用上下料车任务
            SpsAgvAddr agvAddr = spsAgvAddrService.getByStationName(stationName);

        } catch (Exception e) {
            result1 = result(500,e.getMessage(),null);
        }

        spsToAgvUtil.saveMessage(result1,"AGVLeaved",json);
        return result1;
    }


    /**
     * AGV到达任务地标后调用
     * @param json
     * @return
     */
    @RequestMapping("/AGVRequestMes")
    @ResponseBody
    public JSONObject AGVRequestMes(@RequestBody JSONObject json) {
        JSONObject result1 = result();
        Integer agvCode = json.getInteger("agvCode");// 小车号
        String taskCode = json.getString("TaskCode");// 任务编码
        Integer currentNodeCode = json.getInteger("CurrentNodeCode");// 小车当前站点
        Date time = json.getDate("time");// AGV到站时间
        Integer spareField1 = json.getInteger("spareField1");// 备注
        Integer spareField2 = json.getInteger("spareField2");// 备注
        String spareField3 = json.getString("spareField3");// 备注
        String spareField4 = json.getString("spareField4");// 备注

        try {
            SpsAgvAddr agvAddr = spsAgvAddrService.getByStationName(currentNodeCode+"");
            String mainTaskType = agvAddr.getMainTaskType();
            String stationNext = agvAddr.getStationNext();
            // 下料车的话执行库存转移的方法
            if (SPS_AGV_TASK_TYPE_PUT.equals(mainTaskType)){
//                spsTaskService.fulfilTL(agvCode+"",agvAddr.getStationArea());
            }

            // 下料后再次调用放行接口
            // 调用AGV放行接口
//            String s = spsToAgvUtil.postReleaseAGV(agvCode, 1, stationNext);
//            JSONObject result = JSON.parseObject(s);
//            Integer code = result.getInteger("code");
//            if (code == HttpStatus.OK.value()){
//                // 放行成功
//            }
        } catch (Exception e) {
            result1 = result(500,e.getMessage(),null);
        }

        spsToAgvUtil.saveMessage(result1,"AGVRequestMes",json);
        return result1;
    }

    /**
     * AGV请求进入自动工位接口
     * @param json
     * @return
     */
    @RequestMapping("/AGVRequestEntry")
    @ResponseBody
    public JSONObject AGVRequestEntry(@RequestBody JSONObject json) {
        JSONObject result1 = result(500,"操作成功",null);
        Object agvCode = json.getString("agvCode");// 小车号
        Object productCode = json.get("productCode");// AGV绑定的产品编号
        Object productType = json.get("productType");// 产品类型
        Object stationName = json.get("stationName");// 站点编号
        Date time = json.getDate("time");// AGV到站时间

        SpsDevice agv = spsDeviceService.getByAgvCode(agvCode+"");

        if (StringUtils.isBlank(stationName+"") || agv == null){
            return result1;
        }

        SpsAgvAddr agvAddr = spsAgvAddrService.getBelongLineByStationArea(stationName+"");

        try {
            String stationArea = agvAddr.getStationArea();
            // 获取当前小车绑定信息
            LambdaQueryWrapper<SpsBindingAgv> qwBind = new LambdaQueryWrapper<>();
            qwBind.eq(SpsBindingAgv::getStatus, CommonConstant.TASK_STATUS_WWC);
            qwBind.eq(SpsBindingAgv::getAgvCode, agvCode);
            List<SpsBindingAgv> list = spsBindingAgvService.list(qwBind);
            List<String> omNos = list.stream().map(SpsBindingAgv::getOmNo).collect(Collectors.toList());
            if (StringUtils.isNotBlank(stationArea) && !CollectionUtils.isEmpty(omNos)){
                // 站点区域不为空，判断区域内分拣任务是否全部完成，调用放行接口
                LambdaQueryWrapper<BusiTaskFanbao> qwFj = new LambdaQueryWrapper<>();
                qwFj.in(BusiTaskFanbao::getLinkNo,omNos);
                qwFj.in(BusiTaskFanbao::getWarehouseCode,agv.getAttr1());
                qwFj.in(BusiTaskFanbao::getSourceStorage, Arrays.asList(stationArea.split(",")));
                qwFj.eq(BusiTaskFanbao::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
                int count = taskFanbaoService.count(qwFj);
                if (count == 0){
                    LambdaQueryWrapper<BusiTaskFanbao> qwFj1 = new LambdaQueryWrapper<>();
                    qwFj1.in(BusiTaskFanbao::getLinkNo,omNos);
                    qwFj1.eq(BusiTaskFanbao::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
                    int count1 = taskFanbaoService.count(qwFj1);
                    if (count1 == 0){
                        // 更新出库单为已完成
                        LambdaUpdateWrapper<BusiOm> upOm = new LambdaUpdateWrapper<>();
                        upOm.in(BusiOm::getOmNo,omNos);
                        upOm.set(BusiOm::getStatus,CommonConstant.TASK_DAYPLAN_STATUS_YWC);
                        upOm.set(BusiOm::getAttr5,CommonConstant.TASK_STATUS_YWC);
                        omService.update(upOm);
                    }
                    result1.put("code","200");
                }
            }else{
                result1.put("code","200");
            }
        } catch (Exception e) {
            result1.put("code","200");
            result1.put("message",e.getMessage());
        }
        try {
            spsToAgvUtil.saveMessage(result1,"AGVRequestEntry",json);
        } catch (Exception e) {
        }
        return result1;
    }

    private JSONObject result(int code,String msg,String data){
        JSONObject resultJson = new JSONObject();
        resultJson.put("data",data);
        resultJson.put("message",msg);
        resultJson.put("code",code);
        resultJson.put("count",0);
        return resultJson;
    }
    private JSONObject result(){
        JSONObject resultJson = new JSONObject();
        resultJson.put("data",null);
        resultJson.put("message","操作成功");
        resultJson.put("code",200);
        resultJson.put("count",0);
        return resultJson;
    }
}
