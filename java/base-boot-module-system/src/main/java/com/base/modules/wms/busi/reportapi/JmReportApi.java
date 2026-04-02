package com.base.modules.wms.busi.reportapi;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseSupBinItem;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseSupBinItemService;
import com.base.modules.wms.busi.controller.*;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.vo.ReportParamsVo;
import com.base.modules.wms.busi.vo.ShujuReportVo;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.ot.controller.OtLyTaskController;
import com.base.modules.wms.ot.entity.OtLyTask;
import com.base.modules.wms.print.controller.ApiPrintController;
import com.base.modules.wms.util.MyBeanUtils;
import com.base.modules.wms.util.WmsCheckUtil;
import com.base.modules.wms.util.WmsPrintUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;

@Api(tags="积木报表API")
@RestController
@RequestMapping("/base/jmReport")
@Slf4j
public class JmReportApi {

    @Autowired
    private ReportApi reportApi;
    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;
    @Autowired
    private BusiTaskImHisController taskImHisController;
    @Autowired
    private BusiTaskImController taskImController;
    @Autowired
    private BusiImController busiImController;
    @Autowired
    private OtLyTaskController otLyTaskController;
    @Autowired
    private BusiOmController busiOmController;
    @Autowired
    private BusiStockTrimLogController busiStockTrimLogController;
    @Autowired
    private BusiTaskYikuHisController taskYikuHisController;
    @Autowired
    private BusiTaskPandianHisController taskPandianHisController;
    @Autowired
    private BusiStockController busiStockController;
    @Autowired
    private BusiDayPlanController busiDayPlanController;
    @Autowired
    private ApiPrintController apiPrintController;
    @Autowired
    private IBusiImService busiImService;
    @Autowired
    private IBusiImInfoService busiImInfoService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBaseSupBinItemService supBinItemService;
    @Autowired
    private WmsPrintUtil wmsPrintUtil;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBusiOmService busiOmService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private IBusiWorkService workService;
    @Autowired
    private IBusiWorkInfoService workInfoService;

    @Autowired
    private WmsCheckUtil wmsCheckUtil;


