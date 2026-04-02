package com.base.modules.wms.busi.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskPandian;
import com.base.modules.wms.busi.entity.BusiUnnaomalDeal;
import com.base.modules.wms.busi.entity.BusiUnnormal;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.service.IBusiTaskPandianService;
import com.base.modules.wms.busi.service.IBusiUnnaomalDealService;
import com.base.modules.wms.busi.service.IBusiUnnormalService;
import com.base.modules.wms.busi.service.impl.BdtPushInterface;
import com.base.modules.wms.busi.vo.BusiUnnormalPage;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.ot.entity.OtInspRecord;
import com.base.modules.wms.ot.entity.OtMacTask;
import com.base.modules.wms.ot.entity.OtRecheckTask;
import com.base.modules.wms.ot.service.IOtInspRecordService;
import com.base.modules.wms.ot.service.IOtMacTaskService;
import com.base.modules.wms.ot.service.IOtRecheckTaskService;
import com.base.modules.wms.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.activiti.service.IActBusinessService;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 异常登记表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "异常登记表")
@RestController
@RequestMapping("/busi/busiUnnormal")
@Slf4j
public class BusiUnnormalController {
    ExecutorService executor = Executors.newFixedThreadPool(8);
    @Autowired
    private IBusiUnnormalService busiUnnormalService;
    @Autowired
    private IBusiUnnaomalDealService busiUnnaomalDealService;
    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private IActBusinessService actBusinessService;
    @Autowired
    private IBusiTaskPandianService taskPandianService;
    @Autowired
    private IOtInspRecordService otInspRecordService;
    @Autowired
    private IOtMacTaskService otMacTaskService;
    @Autowired
    private IOtRecheckTaskService otRecheckTaskService;
    @Autowired
    private IBusiStockWvService stockWvService;

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private BdtPushInterface bdtPushInterface;
    @Autowired
    private WmsRedisUtil redisUtil;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    /**
     * 分页列表查询
     *
     * @param busiUnnormal
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "异常登记表-分页列表查询")
    @ApiOperation(value = "异常登记表-分页列表查询", notes = "异常登记表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(BusiUnnormal busiUnnormal,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String unnormals = login.getUnnormals();
        if (StringUtils.isBlank(unnormals)) {
            unnormals = "-1";
        }
        QueryWrapper<BusiUnnormal> queryWrapper = QueryGenerator.initQueryWrapper(busiUnnormal, req.getParameterMap());
        if (!unnormals.contains("admin")) {
            queryWrapper.in("unnarmal_desc",Arrays.asList(unnormals.split(",")));
        }
        Page<BusiUnnormal> page = new Page<BusiUnnormal>(pageNo, pageSize);
        IPage<BusiUnnormal> pageList = busiUnnormalService.page(page, queryWrapper);
        return Result.OK(pageList);
    }


    /**
     * 日计划
     *
     * @return
     */
    @AutoLog(value = "日计划-统计")
    @ApiOperation(value = "日计划-统计", notes = "日计划-统计")
    @GetMapping(value = "/getStatusTotal")
    public Result<?> getStatusTotal() {
        Map<String, String> map = busiUnnormalService.getStatusTotal();
        if (map == null) {
            map = new HashMap<>();
            map.put("wcl", "0");
            map.put("ycl", "0");
        }
        return Result.OK(map);
    }

    /**
     * 添加
     *
     * @param busiUnnormalPage
     * @return
     */
    @AutoLog(value = "异常登记表-添加")
    @ApiOperation(value = "异常登记表-添加", notes = "异常登记表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody BusiUnnormalPage busiUnnormalPage) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (CommonConstant.PANDIAN_TYPE_DONGTAIMINGPAN.contains(busiUnnormalPage.getUnnarmalType()) || CommonConstant.PANDIAN_TYPE_DONGTAIANPAN.contains(busiUnnormalPage.getUnnarmalType())) {

            LambdaQueryWrapper<BusiTaskPandian> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskPandian::getTaskNo, busiUnnormalPage.getLinkNo());
            if (StringUtils.isNotBlank(busiUnnormalPage.getLinkLineItemNo())) {
                qwTaskIm.eq(BusiTaskPandian::getLineItemNo, busiUnnormalPage.getLinkLineItemNo());
            }
            BusiTaskPandian taskIm = taskPandianService.getOne(qwTaskIm, false);
            taskIm.setIsUnnormal(1);
            taskPandianService.updateById(taskIm);

