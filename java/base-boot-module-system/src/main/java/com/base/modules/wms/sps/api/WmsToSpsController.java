package com.base.modules.wms.sps.api;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.ds.ItemDataSource;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.modules.wms.base.entity.BaseContainer;
import com.base.modules.wms.base.entity.BaseContainerType;
import com.base.modules.wms.base.service.IBaseContainerService;
import com.base.modules.wms.base.service.IBaseContainerTypeService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.print.entity.PrintTemp;
import com.base.modules.wms.print.service.IPrintTempService;
import com.base.modules.wms.sps.async.SpsAsyncUtil;
import com.base.modules.wms.sps.entity.SpsAgvAddr;
import com.base.modules.wms.sps.entity.SpsBindingAgv;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.entity.SpsMessage;
import com.base.modules.wms.sps.service.*;
import com.base.modules.wms.sps.util.SpsGenerateUtil;
import com.base.modules.wms.sps.util.SpsToAgvUtil;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsPrintUtil;
import com.base.modules.wms.util.WmsRedisUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger.web.SecurityConfigurationBuilder;
import springfox.documentation.swagger.web.UiConfigurationBuilder;

import javax.servlet.http.HttpServletRequest;
import javax.sql.DataSource;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description:
 * @Author: base-boot
 * @Date: 2023-02-13
 * @Version: V1.0
 */
@Api(tags = "SPS控制器")
@RestController
@RequestMapping("/sps/busi")
@Slf4j
public class WmsToSpsController {
    @Autowired
    private SpsGenerateUtil spsGenerateUtil;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiPlanInfoService planInfoService;
    @Autowired
    private ISpsAgvAddrService spsAgvAddrService;
    @Autowired
    private ISpsDeviceService spsDeviceService;
    @Autowired
    private ISpsBindingAgvService bindingAgvService;
    @Autowired
    private IBusiMesJoinEpcService mesJoinEpcService;
    @Autowired
    private SpsToAgvUtil spsToAgvUtil;
    @Autowired
    private ISpsTaskService spsTaskService;
    @Autowired
    private IBusiTaskFanbaoService taskFanbaoService;
    @Autowired
    private IBaseContainerTypeService baseContainerTypeService;
    @Autowired
    private IBaseContainerService baseContainerService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private IBusiScanLogService busiScanLogService;

    @Autowired
    private IPrintTempService printTempService;
    @Autowired
    private SpsAsyncUtil spsAsyncUtil;
    @Autowired
    private IBusiTaskImHisService taskImHisService;
    @Autowired
    private WmsPrintUtil wmsPrintUtil;
    @Autowired
    private AgvToSpsApi agvToSpsApi;
    @Autowired
    private ISpsMessageService spsMessageService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;

