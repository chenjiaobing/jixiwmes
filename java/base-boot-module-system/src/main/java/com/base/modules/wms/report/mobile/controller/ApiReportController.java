package com.base.modules.wms.report.mobile.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseGoodsTransportStorService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.ot.entity.OtLyTask;
import com.base.modules.wms.ot.service.IOtLyTaskService;
import com.base.modules.wms.report.mobile.ReportConstant;
import com.base.modules.wms.report.mobile.entity.reportDetail;
import com.base.modules.wms.report.mobile.entity.reportDetail2;
import com.base.modules.wms.report.mobile.entity.reportVO;
import com.base.modules.wms.report.mobile.util.ReportUtil;
import com.base.modules.wms.util.WmsCheckUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 报表接口
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "报表管理")
@RestController
@RequestMapping("/base/report")
@Slf4j
public class ApiReportController {
    @Autowired
    private IBaseBinService baseBinService;
    @Autowired
    private IOtLyTaskService otLyTaskService;
    @Autowired
    private IBusiStockService busiStockService;
    @Autowired
    private IBaseGoodsService baseGoodsService;
    @Autowired
    private IBusiUnnormalService busiUnnormalService;
    @Autowired
    private IBaseGoodsTransportStorService baseGoodsTransportStorService;
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;
    @Autowired
    private  ReportUtil  reportUtil;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    /**
     * 设备调用，扫描通知
     *
     * @return
     */
    @AutoLog(value = "数据查询")
    @ApiOperation(value = "数据查询", notes = "数据查询")
    @GetMapping(value = "/query")
    public Result<?> getReportData(@RequestParam("reportType") String reportType,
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
                                   @RequestParam(name="pageNo", required = false, defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", required = false, defaultValue="20") Integer pageSize,

                                   HttpServletRequest req) {
        log.info("查询数据；reportType：{},query01:{},query02:{},query03:{},query04:{},query05:{},query06:{},query07:{},query08:{},query09:{},query10:{}",
                reportType, query01, query02, query03, query04, query05, query06, query07, query08, query09, query10
        );

        List<reportVO> listreturn = new ArrayList<>();
        listreturn = getData(reportType,
                query01, query02, query03, query04, query05,
                query06, query07, query08, query09, query10,
                pageNo,pageSize);
        return Result.OK(listreturn);
    }

    protected List<reportVO> getData(String reportType,
                                     String query01,
                                     String query02,
                                     String query03,
                                     String query04,
                                     String query05,
                                     String query06,
                                     String query07,
                                     String query08,
                                     String query09,
                                     String query10,
                                     Integer pageNo,
                                     Integer pageSize
    ) {
        List<reportVO> listreturn = new ArrayList<>();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String username = sysUser.getUsername();
        //领用记录
        if (ReportConstant.REPORT_TYPE_LY.equals(reportType)) {
            listreturn = getLYData(username, query01, query02, query03, query04, query05, query06, query07, query08, query09, query10,pageNo,pageSize);
        }
        //库存查询
        if (ReportConstant.REPORT_TYPE_KCCX.equals(reportType)) {
            listreturn = getKCCXData(username, query01, query02, query03, query04, query05, query06, query07, query08, query09, query10,pageNo,pageSize);
        }
        //物料查询
        if (ReportConstant.REPORT_TYPE_WLCX.equals(reportType)) {
            listreturn = getWLCXData(username, query01, query02, query03, query04, query05, query06, query07, query08, query09, query10,pageNo,pageSize);
        }
        //我的日绩效
        if (ReportConstant.REPORT_TYPE_WDRJX.equals(reportType)) {
            listreturn = getJXData("R", username, query01, query02, query03, query04, query05, query06, query07, query08, query09, query10,pageNo,pageSize);
        }
        //我的周绩效
        if (ReportConstant.REPORT_TYPE_WDZJX.equals(reportType)) {
            listreturn = getJXData("Z", username, query01, query02, query03, query04, query05, query06, query07, query08, query09, query10,pageNo,pageSize);
        }
        //我的月绩效
        if (ReportConstant.REPORT_TYPE_WDYJX.equals(reportType)) {
            listreturn = getJXData("M", username, query01, query02, query03, query04, query05, query06, query07, query08, query09, query10,pageNo,pageSize);
        }
        //我的已完成任务
        if (ReportConstant.REPORT_TYPE_WDYWCRW.equals(reportType)) {
            listreturn = getTaskData(TASK_STATUS_YWC,username, query01, query02, query03, query04, query05, query06, query07, query08, query09, query10,pageNo,pageSize);
        }
        //我的未完成任务
        if (ReportConstant.REPORT_TYPE_WDWWCRW.equals(reportType)) {
            listreturn = getTaskData(CommonConstant.TASK_STATUS_WWC,username, query01, query02, query03, query04, query05, query06, query07, query08, query09, query10,pageNo,pageSize);
        }
        return listreturn;
    }

    protected List<reportVO> getJXData() {
        List<reportVO> listreturn = new ArrayList<>();
        return listreturn;
    }

    protected List<reportVO> getLYData(
            String username,
            String query01,
            String query02,
            String query03,
            String query04,
            String query05,
            String query06,
            String query07,
            String query08,
            String query09,
            String query10,Integer pageNo,
            Integer pageSize) {
        List<reportVO> listreturn = new ArrayList<>();
        QueryWrapper<OtLyTask> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("create_By", username);
        if (StringUtils.isNotBlank(query01)){
            queryWrapper.like("task_no", query01);
        }
        queryWrapper.orderByDesc("create_time");
        Page<OtLyTask> page = new Page<>(pageNo, pageSize);

        List<OtLyTask> list = otLyTaskService.page(page,queryWrapper ).getRecords();
        for (OtLyTask otLyTask : list) {
            reportVO reportVO = new reportVO();
            reportVO.setData01Show(otLyTask.getTaskNo());
            reportVO.setData02Show(otLyTask.getMaterialCode());
            reportVO.setData03Show(otLyTask.getMaterialName());
            reportVO.setData04Show(otLyTask.getNgNum() != null ? otLyTask.getNgNum().toString() : "0"+"/"+otLyTask.getUnit());
            reportVO.setData01Expand(otLyTask.getImBatchNo());
            reportVO.setData02Expand(otLyTask.getCreateBy());
            reportVO.setData03Expand(DateUtils.date2Str(otLyTask.getCreateTime(), DateUtils.datetimeFormat.get()));
            reportVO.setData04Expand(otLyTask.getNgNo() + "-" + otLyTask.getNgDesc());
            reportVO.setData05Expand(otLyTask.getScrapStatus());
            reportVO.setData06Expand(otLyTask.getRelDepNo() + "-" + otLyTask.getRelDepName());
            reportVO.setData07Expand(otLyTask.getOperDesc());
            reportVO.setData08Expand(otLyTask.getNgOperDesc());

            listreturn.add(reportVO);
        }
        return listreturn;
    }

    protected List<reportVO> getKCCXData(
            String username,
            String query01,
            String query02,
            String query03,
            String query04,
            String query05,
            String query06,
            String query07,
            String query08,
            String query09,
            String query10,Integer pageNo,
            Integer pageSize) {
        List<reportVO> listreturn = new ArrayList<>();
        String binno = "";

        QueryWrapper<BusiStockWv> queryWrapper = new QueryWrapper<>();

        if(StringUtil.isEmpty(query01)&&StringUtil.isEmpty(query02)){
             throw new JeecgBootException("请扫描储位或箱码,或输入物料号或物料描述");
        }

        if(StringUtil.isNotEmpty(query01)){
            BaseBin baseBin  = binService.getByBinNoOrRfid( query01);
            if (baseBin != null) {
                binno = baseBin.getBinNo();
                queryWrapper.eq("storage_Code", binno);
            }else{
                queryWrapper.eq("stack_no", query01);
            }
        }
        if (StringUtils.isNotEmpty(query02)){
            queryWrapper.and(q -> {
                q.eq("material_code", query02)
                        .or()
                        .eq("material_name",query02).or()
                        .eq("stack_no",query02);
            });
        }
        queryWrapper.gt("stock_num","0");
        queryWrapper.in("storage_type","lp","zy");
        //Oracle : <> ''
        if(!CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
            queryWrapper.ne("storage_code","");
        }
        queryWrapper.isNotNull("storage_code");
        Page<BusiStockWv> page = new Page<>(pageNo, pageSize);
        List<BusiStockWv> list = stockWvService.page(page,queryWrapper).getRecords();

        Map<String, List<BusiUnnormal>> unnMap = new HashMap<>();
        if (!wmsCheckUtil.getProdLw()) {
            List<String> materialCodes = list.stream().map(BusiStockWv::getMaterialCode).collect(Collectors.toList());
            if (materialCodes.size() > 0) {
                QueryWrapper<BusiUnnormal> queryWrapperun = new QueryWrapper<>();
                queryWrapperun.in("material_code", materialCodes);
                queryWrapperun.ne("unnarmal_type", "fugai");
                queryWrapperun.ne("unnarmal_desc", "fugai");
                List<BusiUnnormal> listnm = busiUnnormalService.list(queryWrapperun);
                unnMap = listnm.stream().collect(Collectors.groupingBy(BusiUnnormal::getMaterialCode, Collectors.toList()));
            }
        }

        if(CollectionUtils.isEmpty(list)) {
            if (wmsCheckUtil.getProdLw()) {
                if (StringUtil.isEmpty(binno)) {
                    LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                    qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
                    qwTaskIm.eq(BusiTaskIm::getStackNo, query01);
                    qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
                    List<BusiTaskIm> list1 = busiTaskImService.list(qwTaskIm);
                    if (!CollectionUtils.isEmpty(list1)) {
                        throw new JeecgBootException(query01 + "该箱码未上架");
                    }
                    LambdaQueryWrapper<BusiTaskImHis> qwTaskImhis = new LambdaQueryWrapper<>();
                    qwTaskImhis.eq(BusiTaskImHis::getTaskType, TASK_TYPE_FALIAO);
                    qwTaskImhis.eq(BusiTaskImHis::getStackNo, query01);
                    qwTaskImhis.eq(BusiTaskImHis::getTaskStatus, TASK_STATUS_YWC);
                    List<BusiTaskImHis> list2 = busiTaskImHisService.list(qwTaskImhis);
                    if (!CollectionUtils.isEmpty(list2)) {
                        throw new JeecgBootException(query01 + "该箱码已下架");
                    }
                }
            }
        }
        for (BusiStockWv busiStock : list) {
            reportVO reportVO = new reportVO();
            reportVO.setData01Show(busiStock.getMaterialName());
            reportVO.setData02Show(busiStock.getImBatchNo());
            reportVO.setData03Show(busiStock.getSupplierName());
            reportVO.setData04Show(busiStock.getStackNo());
            reportVO.setData05Show(busiStock.getStorageCode());
            reportVO.setData06Show(busiStock.getUnit());
            reportVO.setData07Show(busiStock.getMaterialCode());
            reportVO.setData08Show(busiStock.getStockNum().toString());
            reportVO.setData09Show(sysDictService.getTextByCode("stack_type",busiStock.getStorageType()));
            List<reportDetail> detail01 = new ArrayList<>();
            reportDetail reportDetail = new reportDetail();
            List<BusiUnnormal> busiUnnormals = unnMap.get(busiStock.getMaterialCode());
            if (busiUnnormals != null && busiUnnormals.size() > 0) {
                for (BusiUnnormal busiUnnormal : busiUnnormals) {
                    // TODO: 2022/4/10
                    reportDetail.setData02Show(busiUnnormal.getTaskNum() != null ? busiUnnormal.getTaskNum().toString() : "0");//异常数量
                    reportDetail.setData03Show(busiUnnormal.getLinkNo());//单号
                    String text = sysDictService.getTextByCode(CommonConstant.DICT_ORDER_TYPE_ALL,busiUnnormal.getLinkType());
                    reportDetail.setData04Show(text);//类型
                    reportDetail.setData01Expand(busiUnnormal.getCreateBy());//操作人
                    reportDetail.setData02Expand(DateUtils.date2Str(busiUnnormal.getCreateTime(), DateUtils.datetimeFormat.get()));//操作时间
                    reportDetail.setData03Expand("是");// 是否异常
                    reportDetail.setData04Expand(busiUnnormal.getFileId());//异常附件
                    detail01.add(reportDetail);
                }
            }

            reportVO.setDetail01(detail01);
            listreturn.add(reportVO);
        }
        return listreturn;
    }

    protected List<reportVO> getWLCXData(
            String username,
            String query01,
            String query02,
            String query03,
            String query04,
            String query05,
            String query06,
            String query07,
            String query08,
            String query09,
            String query10,Integer pageNo,
            Integer pageSize) {
        List<reportVO> listreturn = new ArrayList<>();
        //查找物料
        BaseGoods one = wmsGoodsUtil.getGoods(query01);
        if(one==null){
            return listreturn;
        }
        reportVO reportVO = new reportVO();
        reportVO.setData01Show(one.getMaterialCode());//物料编码
        reportVO.setData02Show(one.getMaterialName());//物料名称
        String stocksum="0";
        stocksum = reportUtil.getstocksumbytype("",CommonConstant.STOCK_API_STATUS_ZY,one.getMaterialCode());
        reportVO.setData03Show(stocksum);//正在使用
        stocksum = reportUtil.getstocksumbytype("",CommonConstant.STOCK_API_STATUS_WL,one.getMaterialCode());
        reportVO.setData04Show(stocksum);//未来计划需求   越库数量
        stocksum = reportUtil.getstocksumbytype("",CommonConstant.STOCK_API_STATUS_ZK,one.getMaterialCode());
        reportVO.setData05Show(stocksum);//在库库存  良品库存
        stocksum = reportUtil.getstocksumbytype("",CommonConstant.STOCK_API_STATUS_ZT,one.getMaterialCode());
        reportVO.setData06Show(stocksum);//在途库存   在途库存
        //计算异常需求
        QueryWrapper<BusiUnnormal> queryWrapperun = new QueryWrapper<>();
        queryWrapperun.eq("material_code", query01);
        List<BusiUnnormal> list = busiUnnormalService.list(queryWrapperun);
        HashMap<String, String> mapuntype = new HashMap<>();
        for (BusiUnnormal busiUnnormal : list) {
            mapuntype.put(busiUnnormal.getUnnarmalType(), busiUnnormal.getUnnarmalDesc());
        }
        List<reportDetail> detail01 = new ArrayList<>();
        List<reportDetail> detail02 = new ArrayList<>();
        for (Map.Entry<String, String> stringStringEntry : mapuntype.entrySet()) {
            String key = stringStringEntry.getKey();
            String value = stringStringEntry.getValue();
            reportDetail reportDetail = new reportDetail();
            int listcount = 0;
            List<reportDetail2> detail0102 = new ArrayList<>();
            for (BusiUnnormal oneentity : list) {
                if (key.equals(oneentity.getUnnarmalType())) {
                    reportDetail2 reportDetail2 = new reportDetail2();
                    reportDetail2.setData01Show(oneentity.getLinkNo());//单号
                    reportDetail2.setData02Show(oneentity.getUnnarmalDesc());//类型
                    reportDetail2.setData03Show(oneentity.getCreateBy());//操作人
                    reportDetail2.setData04Show(DateUtils.date2Str(oneentity.getCreateTime(), DateUtils.datetimeFormat.get()));//操作时间
                    reportDetail2.setData05Show("是");//是否异常
                    reportDetail2.setData06Show(oneentity.getFileId());//附件
                    listcount++;
                    detail0102.add(reportDetail2);
                }
            }
            reportDetail.setData01Show(value);
            reportDetail.setData02Show(Integer.toString(listcount));
            reportDetail.setDetail01(detail0102);
            detail01.add(reportDetail);
        }
        reportVO.setDetail01(detail01);
        //获取操作
        QueryWrapper<BaseGoodsTransportStor> queryWrappergdt = new QueryWrapper<>();
        queryWrappergdt.eq("material_code", query01);
        List<BaseGoodsTransportStor> list1 = baseGoodsTransportStorService.list(queryWrappergdt);
        Map<String, List<BaseGoodsTransportStor>> listMap = list1.stream().collect(Collectors.groupingBy(BaseGoodsTransportStor::getStorTypeNo, Collectors.toList()));
        for (String storTypeNo : listMap.keySet()) {
            BaseGoodsTransportStor baseGoodsTransportStor = listMap.get(storTypeNo).get(0);
            reportDetail reportDetail = new reportDetail();

            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getMaterialCode,query01);
            qwStockWv.eq(BusiStockWv::getStorTypeNo,storTypeNo);
            List<BusiStockWv> stockWvs = stockWvService.list(qwStockWv);
            int listcount = 0;
            List<reportDetail2> detail0102 = new ArrayList<>();
            for (BusiStockWv stockWv : stockWvs) {
                reportDetail2 reportDetail2 = new reportDetail2();
                reportDetail2.setData01Show(stockWv.getStackNo());//托盘号

                reportDetail2.setData02Show(sysDictService.getTextByCode("stack_type",stockWv.getStorageType()));//库存类型
                reportDetail2.setData03Show(stockWv.getStockNum().intValue()+"");//数量
                reportDetail2.setData04Show(stockWv.getStorageCode());//仓位
                listcount++;
                detail0102.add(reportDetail2);
            }

            reportDetail.setData01Show(baseGoodsTransportStor.getStorTypeName());
            reportDetail.setData02Show(Integer.toString(listcount));
            reportDetail.setDetail01(detail0102);
            detail02.add(reportDetail);
        }
        reportVO.setDetail02(detail02);
        listreturn.add(reportVO);
        return listreturn;
    }