            String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormalPage.getUnnarmalType());

            BusiUnnormal busiUnnormal = new BusiUnnormal();
            BeanUtils.copyProperties(busiUnnormalPage, busiUnnormal);

            busiUnnormal.setMaterialCode(taskIm.getMaterialCode());
            busiUnnormal.setMaterialName(taskIm.getMaterialName());
            busiUnnormal.setSupplierCode(taskIm.getSupplierCode());
            busiUnnormal.setSupplierName(taskIm.getSupplierName());
            busiUnnormal.setStorTypeNo(taskIm.getSourceType());

            busiUnnormal.setUnnarmalNo(code);
            busiUnnormal.setReportUser(login.getWorkNo());
            busiUnnormal.setReprtTime(new Date());
            busiUnnormal.setStatus(BUSI_STATUS_WCL);

            busiUnnormalService.saveMain(busiUnnormal, busiUnnormalPage.getBusiUnnaomalDealList());


            wmsBuisUtil.genrecheckByUnnormalid(busiUnnormal.getId());
            return Result.OK(busiUnnormal);
        } else if (TASK_TYPE_ZZPD.contains(busiUnnormalPage.getUnnarmalType())) {

            LambdaQueryWrapper<BusiStockWv> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiStockWv::getUniqueNo, busiUnnormalPage.getLinkNo());
            BusiStockWv stockWv = stockWvService.getOne(qwTaskIm, false);

            String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormalPage.getUnnarmalType());

            BusiUnnormal busiUnnormal = new BusiUnnormal();
            BeanUtils.copyProperties(busiUnnormalPage, busiUnnormal);

            busiUnnormal.setMaterialCode(stockWv.getMaterialCode());
            busiUnnormal.setMaterialName(stockWv.getMaterialName());
            busiUnnormal.setSupplierCode(stockWv.getSupplierCode());
            busiUnnormal.setSupplierName(stockWv.getSupplierName());
            busiUnnormal.setStorTypeNo(stockWv.getStorTypeNo());

            busiUnnormal.setUnnarmalNo(code);
            busiUnnormal.setReportUser(login.getWorkNo());
            busiUnnormal.setReprtTime(new Date());
            busiUnnormal.setStatus(BUSI_STATUS_WCL);

            busiUnnormalService.saveMain(busiUnnormal, busiUnnormalPage.getBusiUnnaomalDealList());


            wmsBuisUtil.genrecheckByUnnormalid(busiUnnormal.getId());
            return Result.OK(busiUnnormal);
        } else if (TASK_TYPE_DIANJIAN.equals(busiUnnormalPage.getUnnarmalType())) {

            LambdaQueryWrapper<OtInspRecord> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(OtInspRecord::getCheckNo, busiUnnormalPage.getLinkNo());

            OtInspRecord taskIm = otInspRecordService.getOne(qwTaskIm, false);

            String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormalPage.getUnnarmalType());

            BusiUnnormal busiUnnormal = new BusiUnnormal();
            BeanUtils.copyProperties(busiUnnormalPage, busiUnnormal);

            busiUnnormal.setMaterialCode(taskIm.getMacNo());
            busiUnnormal.setMaterialName(taskIm.getMacName());
            busiUnnormal.setSupplierCode(taskIm.getSysOrgCode());

            busiUnnormal.setUnnarmalNo(code);
            busiUnnormal.setReportUser(login.getWorkNo());
            busiUnnormal.setReprtTime(new Date());
            busiUnnormal.setStatus(BUSI_STATUS_WCL);

            busiUnnormalService.saveMain(busiUnnormal, busiUnnormalPage.getBusiUnnaomalDealList());

            wmsBuisUtil.genrecheckByUnnormalid(busiUnnormal.getId());
            return Result.OK(busiUnnormal);
        } else if (TASK_TYPE_WEIXIU.equals(busiUnnormalPage.getUnnarmalType())) {

            LambdaQueryWrapper<OtMacTask> qwMacTask = new LambdaQueryWrapper<>();
            qwMacTask.eq(OtMacTask::getTaskNo, busiUnnormalPage.getLinkNo());
            OtMacTask otMacTask = otMacTaskService.getOne(qwMacTask);

            String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormalPage.getUnnarmalType());

            BusiUnnormal busiUnnormal = new BusiUnnormal();
            BeanUtils.copyProperties(busiUnnormalPage, busiUnnormal);

            busiUnnormal.setMaterialCode(otMacTask.getMacNo());
            busiUnnormal.setMaterialName(otMacTask.getMacName());
            busiUnnormal.setSupplierCode(otMacTask.getMacNgNo());
            busiUnnormal.setSupplierName(otMacTask.getMacNgDesc());
            busiUnnormal.setStorTypeNo(otMacTask.getRpAreaNo());

            busiUnnormal.setUnnarmalNo(code);
            busiUnnormal.setReportUser(login.getWorkNo());
            busiUnnormal.setReprtTime(new Date());
            busiUnnormal.setStatus(BUSI_STATUS_WCL);

            busiUnnormalService.saveMain(busiUnnormal, busiUnnormalPage.getBusiUnnaomalDealList());

            otMacTaskService.updateById(otMacTask);
            wmsBuisUtil.genrecheckByUnnormalid(busiUnnormal.getId());
            return Result.OK(busiUnnormal);
        } else if (TASK_TYPE_JIHE.equals(busiUnnormalPage.getUnnarmalType())) {

            LambdaQueryWrapper<OtRecheckTask> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(OtRecheckTask::getTaskNo, busiUnnormalPage.getLinkNo());
            OtRecheckTask taskIm = otRecheckTaskService.getOne(qwTaskIm, false);

            String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormalPage.getUnnarmalType());

            BusiUnnormal busiUnnormal = new BusiUnnormal();
            BeanUtils.copyProperties(busiUnnormalPage, busiUnnormal);

            if (taskIm != null) {
                busiUnnormal.setMaterialCode(taskIm.getMaterialCode());
                busiUnnormal.setMaterialName(taskIm.getMaterialName());
                busiUnnormal.setSupplierCode(taskIm.getSupplierCode());
                busiUnnormal.setSupplierName(taskIm.getSupplierName());
                busiUnnormal.setStorTypeNo(taskIm.getSourceType());
            }

            busiUnnormal.setUnnarmalNo(code);
            busiUnnormal.setReportUser(login.getWorkNo());
            busiUnnormal.setReprtTime(new Date());
            busiUnnormal.setStatus(BUSI_STATUS_WCL);

            busiUnnormalService.saveMain(busiUnnormal, busiUnnormalPage.getBusiUnnaomalDealList());

            wmsBuisUtil.genrecheckByUnnormalid(busiUnnormal.getId());
            return Result.OK(busiUnnormal);
        }else if(TASK_TYPE_FANBAO.equals(busiUnnormalPage.getUnnarmalType())){
            BusiUnnormal busiUnnormal = null;
            if (UNNORMAL_TYPE_WKSJ.equals(busiUnnormalPage.getUnnarmalDesc())) {
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                qwTaskIm.eq(BusiTaskIm::getLinkNo, busiUnnormalPage.getLinkNo());
                if (StringUtils.isNotBlank(busiUnnormalPage.getLinkLineItemNo())) {
                    qwTaskIm.eq(BusiTaskIm::getLineItemNo, busiUnnormalPage.getLinkLineItemNo());
                }else{
                    qwTaskIm.eq(BusiTaskIm::getOperUser, login.getWorkNo());
                    qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_FANBAO);
                    qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
                }
                List<BusiTaskIm> taskIms = taskImService.list(qwTaskIm);
                if (taskIms == null || taskIms.isEmpty()) {
                    return Result.error("C135(01):异常登记表-添加,无可上报任务!");
                }
                for (BusiTaskIm taskIm : taskIms) {
                    String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormalPage.getUnnarmalType());
                    LambdaQueryWrapper<BusiUnnormal> qwUn = new LambdaQueryWrapper<>();
                    qwUn.eq(BusiUnnormal::getLinkNo,busiUnnormalPage.getLinkNo());
                    qwUn.eq(BusiUnnormal::getStatus,BUSI_STATUS_WCL);
                    qwUn.eq(BusiUnnormal::getUnnarmalDesc,busiUnnormalPage.getUnnarmalDesc());
                    qwUn.eq(BusiUnnormal::getLinkLineItemNo,taskIm.getLineItemNo());
                    BusiUnnormal one = busiUnnormalService.getOne(qwUn, false);
                    if (one != null) {
                        return Result.error("C135(02):异常登记表-添加,请勿重复上报异常");
                    }
                    busiUnnormal = new BusiUnnormal();
                    BeanUtils.copyProperties(busiUnnormalPage, busiUnnormal);
                    busiUnnormal.setMaterialCode(taskIm.getMaterialCode());
                    busiUnnormal.setMaterialName(taskIm.getMaterialName());
                    busiUnnormal.setTaskNum(taskIm.getTaskNum().subtract(taskIm.getCompleteNum()));
                    busiUnnormal.setSupplierCode(taskIm.getSupplierCode());
                    busiUnnormal.setSupplierName(taskIm.getSupplierName());
                    busiUnnormal.setStorTypeNo(taskIm.getSourceType());
                    ConfStorType storType = redisUtil.queryStorType(taskIm.getSourceType(), taskIm.getWarehouseCode());
                    busiUnnormal.setStorTypeName(storType.getStorTypeName());
                    busiUnnormal.setTarStorage(taskIm.getSourceStorage());

                    busiUnnormal.setUnnarmalNo(code);
                    busiUnnormal.setLinkNo(taskIm.getLinkNo());
                    busiUnnormal.setLinkLineItemNo(taskIm.getLineItemNo());
                    busiUnnormal.setReportUser(login.getWorkNo());
                    busiUnnormal.setReprtTime(new Date());
                    busiUnnormal.setStatus(BUSI_STATUS_WCL);
                    busiUnnormalService.saveMain(busiUnnormal, busiUnnormalPage.getBusiUnnaomalDealList());
                    String unnName = CommonConstant.UNNORMAL_LOGIC_ACT+busiUnnormal.getUnnarmalType()+busiUnnormal.getUnnarmalDesc();
                    String taskTypeCheck = sysDictService.queryDictTextByKey(CommonConstant.DICT_UNNORMAL_TYPE, unnName);
                    if(CommonConstant.UNNORMAL_LOGIC_ACT.equals(taskTypeCheck)){
                        taskIm.setTaskStatus(CommonConstant.TASK_STATUS_DCL);
                        actBusinessService.startAct(CommonConstant.ACT_LC_KEY_YCRW, CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormal.getId(), 0, null);
                    }
                    taskIm.setIsUnnormal(1);
                    taskImService.updateById(taskIm);
                    wmsBuisUtil.genrecheckByUnnormalid(busiUnnormal.getId());
                }
            }else{
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                qwTaskIm.eq(BusiTaskIm::getLinkNo, busiUnnormalPage.getLinkNo());
                if (StringUtils.isNotBlank(busiUnnormalPage.getLinkLineItemNo())) {
                    qwTaskIm.eq(BusiTaskIm::getLineItemNo, busiUnnormalPage.getLinkLineItemNo());
                }else{
                    if (CommonConstant.UNNARMAL_TYPE_KXDQ.equals(busiUnnormalPage.getUnnarmalDesc())
                            || CommonConstant.UNNORMAL_NAME.equals(busiUnnormalPage.getUnnarmalDesc())
                            || CommonConstant.UNNARMAL_TYPE_LF.equals(busiUnnormalPage.getUnnarmalDesc())) {
                        return Result.error("C135(03):异常登记表-添加,请进入翻包任务页面上报异常");
                    }
                }
                BusiTaskIm taskIm = taskImService.getOne(qwTaskIm, false);

                String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormalPage.getUnnarmalType());

                LambdaQueryWrapper<BusiUnnormal> qwUn = new LambdaQueryWrapper<>();
                qwUn.eq(BusiUnnormal::getLinkNo,busiUnnormalPage.getLinkNo());
                qwUn.eq(BusiUnnormal::getStatus,BUSI_STATUS_WCL);
                qwUn.eq(BusiUnnormal::getUnnarmalDesc,busiUnnormalPage.getUnnarmalDesc());
                if (StringUtils.isNotBlank(busiUnnormalPage.getLinkLineItemNo())) {
                    qwUn.eq(BusiUnnormal::getLinkLineItemNo,busiUnnormalPage.getLinkLineItemNo());
                }
                BusiUnnormal one = busiUnnormalService.getOne(qwUn, false);
                if (one != null) {
                    return Result.error("C135(04):异常登记表-添加,请勿重复上报异常");
                }

                busiUnnormal = new BusiUnnormal();
                BeanUtils.copyProperties(busiUnnormalPage, busiUnnormal);
                if (StringUtils.isNotBlank(busiUnnormalPage.getLinkLineItemNo())) {
                    busiUnnormal.setMaterialCode(taskIm.getMaterialCode());
                    busiUnnormal.setMaterialName(taskIm.getMaterialName());
                    busiUnnormal.setTaskNum(taskIm.getTaskNum().subtract(taskIm.getCompleteNum()));
                }
                busiUnnormal.setSupplierCode(taskIm.getSupplierCode());
                busiUnnormal.setSupplierName(taskIm.getSupplierName());
                busiUnnormal.setStorTypeNo(taskIm.getSourceType());
                ConfStorType storType = redisUtil.queryStorType(taskIm.getSourceType(), taskIm.getWarehouseCode());
                busiUnnormal.setStorTypeName(storType.getStorTypeName());
                busiUnnormal.setTarStorage(taskIm.getSourceStorage());

                busiUnnormal.setUnnarmalNo(code);
                busiUnnormal.setReportUser(login.getWorkNo());
                busiUnnormal.setReprtTime(new Date());
                busiUnnormal.setStatus(BUSI_STATUS_WCL);

                busiUnnormalService.saveMain(busiUnnormal, busiUnnormalPage.getBusiUnnaomalDealList());

                String unnName = CommonConstant.UNNORMAL_LOGIC_ACT+busiUnnormal.getUnnarmalType()+busiUnnormal.getUnnarmalDesc();

                String taskTypeCheck = sysDictService.queryDictTextByKey(CommonConstant.DICT_UNNORMAL_TYPE, unnName);

                if(CommonConstant.UNNORMAL_LOGIC_ACT.equals(taskTypeCheck)){
                    if (StringUtils.isNotBlank(busiUnnormalPage.getLinkLineItemNo())) {
                        taskIm.setTaskStatus(CommonConstant.TASK_STATUS_DCL);
                        actBusinessService.startAct(CommonConstant.ACT_LC_KEY_YCRW, CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormal.getId(), 0, null);
                    }
                }

                if (CommonConstant.UNNORMAL_NAME_SBGZ.equals(busiUnnormal.getUnnarmalDesc())) {
                    // 异常上报为设备故障时生成设备维修任务
                    otMacTaskService.generateMacTask(busiUnnormal);
                }
                taskIm.setIsUnnormal(1);
                taskImService.updateById(taskIm);
                wmsBuisUtil.genrecheckByUnnormalid(busiUnnormal.getId());
            }
            return Result.OK(busiUnnormal);
        } else {
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getLinkNo, busiUnnormalPage.getLinkNo());
            if (StringUtils.isNotBlank(busiUnnormalPage.getLinkLineItemNo())) {
                qwTaskIm.eq(BusiTaskIm::getLineItemNo, busiUnnormalPage.getLinkLineItemNo());
            }else{
                if (TASK_TYPE_FANBAO.equals(busiUnnormalPage.getUnnarmalType())) {
                    if (CommonConstant.UNNARMAL_TYPE_KXDQ.equals(busiUnnormalPage.getUnnarmalDesc())
                    || CommonConstant.UNNORMAL_NAME.equals(busiUnnormalPage.getUnnarmalDesc())
                    || CommonConstant.UNNARMAL_TYPE_LF.equals(busiUnnormalPage.getUnnarmalDesc())) {
                        return Result.error("C135(05):异常登记表-添加,请进入翻包任务页面上报异常");
                    }
                }
            }
            BusiTaskIm taskIm = taskImService.getOne(qwTaskIm, false);

            String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormalPage.getUnnarmalType());

            LambdaQueryWrapper<BusiUnnormal> qwUn = new LambdaQueryWrapper<>();
            qwUn.eq(BusiUnnormal::getLinkNo,busiUnnormalPage.getLinkNo());
            qwUn.eq(BusiUnnormal::getStatus,BUSI_STATUS_WCL);
            qwUn.eq(BusiUnnormal::getUnnarmalDesc,busiUnnormalPage.getUnnarmalDesc());
            if (StringUtils.isNotBlank(busiUnnormalPage.getLinkLineItemNo())) {
                qwUn.eq(BusiUnnormal::getLinkLineItemNo,busiUnnormalPage.getLinkLineItemNo());
            }
            BusiUnnormal one = busiUnnormalService.getOne(qwUn, false);
            if (one != null) {
                return Result.error("C135(06):异常登记表-添加,请勿重复上报异常");
            }

            BusiUnnormal busiUnnormal = new BusiUnnormal();
            BeanUtils.copyProperties(busiUnnormalPage, busiUnnormal);
            if (StringUtils.isNotBlank(busiUnnormalPage.getLinkLineItemNo())) {
                busiUnnormal.setMaterialCode(taskIm.getMaterialCode());
                busiUnnormal.setMaterialName(taskIm.getMaterialName());
                busiUnnormal.setTaskNum(taskIm.getTaskNum().subtract(taskIm.getCompleteNum()));
            }
            busiUnnormal.setSupplierCode(taskIm.getSupplierCode());
            busiUnnormal.setSupplierName(taskIm.getSupplierName());
            busiUnnormal.setStorTypeNo(taskIm.getSourceType());
            ConfStorType storType = redisUtil.queryStorType(taskIm.getSourceType(), taskIm.getWarehouseCode());
            busiUnnormal.setStorTypeName(storType.getStorTypeName());
            busiUnnormal.setTarStorage(taskIm.getSourceStorage());

            busiUnnormal.setUnnarmalNo(code);
            busiUnnormal.setReportUser(login.getWorkNo());
            busiUnnormal.setReprtTime(new Date());
            busiUnnormal.setStatus(BUSI_STATUS_WCL);

            busiUnnormalService.saveMain(busiUnnormal, busiUnnormalPage.getBusiUnnaomalDealList());

            String unnName = CommonConstant.UNNORMAL_LOGIC_ACT+busiUnnormal.getUnnarmalType()+busiUnnormal.getUnnarmalDesc();

            String taskTypeCheck = sysDictService.queryDictTextByKey(CommonConstant.DICT_UNNORMAL_TYPE, unnName);

            if(CommonConstant.UNNORMAL_LOGIC_ACT.equals(taskTypeCheck)){
                if (StringUtils.isNotBlank(busiUnnormalPage.getLinkLineItemNo())) {
                    taskIm.setTaskStatus(CommonConstant.TASK_STATUS_DCL);
                    actBusinessService.startAct(CommonConstant.ACT_LC_KEY_YCRW, CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormal.getId(), 0, null);
                }
            }

            if (CommonConstant.UNNORMAL_NAME_SBGZ.equals(busiUnnormal.getUnnarmalDesc())) {
                // 异常上报为设备故障时生成设备维修任务
                otMacTaskService.generateMacTask(busiUnnormal);
            }
            taskIm.setIsUnnormal(1);
            taskImService.updateById(taskIm);
            wmsBuisUtil.genrecheckByUnnormalid(busiUnnormal.getId());
            return Result.OK(busiUnnormal);
        }

    }

    /**
     * 添加
     *
     * @param busiUnnormalPage
     * @return
     */
    @AutoLog(value = "异常登记表-添加")
    @ApiOperation(value = "异常登记表-添加", notes = "异常登记表-添加")
    @PostMapping(value = "/addall")
    public Result<?> addall(@RequestBody BusiUnnormalPage busiUnnormalPage) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String unnarmalType = "";
        String attr1 = busiUnnormalPage.getAttr1();//数据字典获取类型
        String attr2 = busiUnnormalPage.getAttr2();//获取JSON内容
        JSONObject jsonObject =  null;
        try{
            jsonObject =  JSON.parseObject(attr2);
        }catch (Exception e){
            e.printStackTrace();
        }
        //根据数据字典获取类型
        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        // 构造查询条件
        query.eq(true, SysDict::getDescription, attr1);
        List<SysDict> list = sysDictService.list(query);
        BusiUnnormal busiUnnormal = new BusiUnnormal();
        if(!CollectionUtils.isEmpty(list)) {
            SysDict sysDict = list.get(0);
            unnarmalType  = sysDict.getDictName();
            String dictCode = sysDict.getDictCode();
            List<DictModel> ls = sysDictService.getDictItems(dictCode);
            for (DictModel l : ls) {
                // 字典文本 获取实体的值
                String jsonkey = l.getValue();
                //反射的方法
                String entity = l.getTitle();
                String jsonvalue =  jsonObject.getString(jsonkey);
                try{

                }catch (Exception e){
                    e.printStackTrace();
                }
                WmsUtil.setEntityValue("busiUnnormal",busiUnnormal,entity,jsonvalue);


            }
        }
       //根据类型获取字典列表
        busiUnnormalPage.setUnnarmalType(unnarmalType);
        busiUnnormalPage.setLinkNo(busiUnnormal.getLinkNo());
        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormalPage.getUnnarmalType());
        BeanUtils.copyProperties(busiUnnormalPage, busiUnnormal);
        busiUnnormal.setUnnarmalNo(code);
        busiUnnormal.setReportUser(login.getWorkNo());
        busiUnnormal.setReprtTime(new Date());
        busiUnnormal.setStatus(BUSI_STATUS_WCL);
        busiUnnormalService.saveMain(busiUnnormal, busiUnnormalPage.getBusiUnnaomalDealList());

        try {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                // TODO
                //查询项目区分字典
                if(wmsCheckUtil.getZdjy()){
                    bdtPushInterface.acceptOrderExcetion(busiUnnormal);
                }
            }
        });
        }catch (Exception e){
            e.printStackTrace();
        }
        return Result.OK(busiUnnormal);
}

    /**
     * 编辑
     *
     * @param busiUnnormalPage
     * @return
     */
    @AutoLog(value = "异常登记表-编辑")
    @ApiOperation(value = "异常登记表-编辑", notes = "异常登记表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody BusiUnnormalPage busiUnnormalPage) {
        BusiUnnormal busiUnnormal = new BusiUnnormal();
        BeanUtils.copyProperties(busiUnnormalPage, busiUnnormal);
        BusiUnnormal busiUnnormalEntity = busiUnnormalService.getById(busiUnnormal.getId());
        if (busiUnnormalEntity == null) {
            return Result.error("C135(07):异常登记表-编辑,[id:%s]未找到对应数据",busiUnnormal.getId());
        }
        busiUnnormalService.updateMain(busiUnnormal, busiUnnormalPage.getBusiUnnaomalDealList());
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "异常登记表-通过id删除")
    @ApiOperation(value = "异常登记表-通过id删除", notes = "异常登记表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        busiUnnormalService.delMain(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "异常登记表-批量删除")
    @ApiOperation(value = "异常登记表-批量删除", notes = "异常登记表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.busiUnnormalService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "异常登记表-通过id查询")
    @ApiOperation(value = "异常登记表-通过id查询", notes = "异常登记表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        BusiUnnormal busiUnnormal = busiUnnormalService.getById(id);
        if (busiUnnormal == null) {
            return Result.error("C135(08):异常登记表-通过id查询,[id:%s]未找到对应数据",id);
        }
        return Result.OK(busiUnnormal);

    }


    /**
     * 通过linkNo查询
     *
     * @param linkNo
     * @return
     */
    @AutoLog(value = "base_unnormal-通过id查询")
    @ApiOperation(value = "base_unnormal-通过id查询", notes = "base_unnormal-通过id查询")
    @GetMapping(value = "/queryByLinkNoLineItemNo")
    public Result<?> queryByLinkNoLineItemNo(@RequestParam(name = "linkNo", required = true) String linkNo,
                                             @RequestParam(name = "lineItemNo", required = true) String lineItemNo) {
        LambdaQueryWrapper<BusiUnnormal> qwUnn = new LambdaQueryWrapper<>();
        qwUnn.eq(BusiUnnormal::getLinkNo, linkNo);
        if (StringUtils.isNotBlank(lineItemNo)) {
            qwUnn.eq(BusiUnnormal::getLinkLineItemNo, lineItemNo);
        }
        BusiUnnormal baseUnnormal = busiUnnormalService.getOne(qwUnn, false);
        if (baseUnnormal == null) {
            return Result.error("C135(09):base_unnormal-通过id查询,[linkNo:%s]未找到对应数据",linkNo);
        }
        return Result.OK(baseUnnormal);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "异常处理表-通过主表ID查询")
    @ApiOperation(value = "异常处理表-通过主表ID查询", notes = "异常处理表-通过主表ID查询")
    @GetMapping(value = "/queryBusiUnnaomalDealByMainId")
    public Result<?> queryBusiUnnaomalDealListByMainId(@RequestParam(name = "id", required = true) String id) {
        List<BusiUnnaomalDeal> busiUnnaomalDealList = busiUnnaomalDealService.selectByMainId(id);
        IPage<BusiUnnaomalDeal> page = new Page<>();
        page.setRecords(busiUnnaomalDealList);
        page.setTotal(busiUnnaomalDealList.size());
        return Result.OK(page);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param busiUnnormal
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiUnnormal busiUnnormal) {
        // Step.1 组装查询条件查询数据
        QueryWrapper<BusiUnnormal> queryWrapper = QueryGenerator.initQueryWrapper(busiUnnormal, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        //Step.2 获取导出数据
        List<BusiUnnormal> queryList = busiUnnormalService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<BusiUnnormal> busiUnnormalList = new ArrayList<BusiUnnormal>();
        if (oConvertUtils.isEmpty(selections)) {
            busiUnnormalList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            busiUnnormalList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        }

        // Step.3 组装pageList
        List<BusiUnnormalPage> pageList = new ArrayList<BusiUnnormalPage>();
        for (BusiUnnormal main : busiUnnormalList) {
            BusiUnnormalPage vo = new BusiUnnormalPage();
            BeanUtils.copyProperties(main, vo);
            List<BusiUnnaomalDeal> busiUnnaomalDealList = busiUnnaomalDealService.selectByMainId(main.getId());
            vo.setBusiUnnaomalDealList(busiUnnaomalDealList);
            pageList.add(vo);
        }

        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "异常登记表列表");
        mv.addObject(NormalExcelConstants.CLASS, BusiUnnormalPage.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("异常登记表数据", "导出人:" + sysUser.getRealname(), "异常登记表"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            MultipartFile file = entity.getValue();// 获取上传文件对象
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            try {
                List<BusiUnnormalPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiUnnormalPage.class, params);
                for (BusiUnnormalPage page : list) {
                    BusiUnnormal po = new BusiUnnormal();
                    BeanUtils.copyProperties(page, po);
                    busiUnnormalService.saveMain(po, page.getBusiUnnaomalDealList());
                }
                return Result.OK("文件导入成功！数据行数:" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C135(10):文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C135(11):文件导入失败！");
    }

}
