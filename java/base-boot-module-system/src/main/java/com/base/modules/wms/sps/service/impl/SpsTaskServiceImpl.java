package com.base.modules.wms.sps.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.sps.entity.SpsAgvAddr;
import com.base.modules.wms.sps.entity.SpsApiEntity;
import com.base.modules.wms.sps.entity.SpsBindingAgv;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.service.ISpsAgvAddrService;
import com.base.modules.wms.sps.service.ISpsBindingAgvService;
import com.base.modules.wms.sps.service.ISpsDeviceService;
import com.base.modules.wms.sps.service.ISpsTaskService;
import com.base.modules.wms.sps.util.SpsToAgvUtil;
import com.base.modules.wms.util.ListUtils;
import com.base.modules.wms.util.WmsRedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.SPS_OM_STATUS_FJZ;
import static com.base.common.constant.CommonConstant.TASK_STATUS_WWC;

@Slf4j
@Service
public class SpsTaskServiceImpl implements ISpsTaskService {

    @Autowired
    private IBusiTaskFanbaoService taskFanbaoService;
    @Autowired
    private IBusiTaskFanbaoHisService taskFanbaoHisService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private ISpsDeviceService spsDeviceService;
    @Autowired
    private ISpsAgvAddrService agvAddrService;
    @Autowired
    private ISpsBindingAgvService bindingAgvService;
    @Autowired
    private SpsToAgvUtil spsToAgvUtil;
    @Autowired
    private IBusiMesJoinEpcService mesJoinEpcService;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;