    /**
     * 出库单绑定料车agv
     *
     * @param req
     * @return
     */
    @AutoLog(value = "出库单绑定料车agv-出库单绑定料车agv")
    @ApiOperation(value = "出库单绑定料车agv-出库单绑定料车agv", notes = "出库单绑定料车agv-出库单绑定料车agv")
    @GetMapping(value = "/bindingLcNo")
    public Result<?> bindingLcNo(@RequestParam(name = "serialnumber", required = false) String scanMacNo,
                                 @RequestParam(name = "agvCode", required = false) String agvCode,
                                 @RequestParam(name = "belongLine", required = false) String belongLine,
                                 @RequestParam(name = "epc") String lcNos,
                                 HttpServletRequest req) {
        log.info("本次入站料车:"+lcNos+" 线路:"+belongLine);
        String[] split = lcNos.split(",");
        for (String lcNo : split) {
            String key = CommonConstant.PREFIX_REDIS_CONF+"SPS_" + lcNo;
            if (redisUtil.hasKey(key)) {
                return Result.error("C202(01):出库单绑定料车agv-出库单绑定料车agv,重复发送！！");
            } else {
                redisUtil.set(key, "1",120);
            }
        }

        List<Map<String,String>> dataShow = null;
        String msg = "";
        try {
            dataShow = new ArrayList<>();
            String warehouseCode = "";

            SpsDevice agv = null;
            SpsAgvAddr spsAgvAddr = null;
            String stationName = null; // 站点编号

            if (StringUtils.isNotBlank(belongLine)){
                if ("1".equals(belongLine)){
                    stationName = CommonConstant.SPS_ADDR_26;
                }else if ("2".equals(belongLine)){
                    stationName = CommonConstant.SPS_ADDR_5;
                }else{
                    return Result.error("C202(02):线路错误");
                }
                JSONObject param = new JSONObject();
                param.put("agvCode",agvCode);
                param.put("stationName",stationName);
                JSONObject jsonObject = agvToSpsApi.AGVArrived(param);
                if (!jsonObject.getString("code").equals("200")){
                    return Result.error("C202(03):agv到站错误");
                }
                LambdaQueryWrapper<SpsDevice> qwDevice = new LambdaQueryWrapper<>();
                qwDevice.eq(SpsDevice::getDeviceNo, agvCode);
                agv = spsDeviceService.getByAgvCode(agvCode);
                if (agv == null) {
                    return Result.error("C202(04):未找到agv");
                }
            }else{
                if (StringUtils.isBlank(agvCode) && StringUtils.isNotBlank(scanMacNo)) {
                    SpsDevice spsDevice = spsDeviceService.getByAgvCode(scanMacNo);
                    stationName = spsDevice.getDevicePosition();
                    spsAgvAddr = spsAgvAddrService.getByStationName(stationName);
                    LambdaQueryWrapper<SpsDevice> qwDevice = new LambdaQueryWrapper<>();
                    qwDevice.eq(SpsDevice::getDeviceType, CommonConstant.SPS_DEVICE_TYPE_AGV);
                    qwDevice.eq(SpsDevice::getDevicePosition, stationName);
                    agv = spsDeviceService.getOne(qwDevice, false);
                    if (agv == null) {
                        return Result.error("C202(05):未找到agv");
                    }
                    agvCode = agv.getDeviceNo();
                    warehouseCode = agv.getAttr1();
                } else {
                    LambdaQueryWrapper<SpsDevice> qwDevice = new LambdaQueryWrapper<>();
                    qwDevice.eq(SpsDevice::getDeviceNo, agvCode);
                    agv = spsDeviceService.getByAgvCode(agvCode);
                    if (agv == null) {
                        return Result.error("C202(06):未找到agv");
                    }
                    warehouseCode = agv.getAttr1();
                    stationName = agv.getDevicePosition();
                    spsAgvAddr = spsAgvAddrService.getByStationName(stationName);
                }
                if (spsAgvAddr == null) {
                    return Result.error("C202(07):未找到站点");
                }
                if (!SPS_AGV_TASK_TYPE_ORIGIN.equals(spsAgvAddr.getMainTaskType())) {
                    return Result.error("C202(08):agv未到站");
                }
                belongLine = spsAgvAddr.getBelongLine();
            }

            for (String lcNo : split) {
                BaseContainerType containerType = baseContainerTypeService.getByStackNo(lcNo);
                if (containerType == null) {
                    return Result.error("C202(09):未找到料车");
                }
                BaseContainer container = baseContainerService.getByConType(containerType.getContainerType(), "1000");
                if (!CommonConstant.SPS_CONTAINER_TYPE_SPS1.equals(container.getContainerLb())
                        && !CommonConstant.SPS_CONTAINER_TYPE_SPS2.equals(container.getContainerLb())) {
                    return Result.error("C202(010):料车类型错误");
                }

                lcNo = containerType.getContainerNo();

                LambdaQueryWrapper<SpsBindingAgv> qwBind = new LambdaQueryWrapper<>();
                qwBind.eq(SpsBindingAgv::getLcNo, lcNo);
                qwBind.eq(SpsBindingAgv::getStatus, CommonConstant.TASK_STATUS_WWC);
                int count = bindingAgvService.count(qwBind);
                if (count > 0) {
                    return Result.error("C202(11):当前料车已绑定");
                }
            }
            if (StringUtils.isNotBlank(agvCode)) {
                LambdaQueryWrapper<SpsBindingAgv> qwBind = new LambdaQueryWrapper<>();
                qwBind.eq(SpsBindingAgv::getAgvCode, agvCode);
                qwBind.eq(SpsBindingAgv::getStatus, CommonConstant.TASK_STATUS_WWC);
                int count = bindingAgvService.count(qwBind);
                if (count > 0) {
                    return Result.error("C202(12):当前AGV正在分拣中");
                }
            }
            Page<BusiMesJoinEpc> page1 = new Page<>(1, split.length);
            QueryWrapper<BusiMesJoinEpc> qwPlanInfo = new QueryWrapper<>();
            if (BUSI_DEFAULT_STATUS_1.equals(belongLine)) {
                qwPlanInfo.eq("attr5", BUSI_PLAN_STATUS_WSC);
            } else {
                qwPlanInfo.eq("attr5", CommonConstant.BUSI_PLAN_STATUS_YSC);
            }
            qwPlanInfo.orderByAsc("attr2");
            qwPlanInfo.orderByAsc("convert(numeric(10,0),seq)");
            qwPlanInfo.orderByAsc("SUBSTRING(VIN, (DATALENGTH(VIN) - 4), 5)");
            List<BusiMesJoinEpc> records = mesJoinEpcService.page(page1, qwPlanInfo).getRecords();
            if (records == null || records.isEmpty()) {
                return Result.error("C202(13):未找到vin");
            }
            String mesNo = "";
            boolean flag = false;
            int i = 0;
            for (BusiMesJoinEpc epc : records) {
                if (StringUtils.isBlank(mesNo)){
                    i++;
                    mesNo = epc.getMesNo();
                }else{
                    if (!mesNo.equals(epc.getMesNo())){
                        flag = true;
                    }else{
                        i++;
                    }
                }

            }
            if (flag){
                return Result.error("C202(14):本次只能分拣%s台！",i);
            }

            QueryWrapper<BusiMesJoinEpc> qwPlanInfo1 = new QueryWrapper<>();
            qwPlanInfo1.select(" TOP 1 *");
            qwPlanInfo1.eq("mes_no",mesNo);
            qwPlanInfo1.orderByDesc("start_seq");
            BusiMesJoinEpc one = mesJoinEpcService.getOne(qwPlanInfo1);
            Integer startSeq = one.getStartSeq() != null ? one.getStartSeq() : 0;
            int j = 0;
            List<SpsBindingAgv> bindingAgvs = new ArrayList<>();
            String seq = generateCodeUtil.generateSeq(SPS_BIND_SEQ);
            for (BusiMesJoinEpc epc : records) {
                startSeq++;
                String lcNo = split[j];
                epc.setAttr3(lcNo);
                j++;
                long start = System.currentTimeMillis();
                spsGenerateUtil.generateOmSps(epc);
                long end = System.currentTimeMillis();
                log.info("sps生成任务耗时:"+ (end-start));

                SpsBindingAgv bindingAgv = spsTaskService.bindingAgv(agv, belongLine, lcNo, epc);
                if (bindingAgv != null) {
                    bindingAgv.setAttr1(seq);
                    bindingAgvs.add(bindingAgv);
                    if (BUSI_DEFAULT_STATUS_1.equals(belongLine)) {
                        if (epc.getStartSeq() == null) {
                            epc.setStartSeq(startSeq);
                            mesJoinEpcService.updateById(epc);
                        }
                    }
                }
                Map<String,String> map = new HashMap<>();
                map.put("planNo",epc.getMesNo());
                map.put("vin",epc.getVin());
                map.put("lcNo",lcNo);
                map.put("VSN",epc.getAttr1());
                map.put("dataId",epc.getId());
                dataShow.add(map);

                // 调用墨水屏显示
                SpsDevice spsLcMsp = spsDeviceService.getByAgvCode(lcNo);
                if (spsLcMsp != null) {
                    Map<String, String> mapParam = spsTaskService.getMspLC(lcNo, epc.getMesNo(), epc.getVin());
//                    spsToAgvUtil.postMsp(spsLcMsp, mapParam);
                }
            }
            bindingAgvService.saveBatch(bindingAgvs);
//            msg = spsTaskService.mspSwitch(agvCode, null, null, warehouseCode);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
            for (String lcNo : split) {
                String key = CommonConstant.PREFIX_REDIS_CONF + "SPS_" + lcNo;
                redisUtil.del(key);
            }
        }
        Map<String, Object> printMap = getPrintMap(dataShow);
        if (StringUtils.isNotBlank(msg) && !"操作成功".equals(msg)){
            return Result.error(msg);
        }
        return Result.OK(printMap);
    }