    @Autowired
    private IBusiStockService busiStockService;


    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @GetMapping(value = "/commJmReport")
    public ResponseEntity<?> commJmReport(HttpServletRequest req) throws Exception {
       String reportName = req.getParameter("reportName");
       int pageNo = Integer.parseInt(StringUtils.isNotBlank(req.getParameter("pageNo")) ? req.getParameter("pageNo") : "1");
       int pageSize = Integer.parseInt(StringUtils.isNotBlank(req.getParameter("pageSize")) ? req.getParameter("pageSize") : "10");
        Map<String, String[]> parameterMap = req.getParameterMap();

        Map<String,Object> map = new HashMap<>();
        Result<?> result = new Result<>();
        ReportParamsVo reportParamsVo = new ReportParamsVo();
        double total = 0;
        List<?> records = new ArrayList<>();
        if (CommonConstant.JM_REPORT_NAME_SFCZB.equals(reportName)){
            reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap,ReportParamsVo.class,req);
            result = reportApi.shujuzongbiaolist(reportParamsVo);
        }else if (CommonConstant.JM_SHUJU_REPORT_ALL.contains(reportName)){
            reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap,ReportParamsVo.class,req);
            reportParamsVo.setType(reportName);
            result = reportApi.shujulist(reportParamsVo);
        }else if (CommonConstant.JM_ZUOYE_REPORT_ALL.contains(reportName)){
            reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap,ReportParamsVo.class,req);
            reportParamsVo.setType(reportName);
            result = reportApi.zuoyeguochenglist(reportParamsVo);
        }
        if (result.isSuccess()){
            IPage<?> page = (IPage<?>) result.getResult();
            records = page.getRecords();
            setQueryDate(records,reportParamsVo);
            total = page.getTotal();
        }
        map.put("data",records);
        map.put("total",(int)Math.ceil(total / pageSize));
        map.put("count",(int)total);
        return new ResponseEntity(map, HttpStatus.OK);
    }


    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @GetMapping(value = "/commJmPrint")
    public ResponseEntity<?> commJmPrint(HttpServletRequest req) throws Exception {
        String printType = req.getParameter("printType");
        String dataId = req.getParameter("dataId");
        int pageNo = Integer.parseInt(StringUtils.isNotBlank(req.getParameter("pageNo")) ? req.getParameter("pageNo") : "1");
        int pageSize = Integer.parseInt(StringUtils.isNotBlank(req.getParameter("pageSize")) ? req.getParameter("pageSize") : "10");
        Map<String, String[]> parameterMap = req.getParameterMap();

        Map<String,Object> map = new HashMap<>();
        Map<String,Object> records = new HashMap();
        List<Map<String,Object>> list = new ArrayList<>();
        if (CommonConstant.TASK_TYPE_NARU.equals(printType)) {//入库单  busi_im
            list.add(getBusiIm(dataId));
        }
        if (CommonConstant.TASK_TYPE_NARU_LIST.equals(printType)) {//入库单  busi_im
            list = getBusiImList(dataId);
        }

        if (CommonConstant.TASK_TYPE_OM.equals(printType)) {//出库单  busi_om
            list.add(getBusiOm(dataId));
        }
        if (CommonConstant.TASK_TYPE_OM_LIST.equals(printType)) {//出库单子表  busi_om_info
            list = getBusiOmList(dataId);
        }
        if (CommonConstant.TASK_TYPE_FZ.equals(printType)) {//入库单  busi_im
            list.add(getBusiFz(dataId));
        }
        if (CommonConstant.TASK_TYPE_FZ_LIST.equals(printType)) {//入库单  busi_im
            list = getBusiFzList(dataId);
        }

        map.put("data",list);
        map.put("total",0);
        map.put("count",0);
        return new ResponseEntity(map, HttpStatus.OK);
    }


    protected Map<String,Object> getBusiIm(String dataId) {
        Map<String,Object> map = new HashMap<>();
        //获取数据
        LambdaQueryWrapper<BusiIm> eq = Wrappers.<BusiIm>lambdaQuery().eq(BusiIm::getImNo, dataId);
        BusiIm busiIm = busiImService.getOne(eq, false);
        List<BusiImInfo> busiImInfoList = busiImInfoService.selectByMainId(busiIm.getImNo());
        Integer printNum = busiIm.getPrintNum() != null ? busiIm.getPrintNum() : 0;
        printNum++;
        busiIm.setPrintNum(printNum);
        busiImService.updateById(busiIm);

        String priority = busiIm.getPriority() != null ? busiIm.getPriority() : "0";
        String s = sysDictService.queryDictTextByKey("priority_level",priority);

        map.put("title",String.format("%s-%s-%s", busiIm.getImNo(), busiIm.getCreateBy(), DateUtils.date2Str(busiIm.getCreateTime(),DateUtils.datetimeFormat.get()) ));
        map.put("imNo",busiIm.getImNo());
        map.put("priority",s);

        String orderTypeText = sysDictService.queryDictTextByKey("order_type", busiIm.getOrderType());
        map.put("orderType",orderTypeText);
        map.put("supplierCode",busiIm.getSupplierCode());
        map.put("supplierName",busiIm.getSupplierName());
        map.put("phone",busiIm.getDriverTel());
        map.put("carNo",busiIm.getCarNo());
        map.put("date",DateUtils.date2Str(busiIm.getExpectTime(),DateUtils.datetimeFormat.get()));
        map.put("remark",busiIm.getRemark());
        map.put("sjdate",busiIm.getActTime());
        map.put("shk",busiIm.getPlatformCode());

        String num = binService.getOverflowBinNumBySupplyNo(busiIm.getSupplierCode());
        String s2 = num != null ? num : "0";
        if (Integer.parseInt(s2) > 0) {
            s2 = "0";
        }else{
            s2 = new BigDecimal(s2).negate().intValue() + "";
        }
        map.put("cckw",s2);

        int supBinFullNum = stockService.getBinIsFull(busiIm.getWarehouseCode(),busiIm.getSupplierCode());
        LambdaQueryWrapper<BaseSupBinItem> qwGys = new LambdaQueryWrapper<>();
        qwGys.eq(BaseSupBinItem::getSupplyNo,busiIm.getSupplierCode());
        int binSum = supBinItemService.count(qwGys);
        BigDecimal tpcount = new BigDecimal("0");

        for (BusiImInfo imInfo : busiImInfoList) {
            try{
                BigDecimal tpsum = wmsPrintUtil.countTpsum(busiIm.getWarehouseCode(),"200",imInfo.getMaterialCode(),busiIm.getSupplierCode(),imInfo.getPlanNum());
                tpcount = tpcount.add(tpsum);
            }catch (Exception e){
                e.printStackTrace();
            }
        }

        BigDecimal bqycw = new BigDecimal(binSum);
        BigDecimal byzhycw = new BigDecimal(supBinFullNum);
        BigDecimal byzhcw =  tpcount;
        BigDecimal byjcccw = new BigDecimal("0");
        byjcccw = bqycw.subtract(byzhycw.add(byzhcw));
        if(byjcccw.compareTo(BigDecimal.ZERO)>0) {
            byjcccw = BigDecimal.ZERO;
        }
        String qycw = bqycw.toString();
        String yzhycw = byzhycw.toString();
        String yzhcw = tpcount.toString();
        String yjcccw = byjcccw.toString();
        map.put("qycw",qycw);
        map.put("yzhycw",yzhycw);
        map.put("yzhcw",yzhcw);
        map.put("yjcccw",yjcccw);
        return map;
    }

    protected Map<String,Object> getBusiOm(String dataId) {
        Map<String,Object> map = new HashMap<>();
        //获取数据
        LambdaQueryWrapper<BusiOm> eq = Wrappers.<BusiOm>lambdaQuery().eq(BusiOm::getOmNo, dataId);
        BusiOm busiOm = busiOmService.getOne(eq, false);
        List<BusiImInfo> busiImInfoList = busiImInfoService.selectByMainId(busiOm.getOmNo());
        Integer printNum = busiOm.getPrintNum() != null ? busiOm.getPrintNum() : 0;
        printNum++;
        busiOm.setPrintNum(printNum);
        busiOmService.updateById(busiOm);

        String priority = busiOm.getPriority() != null ? busiOm.getPriority() : "0";
        String s = sysDictService.queryDictTextByKey("priority_level",priority);

        map.put("title",String.format("%s-%s-%s", busiOm.getOmNo(), busiOm.getCreateBy(), DateUtils.date2Str(busiOm.getCreateTime(),DateUtils.datetimeFormat.get()) ));
        map.put("omNo",busiOm.getOmNo());
        map.put("priority",s);
        map.put("warehouseCode",busiOm.getWarehouseCode());

        String orderTypeText = sysDictService.queryDictTextByKey("order_types", busiOm.getOmType());
        map.put("orderType",orderTypeText);
        map.put("createBy",busiOm.getPlanUser());
        map.put("createTime",DateUtils.date2Str(busiOm.getCreateTime(),DateUtils.datetimeFormat.get()));
        map.put("needTime",DateUtils.date2Str(busiOm.getEndTime(),DateUtils.datetimeFormat.get()));
        map.put("remark",busiOm.getRemark());

        return map;
    }

    protected Map<String,Object> getBusiFz(String dataId) {
        Map<String,Object> map = new HashMap<>();
        //获取数据
        LambdaQueryWrapper<BusiWork> eq = Wrappers.<BusiWork>lambdaQuery().eq(BusiWork::getWorkNo, dataId);
        BusiWork busiWork = workService.getOne(eq, false);

        String priority = busiWork.getPriority() != null ? busiWork.getPriority() : "0";
        String s = sysDictService.queryDictTextByKey("priority_level",priority);

        map.put("workNo",busiWork.getWorkNo());
        map.put("priority",s);
        map.put("warehouseCode",busiWork.getWarehouseCode());

        map.put("materialCode",busiWork.getWorkGoodsNo());
        map.put("materialName",busiWork.getMaterialName());
        map.put("num",busiWork.getPlanNum());
        map.put("unit",busiWork.getUnit());
        map.put("bcDate",DateUtils.date2Str(busiWork.getPlanTime(),DateUtils.datetimeFormat.get()));
        map.put("remark",busiWork.getRemark());

        return map;
    }

    protected List<Map<String,Object>> getBusiImList(String dataId) {
        //获取数据
        LambdaQueryWrapper<BusiIm> eq = Wrappers.<BusiIm>lambdaQuery().eq(BusiIm::getImNo, dataId);
        BusiIm busiIm = busiImService.getOne(eq, false);
        List<Map<String,Object>> list = new ArrayList<>();
        //获取数据
        List<BusiImInfo> busiImInfoList = busiImInfoService.selectByMainId(dataId);
        for (BusiImInfo imInfo : busiImInfoList) {
            Map<String,Object> map = new HashMap<>();
            map.put("materialCode",imInfo.getMaterialCode());
            map.put("materialName",imInfo.getMaterialName());
            map.put("planNum",imInfo.getPlanNum());
            map.put("shNum",imInfo.getYsNum());
            map.put("unit",imInfo.getUnit());
            map.put("remark",imInfo.getRemark());
            String text = sysDictService.getTextByCode("im_Goods_Type",imInfo.getImGoodsType());
            map.put("imGoodsType",text);
            map.put("productionTime",imInfo.getProductionTime());
            String sum = apiPrintController.getRukuPalletCount(imInfo.getImNo(), imInfo.getLineItemNo());
            map.put("stackNum",sum);

            try{
                BigDecimal tpsum = wmsPrintUtil.countTpsum(busiIm.getWarehouseCode(),"200",imInfo.getMaterialCode(),busiIm.getSupplierCode(),imInfo.getPlanNum());
                map.put("yztp",tpsum);
            }catch (Exception e){
                e.printStackTrace();
            }
            list.add(map);
        }

        return list;
    }

    protected List<Map<String,Object>> getBusiOmList(String dataId) {
        //获取数据
        LambdaQueryWrapper<BusiOm> eq = Wrappers.<BusiOm>lambdaQuery().eq(BusiOm::getOmNo, dataId);
        BusiOm busiOm = busiOmService.getOne(eq, false);
        List<Map<String,Object>> list = new ArrayList<>();
        //获取数据
        List<BusiOmInfo> busiOmInfoList = omInfoService.selectByMainId(dataId);
        for (BusiOmInfo omInfo : busiOmInfoList) {
            Map<String,Object> map = new HashMap<>();
            map.put("materialCode",omInfo.getMaterialCode());
            map.put("materialName",omInfo.getMaterialName());
            map.put("planNum",omInfo.getPlanNum());
            map.put("unit",omInfo.getUnit());
            map.put("remark",omInfo.getRemark());
            String text = sysDictService.getTextByCode("im_Goods_Type",omInfo.getImGoodsType());
            map.put("imGoodsType",text);
            map.put("productionTime",omInfo.getBatchNo());
            map.put("supplierCode",omInfo.getSupplierCode());
            map.put("supplierName",omInfo.getSupplierName());
            map.put("batchNo",omInfo.getBatchNo());

            try{
                BigDecimal tpsum = wmsPrintUtil.countTpsum(busiOm.getWarehouseCode(),"200",omInfo.getMaterialCode(),busiOm.getSupplierCode(),omInfo.getPlanNum());
                map.put("yztp",tpsum);
            }catch (Exception e){
                e.printStackTrace();
            }
            list.add(map);
        }

        return list;
    }
    protected List<Map<String,Object>> getBusiFzList(String dataId) {
        //获取数据
        LambdaQueryWrapper<BusiWork> eq = Wrappers.<BusiWork>lambdaQuery().eq(BusiWork::getWorkNo, dataId);
        BusiWork busiWork = workService.getOne(eq, false);
        List<Map<String,Object>> list = new ArrayList<>();
        //获取数据
        List<BusiWorkInfo> busiWorkInfoList = workInfoService.selectByMainId(dataId);
        for (BusiWorkInfo workInfo : busiWorkInfoList) {
            Map<String,Object> map = new HashMap<>();
            map.put("materialCode",workInfo.getMaterialCode());
            map.put("materialName",workInfo.getMaterialName());
            map.put("supplierCode",workInfo.getSupplierCode());
            map.put("supplierName",workInfo.getSupplierName());
            map.put("planNum",workInfo.getPlanNum());
            map.put("unit",workInfo.getUnit());

            list.add(map);
        }

        return list;
    }

    private void setQueryDate(List<?> list,ReportParamsVo paramsVo){
        for (Object o : list) {
            ShujuReportVo sj = (ShujuReportVo) o;
            sj.setQuery79(paramsVo.getStartTime());
            sj.setQuery80(paramsVo.getEndTime());
        }

    }



    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @GetMapping(value = "/getkccx")
    public Result<?> getkccx(ReportParamsVo reportParamsVo,
                             @RequestParam(name = "warehouseCode", required = false)String whNO,
                             @RequestParam(name = "materialCode", required = false)String materialCode,
                             @RequestParam(name = "id", required = false)String id,
                             @RequestParam(name = "supplierCode", required = false)String supplierCode) throws Exception {


        HashMap<String, String> map = new HashMap<>();
        if(reportParamsVo.getPageNo()==null){
            reportParamsVo.setPageNo(1);
        }
        if(reportParamsVo.getPageSize()==null){
            reportParamsVo.setPageSize(10);
        }
        if(StringUtils.isBlank(reportParamsVo.getStartTime())){
            Date date = new Date();
            date.setTime(0);
            String s = DateUtils.date2Str(date, DateUtils.date_sdf.get());
            reportParamsVo.setStartTime(s);
        }
        if(StringUtils.isBlank(reportParamsVo.getEndTime())){
            String date = DateUtils.getDate("yyyy-MM-dd hh:mm:ss");
            reportParamsVo.setEndTime(date);
        }
        Map<String,Object> params = new HashMap<String,Object>();
        params = JSON.parseObject(JSON.toJSONString(reportParamsVo), new TypeReference<Map<String, Object>>() {
        });
        params.put("warehouseCode",whNO);
        params.put("id",id);
        params.put("materialCode",materialCode);
        params.put("supplierCode",supplierCode);
        Page<BusiStock> page = new Page(reportParamsVo.getPageNo(),reportParamsVo.getPageSize());
        IPage<BusiStock> pagelist = busiStockService.getListkccx(page,params);
        return Result.OK(pagelist);
    }



    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @GetMapping(value = "/commJmReportSon")
    public ResponseEntity<?> commJmReportSon(HttpServletRequest req) throws Exception {

        String reportName = req.getParameter("reportName");
        int pageNo = Integer.parseInt(StringUtils.isNotBlank(req.getParameter("pageNo")) ? req.getParameter("pageNo") : "1");
        int pageSize = Integer.parseInt(StringUtils.isNotBlank(req.getParameter("pageSize")) ? req.getParameter("pageSize") : "10");
        Map<String, String[]> parameterMap = req.getParameterMap();

        Map<String,Object> map = new HashMap<>();
        Result<?> result = new Result<>();
        double total = 0;
        List<?> records = new ArrayList<>();
        if (CommonConstant.JM_BUSI_IM_TASK_HIS.equals(reportName)){
            BusiTaskImHis reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap, BusiTaskImHis.class,req);
            result = taskImHisController.queryPageList(reportParamsVo,pageNo,pageSize,req);
        }else if (CommonConstant.JM_BUSI_IM_TASK.equals(reportName)){
            BusiTaskIm reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap, BusiTaskIm.class,req);
            result = taskImController.queryPageList1(reportParamsVo,pageNo,pageSize,req);
        }else if (CommonConstant.JM_BUSI_IM_INFO.equals(reportName)){
            BusiImInfo reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap, BusiImInfo.class,req);
            result = busiImController.getImInfoJoinImList(reportParamsVo,pageNo,pageSize);
        }else if (CommonConstant.JM_OT_LY_TASK.equals(reportName)){
            OtLyTask reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap, OtLyTask.class,req);
            result = otLyTaskController.queryPageList(reportParamsVo,pageNo,pageSize,req);
        }else if (CommonConstant.JM_BUSI_OM_INFO.equals(reportName)){
            BusiOmInfo reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap, BusiOmInfo.class,req);
            result = busiOmController.getOmInfoJoinOmList(reportParamsVo,pageNo,pageSize);
        }else if (CommonConstant.JM_STOCK_TRIM_LOG.equals(reportName)){
            BusiStockTrimLog reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap, BusiStockTrimLog.class,req);
            result = busiStockTrimLogController.queryPageList(reportParamsVo,pageNo,pageSize,req);
        }else if (CommonConstant.JM_BUSI_TASK_YIKU.equals(reportName)){
            BusiTaskYikuHis reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap, BusiTaskYikuHis.class,req);
            result = taskYikuHisController.queryPageList(reportParamsVo,pageNo,pageSize,req);
        }else if (CommonConstant.JM_BUSI_TASK_PANDIAN.equals(reportName)){
            BusiTaskPandianHis reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap, BusiTaskPandianHis.class,req);
            result = taskPandianHisController.queryPageList(reportParamsVo,pageNo,pageSize,req);
        }else if (CommonConstant.JM_BUSI_STOCK.equals(reportName)){
            BusiStockWv reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap, BusiStockWv.class,req);
            result = busiStockController.stockWvListPage(reportParamsVo,pageNo,pageSize,req);
        }else if (CommonConstant.JM_BUSI_DAY_PLAN.equals(reportName)){
            BusiDayPlan reportParamsVo = MyBeanUtils.generateQueryBean(parameterMap, BusiDayPlan.class,req);
            result = busiDayPlanController.queryPageList(reportParamsVo,pageNo,pageSize,req);
        }

        if (result.isSuccess()){
            IPage<?> page = (IPage<?>) result.getResult();
            records = page.getRecords();
            total = page.getTotal();
        }
        map.put("data",records);
        map.put("total",(int)Math.ceil(total / pageSize));
        map.put("count",(int)total);
        return new ResponseEntity(map, HttpStatus.OK);
    }

}