    protected List<reportVO> getJXData(
            String jxtype,
            String username,
            String query01,
            String query02,
            String query03,
            String query04,
            String query05,
            String query06,
            String query07,
            String query08,
            String query09,
            String query10,Integer pageNo,
            Integer pageSize) {
        List<reportVO> listreturn = new ArrayList<>();
        //查找库位
        reportVO reportVO = new reportVO();


        String datebeginstr = null;
        String dateendstr = null;
        Date datebegin = null;
        Date dateend = null;

        if ("R".equals(jxtype)) {
            try{
                datebeginstr = DateUtils.date2Str(DateUtils.date_sdf.get() );
                datebegin = getTime().parse(datebeginstr+ " 00:00:00");
            }catch (Exception e){
            }
            try{
                dateendstr = DateUtils.date2Str(DateUtils.date_sdf.get() );
                dateend = getTime().parse(dateendstr+ " 23:59:59");
            }catch (Exception e){
            }
        }
        if ("Z".equals(jxtype)) {
            try{//周开始时间
                datebeginstr = getfirstweekday();
                datebegin = getTime().parse(datebeginstr+ " 00:00:00");
            }catch (Exception e){
            }
            try{
                dateendstr = getlastweekday();

                dateend = getTime().parse(dateendstr+ " 23:59:59");
            }catch (Exception e){
            }
        }
        if ("M".equals(jxtype)) {
            try{//月开始时间
                datebeginstr = getfirstmonthday();
                datebegin = getTime().parse(datebeginstr+ " 00:00:00");
            }catch (Exception e){
            }
            try{
                dateendstr = getlastmonthday();
                dateend = getTime().parse(DateUtils.date2Str(DateUtils.date_sdf.get() )+ " 23:59:59");
            }catch (Exception e){
            }
        }
        reportVO.setData01Show(datebeginstr);
        reportVO.setData02Show(dateendstr);
        QueryWrapper<BusiTaskIm> queryWrappetask = new QueryWrapper<>();
        queryWrappetask.eq("oper_User", username);
        queryWrappetask.ge("req_Time",datebegin);
        queryWrappetask.le("req_Time",dateend);
        queryWrappetask.ne("task_Status", TASK_STATUS_YWC);
        Page<BusiTaskIm> page = new Page<>(pageNo, pageSize);

        List<BusiTaskIm> listtask = busiTaskImService.page(page,queryWrappetask).getRecords();
        BigDecimal tasksum = new BigDecimal("0");
        for (BusiTaskIm busiTaskIm : listtask) {
            tasksum = tasksum.add(busiTaskIm.getTaskNum());
        }
        reportVO.setData03Show(Integer.toString(tasksum.intValue()));
        QueryWrapper<BusiTaskImHis> queryWrappetaskhis = new QueryWrapper<>();
        queryWrappetaskhis.eq("create_by", username);
        queryWrappetaskhis.ge("create_Time",datebegin);
        queryWrappetaskhis.le("create_Time",dateend);
        List<BusiTaskImHis> listtaskhis = busiTaskImHisService.list(queryWrappetaskhis);
        BigDecimal tasksumhis = new BigDecimal("0");
        for (BusiTaskImHis busiTaskImhis : listtaskhis) {
            BigDecimal taskNum = busiTaskImhis.getTaskNum() != null ? busiTaskImhis.getTaskNum() : BigDecimal.ZERO;
            tasksumhis = tasksumhis.add(taskNum);
        }
        reportVO.setData04Show(Integer.toString(tasksumhis.intValue()));
        reportVO.setData05Show("待计算");
        listreturn.add(reportVO);
        return listreturn;
    }
    protected List<reportVO> getTaskData(
            String tasktype,
            String username,
            String query01,
            String query02,
            String query03,
            String query04,
            String query05,
            String query06,
            String query07,
            String query08,
            String query09,
            String query10,Integer pageNo,
            Integer pageSize) {
        List<reportVO> listreturn = new ArrayList<>();
        String datebeginstr = null;
        String dateendstr = null;
        Date datebegin = null;
        Date dateend = null;
            try{
                datebeginstr = DateUtils.date2Str(DateUtils.date_sdf.get() );
                datebegin = getTime().parse(datebeginstr+ " 00:00:00");
            }catch (Exception e){
            }
            try{
                dateendstr = DateUtils.date2Str(DateUtils.date_sdf.get() );
                dateend = getTime().parse(dateendstr+ " 23:59:59");
            }catch (Exception e){
            }

        if(TASK_STATUS_YWC.equals(TASK_STATUS_YWC)){
            QueryWrapper<BusiTaskImHis> queryWrappetaskhis = new QueryWrapper<>();
            queryWrappetaskhis.eq("create_by", username);
            queryWrappetaskhis.ge("create_Time",datebegin);
            queryWrappetaskhis.le("create_Time",dateend);
            Page<BusiTaskImHis> page = new Page<>(pageNo, pageSize);

            List<BusiTaskImHis> listtaskhis = busiTaskImHisService.page(page,queryWrappetaskhis).getRecords();
            for (BusiTaskImHis busiTaskImhis : listtaskhis) {
                reportVO reportVO = new reportVO();
                reportVO.setData01Show(busiTaskImhis.getPriority());
                reportVO.setData02Show(busiTaskImhis.getTaskType());
                reportVO.setData03Show(busiTaskImhis.getLinkNo());
                String reqtime = DateUtils.date2Str(busiTaskImhis.getReqTime(), DateUtils.datetimeFormat.get());
                reportVO.setData04Show(reqtime);
                reportVO.setData05Show(busiTaskImhis.getMaterialCode()+"-"+busiTaskImhis.getMaterialName());
                reportVO.setData06Show(busiTaskImhis.getTaskNum().toString());
                String comtime = DateUtils.date2Str(busiTaskImhis.getCreateTime(), DateUtils.datetimeFormat.get());
                reportVO.setData07Show(comtime);
                listreturn.add(reportVO);
            }

        }else{
            QueryWrapper<BusiTaskIm> queryWrappetask = new QueryWrapper<>();
            queryWrappetask.eq("oper_User", username);
            queryWrappetask.eq("task_Status", TASK_STATUS_YWC);
            Page<BusiTaskIm> page = new Page<>(pageNo, pageSize);

            List<BusiTaskIm> listtask = busiTaskImService.page(page,queryWrappetask).getRecords();
             for (BusiTaskIm busiTaskIm : listtask) {
                 reportVO reportVO = new reportVO();
                 reportVO.setData01Show(busiTaskIm.getPriority());
                 reportVO.setData02Show(busiTaskIm.getTaskType());
                 reportVO.setData03Show(busiTaskIm.getLinkNo());
                 String reqtime = DateUtils.date2Str(busiTaskIm.getReqTime(), DateUtils.datetimeFormat.get());
                 reportVO.setData04Show(reqtime);
                 reportVO.setData05Show(busiTaskIm.getMaterialCode()+"-"+busiTaskIm.getMaterialName());
                 reportVO.setData06Show(busiTaskIm.getTaskNum().toString());
                 listreturn.add(reportVO);
            }
        }
        return listreturn;
    }