    /**
     * 返回当前能分拣的台数
     *
     * @param req
     * @return
     */
    @AutoLog(value = "返回当前能分拣的台数-返回当前能分拣的台数")
    @ApiOperation(value = "返回当前能分拣的台数-返回当前能分拣的台数", notes = "返回当前能分拣的台数-返回当前能分拣的台数")
    @GetMapping(value = "/getFjts")
    public Result<?> getFjts(@RequestParam("belongLine") String belongLine,
                             HttpServletRequest req) {
        ConfWhControl whControl = wmsRedisUtil.queryConfWhControl("100");
        int attr5 = Integer.parseInt(whControl.getAttr5() != null ? whControl.getAttr5() : "3");
        QueryWrapper<BusiMesJoinEpc> qwPlanInfo = new QueryWrapper<>();
        qwPlanInfo.select(" TOP "+attr5+" *");
        if (BUSI_DEFAULT_STATUS_1.equals(belongLine)) {
            qwPlanInfo.eq("attr5", BUSI_PLAN_STATUS_WSC);
        } else {
            qwPlanInfo.eq("attr5", CommonConstant.BUSI_PLAN_STATUS_YSC);
        }
        qwPlanInfo.orderByAsc("attr2");
        qwPlanInfo.orderByAsc("convert(numeric(10,0),seq)");
        qwPlanInfo.orderByAsc("SUBSTRING(VIN, (DATALENGTH(VIN) - 4), 5)");
        List<BusiMesJoinEpc> records = mesJoinEpcService.list(qwPlanInfo);
        if (records == null || records.isEmpty()) {
            return Result.OK("本次可分拣0台！");
        }
        String mesNo = "";
        boolean flag = false;
        int i = 0;
        for (BusiMesJoinEpc epc : records) {
            if (StringUtils.isBlank(mesNo)){
                i++;
                mesNo = epc.getMesNo();
            }else{
                if (!mesNo.equals(epc.getMesNo())){
                    flag = true;
                }else{
                    i++;
                }
            }
        }
        return Result.OK("本次可分拣"+i+"台！");
    }