    @Override
    public String updateTask(SpsApiEntity param) {
        String query01 = param.getQuery01(); // 操作人
        String query02 = param.getQuery02(); // 位置
        String query03 = param.getQuery03(); // 位置
        if (StringUtils.isBlank(query03)){
            return "";
        }
        String[] ids = query03.split(",");
        String belongLine = "";
        for (String id : ids) {
            // 获取所有已绑定工单排序
            LambdaQueryWrapper<BusiTaskFanbao> qwFj = new LambdaQueryWrapper<>();
            qwFj.eq(BusiTaskFanbao::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
            qwFj.eq(BusiTaskFanbao::getId, id);
            List<BusiTaskFanbao> fanbaos = taskFanbaoService.list(qwFj);

            if (CollectionUtils.isEmpty(fanbaos)){
                continue;
            }

            BusiTaskFanbao fj = fanbaos.get(0);

            belongLine = fj.getBelongLine();

            if (fj.getTaskStatus().equals(CommonConstant.TASK_STATUS_YWC)){
                continue;
            }

            // 更新任务
            fj.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
            fj.setCompleteNum(fj.getTaskNum());
            fj.setOperUser(query01);
            fj.setOperTime(new Date());
            taskFanbaoService.updateById(fj);

            // 插入历史任务
            BusiTaskFanbaoHis fjHis = new BusiTaskFanbaoHis();
            BeanUtils.copyProperties(fj,fjHis);
            taskFanbaoHisService.save(fjHis);

            // 更新库存
            stockService.saveFkc(fj.getAttr4(),fj.getTaskNum(),fj.getLinkNo());

            String stock = stockService.saveStock(fj,CommonConstant.STOCK_STATUS_ZY,fj.getCompleteNum(),fj.getCompleteNum());

        }
        return belongLine;
    }

    @Override
    public String mspSwitch(String agvCode, String scanMacNo, String epc,String warehouseCode,String beLine) {
        Map<String,Map<String,List<String>>> map = new HashMap<>();
        List<BusiTaskFanbao> fanbaos = new ArrayList<>();
        List<String> omNos = new ArrayList<>();
        String stationArea = "";
        String nextAddr = "";
        SpsDevice agvDev = null;
        String message = "操作成功";
        if (StringUtils.isNotBlank(epc)){
            agvDev = spsDeviceService.getByAgvCode(epc);
            if (agvDev == null) {
                return "未找到墨水屏";
            }
            SpsDevice scanMac = spsDeviceService.getByAgvCode(scanMacNo);
            agvCode = agvDev.getProdNo();
            if (StringUtils.isBlank(agvCode)){
                // 扫描到没绑定的就默认灭灯
                Map<String,String> mapParam = new HashMap<>();
                mapParam.put("isOFF","false");
                if (StringUtils.isBlank(scanMacNo)) {
//                    mapParam.put("isBut","1");
                }
                // 调用墨水屏灭灯接口
                spsToAgvUtil.postMsp(agvDev,mapParam,map);
                agvDev.setStatus("0");  // 设置为灭灯
                agvDev.setAttr6("0");  // 设置为灭灯
                spsDeviceService.updateById(agvDev);

                spsToAgvUtil.sendCmd(map);
                return "绑定AGV为空";
            }
            warehouseCode = agvDev.getAttr1();
            synchronized (this) {
//                Map<String, String> mapParam = getMspHX(binNo);
                Map<String,String> mapParam = new HashMap<>();
                mapParam.put("isOFF","false");
                if (StringUtils.isBlank(scanMacNo)) {
//                    mapParam.put("isBut","1");
                }
                // 调用墨水屏灭灯接口
                spsToAgvUtil.postMsp(agvDev,mapParam,map);
                String taskId = agvDev.getAttr4();

                // 当前是亮灯状态  完成一条分拣任务
                SpsApiEntity param = new SpsApiEntity();
                if (scanMac != null) {
                    param.setQuery01(scanMac.getUsePerson());
                }
                param.setQuery02(agvDev.getDevicePosition());
                param.setQuery03(taskId);
                beLine = updateTask(param);

                agvDev.setStatus("0");  // 设置为灭灯
                agvDev.setAttr6("0");  // 设置为灭灯
                spsDeviceService.updateById(agvDev);
            }

            // 根据设备位置拿到对应的站点
        }

        // 获取当前小车绑定信息
        LambdaQueryWrapper<SpsBindingAgv> qwBind = new LambdaQueryWrapper<>();
        qwBind.eq(SpsBindingAgv::getStatus, CommonConstant.TASK_STATUS_WWC);
        qwBind.eq(SpsBindingAgv::getAgvCode, agvCode);
        List<SpsBindingAgv> list = bindingAgvService.list(qwBind);
        if (list.isEmpty()){
            spsToAgvUtil.sendCmd(map);
            return "Agv无绑定信息";
        }
        omNos = list.stream().map(SpsBindingAgv::getOmNo).collect(Collectors.toList());

        if (StringUtils.isBlank(warehouseCode)){
            warehouseCode = "100";
        }
        ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(warehouseCode);

        // 点亮下一个墨水屏
        // 根据出库单号拿到需要点亮的工位
        LambdaQueryWrapper<BusiTaskFanbao> qwFj = new LambdaQueryWrapper<>();
        qwFj.in(BusiTaskFanbao::getLinkNo,omNos);
        qwFj.eq(BusiTaskFanbao::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
        int count = taskFanbaoService.count(qwFj);
        if (count == 0){
            fulfilTL(agvCode,null);
            if (agvDev != null) {
                agvDev.setAttr4("");  // 重置绑定任务
                agvDev.setProdNo("");  // 重置绑定agv
                spsDeviceService.updateById(agvDev);
            }
            spsToAgvUtil.sendCmd(map);
            return "无下一分拣任务";
        }
        if ("1".equals(whControl.getIsDouble())){
            if (StringUtils.isNotBlank(beLine)) {
                qwFj.eq(BusiTaskFanbao::getBelongLine,beLine);
            }
        }
        fanbaos = taskFanbaoService.list(qwFj);

        if (CollectionUtils.isEmpty(fanbaos)){
            if (agvDev != null) {
                agvDev.setAttr4("");  // 重置绑定任务
                agvDev.setProdNo("");  // 重置绑定agv
                spsDeviceService.updateById(agvDev);
            }
            spsToAgvUtil.sendCmd(map);
            return "无下一分拣任务";
        }

        int attr1 = Integer.parseInt(StringUtils.isBlank(whControl.getAttr1()) ? "1" : whControl.getAttr1());
        LambdaQueryWrapper<SpsDevice> qwDevs = new LambdaQueryWrapper<>();
        qwDevs.eq(SpsDevice::getProdNo,agvCode);
        qwDevs.eq(SpsDevice::getStatus,"1");
        if ("1".equals(whControl.getIsDouble())){
            if (StringUtils.isNotBlank(beLine)) {
                qwDevs.exists("select 1 from base_bin a where sps_device.device_position = a.bin_no and a.bin_group = '"+beLine+"'");
            }
        }
        int count1 = spsDeviceService.count(qwDevs);
        if (count1 > attr1){
            if (agvDev != null) {
                agvDev.setAttr4("");  // 重置绑定任务
                agvDev.setProdNo("");  // 重置绑定agv
                spsDeviceService.updateById(agvDev);
            }
            spsToAgvUtil.sendCmd(map);
            return "";
        }

        Map<String, List<BusiTaskFanbao>> fanbaoMap = null;
        if ("1".equals(whControl.getIsDouble())) {
            fanbaoMap = fanbaos.stream().collect(Collectors.groupingBy(BusiTaskFanbao::getBelongLine, Collectors.toList()));
        }else{
            fanbaoMap = new HashMap<>();
            fanbaoMap.put("one",fanbaos);
        }

        boolean flag = true;

        for (Map.Entry<String, List<BusiTaskFanbao>> entry : fanbaoMap.entrySet()) {
            fanbaos = entry.getValue();
            // 通过出库排序策略对工位排序
            Map<String, List<BusiTaskFanbao>> binNoMap = fanbaos.stream().collect(Collectors.groupingBy(BusiTaskFanbao::getSourceStorage, Collectors.toList()));

            List<BusiTaskFanbao> taskFanbaos = new ArrayList<>();
            for (Map.Entry<String, List<BusiTaskFanbao>> entry1 : binNoMap.entrySet()) {
                taskFanbaos.add(entry1.getValue().get(0));
            }

            if (taskFanbaos.size() > 1){
                ConfStorType confStockTye = wmsRedisUtil.queryStorType(CommonConstant.BASE_STORETYPE_SPSFJQ, warehouseCode);
                // 通过出库排序策略对工位排序
                String[] sortNameArr = {"sourceStorage"};
                boolean[] isAscArr = {true};
                ListUtils.movingType(taskFanbaos,confStockTye,sortNameArr,isAscArr);
            }

            int i = 0;
            int numD = Integer.parseInt(StringUtils.isNotBlank(whControl.getNumd()) ? whControl.getNumd() : "1");

            for (BusiTaskFanbao fanbao : taskFanbaos) {

                String binNo = fanbao.getSourceStorage();

                List<BusiTaskFanbao> fanbaoList = binNoMap.get(binNo);

                String taskId = "";
                BigDecimal big = BigDecimal.ZERO;
                for (BusiTaskFanbao busiTaskFanbao : fanbaoList) {
                    if (StringUtils.isBlank(taskId)) {
                        taskId = busiTaskFanbao.getId();
                    }else{
                        taskId = taskId + "," + busiTaskFanbao.getId();
                    }
                    big = big.add(busiTaskFanbao.getTaskNum());
                }

                i++;
                // 通过工位查询到墨水屏判断是否需要点亮
                String storage = fanbao.getSourceStorage();
                LambdaQueryWrapper<SpsDevice> qwDev = new LambdaQueryWrapper<>();
                qwDev.eq(SpsDevice::getDevicePosition,storage);
                qwDev.eq(SpsDevice::getDeviceType,CommonConstant.SPS_DEVICE_TYPE_MSP);
                SpsDevice device = spsDeviceService.getOne(qwDev, false);
                if (device == null){
                    message = "墨水屏不存在:"+storage;
                    continue;
                }
                if ("0".equals(device.getStatus())){
                    device.setAttr4(taskId);  // 绑定的任务id
                    device.setProdNo(agvCode);  // 绑定的小车号
                    // 点亮工位
                    // 调用墨水屏点亮接口
                    Map<String, String> mapParam = getMspDL(fanbao.getMaterialCode(),fanbao.getTarStorage(),big.intValue()+"",fanbao.getTaskNum().intValue()+"",agvCode);
                    spsToAgvUtil.postMsp(device,mapParam,map);

                    device.setStatus("1");  // 设置为点亮
                    device.setAttr6("0");  // 未收到回调
                    spsDeviceService.updateById(device);
                }else{
                    String attr4 = device.getAttr4() != null ? device.getAttr4() : "";
                    if (!CommonConstant.BUSI_DEFAULT_STATUS_1.equals(device.getAttr6())){
                        if (attr4.contains(fanbao.getId())){
                            if (StringUtils.isNotBlank(epc)) {
                                device.setAttr4(taskId);  // 绑定的任务id
                                device.setStatus("1");  // 设置为点亮
                                device.setAttr6("0");  // 未收到回调
                                device.setProdNo(agvCode);  // 绑定的小车号
                                Map<String, String> mapParam = getMspDL(fanbao.getMaterialCode(),fanbao.getTarStorage(),big.intValue()+"",fanbao.getTaskNum().intValue()+"",agvCode);
                                spsToAgvUtil.postMsp(device,mapParam,map);
                                spsDeviceService.updateById(device);
                            }
                        }else{
                            log.info("上一任务未完成，不点亮当前任务 小车号:"+agvCode);
                            break;
                        }
                    }
                }

                if (agvDev != null && agvDev.getId().equals(device.getId())){
                    flag = false;
                }
                if (i >= numD){
                    break;
                }
            }
        }
        spsToAgvUtil.sendCmd(map);

        if (agvDev != null && flag) {
            agvDev.setAttr4("");  // 重置绑定任务
            agvDev.setProdNo("");  // 重置绑定agv
            spsDeviceService.updateById(agvDev);
        }
        return message;
    }

    public Map<String,String> getMspDL(String materialCode,String binNo,String taskNum,String oneNum,String ageCode){
        Map<String,String> map = new HashMap<>();
        String lineCont1 = "物料件号：{"+materialCode+"}";
        map.put("isOFF","true");
        String lineCont2 = "料车：{"+ageCode+"_"+binNo+"}";
        String lineCont3 = "总数：["+taskNum+".]单车：["+oneNum+".]";
        map.put("lineCont1",lineCont1);
        map.put("lineCont2",lineCont2);
        map.put("lineCont3",lineCont3);
        return map;
    }

    @Override
    public Map<String,String> getMspLC(String lcNo, String planNo, String linkNo){
        Map<String,String> map = new HashMap<>();
        String lineCont1 = "料车编号：{"+lcNo+"}";
        String lineCont2 = "计划编号：{"+planNo+"}";
        String lineCont3 = "VID：{"+linkNo+"}";
        map.put("lineCont1",lineCont1);
        map.put("lineCont2",lineCont2);
        map.put("lineCont3",lineCont3);
        return map;
    }

    private Map<String,String> getMspHX(String binNo){
        if (StringUtils.isBlank(binNo)){
            binNo = ".";
        }
        String lineCont2 = "仓位：{"+binNo+"}";
        BusiStock stock = stockService.getStockCountByBinNo(binNo);
        Map<String,String> map = new HashMap<>();
        map.put("isOFF","false");
        map.put("lineCont2",lineCont2);
        if (stock != null) {
            String lineCont1 = "物料件号：{"+stock.getMaterialCode()+"}";
            lineCont2 = "仓位：{"+binNo+"}";
            String lineCont3 = "库存：{"+stock.getStockNum()+"}";
            map.put("lineCont1",lineCont1);
            map.put("lineCont2",lineCont2);
            map.put("lineCont3",lineCont3);
        }else{
            String lineCont1 = "物料件号：{.}";
            lineCont2 = "仓位：{"+binNo+"}";
            String lineCont3 = "库存：{.}";
            map.put("lineCont1",lineCont1);
            map.put("lineCont2",lineCont2);
            map.put("lineCont3",lineCont3);
        }
        return map;
    }

    /**
     * 终点投料料车库存转移到对应的起始工位
     * @param agvCode
     */
    @Async
    @Override
    public void fulfilTL(String agvCode,String tarBinNo) {
        List<SpsBindingAgv> bindingAgvs;
        synchronized (this) {
            LambdaQueryWrapper<SpsBindingAgv> qwBind = new LambdaQueryWrapper<>();
            qwBind.eq(SpsBindingAgv::getAgvCode,agvCode);
            qwBind.eq(SpsBindingAgv::getStatus, CommonConstant.TASK_STATUS_WWC);
            bindingAgvs = bindingAgvService.list(qwBind);
            if (bindingAgvs == null || bindingAgvs.isEmpty()){
                return;
            }
            for (SpsBindingAgv bindingAgv : bindingAgvs) {
                // 更新绑定表为完成状态
                bindingAgv.setStatus(CommonConstant.TASK_STATUS_YWC);
                bindingAgv.setOutTime(new Date());
                bindingAgvService.updateById(bindingAgv);
            }
            List<String> omNos = bindingAgvs.stream().map(SpsBindingAgv::getOmNo).collect(Collectors.toList());
            // 更新出库单为已完成
            LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
            qwOm.in(BusiOm::getOmNo,omNos);
            qwOm.eq(BusiOm::getAttr5,SPS_OM_STATUS_FJZ);
            List<BusiOm> list1 = omService.list(qwOm);
            for (BusiOm busiOm : list1) {
                busiOm.setStatus(CommonConstant.TASK_DAYPLAN_STATUS_YWC);
                busiOm.setAttr5(CommonConstant.TASK_STATUS_YWC);
                omService.updateById(busiOm);
            }
        }

        for (SpsBindingAgv bindingAgv : bindingAgvs) {
            String stackNo = bindingAgv.getLcNo();
            // 执行库存转移
            stockService.spsTransferStockBath(stackNo,tarBinNo);
        }
    }

    /**
     * 随车移动
     * @param binNo 当前工位
     * @param epc
     */
    @Override
    public void transferStock(String binNo, String epc) {
        // 通过当前工位查询所属线路
        SpsAgvAddr spsAgvAddr = agvAddrService.getBelongLineByStationArea(binNo);
        if (spsAgvAddr != null) {
            String belongLine = spsAgvAddr.getBelongLine();

            // 拿到车辆vin
            BusiMesJoinEpc mesEpc = mesJoinEpcService.getByEpc(epc);
            String vin = mesEpc.getVin();

            // 拿到vin绑定的料车
            LambdaQueryWrapper<SpsBindingAgv> qwBind = new LambdaQueryWrapper<>();
            qwBind.eq(SpsBindingAgv::getVin,vin);
            qwBind.eq(SpsBindingAgv::getBelongLine,belongLine);
            SpsBindingAgv bindingAgv = bindingAgvService.getOne(qwBind, false);
            String lcNo = bindingAgv.getLcNo();

            // 执行库存转移
            stockService.spsTransferStockBath(lcNo,binNo);
        }
    }

    @Override
    public SpsBindingAgv bindingAgv(SpsDevice agv, String belongLine,String lcNo,BusiMesJoinEpc epc){

        LambdaQueryWrapper<SpsBindingAgv> qwBind = new LambdaQueryWrapper<>();
        qwBind.eq(SpsBindingAgv::getAgvCode,agv.getDeviceNo());
        qwBind.eq(SpsBindingAgv::getVin,lcNo);
        qwBind.eq(SpsBindingAgv::getStatus,CommonConstant.TASK_STATUS_WWC);
        int count = bindingAgvService.count(qwBind);
        if (count > 0) {
            return null;
        }

        LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
        qwOm.eq(BusiOm::getOmType, CommonConstant.PLAN_TYPE_SPSSX);
        qwOm.eq(BusiOm::getWarehouseCode, agv.getAttr1());
        qwOm.eq(BusiOm::getLinkType, belongLine);
        qwOm.eq(BusiOm::getStatus, CommonConstant.TASK_DAYPLAN_STATUS_WWC);
        qwOm.eq(BusiOm::getAttr5, CommonConstant.SPS_OM_STATUS_DDZ);
        qwOm.eq(BusiOm::getLinkNo, epc.getVin());
        List<BusiOm> list = omService.list(qwOm);
        for (BusiOm om : list) {
            String linkNo = om.getLinkNo();
            String mesNo = om.getPlanNo();
            String omNo = om.getOmNo();
            om.setAttr5(CommonConstant.SPS_OM_STATUS_FJZ);
            omService.updateById(om);
            LambdaQueryWrapper<BusiTaskFanbao> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(BusiTaskFanbao::getLinkNo,omNo);
            List<BusiTaskFanbao> fjList = taskFanbaoService.list(queryWrapper);
            for (BusiTaskFanbao fj : fjList) {
                fj.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
                fj.setStackNo(lcNo);
            }
            taskFanbaoService.updateBatchById(fjList);

            SpsBindingAgv bindingAgv = new SpsBindingAgv();
            bindingAgv.setAgvCode(agv.getDeviceNo());
            bindingAgv.setMesNo(mesNo);
            bindingAgv.setOmNo(omNo);
            bindingAgv.setVin(linkNo);
            bindingAgv.setLcNo(lcNo);
            bindingAgv.setBelongLine(belongLine);
            bindingAgv.setStatus(CommonConstant.TASK_STATUS_WWC);
            bindingAgv.setInTime(new Date());
            agv.setProdNo(om.getPlanNo());
            spsDeviceService.updateById(agv);
            return bindingAgv;
        }
        return null;
    }

}