    /**
     * 时间格式化
     */
    private static SimpleDateFormat getTime() {
        return DateUtils.datetimeFormat.get();
    }

    protected String getfirstweekday(){
        Calendar cal = Calendar.getInstance();
        try {
        cal.setTime(new SimpleDateFormat("yyyy-MM-dd").parse(DateUtils.getDate("yyyy-MM-dd")));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        int d = 0;
        if(cal.get(Calendar.DAY_OF_WEEK)==1){
            d = -6;
        }else{
            d = 2-cal.get(Calendar.DAY_OF_WEEK);
        }
        cal.add(Calendar.DAY_OF_WEEK, d);
        //所在周开始日期
        return new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
    }
    protected String getlastweekday() {

        Calendar cal = Calendar.getInstance();

        try {
            cal.setTime(new SimpleDateFormat("yyyy-MM-dd").parse(DateUtils.getDate("yyyy-MM-dd")));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        int d = 0;
        if (cal.get(Calendar.DAY_OF_WEEK) == 1) {
            d = -6;
        } else {
            d = 2 - cal.get(Calendar.DAY_OF_WEEK);
        }
        cal.add(Calendar.DAY_OF_WEEK, d);
        //所在周开始日期
        cal.add(Calendar.DAY_OF_WEEK, 6);
        //所在周结束日期
        return new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
    }
    protected String getfirstmonthday(){
        SimpleDateFormat sdf = new SimpleDateFormat("MM");
        String format = sdf.format(new Date());
        int month = Integer.parseInt(format);
        System.out.println(month);
        String firstDayOfMonth = getFirstDayOfMonth(month);
        System.out.println(month+"月第一天："+firstDayOfMonth);
        return firstDayOfMonth;

    }
    protected String getlastmonthday(){
        SimpleDateFormat sdf = new SimpleDateFormat("MM");
        String format = sdf.format(new Date());
        int month = Integer.parseInt(format);
        System.out.println(month);
        String lastDayOfMonth = getLastDayOfMonth(month);
        System.out.println(month+"月最后一天："+lastDayOfMonth);
        return lastDayOfMonth;

    }
    /**
     * 获取当前月第一天
     * @param month
     * @return
     */
    public static String getFirstDayOfMonth(int month) {
        Calendar calendar = Calendar.getInstance();
        // 设置月份
        calendar.set(Calendar.MONTH, month - 1);
        // 获取某月最小天数
        int firstDay = calendar.getActualMinimum(Calendar.DAY_OF_MONTH);
        // 设置日历中月份的最小天数
        calendar.set(Calendar.DAY_OF_MONTH, firstDay);
        // 格式化日期
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String firstDayDate = sdf.format(calendar.getTime());
        return firstDayDate;
    }
    /**
     * 获取当前月最后一天
     * @param month
     * @return
     */
    public static String getLastDayOfMonth(int month) {
        Calendar calendar = Calendar.getInstance();
        // 设置月份
        calendar.set(Calendar.MONTH, month - 1);
        // 获取某月最大天数
        int lastDay=0;
        //2月的平年瑞年天数
        if(month==2) {
            // 这个api在计算2020年2月的过程中有问题
            lastDay = calendar.getLeastMaximum(Calendar.DAY_OF_MONTH);
        }else {
            lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        }
        // 设置日历中月份的最大天数
        calendar.set(Calendar.DAY_OF_MONTH, lastDay);
        // 格式化日期
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String lastDayDate = sdf.format(calendar.getTime());
        return lastDayDate;
    }
}