    /**
     * PDA任务完成时获取打印信息
     * @return
     */
    public Map<String,Object> getPrintMap(List<Map<String,String>> dataShow) {
        Map<String,Object> map = new HashMap<>();
        List<String> printList = new ArrayList<>();

        PrintTemp printTemp = wmsPrintUtil.printZpl("", "sps_bind");
        Assert.notNull(printTemp,"打印服务未配置！");
        for (Map<String, String> map1 : dataShow) {
            String dataId = map1.get("dataId");
            String datacontent = printTemp.getTempData();
            String sql = com.aliyun.oss.common.utils.StringUtils.replace(printTemp.getParam1(),"{query01}",dataId);
            List<Map<String, Object>> maps = printTempService.getlist2(printTemp.getTempNo(),sql);
            for (Map<String, Object> map2 : maps) {
                for (Map.Entry<String, Object> entry : map2.entrySet()) {
                    datacontent = com.aliyun.oss.common.utils.StringUtils.replace(datacontent, "{" + entry.getKey() + "}", entry.getValue()!=null?entry.getValue().toString():"");
                }
            }
            printList.add(datacontent);
        }
        map.put("printList",printList);
        map.put("dataShow",dataShow);
        return map;
    }

    /**
     * 检查agv是否绑定
     *
     * @param req
     * @return
     */
    @AutoLog(value = "标签返回POST")
    @ApiOperation(value = "标签返回", notes = "标签返回")
    @PostMapping(value = "/receivefrombqpost")
    public Result<?> receiveFromBqpost(HttpServletRequest req) {
        String bqid = req.getParameter("bqid");
        String bqnr = req.getParameter("bqnr");
        BusiScanLog busiScanLog = new BusiScanLog();
        busiScanLog.setMarkNo(bqid);
        busiScanLog.setMacId(bqid);
        busiScanLog.setOperResult(bqnr);
        busiScanLogService.save(busiScanLog);
        return Result.OK("操作成功");
    }

    /**
     * 检查agv是否绑定
     *
     * @param req
     * @return
     */
    @AutoLog(value = "标签返回GET")
    @ApiOperation(value = "标签返回", notes = "标签返回")
    @GetMapping(value = "/receivefrombqget")
    public ResponseEntity receiveFromBqget(HttpServletRequest req) {
        String bqid = req.getParameter("bqid");
        String bqnr = req.getParameter("bqnr");
        String type = req.getParameter("type");
        String valueCmd = req.getParameter("valueCmd");
        if (StringUtils.isBlank(type)){
            log.info(String.format("按键灭灯调用bqid=>%s",bqid));
            SpsDevice byBqid = spsDeviceService.getByBqid(bqid);
            if (byBqid == null){
                log.info(String.format("墨水屏标签不存在,bqid=>%s",bqid));
                return new ResponseEntity<>("", HttpStatus.OK);
            }
            String key = CommonConstant.PREFIX_REDIS_CONF + byBqid.getDeviceNo();
            ConfWhControl whControl = wmsRedisUtil.queryConfWhControl("100");
            String time = StringUtils.isNotBlank(whControl.getAttr3()) ? whControl.getAttr3() : "10";
            if (redisUtil.hasKey(key)) {
                log.info(String.format("短时间重复按键灭灯不做操作,bqid=>%s",bqid));
                return new ResponseEntity<>("", HttpStatus.OK);
            } else {
                redisUtil.set(key, "1",Long.parseLong(time));
            }
            BusiScanLog busiScanLog = new BusiScanLog();
            busiScanLog.setMarkNo(bqid);
            busiScanLog.setMacId(bqid);
            busiScanLog.setScanType("按键灭灯");
            busiScanLog.setOperResult(bqnr);
            busiScanLogService.save(busiScanLog);

            if (bqid != null) {
                spsAsyncUtil.mspButtonOff(bqid,busiScanLog.getId());
            }
        }else if (BUSI_DEFAULT_STATUS_2.equals(type)){
            // f0314c07ffb60000
            log.info(String.format("命令执行结果回调命令key=>%s,value=>%s",bqid,bqnr));
            BusiScanLog busiScanLog = new BusiScanLog();
            busiScanLog.setMarkNo(bqid);
            busiScanLog.setMacId(bqid);
            busiScanLog.setScanType("执行命令回调");
            busiScanLog.setOperResult(bqnr);
            busiScanLog.setRemark(valueCmd);
            busiScanLogService.save(busiScanLog);
            SpsDevice spsBq = spsDeviceService.getByBqid(bqid);
            if (spsBq == null){
                log.info(String.format("墨水屏标签不存在,bqid=>%s",bqid));
                return new ResponseEntity<>("", HttpStatus.OK);
            }
            if (BUSI_DEFAULT_STATUS_1.equals(spsBq.getStatus())){
                spsBq.setAttr6("1");
                spsDeviceService.updateById(spsBq);
                log.info(String.format("墨水屏标签成功点亮,bqid=>%s",bqid));
            }else{
                log.info(String.format("墨水屏标签状态未点亮,bqid=>%s",bqid));
            }
        }else if (BUSI_DEFAULT_STATUS_1.equals(type)){
//            log.info(String.format("命令执行结果回调命令key=>%s,value=>%s",bqid,bqnr));
//            if (StringUtils.isNotBlank(bqnr) && bqnr.contains(CommonConstant.SPS_MSP_ML_LD)){
//                String id = bqnr.substring(2, 6);
//                SpsDevice spsBq = spsDeviceService.getByBqid(id);
//                if (spsBq == null){
//                    log.info(String.format("墨水屏标签不存在,bqid=>%s",id));
//                    return new ResponseEntity<>("", HttpStatus.OK);
//                }
//                String key = CommonConstant.PREFIX_REDIS_CONF + spsBq.getDeviceNo();
//                ConfWhControl whControl = wmsRedisUtil.queryConfWhControl("100");
//                String time = StringUtils.isNotBlank(whControl.getAttr3()) ? whControl.getAttr3() : "10";
//                if (redisUtil.hasKey(key)) {
//                    log.info(String.format("短时间重复按键灭灯不做操作,bqid=>%s",bqid));
//                    return new ResponseEntity<>("", HttpStatus.OK);
//                } else {
//                    redisUtil.set(key, "1",Long.parseLong(time));
//                }
//
//                if (!BUSI_DEFAULT_STATUS_1.equals(spsBq.getStatus())){
//                    QueryWrapper<SpsMessage> qwMsg = new QueryWrapper<>();
//                    qwMsg.select("TOP 1 *");
//                    qwMsg.eq("task_code",bqid);
//                    qwMsg.eq("json_content",bqnr);
//                    qwMsg.orderByDesc("create_time");
//                    List<SpsMessage> list = spsMessageService.list(qwMsg);
//                    if (list != null && !list.isEmpty()){
//                        SpsMessage message = list.get(0);
//                        String attr5 = message.getAttr5();
//                        String agvCode = message.getAgvCode();
//                        if (StringUtils.isNotBlank(attr5)){
//                            spsBq.setStatus("1");
//                            spsBq.setAttr4(attr5);
//                            spsBq.setProdNo(agvCode);
//                            spsDeviceService.updateById(spsBq);
//                        }
//                    }
//                }
//            }
        }
        return new ResponseEntity<>("", HttpStatus.OK);
    }

