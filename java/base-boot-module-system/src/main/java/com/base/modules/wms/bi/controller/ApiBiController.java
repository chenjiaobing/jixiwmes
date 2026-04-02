package com.base.modules.wms.bi.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.comconf.entity.ComconfShift;
import com.base.modules.wms.comconf.service.IComconfShiftService;
import com.base.modules.wms.config.entity.ComconfWf;
import com.base.modules.wms.config.service.IComconfWfService;
import com.base.modules.wms.ot.service.IOtLyTaskService;
import com.base.modules.wms.report.mobile.util.ReportUtil;
import com.base.modules.wms.sps.entity.SpsAgvAddr;
import com.base.modules.wms.sps.entity.SpsBindingAgv;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.service.ISpsAgvAddrService;
import com.base.modules.wms.sps.service.ISpsBindingAgvService;
import com.base.modules.wms.sps.service.ISpsDeviceService;
import com.base.modules.wms.util.DateUtil;
import com.base.modules.wms.util.WmsUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.online.cgreport.service.a.b;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstantBi.*;

/**
 * @Description: BIAPI管理
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "BIAPI管理")
@RestController
@RequestMapping("/base/bi")
@Slf4j
public class ApiBiController {
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBusiPlanService planService;
    @Autowired
    private IBusiGdScanLogService gdScanLogService;
    @Autowired
    private IBusiUnnormalService unnormalService;
    @Autowired
    private IBusiTaskYikuService taskYikuService;
    @Autowired
    private IBusiCarSeqService busiCarSeqService;
    @Autowired
    private IComconfWfService comconfWfService;
    @Autowired
    private IComconfShiftService comconfShiftService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBaseUserService userService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBaseBomService bomService;
    @Autowired
    private ISpsBindingAgvService spsBindingAgvService;
    @Autowired
    private ISpsDeviceService spsDeviceService;
    @Autowired
    private ISpsAgvAddrService agvAddrService;
    @Autowired
    private IBaseScheduleInfoService scheduleInfoService;
    @Autowired
    private IBaseUserConfService userConfService;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiTaskFanbaoService fanbaoService;
    @Autowired
    private IBaseContainerService containerService;
    @Autowired
    private IBaseContainerTypeService containerTypeService;
    @Autowired
    private b cgreportAPIService;

    /**
     * onLineId  读取在线开发的数据，形成BI所需要的数据
     *
     * @return
     */
    @AutoLog(value = "数据查询")
    @ApiOperation(value = "数据查询", notes = "数据查询")
    @GetMapping(value = "/getdata")
    public Result<?> getReportData(@RequestParam("onLineId") String onLineId,
                                   @RequestParam(value = "query01", required = false) String query01,
                                   @RequestParam(value = "query02", required = false) String query02,
                                   @RequestParam(value = "query03", required = false) String query03,
                                   @RequestParam(value = "query04", required = false) String query04,
                                   @RequestParam(value = "query05", required = false) String query05,
                                   @RequestParam(value = "query06", required = false) String query06,
                                   @RequestParam(value = "query07", required = false) String query07,
                                   @RequestParam(value = "query08", required = false) String query08,
                                   @RequestParam(value = "query09", required = false) String query09,
                                   @RequestParam(value = "query10", required = false) String query10,

                                   HttpServletRequest req) {
        log.info("查询数据；onLineId：{},query01:{},query02:{},query03:{},query04:{},query05:{},query06:{},query07:{},query08:{},query09:{},query10:{}",
                onLineId, query01, query02, query03, query04, query05, query06, query07, query08, query09, query10
        );
        HashMap<String, String> map = new HashMap<>();
        if(StringUtil.isNotEmpty(query01)){
            map.put("query01", query01);
        }if(StringUtil.isNotEmpty(query02)){
            map.put("query02", query02);
        } if(StringUtil.isNotEmpty(query03)){
            map.put("query03", query03);
        } if(StringUtil.isNotEmpty(query04)){
            map.put("query04", query04);
        } if(StringUtil.isNotEmpty(query05)){
            map.put("query05", query05);
        } if(StringUtil.isNotEmpty(query06)){
            map.put("query06", query06);
        } if(StringUtil.isNotEmpty(query07)){
            map.put("query07", query07);
        } if(StringUtil.isNotEmpty(query08)){
            map.put("query08", query08);
        } if(StringUtil.isNotEmpty(query09)){
            map.put("query09", query09);
        } if(StringUtil.isNotEmpty(query10)){
            map.put("query10", query10);
        }
        Map maps = new HashMap();
        //map替换sql中数据
        if (map != null) {
            for (String key : map.keySet()) {
                maps.put(key, map.get(key));
            }
            maps.put("getAll", null);
            maps.put("pageNo", 1);
            maps.put("pageSize", 9999);
            maps.put("_t", "");
        } else {
            maps.put("getAll", "true");
        }
        Object result = this.cgreportAPIService.getDataById(onLineId, maps).get("records");
        return Result.OK(result);
    }
    /**纳入和月台看板
     *
     * @return
     */
    @AutoLog(value = "纳入和月台看板-欠料信息")
    @ApiOperation(value = "纳入和月台看板-欠料信息", notes = "纳入和月台看板-欠料信息")
    @GetMapping(value = "/getQianLiaoData")
    public Result<?> getQianLiaoData(@RequestParam("biType") String biType,
                                     @RequestParam("dataType") String dataType,
                                   HttpServletRequest req) {
        //TODO






        return Result.OK(null);
    }
    /**纳入和月台看板
     *
     * @return
     */
    @AutoLog(value = "纳入和月台看板-当前收货信息")
    @ApiOperation(value = "纳入和月台看板-当前收货信息", notes = "纳入和月台看板-当前收货信息")
    @GetMapping(value = "/getBusiImInfo")
    public Result<?> getBusiImInfo() {
        List<Map> list = busiCarSeqService.getBusiImInfo();
        return Result.OK(list);
    }
    /**纳入和月台看板
     *
     * @return
     */
    @AutoLog(value = "纳入和月台看板-车辆排队信息")
    @ApiOperation(value = "纳入和月台看板-车辆排队信息", notes = "纳入和月台看板-车辆排队信息")
    @GetMapping(value = "/getBusiCarSeq")
    public Result<?> getBusiCarSeq() {
        String carStatus = "排队中";
        List<Map> list = busiCarSeqService.getBusiCarSeqInfoByStatus(carStatus);
        return Result.OK(list);
    }

    /**纳入和月台看板
     *
     * @return
     */
    @AutoLog(value = "纳入和月台看板-仓位使用情况统计")
    @ApiOperation(value = "纳入和月台看板-仓位使用情况统计", notes = "纳入和月台看板-仓位使用情况统计")
    @GetMapping(value = "/getWhtotalinfo")
    public Result<?> getWhtotalinfo() {
        List<Map> list = busiCarSeqService.getWhtotalinfo();
        return Result.OK(list);
    }

    /**纳入和月台看板
     *
     * @return
     */
    @AutoLog(value = "翻包-翻包看板")
    @ApiOperation(value = "翻包-翻包看板", notes = "翻包-翻包看板")
    @GetMapping(value = "/getFanbaoData/{type}")
    public ResponseEntity<?> getFanbaoData(@PathVariable("type") String type) {
        List<Map<String,String>> maps = new ArrayList<>();
        if (BI_FANBAO_JJRW.equals(type)){
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getTaskType,"fanbao");
            qwTaskIm.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_WWC);
            qwTaskIm.gt(BusiTaskIm::getPriority,0);
            List<BusiTaskIm> taskIms = busiTaskImService.list(qwTaskIm);
            for (BusiTaskIm taskIm : taskIms) {
                Map<String,String> map = new HashMap<>();
                map.put("plan_no",taskIm.getLinkNo());
                BigDecimal hour = taskIm.getLimitHour() != null ? taskIm.getLimitHour() : BigDecimal.ZERO;
                Date date = DateUtil.addDays(taskIm.getReqTime(), hour.intValue());

                map.put("plan_need_time",DateUtils.date2Str(date,DateUtils.datetimeFormat.get()));
                map.put("delivery_area",taskIm.getTarStorage());
                String textByKey = sysDictService.queryDictTextByKey("order_type_all", taskIm.getFxFlag());
                map.put("task_type",textByKey);
                maps.add(map);
            }


        }else if (BI_FANBAO_DQFBXX.equals(type)){
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getTaskType,"fanbao");
            qwTaskIm.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_WWC);
            List<BusiTaskIm> taskIms = busiTaskImService.list(qwTaskIm);
            for (BusiTaskIm taskIm : taskIms) {
                Map<String,String> map = new HashMap<>();
                BigDecimal hour = taskIm.getLimitHour() != null ? taskIm.getLimitHour() : BigDecimal.ZERO;
                Date date = DateUtil.addDays(taskIm.getReqTime(), hour.intValue());

                map.put("supplier_name",taskIm.getSupplierCode());
                map.put("material_code",taskIm.getMaterialCode());
                map.put("material_name",taskIm.getMaterialName());
                map.put("request_com_time",DateUtils.date2Str(date,DateUtils.datetimeFormat.get()));
                map.put("current_area",taskIm.getSourceStorage());
                maps.add(map);
            }

        }

        return new ResponseEntity(maps, HttpStatus.OK);
    }


    /**纳入和月台看板
     *
     * @return
     */
    @AutoLog(value = "当班-人员")
    @ApiOperation(value = "当班-人员", notes = "当班-人员")
    @GetMapping(value = "/getUserData/{taskType}/{type}")
    public ResponseEntity<?> getUserData(@PathVariable("taskType") String taskType,@PathVariable("type") String type) {

        List<Map<String,String>> maps = new ArrayList<>();
        if (BI_USER_ALL.equals(taskType)){
            taskType = "";
        }
        if (BI_USER_RYGZLTJ.equals(type)){
            List<Map<String, String>> userGZL = userService.getUserGZL(taskType);
            if (userGZL != null) {
                maps = userGZL;
            }
        }else if (BI_USER_DBRYXX.equals(type)){
            Date date = new Date();
            String bc = WmsUtil.getBc(date); // 当前班次
            List<BaseUser> users = userService.getByOperType(bc,taskType);
            for (BaseUser user : users) {
                Map<String,String> map = new HashMap<>();
                map.put("position",user.getSkill());
                map.put("name",user.getUserName());
                map.put("number",user.getPhoneNum());
                maps.add(map);
            }
        }

        return new ResponseEntity(maps, HttpStatus.OK);
    }

    /**Bi看板-操作指南
     *
     * @return
     */
    @AutoLog(value = "Bi看板-操作指南")
    @ApiOperation(value = "Bi看板-操作指南", notes = "Bi看板-操作指南")
    @GetMapping(value = "/getOperManual")
    public Result<?> getSupUseInfo(@RequestParam("ruleCode") String ruleCode) {
        QueryWrapper<ComconfWf> qw = new QueryWrapper<ComconfWf>();
        qw.eq("module_code",ruleCode);
        List<ComconfWf> list = comconfWfService.list(qw);
        return Result.OK(list);
    }


    /**
     *查询上一个班次的紧急任务
     * @return
     */
    @AutoLog(value = "查询上一个班次的紧急任务-查询上一个班次的紧急任务")
    @ApiOperation(value = "查询上一个班次的紧急任务-查询上一个班次的紧急任务", notes = "查询上一个班次的紧急任务-查询上一个班次的紧急任务")
    @GetMapping(value = "/getJipeiSbcjjrwData/{taskType}")
    public ResponseEntity<?> getJipeiSbcjjrwData(@PathVariable("taskType") String taskType) {

        String tarType = "";

        if (BI_TYPE_FENZHUANG.equals(taskType)){
            tarType = "900";
            taskType = "";
        }

        Date date = new Date();
        String bc = WmsUtil.getBc(date); // 当前班次
        String bc1 = ""; // 上班次
        if (BI_BC_DAYTIME.equals(bc)){
            bc1 = BI_BC_NIGHT;
        }else {
            bc1 = BI_BC_DAYTIME;
        }

        LambdaQueryWrapper<ComconfShift> qwShift = new LambdaQueryWrapper<>();
        qwShift.eq(ComconfShift::getShiftCode,bc);
        ComconfShift shift = comconfShiftService.getOne(qwShift);

        String shiftBegin = shift.getShiftBegin();
        String shiftEnd = shift.getShiftEnd();
        String isNextDay = shift.getShiftIsNextDay();

        String pre = DateUtil.convert2String(date, "yyyy-MM-dd");
        Date begin = DateUtil.convert2Date(pre + " "+shiftBegin, "yyyy-MM-dd HH:mm");
        Date end = DateUtil.convert2Date(pre + " "+shiftEnd, "yyyy-MM-dd HH:mm");
        List<BusiTaskIm> list = new ArrayList<>();

        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getTaskType,taskType);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_WWC);
        if (StringUtils.isNotBlank(tarType)) {
            qwTaskIm.eq(BusiTaskIm::getTarType,tarType);
        }
        qwTaskIm.gt(BusiTaskIm::getPriority,0);

        if (BI_COMM_ZERO.equals(isNextDay)){
            if (DateUtil.isEffectiveDate(date,begin,end)){
                LambdaQueryWrapper<ComconfShift> qwShift1 = new LambdaQueryWrapper<>();
                qwShift1.eq(ComconfShift::getShiftCode,bc1);
                ComconfShift shift1 = comconfShiftService.getOne(qwShift1);

                String shiftBegin1 = shift1.getShiftBegin();
                String shiftEnd1 = shift1.getShiftEnd();

                Date begi = DateUtil.convert2Date(pre + " "+shiftBegin1, "yyyy-MM-dd HH:mm");
                Date en = DateUtil.convert2Date(pre + " "+shiftEnd1, "yyyy-MM-dd HH:mm");

                Date begi1 = DateUtil.addDays(begi, -1);

                qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begi1);
                qwTaskIm.lt(BusiTaskIm::getWorkClassDate,en);
                list = busiTaskImService.list(qwTaskIm);

            }
        }else{
            long time = begin.getTime();
            long time1 = end.getTime();
            long now = date.getTime();

            if (now > time && now > time1){
                Date end1 = DateUtil.addDays(end, 1);
                if (DateUtil.isEffectiveDate(date,begin,end1)){

                    LambdaQueryWrapper<ComconfShift> qwShift1 = new LambdaQueryWrapper<>();
                    qwShift1.eq(ComconfShift::getShiftCode,bc1);
                    ComconfShift shift1 = comconfShiftService.getOne(qwShift1);

                    String shiftBegin1 = shift1.getShiftBegin();
                    String shiftEnd1 = shift1.getShiftEnd();

                    Date begin1 = DateUtil.convert2Date(pre + " "+shiftBegin1, "yyyy-MM-dd HH:mm");
                    Date en = DateUtil.convert2Date(pre + " "+shiftEnd1, "yyyy-MM-dd HH:mm");

                    qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin1);
                    qwTaskIm.lt(BusiTaskIm::getWorkClassDate,en);
                    list = busiTaskImService.list(qwTaskIm);
                }
            }else{
                Date begin1 = DateUtil.addDays(begin, -1);
                if (DateUtil.isEffectiveDate(date,begin1,end)){

                    LambdaQueryWrapper<ComconfShift> qwShift1 = new LambdaQueryWrapper<>();
                    qwShift1.eq(ComconfShift::getShiftCode,bc1);
                    ComconfShift shift1 = comconfShiftService.getOne(qwShift1);

                    String shiftBegin1 = shift1.getShiftBegin();
                    String shiftEnd1 = shift1.getShiftEnd();

                    Date begi = DateUtil.convert2Date(pre + " "+shiftBegin1, "yyyy-MM-dd HH:mm");
                    Date en = DateUtil.convert2Date(pre + " "+shiftEnd1, "yyyy-MM-dd HH:mm");

                    Date begin2 = DateUtil.addDays(begi, -1);
                    Date en2 = DateUtil.addDays(en, -1);

                    qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin2);
                    qwTaskIm.lt(BusiTaskIm::getWorkClassDate,en2);
                    list = busiTaskImService.list(qwTaskIm);
                }
            }

        }

        List<Map<String,String>> maps = new ArrayList<>();
        for (BusiTaskIm taskIm : list) {
            Map<String,String> map = new HashMap<>();
            map.put("material_code",taskIm.getMaterialCode());
            map.put("material_name",taskIm.getMaterialName());
            map.put("plan_need_time",DateUtils.date2Str(taskIm.getWorkClassDate(),DateUtils.datetimeFormat.get()));
            map.put("current_area",taskIm.getSourceStorage());
            maps.add(map);
        }

        return new ResponseEntity(maps, HttpStatus.OK);
    }


    /**
     *查询上一个班次的紧急任务
     * @return
     */
    @AutoLog(value = "查询上一个班次的异常任务-查询上一个班次的异常任务")
    @ApiOperation(value = "查询上一个班次的异常任务-查询上一个班次的异常任务", notes = "查询上一个班次的异常任务-查询上一个班次的异常任务")
    @GetMapping(value = "/getJipeiSbcYcrwData/{taskType}")
    public ResponseEntity<?> getJipeiSbcYcrwData(@PathVariable("taskType") String taskType) {

        String tarType = "";

        if (BI_TYPE_FENZHUANG.equals(taskType)){
            tarType = "900";
            taskType = "";
        }
        Date date = new Date();
        String bc = WmsUtil.getBc(date); // 当前班次
        String bc1 = ""; // 上班次
        if (BI_BC_DAYTIME.equals(bc)){
            bc1 = BI_BC_NIGHT;
        }else {
            bc1 = BI_BC_DAYTIME;
        }

        LambdaQueryWrapper<ComconfShift> qwShift = new LambdaQueryWrapper<>();
        qwShift.eq(ComconfShift::getShiftCode,bc);
        ComconfShift shift = comconfShiftService.getOne(qwShift);

        String shiftBegin = shift.getShiftBegin();
        String shiftEnd = shift.getShiftEnd();
        String isNextDay = shift.getShiftIsNextDay();

        String pre = DateUtil.convert2String(date, "yyyy-MM-dd");
        Date begin = DateUtil.convert2Date(pre + " "+shiftBegin, "yyyy-MM-dd HH:mm");
        Date end = DateUtil.convert2Date(pre + " "+shiftEnd, "yyyy-MM-dd HH:mm");
        List<BusiTaskIm> list = new ArrayList<>();

        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getIsUnnormal,1);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_WWC);
        qwTaskIm.eq(BusiTaskIm::getTaskType,taskType);
        if (StringUtils.isNotBlank(tarType)) {
            qwTaskIm.eq(BusiTaskIm::getTarType,tarType);
        }

        if (BI_COMM_ZERO.equals(isNextDay)){
            if (DateUtil.isEffectiveDate(date,begin,end)){
                LambdaQueryWrapper<ComconfShift> qwShift1 = new LambdaQueryWrapper<>();
                qwShift1.eq(ComconfShift::getShiftCode,bc1);
                ComconfShift shift1 = comconfShiftService.getOne(qwShift1);

                String shiftBegin1 = shift1.getShiftBegin();
                String shiftEnd1 = shift1.getShiftEnd();

                Date begi = DateUtil.convert2Date(pre + " "+shiftBegin1, "yyyy-MM-dd HH:mm");
                Date en = DateUtil.convert2Date(pre + " "+shiftEnd1, "yyyy-MM-dd HH:mm");

                Date begi1 = DateUtil.addDays(begi, -1);

                qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begi1);
                qwTaskIm.lt(BusiTaskIm::getWorkClassDate,en);
                list = busiTaskImService.list(qwTaskIm);

            }
        }else{
            long time = begin.getTime();
            long time1 = end.getTime();
            long now = date.getTime();

            if (now > time && now > time1){
                Date end1 = DateUtil.addDays(end, 1);
                if (DateUtil.isEffectiveDate(date,begin,end1)){

                    LambdaQueryWrapper<ComconfShift> qwShift1 = new LambdaQueryWrapper<>();
                    qwShift1.eq(ComconfShift::getShiftCode,bc1);
                    ComconfShift shift1 = comconfShiftService.getOne(qwShift1);

                    String shiftBegin1 = shift1.getShiftBegin();
                    String shiftEnd1 = shift1.getShiftEnd();

                    Date begin1 = DateUtil.convert2Date(pre + " "+shiftBegin1, "yyyy-MM-dd HH:mm");
                    Date en = DateUtil.convert2Date(pre + " "+shiftEnd1, "yyyy-MM-dd HH:mm");

                    qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin1);
                    qwTaskIm.lt(BusiTaskIm::getWorkClassDate,en);
                    list = busiTaskImService.list(qwTaskIm);
                }
            }else{
                Date begin1 = DateUtil.addDays(begin, -1);
                if (DateUtil.isEffectiveDate(date,begin1,end)){

                    LambdaQueryWrapper<ComconfShift> qwShift1 = new LambdaQueryWrapper<>();
                    qwShift1.eq(ComconfShift::getShiftCode,bc1);
                    ComconfShift shift1 = comconfShiftService.getOne(qwShift1);

                    String shiftBegin1 = shift1.getShiftBegin();
                    String shiftEnd1 = shift1.getShiftEnd();

                    Date begi = DateUtil.convert2Date(pre + " "+shiftBegin1, "yyyy-MM-dd HH:mm");
                    Date en = DateUtil.convert2Date(pre + " "+shiftEnd1, "yyyy-MM-dd HH:mm");

                    Date begin2 = DateUtil.addDays(begi, -1);
                    Date en2 = DateUtil.addDays(en, -1);
                    qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin2);
                    qwTaskIm.lt(BusiTaskIm::getWorkClassDate,en2);
                    list = busiTaskImService.list(qwTaskIm);
                }
            }

        }

        List<Map<String,String>> maps = new ArrayList<>();
        for (BusiTaskIm taskIm : list) {
            Map<String,String> map = new HashMap<>();
            map.put("material_code",taskIm.getMaterialCode());
            map.put("material_name",taskIm.getMaterialName());
            map.put("plan_need_time",DateUtils.date2Str(taskIm.getWorkClassDate(),DateUtils.datetimeFormat.get()));
            map.put("current_area",taskIm.getSourceStorage());
            maps.add(map);
        }

        return new ResponseEntity(maps, HttpStatus.OK);
    }



    /**
     *查询上一个班次的紧急任务
     * @return
     */
    @AutoLog(value = "查询当前班次的紧急任务-查询当前班次的紧急任务")
    @ApiOperation(value = "查询当前班次的紧急任务-查询当前班次的紧急任务", notes = "查询当前班次的紧急任务-查询当前班次的紧急任务")
    @GetMapping(value = "/getJipeidbcjjrwData/{taskType}")
    public ResponseEntity<?> getJipeidbcjjrwData(@PathVariable("taskType") String taskType) {

        Date date = new Date();
        String bc = WmsUtil.getBc(date); // 当前班次

        LambdaQueryWrapper<ComconfShift> qwShift = new LambdaQueryWrapper<>();
        qwShift.eq(ComconfShift::getShiftCode,bc);
        ComconfShift shift1 = comconfShiftService.getOne(qwShift);

        String shiftBegin = shift1.getShiftBegin();
        String shiftEnd = shift1.getShiftEnd();
        String isNextDay = shift1.getShiftIsNextDay();

        String pre = DateUtil.convert2String(date, "yyyy-MM-dd");
        Date begin = DateUtil.convert2Date(pre + " "+shiftBegin, "yyyy-MM-dd HH:mm");
        Date end = DateUtil.convert2Date(pre + " "+shiftEnd, "yyyy-MM-dd HH:mm");

        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        String tarType = "";

        if (BI_TYPE_FENZHUANG.equals(taskType)){
            tarType = "900";
            taskType = "";
        }
        if (StringUtils.isNotBlank(tarType)) {
            qwTaskIm.eq(BusiTaskIm::getTarType,tarType);
        }
        qwTaskIm.gt(BusiTaskIm::getPriority,0);
        qwTaskIm.eq(BusiTaskIm::getTaskType,taskType);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_WWC);

        List<BusiTaskIm> list = new ArrayList<>();
        if (BI_COMM_ZERO.equals(isNextDay)){
            if (DateUtil.isEffectiveDate(date,begin,end)){

                qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin);
                qwTaskIm.lt(BusiTaskIm::getWorkClassDate,end);
                list = busiTaskImService.list(qwTaskIm);

            }
        }else{
            long time = begin.getTime();
            long time1 = end.getTime();
            long now = date.getTime();

            if (now > time && now > time1){
                Date end1 = DateUtil.addDays(end, 1);
                if (DateUtil.isEffectiveDate(date,begin,end1)){

                    qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin);
                    qwTaskIm.lt(BusiTaskIm::getWorkClassDate,end1);
                    list = busiTaskImService.list(qwTaskIm);
                }
            }else{
                Date begin1 = DateUtil.addDays(begin, -1);
                if (DateUtil.isEffectiveDate(date,begin1,end)){

                    qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin1);
                    qwTaskIm.lt(BusiTaskIm::getWorkClassDate,end);
                    list = busiTaskImService.list(qwTaskIm);
                }
            }

        }

        List<Map<String,String>> maps = new ArrayList<>();
        for (BusiTaskIm taskIm : list) {
            Map<String,String> map = new HashMap<>();
            map.put("material_code",taskIm.getMaterialCode());
            map.put("material_name",taskIm.getMaterialName());
            map.put("plan_need_time",DateUtils.date2Str(taskIm.getWorkClassDate(),DateUtils.datetimeFormat.get()));
            map.put("current_area",taskIm.getSourceStorage());
            maps.add(map);
        }

        return new ResponseEntity(maps, HttpStatus.OK);
    }


    /**
     *查询上一个班次的紧急任务
     * @return
     */
    @AutoLog(value = "查询当前班次的正常任务-查询当前班次的正常任务")
    @ApiOperation(value = "查询当前班次的正常任务-查询当前班次的正常任务", notes = "查询当前班次的正常任务-查询当前班次的正常任务")
    @GetMapping(value = "/getJipeidbczcrwData/{taskType}")
    public ResponseEntity<?> getJipeidbczcrwData(@PathVariable("taskType") String taskType) {

        Date date = new Date();
        String bc = WmsUtil.getBc(date); // 当前班次

        LambdaQueryWrapper<ComconfShift> qwShift = new LambdaQueryWrapper<>();
        qwShift.eq(ComconfShift::getShiftCode,bc);
        ComconfShift shift1 = comconfShiftService.getOne(qwShift);

        String shiftBegin = shift1.getShiftBegin();
        String shiftEnd = shift1.getShiftEnd();
        String isNextDay = shift1.getShiftIsNextDay();

        String pre = DateUtil.convert2String(date, "yyyy-MM-dd");
        Date begin = DateUtil.convert2Date(pre + " "+shiftBegin, "yyyy-MM-dd HH:mm");
        Date end = DateUtil.convert2Date(pre + " "+shiftEnd, "yyyy-MM-dd HH:mm");

        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        String tarType = "";

        if (BI_TYPE_FENZHUANG.equals(taskType)){
            tarType = "900";
            taskType = "";
        }
        if (StringUtils.isNotBlank(tarType)) {
            qwTaskIm.eq(BusiTaskIm::getTarType,tarType);
        }
        qwTaskIm.eq(BusiTaskIm::getPriority,0);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_WWC);
        qwTaskIm.eq(BusiTaskIm::getTaskType,taskType);

        List<BusiTaskIm> list = new ArrayList<>();
        if (BI_COMM_ZERO.equals(isNextDay)){
            if (DateUtil.isEffectiveDate(date,begin,end)){

                qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin);
                qwTaskIm.lt(BusiTaskIm::getWorkClassDate,end);
                list = busiTaskImService.list(qwTaskIm);

            }
        }else{
            long time = begin.getTime();
            long time1 = end.getTime();
            long now = date.getTime();

            if (now > time && now > time1){
                Date end1 = DateUtil.addDays(end, 1);
                if (DateUtil.isEffectiveDate(date,begin,end1)){

                    qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin);
                    qwTaskIm.lt(BusiTaskIm::getWorkClassDate,end1);
                    list = busiTaskImService.list(qwTaskIm);
                }
            }else{
                Date begin1 = DateUtil.addDays(begin, -1);
                if (DateUtil.isEffectiveDate(date,begin1,end)){

                    qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin1);
                    qwTaskIm.lt(BusiTaskIm::getWorkClassDate,end);
                    list = busiTaskImService.list(qwTaskIm);
                }
            }

        }

        List<Map<String,String>> maps = new ArrayList<>();
        for (BusiTaskIm taskIm : list) {
            Map<String,String> map = new HashMap<>();
            map.put("material_code",taskIm.getMaterialCode());
            map.put("material_name",taskIm.getMaterialName());
            map.put("plan_need_time",DateUtils.date2Str(taskIm.getWorkClassDate(),DateUtils.datetimeFormat.get()));
            map.put("current_area",taskIm.getSourceStorage());
            maps.add(map);
        }

        return new ResponseEntity(maps, HttpStatus.OK);
    }


    /**
     *查询当前班次的异常任务
     * @return
     */
    @AutoLog(value = "查询当前班次的异常任务-查询当前班次的异常任务")
    @ApiOperation(value = "查询当前班次的异常任务-查询当前班次的异常任务", notes = "查询当前班次的异常任务-查询当前班次的异常任务")
    @GetMapping(value = "/getJipeidbcYcrwData/{taskType}")
    public ResponseEntity<?> getJipeidbcYcrwData(@PathVariable("taskType") String taskType) {

        Date date = new Date();
        String bc = WmsUtil.getBc(date); // 当前班次

        LambdaQueryWrapper<ComconfShift> qwShift = new LambdaQueryWrapper<>();
        qwShift.eq(ComconfShift::getShiftCode,bc);
        ComconfShift shift1 = comconfShiftService.getOne(qwShift);

        String shiftBegin = shift1.getShiftBegin();
        String shiftEnd = shift1.getShiftEnd();
        String isNextDay = shift1.getShiftIsNextDay();

        String pre = DateUtil.convert2String(date, "yyyy-MM-dd");
        Date begin = DateUtil.convert2Date(pre + " "+shiftBegin, "yyyy-MM-dd HH:mm");
        Date end = DateUtil.convert2Date(pre + " "+shiftEnd, "yyyy-MM-dd HH:mm");

        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        String tarType = "";

        if (BI_TYPE_FENZHUANG.equals(taskType)){
            tarType = "900";
            taskType = "";
        }
        if (StringUtils.isNotBlank(tarType)) {
            qwTaskIm.eq(BusiTaskIm::getTarType,tarType);
        }
        qwTaskIm.eq(BusiTaskIm::getIsUnnormal,1);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_WWC);
        qwTaskIm.eq(BusiTaskIm::getTaskType,taskType);

        List<BusiTaskIm> list = new ArrayList<>();
        if (BI_COMM_ZERO.equals(isNextDay)){
            if (DateUtil.isEffectiveDate(date,begin,end)){

                qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin);
                qwTaskIm.lt(BusiTaskIm::getWorkClassDate,end);
                list = busiTaskImService.list(qwTaskIm);

            }
        }else{
            long time = begin.getTime();
            long time1 = end.getTime();
            long now = date.getTime();

            if (now > time && now > time1){
                Date end1 = DateUtil.addDays(end, 1);
                if (DateUtil.isEffectiveDate(date,begin,end1)){

                    qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin);
                    qwTaskIm.lt(BusiTaskIm::getWorkClassDate,end1);
                    list = busiTaskImService.list(qwTaskIm);
                }
            }else{
                Date begin1 = DateUtil.addDays(begin, -1);
                if (DateUtil.isEffectiveDate(date,begin1,end)){

                    qwTaskIm.gt(BusiTaskIm::getWorkClassDate,begin1);
                    qwTaskIm.lt(BusiTaskIm::getWorkClassDate,end);
                    list = busiTaskImService.list(qwTaskIm);
                }
            }

        }

        List<Map<String,String>> maps = new ArrayList<>();
        for (BusiTaskIm taskIm : list) {
            Map<String,String> map = new HashMap<>();
            map.put("material_code",taskIm.getMaterialCode());
            map.put("material_name",taskIm.getMaterialName());
            map.put("plan_need_time",DateUtils.date2Str(taskIm.getWorkClassDate(),DateUtils.datetimeFormat.get()));
            map.put("current_area",taskIm.getSourceStorage());
            maps.add(map);
        }

        return new ResponseEntity(maps, HttpStatus.OK);
    }


    /**
     *查询当前班次的异常任务
     * @return
     */
    @AutoLog(value = "查询上班次的应执行任务统计")
    @ApiOperation(value = "查询上班次的应执行任务统计", notes = "查询上班次的应执行任务统计")
    @GetMapping(value = "/getJipeisbcrwtj/{taskType}/{type}")
    public ResponseEntity<?> getJipeisbcrwtj(@PathVariable("taskType") String taskType,@PathVariable("type") String type) {

        String tarType = "";

        if (BI_TYPE_FENZHUANG.equals(taskType)){
            tarType = "900";
            taskType = "";
        }
        Map<String,String> map = new HashMap<>();
        String num = BI_COMM_ZERO;
        if (BI_TYPE_ZDDS.equals(type)){
            num = sbcrwtj("","",tarType);

        }else if (BI_TYPE_DDYWC.equals(type)){
            num = sbcrwtj(TASK_STATUS_YWC,taskType,tarType);
        }else if (BI_TYPE_DDWWC.equals(type)){
            num = sbcrwtj(TASK_STATUS_WWC,taskType,tarType);
        }else if (BI_TYPE_DDWWL.equals(type)){
            String sbcrwtj = sbcrwtj("", taskType, tarType);
            String count1 = BI_COMM_ZERO.equals(sbcrwtj) ? "1" : sbcrwtj;
            BigDecimal count = new BigDecimal(count1);
            BigDecimal ywc = new BigDecimal(sbcrwtj(TASK_STATUS_YWC,taskType,tarType));
            num = ywc.divide(count,BigDecimal.ROUND_CEILING, RoundingMode.DOWN).multiply(new BigDecimal(100)).intValue() + "%";

        }
        map.put("value",num);
        return new ResponseEntity(map, HttpStatus.OK);
    }


    private String sbcrwtj(String status,String type,String tarType){

        Date date = new Date();
        String bc = WmsUtil.getBc(date); // 当前班次
        String bc1 = ""; // 上班次
        if (BI_BC_DAYTIME.equals(bc)){
            bc1 = BI_BC_NIGHT;
        }else {
            bc1 = BI_BC_DAYTIME;
        }

        String count = BI_COMM_ZERO;

        LambdaQueryWrapper<ComconfShift> qwShift = new LambdaQueryWrapper<>();
        qwShift.eq(ComconfShift::getShiftCode,bc);
        ComconfShift shift = comconfShiftService.getOne(qwShift);

        String shiftBegin = shift.getShiftBegin();
        String shiftEnd = shift.getShiftEnd();
        String isNextDay = shift.getShiftIsNextDay();

        String pre = DateUtil.convert2String(date, "yyyy-MM-dd");
        Date begin = DateUtil.convert2Date(pre + " "+shiftBegin, "yyyy-MM-dd HH:mm");
        Date end = DateUtil.convert2Date(pre + " "+shiftEnd, "yyyy-MM-dd HH:mm");

        QueryWrapper<BusiTaskIm> qwTaskIm = new QueryWrapper<>();
        qwTaskIm.select(" count( DISTINCT  task_no ) as link_no");
//        qwTaskIm.in("fx_flag","1","3","8","szck");
        if (StringUtils.isNotBlank(status)){
            qwTaskIm.eq("task_status",status);
        }
        if (StringUtils.isNotBlank(type)){
            qwTaskIm.eq("task_type",type);
        }
        if (StringUtils.isNotBlank(tarType)) {
            qwTaskIm.eq("tar_type",tarType);
        }
        if (BI_COMM_ZERO.equals(isNextDay)){
            if (DateUtil.isEffectiveDate(date,begin,end)){
                LambdaQueryWrapper<ComconfShift> qwShift1 = new LambdaQueryWrapper<>();
                qwShift1.eq(ComconfShift::getShiftCode,bc1);
                ComconfShift shift1 = comconfShiftService.getOne(qwShift1);

                String shiftBegin1 = shift1.getShiftBegin();
                String shiftEnd1 = shift1.getShiftEnd();

                Date begi = DateUtil.convert2Date(pre + " "+shiftBegin1, "yyyy-MM-dd HH:mm");
                Date en = DateUtil.convert2Date(pre + " "+shiftEnd1, "yyyy-MM-dd HH:mm");

                Date begi1 = DateUtil.addDays(begi, -1);

//                qwTaskIm.gt("work_class_date",begi1);
                qwTaskIm.lt("work_class_date",en);
                BusiTaskIm one = busiTaskImService.getOne(qwTaskIm);
                count = one.getLinkNo();

            }
        }else{
            long time = begin.getTime();
            long time1 = end.getTime();
            long now = date.getTime();

            if (now > time && now > time1){
                Date end1 = DateUtil.addDays(end, 1);
                if (DateUtil.isEffectiveDate(date,begin,end1)){

                    LambdaQueryWrapper<ComconfShift> qwShift1 = new LambdaQueryWrapper<>();
                    qwShift1.eq(ComconfShift::getShiftCode,bc1);
                    ComconfShift shift1 = comconfShiftService.getOne(qwShift1);

                    String shiftBegin1 = shift1.getShiftBegin();
                    String shiftEnd1 = shift1.getShiftEnd();

                    Date begin1 = DateUtil.convert2Date(pre + " "+shiftBegin1, "yyyy-MM-dd HH:mm");
                    Date en = DateUtil.convert2Date(pre + " "+shiftEnd1, "yyyy-MM-dd HH:mm");


                    qwTaskIm.gt("work_class_date",begin1);
                    qwTaskIm.lt("work_class_date",en);
                    BusiTaskIm one = busiTaskImService.getOne(qwTaskIm);
                    count = one.getLinkNo();
                }
            }else{
                Date begin1 = DateUtil.addDays(begin, -1);
                if (DateUtil.isEffectiveDate(date,begin1,end)){

                    LambdaQueryWrapper<ComconfShift> qwShift1 = new LambdaQueryWrapper<>();
                    qwShift1.eq(ComconfShift::getShiftCode,bc1);
                    ComconfShift shift1 = comconfShiftService.getOne(qwShift1);

                    String shiftBegin1 = shift1.getShiftBegin();
                    String shiftEnd1 = shift1.getShiftEnd();

                    Date begi = DateUtil.convert2Date(pre + " "+shiftBegin1, "yyyy-MM-dd HH:mm");
                    Date en = DateUtil.convert2Date(pre + " "+shiftEnd1, "yyyy-MM-dd HH:mm");

                    Date begin2 = DateUtil.addDays(begi, -1);
                    Date en2 = DateUtil.addDays(en, -1);

//                    qwTaskIm.gt("work_class_date",begin2);
                    qwTaskIm.lt("work_class_date",en2);
                    BusiTaskIm one = busiTaskImService.getOne(qwTaskIm);
                    count = one.getLinkNo();
                }
            }

        }
        return count;
    }

    /**
     *查询当前班次的异常任务
     * @return
     */
    @AutoLog(value = "查询当前班次的应执行任务统计")
    @ApiOperation(value = "查询当前班次的应执行任务统计", notes = "查询当前班次的应执行任务统计")
    @GetMapping(value = "/getJipeidbyzxrwtj/{taskType}/{type}")
    public ResponseEntity<?> getJipeidbyzxrwtj(@PathVariable("taskType") String taskType,@PathVariable("type") String type) {

        String tarType = "";
        if (BI_TYPE_FENZHUANG.equals(type)){
            tarType = "900";
            type = "";
        }
        Map<String,String> map = new HashMap<>();
        String num = BI_COMM_ZERO;
        if (BI_TYPE_ZDDS.equals(type)){
            num = dbyzxrwtj("","",tarType);

        }else if (BI_TYPE_DDYWC.equals(type)){
            num = dbyzxrwtj(TASK_STATUS_YWC,taskType,tarType);
        }else if (BI_TYPE_DDWWC.equals(type)){
            num = dbyzxrwtj(TASK_STATUS_WWC,taskType,tarType);
        }else if (BI_TYPE_DDWWL.equals(type)){
            String dbyzxrwtj = dbyzxrwtj("", taskType, tarType);
            String count1 = BI_COMM_ZERO.equals(dbyzxrwtj) ? "1" : dbyzxrwtj;
            BigDecimal count = new BigDecimal(count1);
            BigDecimal ywc = new BigDecimal(dbyzxrwtj(TASK_STATUS_YWC,taskType,tarType));
            num = ywc.divide(count,BigDecimal.ROUND_CEILING, RoundingMode.DOWN).multiply(new BigDecimal(100)).intValue() + "%";

        }
        map.put("value",num);
        return new ResponseEntity(map, HttpStatus.OK);
    }



    private String dbyzxrwtj(String status,String type,String tarType){

        Date date = new Date();
        String bc = WmsUtil.getBc(date); // 当前班次

        LambdaQueryWrapper<ComconfShift> qwShift = new LambdaQueryWrapper<>();
        qwShift.eq(ComconfShift::getShiftCode,bc);
        ComconfShift shift1 = comconfShiftService.getOne(qwShift);

        String shiftBegin = shift1.getShiftBegin();
        String shiftEnd = shift1.getShiftEnd();
        String isNextDay = shift1.getShiftIsNextDay();

        String pre = DateUtil.convert2String(date, "yyyy-MM-dd");
        Date begin = DateUtil.convert2Date(pre + " "+shiftBegin, "yyyy-MM-dd HH:mm");
        Date end = DateUtil.convert2Date(pre + " "+shiftEnd, "yyyy-MM-dd HH:mm");

        List<BusiTaskIm> list = new ArrayList<>();

        String count = BI_COMM_ZERO;

        QueryWrapper<BusiTaskIm> qwTaskIm = new QueryWrapper<>();
        qwTaskIm.select(" count( DISTINCT  link_no ) as link_no");
        if (StringUtils.isNotBlank(tarType)){
            qwTaskIm.eq("tar_type",tarType);
        }
        qwTaskIm.in("fx_flag","1","3","8","szck");
        if (StringUtils.isNotBlank(status)){
            qwTaskIm.eq("task_status",status);
        }
        if (StringUtils.isNotBlank(type)){
            qwTaskIm.eq("task_type",type);
        }
        if (BI_COMM_ZERO.equals(isNextDay)){
            if (DateUtil.isEffectiveDate(date,begin,end)){

                qwTaskIm.gt("work_class_date",begin);
                qwTaskIm.lt("work_class_date",end);
                BusiTaskIm one = busiTaskImService.getOne(qwTaskIm);
                count = one.getLinkNo();

            }
        }else{
            long time = begin.getTime();
            long time1 = end.getTime();
            long now = date.getTime();

            if (now > time && now > time1){
                Date end1 = DateUtil.addDays(end, 1);
                if (DateUtil.isEffectiveDate(date,begin,end1)){

                    qwTaskIm.gt("work_class_date",begin);
                    qwTaskIm.lt("work_class_date",end1);
                    BusiTaskIm one = busiTaskImService.getOne(qwTaskIm);
                    count = one.getLinkNo();
                }
            }else{
                Date begin1 = DateUtil.addDays(begin, -1);
                if (DateUtil.isEffectiveDate(date,begin1,end)){

                    qwTaskIm.gt("work_class_date",begin1);
                    qwTaskIm.lt("work_class_date",end);
                    BusiTaskIm one = busiTaskImService.getOne(qwTaskIm);
                    count = one.getLinkNo();
                }
            }

        }

        return count;
    }



    /**
     *查询当前班次的可执行任务统计
     * @return
     */
    @AutoLog(value = "查询当前班次的可执行任务统计")
    @ApiOperation(value = "查询当前班次的可执行任务统计", notes = "查询当前班次的可执行任务统计")
    @GetMapping(value = "/getJipeidbkzxrwtj/{taskType}/{type}")
    public ResponseEntity<?> getJipeidbkzxrwtj(@PathVariable("taskType") String taskType, @PathVariable("type") String type) {

        String tarType = "";
        if (BI_TYPE_FENZHUANG.equals(type)){
            tarType = "900";
            type = "";
        }
        Map<String,String> map = new HashMap<>();
        String num = BI_COMM_ZERO;
        if (BI_TYPE_ZDDS.equals(type)){
            num = dbkzxrwtj("",taskType,tarType);
        }else if (BI_TYPE_DDYWC.equals(type)){
            num = dbkzxrwtj(TASK_STATUS_YWC,taskType,tarType);
        }else if (BI_TYPE_DDWWC.equals(type)){
            num = dbkzxrwtj(TASK_STATUS_WWC,taskType,tarType);
        }else if (BI_TYPE_DDYCS.equals(type)){
            num = dbkzxrwtj(BI_TYPE_YCS,taskType,tarType);
        }else if (BI_TYPE_DDWWL.equals(type)){
            BigDecimal count = new BigDecimal(dbkzxrwtj("",taskType,tarType));
            BigDecimal ywc = new BigDecimal(dbkzxrwtj(TASK_STATUS_YWC,taskType,tarType));
            if (count.compareTo(BigDecimal.ZERO) == 0) {
                count = BigDecimal.ONE;
            }
            num = ywc.divide(count,BigDecimal.ROUND_CEILING, RoundingMode.DOWN).multiply(new BigDecimal(100)).intValue() + "%";
        }
        map.put("value",num);
        return new ResponseEntity(map, HttpStatus.OK);
    }


    private String dbkzxrwtj(String status,String type,String tarType){

        Date date = new Date();
        String bc = WmsUtil.getBc(date); // 当前班次

        LambdaQueryWrapper<ComconfShift> qwShift = new LambdaQueryWrapper<>();
        qwShift.eq(ComconfShift::getShiftCode,bc);
        ComconfShift shift1 = comconfShiftService.getOne(qwShift);

        String shiftBegin = shift1.getShiftBegin();
        String shiftEnd = shift1.getShiftEnd();
        String isNextDay = shift1.getShiftIsNextDay();

        String pre = DateUtil.convert2String(date, "yyyy-MM-dd");
        Date begin = DateUtil.convert2Date(pre + " "+shiftBegin, "yyyy-MM-dd HH:mm");
        Date end = DateUtil.convert2Date(pre + " "+shiftEnd, "yyyy-MM-dd HH:mm");

        List<BusiTaskIm> list = new ArrayList<>();

        String count = BI_COMM_ZERO;

        QueryWrapper<BusiTaskIm> qwTaskIm = new QueryWrapper<>();
        qwTaskIm.select(" count( DISTINCT  task_no ) as link_no");
        if (StringUtils.isNotBlank(tarType)){
            qwTaskIm.eq("tar_type",tarType);
        }
        if (StringUtils.isNotBlank(status)){
            if (!BI_TYPE_YCS.equals(status)) {
                qwTaskIm.eq("task_status",status);
            }else{
                qwTaskIm.eq("is_unnormal",1);
            }
        }
        if (StringUtils.isNotBlank(type)){
            qwTaskIm.eq("task_type",type);
        }
        if (BI_COMM_ZERO.equals(isNextDay)){
            if (DateUtil.isEffectiveDate(date,begin,end)){

                qwTaskIm.gt("work_class_date",begin);
                qwTaskIm.lt("work_class_date",end);
                BusiTaskIm one = busiTaskImService.getOne(qwTaskIm);
                count = one.getLinkNo();

            }
        }else{
            long time = begin.getTime();
            long time1 = end.getTime();
            long now = date.getTime();

            if (now > time && now > time1){
                Date end1 = DateUtil.addDays(end, 1);
                if (DateUtil.isEffectiveDate(date,begin,end1)){

                    qwTaskIm.gt("work_class_date",begin);
                    qwTaskIm.lt("work_class_date",end1);
                    BusiTaskIm one = busiTaskImService.getOne(qwTaskIm);
                    count = one.getLinkNo();
                }
            }else{
                Date begin1 = DateUtil.addDays(begin, -1);
                if (DateUtil.isEffectiveDate(date,begin1,end)){

                    qwTaskIm.gt("work_class_date",begin1);
                    qwTaskIm.lt("work_class_date",end);
                    BusiTaskIm one = busiTaskImService.getOne(qwTaskIm);
                    count = one.getLinkNo();
                }
            }

        }

        return count;
    }



    /**
     *查询当前班次的可执行任务统计
     * @return
     */
    @AutoLog(value = "查询当前班次的移库任务统计")
    @ApiOperation(value = "查询当前班次的移库任务统计", notes = "查询当前班次的移库任务统计")
    @GetMapping(value = "/getyikudbkzxrwtj/{type}")
    public ResponseEntity<?> getyikudbkzxrwtj(@PathVariable("type") String type) {

        String tarType = "";
        if (BI_TYPE_FENZHUANG.equals(type)){
            tarType = "900";
            type = "";
        }
        Map<String,String> map = new HashMap<>();
        String num = BI_COMM_ZERO;
        if (BI_TYPE_ZDDS.equals(type)){
            num = dbykrwtj("","",tarType);
        }else if (BI_TYPE_DDYWC.equals(type)){
            num = dbykrwtj(TASK_STATUS_YWC,"",tarType);
        }else if (BI_TYPE_DDWWC.equals(type)){
            num = dbykrwtj(TASK_STATUS_WWC,"",tarType);
        }else if (BI_TYPE_DDYCS.equals(type)){
            num = dbykrwtj("",BI_TYPE_YCS,tarType);
        }else if (BI_TYPE_DDWWL.equals(type)){
            BigDecimal count = new BigDecimal(dbykrwtj("","",tarType));
            BigDecimal ywc = new BigDecimal(dbykrwtj(TASK_STATUS_YWC,"",tarType));
            num = ywc.divide(count,BigDecimal.ROUND_CEILING, RoundingMode.DOWN).multiply(new BigDecimal(100)).intValue() + "%";

        }
        map.put("value",num);
        return new ResponseEntity(map, HttpStatus.OK);
    }

    private String dbykrwtj(String status,String type,String tarType){

        Date date = new Date();
        String bc = WmsUtil.getBc(date); // 当前班次

        LambdaQueryWrapper<ComconfShift> qwShift = new LambdaQueryWrapper<>();
        qwShift.eq(ComconfShift::getShiftCode,bc);
        ComconfShift shift1 = comconfShiftService.getOne(qwShift);

        String shiftBegin = shift1.getShiftBegin();
        String shiftEnd = shift1.getShiftEnd();
        String isNextDay = shift1.getShiftIsNextDay();

        String pre = DateUtil.convert2String(date, "yyyy-MM-dd");
        Date begin = DateUtil.convert2Date(pre + " "+shiftBegin, "yyyy-MM-dd HH:mm");
        Date end = DateUtil.convert2Date(pre + " "+shiftEnd, "yyyy-MM-dd HH:mm");

        List<BusiTaskIm> list = new ArrayList<>();

        String count = BI_COMM_ZERO;

        QueryWrapper<BusiTaskYiku> qwTaskIm = new QueryWrapper<>();
        qwTaskIm.select(" count( DISTINCT  link_no ) as link_no");
        if (StringUtils.isNotBlank(tarType)){
            qwTaskIm.eq("tar_type",tarType);
        }
        if (StringUtils.isNotBlank(status)){
            qwTaskIm.eq("task_status",status);
        }
        if (BI_TYPE_YCS.equals(type)){
            qwTaskIm.eq("is_unnormal",1);
        }
        if (BI_COMM_ZERO.equals(isNextDay)){
            if (DateUtil.isEffectiveDate(date,begin,end)){

                qwTaskIm.gt("create_time",begin);
                qwTaskIm.lt("create_time",end);
                BusiTaskYiku one = taskYikuService.getOne(qwTaskIm);
                count = one.getLinkNo();

            }
        }else{
            long time = begin.getTime();
            long time1 = end.getTime();
            long now = date.getTime();

            if (now > time && now > time1){
                Date end1 = DateUtil.addDays(end, 1);
                if (DateUtil.isEffectiveDate(date,begin,end1)){

                    qwTaskIm.gt("create_time",begin);
                    qwTaskIm.lt("create_time",end1);
                    BusiTaskYiku one = taskYikuService.getOne(qwTaskIm);
                    count = one.getLinkNo();
                }
            }else{
                Date begin1 = DateUtil.addDays(begin, -1);
                if (DateUtil.isEffectiveDate(date,begin1,end)){

                    qwTaskIm.gt("create_time",begin1);
                    qwTaskIm.lt("create_time",end);
                    BusiTaskYiku one = taskYikuService.getOne(qwTaskIm);
                    count = one.getLinkNo();
                }
            }

        }

        return count;
    }
    /**纳入和月台看板
     *
     * @return
     */
    @AutoLog(value = "纳入和月台看板-待上架物料信息")
    @ApiOperation(value = "纳入和月台看板-待上架物料信息", notes = "纳入和月台看板-待上架物料信息")
    @GetMapping(value = "/getUnShangjiaInfo")
    public Result<?> getUnShangjiaInfo() {
        String tasktype= CommonConstant.TASK_TYPE_SHANGJIA;
        List<Map> list = busiCarSeqService.getUnShangjiaInfo(tasktype);
        return Result.OK(list);
    }
    /**纳入和月台看板
     *
     * @return
     */
    @AutoLog(value = "纳入和月台看板-供应商储位占用信息")
    @ApiOperation(value = "纳入和月台看板-供应商储位占用信息", notes = "纳入和月台看板-供应商储位占用信息")
    @GetMapping(value = "/getSupUseInfo")
    public Result<?> getSupUseInfo() {
        List<Map> list = busiCarSeqService.getSupUseInfo();
        return Result.OK(list);
    }

    /**质检看板
     *
     * @return
     */
    @AutoLog(value = "质检看板-来料加急待检")
    @ApiOperation(value = "质检看板-来料加急待检", notes = "质检看板-来料加急待检")
    @GetMapping(value = "/getImUnCheck")
    public Result<?> getImUnCheck() {
        List<Map> list = busiCarSeqService.getImUnCheck();
        return Result.OK(null);
    }
    /**质检看板
     *
     * @return
     */
    @AutoLog(value = "质检看板-来料报检信息")
    @ApiOperation(value = "质检看板-来料报检信息", notes = "质检看板-来料报检信息")
    @GetMapping(value = "/getImBaoCheck")
    public Result<?> getImBaoCheck() {
        List<Map> list = busiCarSeqService.getImBaoCheck();
        return Result.OK(list);
    }
    /**质检看板
     *
     * @return
     */
    @AutoLog(value = "质检看板-来料送检信息")
    @ApiOperation(value = "质检看板-来料送检信息", notes = "质检看板-来料送检信息")
    @GetMapping(value = "/getImSongCheck")
    public Result<?> getImSongCheck() {
        List<Map> list = busiCarSeqService.getImSongCheck();
        return Result.OK(list);
    }



    /**纳入和月台看板
     *
     * @return
     */
    @AutoLog(value = "WMS-WMS看板")
    @ApiOperation(value = "WMS-WMS看板", notes = "WMS-WMS看板")
    @GetMapping(value = "/getWMSData/{type}")
    public ResponseEntity<?> getWMSData(@PathVariable("type") String type) {
        Object maps = new Object();
        if (BI_TYPE_KCYJ.equals(type)){
            maps = stockWvService.getStockYj(); // 库存预警

        }else if (BI_TYPE_BYLLBL.equals(type)){
            maps = busiTaskImService.getByByllbl(); // 本月不良
        }else if (BI_TYPE_CSRW.equals(type)){
            maps = busiTaskImService.getCsrw(); // 超时任务
        }else if (BI_TYPE_JHPCCL.equals(type)){
            maps = planService.getJhpccl("dd"); // 计划排产车辆
        }else if (BI_TYPE_SXCL.equals(type)){
            maps = gdScanLogService.getSxcl(BUSI_XIAXIAN_GONGWEI_D01,"dd");
        }else if (BI_TYPE_XXCL.equals(type)){
            maps = gdScanLogService.getSxcl(BUSI_XIAXIAN_GONGWEI_D02,"dd"); // 已下线车辆
        }else if (BI_TYPE_YCS.equals(type)){
            maps = busiTaskImService.getyczs(); // 异常总数
        }

        return new ResponseEntity(maps, HttpStatus.OK);
    }



    /**
     * 主机厂看板
     *
     * @return
     */
    @AutoLog(value = "看板-主机厂看板")
    @ApiOperation(value = "看板-主机厂看板", notes = "看板-主机厂看板")
    @GetMapping(value = "/getZJCData/{type}")
    public ResponseEntity<?> getZJCData(@PathVariable("type") String type) {
        Object maps = new Object();
        if (BI_TYPE_DZWL.equals(type)){
            maps = stockWvService.getStockDzwl(); // 呆滞物料
        }else if (BI_TYPE_XQSX.equals(type)){
            maps = stockWvService.getByXqsx(); // 效期失效
        }else if (BI_TYPE_QTXX.equals(type)){
            maps = bomService.getQttj(); // 各车型齐套统计
        }else if (BI_TYPE_GYSCSSH.equals(type)){
            maps = imService.getGyscssh(); // 供应商超时送货
        }else if (BI_TYPE_BYYC.equals(type)){
            maps = unnormalService.getByyc(); // 本月异常类型
        }else if (BI_TYPE_DDZS.equals(type)){
            maps = planService.getDdzs("mm"); // 订单总数
        }else if (BI_TYPE_CLZS.equals(type)){
            maps = planService.getJhpccl("mm"); // 车辆总数
        }else if (BI_TYPE_QTZS.equals(type)){
//            maps = gdScanLogService.getSxcl("D02","dd"); // 齐套总数
        }else if (BI_TYPE_XXCL.equals(type)){
            maps = gdScanLogService.getSxcl(BUSI_XIAXIAN_GONGWEI_D02,"mm"); // 已下线车辆
        }else if (BI_TYPE_WXXCL.equals(type)){
            maps = gdScanLogService.getWxxcl("mm"); // 已下线车辆
        }

        return new ResponseEntity(maps, HttpStatus.OK);
    }




    /**
     * 分拣区大屏
     * @return
     */
    @AutoLog(value = "分拣区大屏-分拣区大屏")
    @ApiOperation(value = "分拣区大屏-分拣区大屏", notes = "分拣区大屏-分拣区大屏")
    @GetMapping(value = "/getSpsData/{type}")
    public ResponseEntity<?> getSpsData(@PathVariable("type") String type) {
        Object maps = new Object();
        if (type.contains(BI_TYPE_JHZJH)){
            maps = getjhjh(type);
        }else if (BI_TYPE_DDZJH.equals(type)){
            maps = getjhjh(type);
        }else if (type.contains(BI_TYPE_AGVWZ)){
            maps = new ArrayList<>();
            LambdaQueryWrapper<SpsAgvAddr> qwAddr = new LambdaQueryWrapper<>();
            if (BI_TYPE_AGVWZ1.equals(type)) {
                qwAddr.eq(SpsAgvAddr::getBelongLine,"1");
            }else{
                qwAddr.eq(SpsAgvAddr::getBelongLine,"2");
            }
            List<SpsAgvAddr> list = agvAddrService.list(qwAddr);
            List<String> stations = list.stream().map(SpsAgvAddr::getStationName).collect(Collectors.toList());

            LambdaQueryWrapper<SpsDevice> qwDev = null;
            if (stations.size() > 0) {
                qwDev = new LambdaQueryWrapper<>();
                qwDev.eq(SpsDevice::getDeviceType,SPS_DEVICE_TYPE_AGV);
                qwDev.in(SpsDevice::getDevicePosition,stations);
                maps = spsDeviceService.list(qwDev);
            }
        }else if (BI_TYPE_DBRYXX.equals(type)){
            maps =  new ArrayList<>();
            Date date = new Date();
            String bc = WmsUtil.getBc(date);
            Date gzr = WmsUtil.getGzrByTime(date,bc);
            int day = DateUtil.getDay(gzr);
            String month = DateUtil.convert2String(gzr, "yyyy-MM");
            LambdaQueryWrapper<BaseScheduleInfo> qwSchedule = new LambdaQueryWrapper<>();
            qwSchedule.eq(BaseScheduleInfo::getPbType,bc); // 班次，排班类型
            qwSchedule.eq(BaseScheduleInfo::getPlanDate,month); // 月
            qwSchedule.eq(BaseScheduleInfo::getPlanDay,day); // 日
            List<BaseScheduleInfo> scheduleInfos = scheduleInfoService.list(qwSchedule);
            List<String> userNos = scheduleInfos.stream().map(BaseScheduleInfo::getUserNo).collect(Collectors.toList());

            if (userNos.size() > 0) {
                LambdaQueryWrapper<BaseUserConf> qwUserConf = new LambdaQueryWrapper<>();
                qwUserConf.in(BaseUserConf::getUserNo,userNos);
                qwUserConf.eq(BaseUserConf::getConfItem,TASK_TYPE_SPSTL); // 操作

                List<BaseUserConf> userConfs = userConfService.list(qwUserConf);
                List<String> users = userConfs.stream().map(BaseUserConf::getUserNo).collect(Collectors.toList());

                if (users.size() > 0) {
                    LambdaQueryWrapper<BaseUser> qwUser = new LambdaQueryWrapper<>();
                    qwUser.in(BaseUser::getUserNo,users);
                    maps = userService.list(qwUser);
                }
            }

        }else if (type.contains(BI_TYPE_MSPYC)){  // 异常的墨水屏
            maps = getDeviceType(type,BI_COMM_ZERO);
        }else if (type.contains(BI_TYPE_MSPZT)){ // 正常的墨水屏
            maps = getDeviceType(type,"1");
        }else if (type.contains(BI_TYPE_DJRW)){

            QueryWrapper<BusiPlan> qwPlan = new QueryWrapper<>();
            qwPlan.in("status", TASK_DAYPLAN_STATUS_YWC,PLAN_STATUS_YSX);
            qwPlan.eq("need_date", DateUtils.date2Str(new Date(),DateUtils.yyyyMMdd.get()));
            List<BusiPlan> plans = planService.list(qwPlan);
            List<String> mesNos = plans.stream().map(BusiPlan::getMesNo).collect(Collectors.toList());

            int count = 0;
            if (mesNos.size() > 0) {
                LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
                qwOm.eq(BusiOm::getStatus,TASK_DAYPLAN_STATUS_WWC);
                qwOm.eq(BusiOm::getOmType,PLAN_TYPE_SPSSX);
                qwOm.in(BusiOm::getPlanNo,mesNos);
                if (BI_TYPE_DJRW1.equals(type)) {
                    qwOm.eq(BusiOm::getLinkType,"1");
                }else{
                    qwOm.eq(BusiOm::getLinkType,"2");
                }
                List<BusiOm> list = omService.list(qwOm);
                List<String> omNos = list.stream().map(BusiOm::getOmNo).collect(Collectors.toList());

                LambdaQueryWrapper<BusiTaskFanbao> qwFanbao = new LambdaQueryWrapper<>();
                qwFanbao.in(BusiTaskFanbao::getLinkNo,omNos);
                qwFanbao.eq(BusiTaskFanbao::getTaskStatus,TASK_STATUS_WWC);
                count = fanbaoService.count(qwFanbao);
            }

            Map<String,String> map = new HashMap<>();
            map.put("value",count+"");
            maps = map;

        }else if (type.contains(BI_TYPE_YJRW)){
            QueryWrapper<BusiPlan> qwPlan = new QueryWrapper<>();
            qwPlan.in("status", TASK_DAYPLAN_STATUS_YWC,PLAN_STATUS_YSX);
            qwPlan.eq("need_date", DateUtils.date2Str(new Date(),DateUtils.yyyyMMdd.get()));
            List<BusiPlan> plans = planService.list(qwPlan);
            List<String> mesNos = plans.stream().map(BusiPlan::getMesNo).collect(Collectors.toList());

            List<String> omNos = new ArrayList<>();
            if (mesNos.size() > 0) {
                QueryWrapper<BusiOm> qwOm = new QueryWrapper<>();
                qwOm.eq("status",TASK_DAYPLAN_STATUS_WWC);
                qwOm.eq("om_type",PLAN_TYPE_SPSSX);
                qwOm.in("plan_no",mesNos);
                if (BI_TYPE_YJRW1.equals(type)) {
                    qwOm.eq("link_type","1");
                }else{
                    qwOm.eq("link_type","2");
                }
                List<BusiOm> list = omService.list(qwOm);
                omNos = list.stream().map(BusiOm::getOmNo).collect(Collectors.toList());
            }

            int count = 0;
            if (omNos.size() > 0) {
                LambdaQueryWrapper<BusiTaskFanbao> qwFanbao = new LambdaQueryWrapper<>();
                qwFanbao.in(BusiTaskFanbao::getLinkNo,omNos);
                qwFanbao.eq(BusiTaskFanbao::getTaskStatus,TASK_STATUS_YWC);
                count = fanbaoService.count(qwFanbao);
            }

            Map<String,String> map = new HashMap<>();
            map.put("value",count+"");
            maps = map;
        }else if (BI_TYPE_AGV.equals(type)){
            LambdaQueryWrapper<SpsDevice> qwDev = new LambdaQueryWrapper<>();
            qwDev.eq(SpsDevice::getDeviceType,SPS_DEVICE_TYPE_AGV);
            int znum = spsDeviceService.count(qwDev);
            qwDev.eq(SpsDevice::getIsOnline,"1");
            int zcnum = spsDeviceService.count(qwDev);
            LambdaQueryWrapper<SpsDevice> qwDev1 = new LambdaQueryWrapper<>();
            qwDev1.eq(SpsDevice::getIsOnline,BI_COMM_ZERO);
            int ycnum = spsDeviceService.count(qwDev1);
            double zcl = (double) zcnum / (znum == 0 ? 1 : znum);
            String  str = String.format("%.2f",zcl);
            Map<String,String> map = new HashMap<>();
            map.put("znum",znum+"");
            map.put("zcnum",zcnum+"");
            map.put("ycnum",ycnum+"");
            map.put("zcl",str+"%");
            maps = map;
        }else if (type.contains(BI_TYPE_LC)){
            LambdaQueryWrapper<BaseContainer> qwCon = new LambdaQueryWrapper<>();
            if (BI_TYPE_LC1.equals(type)) {
                qwCon.eq(BaseContainer::getContainerLb,SPS_CONTAINER_TYPE_SPS1);
            }else{
                qwCon.eq(BaseContainer::getContainerLb,SPS_CONTAINER_TYPE_SPS2);
            }
            List<BaseContainer> list = containerService.list(qwCon);
            List<String> conTypes = list.stream().map(BaseContainer::getContainerType).collect(Collectors.toList());

            int znum = 0;
            int zcnum = 0;
            int ycnum = 0;
            if (conTypes.size() > 0) {
                LambdaQueryWrapper<BaseContainerType> qwConType = new LambdaQueryWrapper<>();
                qwConType.in(BaseContainerType::getContainerType,conTypes);
                znum = containerTypeService.count(qwConType);
                qwConType.eq(BaseContainerType::getIsActive,"1");
                zcnum = containerTypeService.count(qwConType);
                LambdaQueryWrapper<BaseContainerType> qwConType1 = new LambdaQueryWrapper<>();
                qwConType1.in(BaseContainerType::getContainerType,conTypes);
                qwConType1.eq(BaseContainerType::getIsActive,BI_COMM_ZERO);
                ycnum = containerTypeService.count(qwConType1);
            }

            double zcl = (double) zcnum / (znum == 0 ? 1 : znum);
            String  str = String.format("%.2f",zcl);
            Map<String,String> map = new HashMap<>();
            map.put("znum",znum+"");
            map.put("zcnum",zcnum+"");
            map.put("ycnum",ycnum+"");
            map.put("zcl",str+"%");
            maps = map;
        }else if (type.contains(BI_TYPE_MSP)){
            LambdaQueryWrapper<SpsAgvAddr> qwAddr = new LambdaQueryWrapper<>();
            if (BI_TYPE_MSP1.equals(type)) {
                qwAddr.eq(SpsAgvAddr::getBelongLine,"1");
            }else{
                qwAddr.eq(SpsAgvAddr::getBelongLine,"2");
            }
            qwAddr.isNotNull(SpsAgvAddr::getStationArea);
            List<SpsAgvAddr> list = agvAddrService.list(qwAddr);
            List<String> binNos = new ArrayList<>();
            for (SpsAgvAddr addr : list) {
                String[] split = addr.getStationArea().split(",");
                binNos.addAll(Arrays.asList(split));
            }
            int znum = 0;
            int zcnum = 0;
            int ycnum = 0;
            if (binNos.size() > 0) {
                LambdaQueryWrapper<SpsDevice> qwDev = new LambdaQueryWrapper<>();
                qwDev.eq(SpsDevice::getDeviceType,SPS_DEVICE_TYPE_MSP);
                qwDev.in(SpsDevice::getDevicePosition,binNos);
                znum = spsDeviceService.count(qwDev);
                qwDev.eq(SpsDevice::getIsOnline,"1");
                zcnum = spsDeviceService.count(qwDev);

                LambdaQueryWrapper<SpsDevice> qwDev1 = new LambdaQueryWrapper<>();
                qwDev1.eq(SpsDevice::getDeviceType,SPS_DEVICE_TYPE_MSP);
                qwDev1.in(SpsDevice::getDevicePosition,binNos);
                qwDev1.eq(SpsDevice::getIsOnline,BI_COMM_ZERO);
                ycnum = spsDeviceService.count(qwDev1);
            }

            double zcl = (double) zcnum/ (znum == 0 ? 1 : znum );
            String  str = String.format("%.2f",zcl);
            Map<String,String> map = new HashMap<>();
            map.put("znum",znum+"");
            map.put("zcnum",zcnum+"");
            map.put("ycnum",ycnum+"");
            map.put("zcl",str+"%");
            maps = map;
        }else if (type.contains(BI_TYPE_RFIDSH)){
            LambdaQueryWrapper<SpsDevice> qwDev = new LambdaQueryWrapper<>();
            qwDev.eq(SpsDevice::getDeviceType,BI_TYPE_RFIDSH);
            int znum = spsDeviceService.count(qwDev);
            qwDev.eq(SpsDevice::getIsOnline,"1");
            int zcnum = spsDeviceService.count(qwDev);
            LambdaQueryWrapper<SpsDevice> qwDev1 = new LambdaQueryWrapper<>();
            qwDev1.eq(SpsDevice::getDeviceType,BI_TYPE_RFIDSH);
            qwDev1.eq(SpsDevice::getIsOnline,BI_COMM_ZERO);
            int ycnum = spsDeviceService.count(qwDev1);

            double zcl = (double) zcnum / (znum == 0 ? 1 : znum);
            String  str = String.format("%.2f",zcl);

            Map<String,String> map = new HashMap<>();
            map.put("znum",znum+"");
            map.put("zcnum",zcnum+"");
            map.put("ycnum",ycnum+"");
            map.put("zcl",str+"%");
            maps = map;
        }

        return new ResponseEntity(maps, HttpStatus.OK);
    }
    private Object getDeviceType(String type,String status){
        List<SpsDevice> list1 = new ArrayList<>();
        LambdaQueryWrapper<SpsAgvAddr> qwAddr = new LambdaQueryWrapper<>();
        if (BI_TYPE_MSPYC1.equals(type)) {
            qwAddr.eq(SpsAgvAddr::getBelongLine,"1");
        }else{
            qwAddr.eq(SpsAgvAddr::getBelongLine,"2");
        }
        qwAddr.isNotNull(SpsAgvAddr::getStationArea);
        List<SpsAgvAddr> list = agvAddrService.list(qwAddr);
        List<String> binNos = new ArrayList<>();
        LambdaQueryWrapper<SpsDevice> qwDev = null;
        for (SpsAgvAddr addr : list) {
            String[] split = addr.getStationArea().split(",");
            binNos.addAll(Arrays.asList(split));
        }
        if (binNos.size() > 0) {
            qwDev = new LambdaQueryWrapper<>();
            if (BI_COMM_ONE.equals(status)) {
                qwDev.eq(SpsDevice::getIsOnline,"1");
            }else{
                qwDev.eq(SpsDevice::getIsOnline,BI_COMM_ZERO);
            }
            qwDev.eq(SpsDevice::getDeviceType,SPS_DEVICE_TYPE_MSP);
            qwDev.in(SpsDevice::getDevicePosition,binNos);
            list1 = spsDeviceService.list(qwDev);
        }
        return list1;
    }

    private Object getjhjh(String type){
        QueryWrapper<BusiPlan> qwPlan = new QueryWrapper<>();
        if (type.contains(BI_TYPE_JHZJH)) {
            qwPlan.in("status", TASK_DAYPLAN_STATUS_YWC,PLAN_STATUS_YSX);
        }else if (BI_TYPE_DDZJH.equals(type)){
            qwPlan.in("status", "未上线");
        }
        qwPlan.eq("need_date", DateUtils.date2Str(new Date(),DateUtils.yyyyMMdd.get()));
        List<BusiPlan> list = planService.list(qwPlan);

        List<String> mess = list.stream().map(BusiPlan::getMesNo).collect(Collectors.toList());
        List<SpsBindingAgv> yfjs = null;
        if (!CollectionUtils.isEmpty(mess)) {
            QueryWrapper<SpsBindingAgv> qwBind = new QueryWrapper<>();
            qwBind.select("mes_no,count(*) attr5");
            qwBind.in("mes_no",mess);
            qwBind.eq("status",TASK_STATUS_YWC);
            if (BI_TYPE_JHZJH1.equals(type)) {
                qwBind.eq("belong_line",1);
            }else{
                qwBind.eq("belong_line",2);
            }
            qwBind.groupBy("mes_no");
            yfjs = spsBindingAgvService.list(qwBind);
        }

        Map<String, List<SpsBindingAgv>> yfjMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(yfjs)) {
            yfjMap = yfjs.stream().collect(Collectors.groupingBy(SpsBindingAgv::getMesNo, Collectors.toList()));
        }

        for (BusiPlan plan : list) {
            List<SpsBindingAgv> bindingAgvs = yfjMap.get(plan.getMesNo());
            if (!CollectionUtils.isEmpty(bindingAgvs)){
                SpsBindingAgv bindingAgv = bindingAgvs.get(0);
                plan.setAttr5(bindingAgv.getAttr5());
            }else{
                plan.setAttr5(BI_COMM_ZERO);
            }
        }
        return list;
    }

}