    /**
     * 检查agv是否绑定
     *
     * @param req
     * @return
     */
    @AutoLog(value = "检查agv是否绑定")
    @ApiOperation(value = "检查agv是否绑定", notes = "检查agv是否绑定")
    @GetMapping(value = "/checkAgvBind")
    public Result<?> checkAgvBind(@RequestParam(name = "agvCode") String agvCode,
                                  HttpServletRequest req) {

        SpsDevice agv = spsDeviceService.getByAgvCode(agvCode);
        if (agv == null) {
            return Result.error("C202(15):agv不存在");
        }

//        LambdaQueryWrapper<SpsBindingAgv> qwBind = new LambdaQueryWrapper<>();
//        qwBind.eq(SpsBindingAgv::getAgvCode, agv.getDeviceNo());
//        qwBind.eq(SpsBindingAgv::getStatus, CommonConstant.TASK_STATUS_WWC);
//        int count = bindingAgvService.count(qwBind);
//        if (count > 0) {
//            return Result.error("请勿重复绑定");
//        }

        return Result.OK("操作成功");
    }

    /**
     * 检查lc是否绑定
     *
     * @param req
     * @return
     */
    @AutoLog(value = "检查lc是否绑定")
    @ApiOperation(value = "检查lc是否绑定", notes = "检查lc是否绑定")
    @GetMapping(value = "/checkLcBind")
    public Result<?> checkLcBind(@RequestParam(name = "epc") String epc,
                                 HttpServletRequest req) {
        BaseContainerType containerType = baseContainerTypeService.getByStackNo(epc);
        if (containerType == null) {
            return Result.error("C202(16):未找到料车");
        }
        BaseContainer container = baseContainerService.getByConType(containerType.getContainerType(), "1000");
        if (!CommonConstant.SPS_CONTAINER_TYPE_SPS1.equals(container.getContainerLb())
                && !CommonConstant.SPS_CONTAINER_TYPE_SPS2.equals(container.getContainerLb())) {
            return Result.error("C202(17):料车类型错误");
        }
//        LambdaQueryWrapper<SpsBindingAgv> qwBind = new LambdaQueryWrapper<>();
//        qwBind.eq(SpsBindingAgv::getLcNo, epc);
//        qwBind.eq(SpsBindingAgv::getStatus, CommonConstant.TASK_STATUS_WWC);
//        int count = bindingAgvService.count(qwBind);
//        if (count > 0) {
//            return Result.error("请勿重复绑定");
//        }

        return Result.OK("操作成功");
    }

    /**
     * 灭灯接口
     *
     * @param req
     * @return
     */
    @AutoLog(value = "灭灯接口-灭灯接口")
    @ApiOperation(value = "灭灯接口-灭灯接口", notes = "灭灯接口-灭灯接口")
    @PostMapping(value = "/offLamp")
    public Result<?> offLamp(@RequestParam(name = "scanMacNo") String scanMacNo,
                             @RequestParam(name = "epc") String epc,
                             HttpServletRequest req) {
        String regex = "[\t\n\r\\s]";
        epc = epc.replaceAll(regex, "");
        String key = CommonConstant.PREFIX_REDIS_CONF + epc;
        ConfWhControl whControl = wmsRedisUtil.queryConfWhControl("100");
        String time = StringUtils.isNotBlank(whControl.getAttr3()) ? whControl.getAttr3() : "10";
        String time1 = StringUtils.isNotBlank(whControl.getAttr4()) ? whControl.getAttr4() : "10";
        if (redisUtil.hasKey(key)) {
            String key1 = CommonConstant.PREFIX_REDIS_SPS + epc;
            if (redisUtil.hasKey(key1)) {
                log.info("短时间多次灭灯不做操作");
                return Result.OK("操作成功");
            }else{
                redisUtil.set(key1, "1",Long.parseLong(time1));
            }

            Map<String,Map<String,List<String>>> map2 = new HashMap<>();
            try {
                if ("1".equals(whControl.getIsActSps())) {
                    spsTaskService.mspSwitch(null, scanMacNo, epc, null,null);
                } else {
                    HashMap<String, String> map = new HashMap<>();

                    SpsDevice spsDevice = spsDeviceService.getByAgvCode(epc);

                    String binNo = spsDevice.getDevicePosition();
                    if (StringUtils.isBlank(binNo)) {
                        binNo = ".";
                    }
                    String lineCont2 = "仓位：{" + binNo + "}";
                    BusiStock stock = stockService.getStockCountByBinNo(binNo);
                    if ("1".equals(spsDevice.getStatus())) {
                        map.put("isOFF", "false");
                        spsDevice.setStatus("0");
                    } else {
                        map.put("isOFF", "true");
                        spsDevice.setStatus("1");
                    }
                    map.put("lineCont2", lineCont2);
                    if (stock != null) {
                        String lineCont1 = "物料件号：{" + stock.getMaterialCode() + "}";
                        lineCont2 = "仓位：{" + binNo + "}";
                        String lineCont3 = "数量：{" + stock.getStockNum() + "}";
                        map.put("lineCont1", lineCont1);
                        map.put("lineCont2", lineCont2);
                        map.put("lineCont3", lineCont3);
                    } else {
                        String lineCont1 = "物料件号：{.}";
                        lineCont2 = "料车：{" + binNo + "}";
                        String lineCont3 = "数量：{.}";
                        map.put("lineCont1", lineCont1);
                        map.put("lineCont2", lineCont2);
                        map.put("lineCont3", lineCont3);
                    }
                    spsToAgvUtil.postMsp(spsDevice, map,map2);
                    spsDeviceService.updateById(spsDevice);
                }
                spsToAgvUtil.sendCmd(map2);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }finally {
                redisUtil.del(key);
            }
        } else {
            redisUtil.set(key, "1",Long.parseLong(time));
        }
        return Result.OK("操作成功");
    }



    /**
     * 灭灯接口
     *
     * @param req
     * @return
     */
    @AutoLog(value = "灭灯接口-灭灯接口")
    @ApiOperation(value = "灭灯接口-灭灯接口", notes = "灭灯接口-灭灯接口")
    @PostMapping(value = "/offLamp2")
    public Result<?> offLamp2(@RequestParam(name = "scanMacNo") String scanMacNo,
                             @RequestParam(name = "epc") String epc,
                             HttpServletRequest req) {
        Map<String,Map<String,List<String>>> map2 = new HashMap<>();
        HashMap<String, String> map = new HashMap<>();
        SpsDevice spsDevice = spsDeviceService.getByAgvCode(epc);
        String binNo = spsDevice.getDevicePosition();
        if (StringUtils.isBlank(binNo)) {
            binNo = ".";
        }
        String lineCont2 = "仓位：{" + binNo + "}";
        BusiStock stock = stockService.getStockCountByBinNo(binNo);
        if ("1".equals(spsDevice.getStatus())) {
            map.put("isOFF", "false");
            spsDevice.setStatus("0");
        } else {
            map.put("isOFF", "true");
            spsDevice.setStatus("1");
        }
        map.put("lineCont2", lineCont2);
        if (stock != null) {
            String lineCont1 = "物料件号：{" + stock.getMaterialCode() + "}";
            lineCont2 = "仓位：{" + binNo + "}";
            String lineCont3 = "数量：{" + stock.getStockNum() + "}";
            map.put("lineCont1", lineCont1);
            map.put("lineCont2", lineCont2);
            map.put("lineCont3", lineCont3);
        } else {
            String lineCont1 = "物料件号：{.}";
            lineCont2 = "料车：{" + binNo + "}";
            String lineCont3 = "数量：{.}";
            map.put("lineCont1", lineCont1);
            map.put("lineCont2", lineCont2);
            map.put("lineCont3", lineCont3);
        }
        spsToAgvUtil.postMsp(spsDevice, map,map2);
        spsDeviceService.updateById(spsDevice);
        spsToAgvUtil.sendCmd(map2);
        return Result.OK("操作成功");
    }

    /**
     * 重启清屏
     *
     * @param req
     * @return
     */
    @AutoLog(value = "重启接口-重启接口")
    @ApiOperation(value = "重启接口-重启接口", notes = "重启接口-重启接口")
    @GetMapping(value = "/offLamp1")
    public Result<?> offLamp1(@RequestParam(name = "ids", required = false) String ids,
                              @RequestParam(name = "type") String type,
                              HttpServletRequest req) {
        LambdaQueryWrapper<SpsDevice> qwDev = new LambdaQueryWrapper<>();
        qwDev.eq(SpsDevice::getDeviceType, CommonConstant.SPS_DEVICE_TYPE_MSP);
        if (ids != null && ids.length() > 0) {
            qwDev.in(SpsDevice::getId, Arrays.asList(ids.split(",")));
        }
        qwDev.isNotNull(SpsDevice::getDevicePosition);
        qwDev.orderByAsc(SpsDevice::getDevicePosition);
        List<SpsDevice> list = spsDeviceService.list(qwDev);

        for (SpsDevice spsDevice : list) {
            spsToAgvUtil.postMsp(spsDevice, type);
        }

        return Result.OK("操作成功");
    }

    /**
     * 测试msp
     *
     * @param req
     * @return
     */
    @AutoLog(value = "测试-msp")
    @ApiOperation(value = "测试-msp", notes = "测试-msp")
    @GetMapping(value = "/testOffLamp")
    public Result<?> testOffLamp(@RequestParam(name = "ids", required = false) String ids,
                                 HttpServletRequest req) {
        Map<String,Map<String,List<String>>> map2 = new HashMap<>();
        HashMap<String, String> map = new HashMap<>();
        LambdaQueryWrapper<SpsDevice> qwSps = new LambdaQueryWrapper<>();
        qwSps.eq(SpsDevice::getDeviceType, CommonConstant.SPS_DEVICE_TYPE_MSP);
        qwSps.isNotNull(SpsDevice::getDevicePosition);
        qwSps.orderByAsc(SpsDevice::getDevicePosition);
        if (ids != null && ids.length() > 0) {
            qwSps.in(SpsDevice::getId, Arrays.asList(ids.split(",")));
        }
        List<SpsDevice> byAgvCode = spsDeviceService.list(qwSps);

        for (SpsDevice spsDevice : byAgvCode) {
            String binNo = spsDevice.getDevicePosition();
            if (StringUtils.isBlank(binNo)) {
                binNo = ".";
            }
            String lineCont2 = "仓位：{" + binNo + "}";
            BusiStock stock = stockService.getStockCountByBinNo(binNo);
            if ("1".equals(spsDevice.getStatus())) {
                map.put("isOFF", "false");
                spsDevice.setStatus("0");
            } else {
                map.put("isOFF", "true");
                spsDevice.setStatus("1");
            }
            map.put("lineCont2", lineCont2);
            if (stock != null) {
                String lineCont1 = "物料件号：{" + stock.getMaterialCode() + "}";
                lineCont2 = "仓位：{" + binNo + "}";
                String lineCont3 = "库存：{" + stock.getStockNum() + "}";
                map.put("lineCont1", lineCont1);
                map.put("lineCont2", lineCont2);
                map.put("lineCont3", lineCont3);
            } else {
                String lineCont1 = "物料件号：{889999999R.}";
                lineCont2 = "仓位：{" + binNo + "}";
                String lineCont3 = "总数：[20.]单车：[10.]";
                map.put("lineCont1", lineCont1);
                map.put("lineCont2", lineCont2);
                map.put("lineCont3", lineCont3);
            }
            spsToAgvUtil.postMsp(spsDevice, map,map2);
            spsDeviceService.updateById(spsDevice);
        }

        spsToAgvUtil.sendCmd(map2);

        return Result.OK("操作成功");
    }

    /**
     * 测试msp
     *
     * @param req
     * @return
     */
    @AutoLog(value = "测试-msp")
    @ApiOperation(value = "测试-msp", notes = "测试-msp")
    @GetMapping(value = "/testDruid")
    public Result<?> testDruid(@RequestParam(name = "flag", required = true) String flag,
                               HttpServletRequest req) {
        DataSource dataSource = jdbcTemplate.getDataSource();
        DynamicRoutingDataSource dynamicRoutingDataSource = (DynamicRoutingDataSource) dataSource;
        ItemDataSource master = (ItemDataSource) dynamicRoutingDataSource.getDataSource("master");
        DruidDataSource dr = (DruidDataSource) master.getDataSource();
        log.info("设置链接池=============》");
        List<String> activeConnectionStackTrace = dr.getActiveConnectionStackTrace();
        String dump = dr.dump();
        log.info("连接信息===========》:" + dump);
        for (String s : activeConnectionStackTrace) {
            log.info("堵塞信息:" + s);
        }
        return Result.OK("操作成功");
    }


    /**
     * 出库单绑定料车agv
     *
     * @param req
     * @return
     */
    @AutoLog(value = "出库单绑定料车agv-出库单绑定料车agv")
    @ApiOperation(value = "出库单绑定料车agv-出库单绑定料车agv", notes = "出库单绑定料车agv-出库单绑定料车agv")
    @GetMapping(value = "/dlmsp")
    public Result<?> dlmsp(@RequestParam(name = "id") String id,
                                 @RequestParam(name = "type") String type,
                                 HttpServletRequest req) {
        BusiTaskFanbao byId = taskFanbaoService.getById(id);
        String linkNo = byId.getLinkNo();

        if (byId.getTaskStatus().equals(TASK_STATUS_YWC)){
            Result.error("C202(18):分拣任务已完成");
        }
        List<SpsBindingAgv> bindingAgvs = bindingAgvService.getBindingByOmNo(linkNo);
        if (bindingAgvs == null || bindingAgvs.isEmpty()){
            return Result.error("C202(19):当前任务未进站绑定！");
        }

        List<String> omNos = bindingAgvs.stream().map(SpsBindingAgv::getOmNo).collect(Collectors.toList());
        SpsBindingAgv bindingAgv = bindingAgvs.get(0);

        Map<String,Map<String,List<String>>> map2 = new HashMap<>();
        // 点亮墨水瓶
        String binNo = byId.getSourceStorage();
        // 点亮一个墨水屏
        // 根据出库单号拿到需要点亮的工位
        LambdaQueryWrapper<BusiTaskFanbao> qwFj = new LambdaQueryWrapper<>();
        qwFj.in(BusiTaskFanbao::getLinkNo,omNos);
        qwFj.eq(BusiTaskFanbao::getSourceStorage,binNo);
        qwFj.eq(BusiTaskFanbao::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
        List<BusiTaskFanbao> fjs = taskFanbaoService.list(qwFj);
        String taskId = "";
        BigDecimal big = BigDecimal.ZERO;
        for (BusiTaskFanbao busiTaskFanbao : fjs) {
            if (StringUtils.isBlank(taskId)) {
                taskId = busiTaskFanbao.getId();
            }else{
                taskId = taskId + "," + busiTaskFanbao.getId();
            }
            big = big.add(busiTaskFanbao.getTaskNum());
        }
        LambdaQueryWrapper<SpsDevice> qwdev = new LambdaQueryWrapper<>();
        qwdev.eq(SpsDevice::getDevicePosition,binNo);
        qwdev.eq(SpsDevice::getDeviceType,SPS_DEVICE_TYPE_MSP);
        List<SpsDevice> devices = spsDeviceService.list(qwdev);
        if (devices == null || devices.isEmpty()){
            return Result.error("C202(20):墨水屏不存在！");
        }
        SpsDevice device = devices.get(0);
        if ("1".equals(device.getStatus())) {
            String attr4 = device.getAttr4();
            if (attr4.contains(id)){
                Map<String, String> mapParam = spsTaskService.getMspDL(byId.getMaterialCode(),byId.getTarStorage(),big.intValue()+"",byId.getTaskNum().intValue()+"",bindingAgv.getAgvCode());
                spsToAgvUtil.postMsp(device,mapParam,map2);
            }else{
                return Result.error("C202(21):墨水屏分拣任务未完成！");
            }
        }else{
            device.setStatus("1");  // 设置为点亮
            device.setProdNo(bindingAgv.getAgvCode());  // 绑定的小车号
            device.setAttr4(taskId);  // 绑定的小车号
            // 点亮工位
            // 调用墨水屏点亮接口
            Map<String, String> mapParam = spsTaskService.getMspDL(byId.getMaterialCode(),byId.getTarStorage(),big.intValue()+"",byId.getTaskNum().intValue()+"",bindingAgv.getAgvCode());
            spsToAgvUtil.postMsp(device,mapParam,map2);
            spsDeviceService.updateById(device);
        }
        spsToAgvUtil.sendCmd(map2);
        return Result.OK();
    }
}
