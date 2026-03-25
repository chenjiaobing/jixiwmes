package com.base.modules.wms.busi.reportapi;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.DateUtils;
import com.base.modules.wms.busi.entity.BusiIm;
import com.base.modules.wms.busi.service.IBusiTaskImHisService;
import com.base.modules.wms.busi.vo.ReportParamsVo;
import com.base.modules.wms.busi.vo.ShujuReportVo;
import com.base.modules.wms.importpage.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.*;

import static com.base.common.constant.CommonConstant.BUSI_DEFAULT_CREATE_BY;

@Api(tags="报表api")
@RestController
@RequestMapping("/base/reportapi")
@Slf4j
public class ReportApi<T> {

    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;


    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @GetMapping(value = "/shujulist")
    @PermissionData(pageComponent="wms/datareport/DataReportNaruList")
    public Result<?> shujulist(ReportParamsVo reportParamsVo) throws Exception {
        String auth = QueryGenerator.installAuthJdbc(BusiIm.class);
        System.out.println("auth***"+auth);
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
            String date = DateUtils.getDate("yyyy-MM-dd");
            reportParamsVo.setEndTime(date);
        }
        String reporttype = reportParamsVo.getType();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String,Object> params = new HashMap<String,Object>();
        params = JSON.parseObject(JSON.toJSONString(reportParamsVo), new TypeReference<Map<String, Object>>() {
        });
        Page<ShujuReportVo> page = new Page(reportParamsVo.getPageNo(),reportParamsVo.getPageSize());
        IPage<ShujuReportVo> pagelist = busiTaskImHisService.shujureport(page,params,auth);
        return Result.OK(pagelist);
    }
    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @RequestMapping(value = "/shujuExport")
    @PermissionData(pageComponent="wms/datareport/DataReportNaruList")
    public ModelAndView shujuExport(@RequestBody ReportParamsVo reportParamsVo) throws Exception {
        String auth = QueryGenerator.installAuthJdbc(BusiIm.class);
        System.out.println("auth***"+auth);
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
            String date = DateUtils.getDate("yyyy-MM-dd");
            reportParamsVo.setEndTime(date);
        }
        String reporttype = reportParamsVo.getType();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String,Object> params = new HashMap<String,Object>();
        params = JSON.parseObject(JSON.toJSONString(reportParamsVo), new TypeReference<Map<String, Object>>() {
        });
        Page<ShujuReportVo> page = new Page(reportParamsVo.getPageNo(),reportParamsVo.getPageSize());
        IPage<ShujuReportVo> pagelist = busiTaskImHisService.shujureport(page,params,auth);
        List<ShujuReportVo> records = pagelist.getRecords();
        List list = new ArrayList<>();
        Class clazz = null;
        String tatle = "";

        String type = reportParamsVo.getType();
        if ("naru".equals(type)){
            for (ShujuReportVo record : records) {
                ShujuNaruReportImport tar = new ShujuNaruReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "数据报表收货";
            clazz = ShujuNaruReportImport.class;
        }else if ("songjian".equals(type)){
            for (ShujuReportVo record : records) {
                ShujuSongjianReportImport tar = new ShujuSongjianReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "数据报表送检";
            clazz = ShujuSongjianReportImport.class;
        }else if ("shangxian".equals(type)){
            for (ShujuReportVo record : records) {
                ShujuShangxianReportImport tar = new ShujuShangxianReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "数据报表上线";
            clazz = ShujuShangxianReportImport.class;
        }else if ("pandian".equals(type)){
            for (ShujuReportVo record : records) {
                ShujuPandianReportImport tar = new ShujuPandianReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "数据报表盘点";
            clazz = ShujuPandianReportImport.class;
        }else if ("nixiang".equals(type)){
            for (ShujuReportVo record : records) {
                ShujuNixiangReportImport tar = new ShujuNixiangReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "数据报表逆向";
            clazz = ShujuNixiangReportImport.class;
        }
        return exportXls(clazz,list,tatle);
    }

    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @GetMapping(value = "/shujuzongbiaolist")
    @PermissionData(pageComponent="wms/repo/ReportTotalList")
    public Result<?> shujuzongbiaolist(ReportParamsVo reportParamsVo) throws Exception {
        String auth = QueryGenerator.installAuthJdbc(BusiIm.class);
        System.out.println("auth***"+auth);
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
            String date = DateUtils.getDate("yyyy-MM-dd");
            reportParamsVo.setEndTime(date);
        }
        String reporttype = reportParamsVo.getType();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String,Object> params = new HashMap<String,Object>();
        params = JSON.parseObject(JSON.toJSONString(reportParamsVo), new TypeReference<Map<String, Object>>() {
        });
        Page<ShujuReportVo> page = new Page(reportParamsVo.getPageNo(),reportParamsVo.getPageSize());
        IPage<ShujuReportVo> pagelist = busiTaskImHisService.shujuzongbiaolist(page,params,auth);
        return Result.OK(pagelist);
    }

    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @GetMapping(value = "/shujuzongbiaolist2")
    @PermissionData(pageComponent="wms/repo/ReportTotalList")
    public Result<?> shujuzongbiaolist2(ReportParamsVo reportParamsVo) throws Exception {
        String auth = QueryGenerator.installAuthJdbc(BusiIm.class);
        System.out.println("auth***"+auth);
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
            String date = DateUtils.getDate("yyyy-MM-dd");
            reportParamsVo.setEndTime(date);
        }
        String reporttype = reportParamsVo.getType();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String,Object> params = new HashMap<String,Object>();
        params = JSON.parseObject(JSON.toJSONString(reportParamsVo), new TypeReference<Map<String, Object>>() {
        });
        Page<ShujuReportVo> page = new Page(reportParamsVo.getPageNo(),reportParamsVo.getPageSize());
        IPage<ShujuReportVo> pagelist = busiTaskImHisService.shujuzongbiaolist2(page,params,auth);
        return Result.OK(pagelist);
    }
    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @RequestMapping(value = "/shujuzongbiaoExport")
    @PermissionData(pageComponent="wms/repo/ReportTotalList")
    public ModelAndView shujuzongbiaoExport(@RequestBody ReportParamsVo reportParamsVo) throws Exception {
        String auth = QueryGenerator.installAuthJdbc(BusiIm.class);
        System.out.println("auth***"+auth);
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
            String date = DateUtils.getDate("yyyy-MM-dd");
            reportParamsVo.setEndTime(date);
        }
        String reporttype = reportParamsVo.getType();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String,Object> params = new HashMap<String,Object>();
        params = JSON.parseObject(JSON.toJSONString(reportParamsVo), new TypeReference<Map<String, Object>>() {
        });
        Page<ShujuReportVo> page = new Page(1,999999);
        IPage<ShujuReportVo> pagelist = busiTaskImHisService.shujuzongbiaolist(page,params,auth);

        List<ShujuReportVo> records = pagelist.getRecords();
        List list = new ArrayList<>();
        Class clazz = null;
        String tatle = "";

        String type = reportParamsVo.getType();

        for (ShujuReportVo record : records) {
            ShujuZongbiaoReportImport tar = new ShujuZongbiaoReportImport();
            BeanUtils.copyProperties(record,tar);
            list.add(tar);
        }
        tatle = "数据总表";
        clazz = ShujuZongbiaoReportImport.class;

        return exportXls(clazz,list,tatle);
    }
    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @RequestMapping(value = "/shujuzongbiaoExport2")
    @PermissionData(pageComponent="wms/repo/ReportTotalList")
    public ModelAndView shujuzongbiaoExport2(@RequestBody ReportParamsVo reportParamsVo) throws Exception {
        String auth = QueryGenerator.installAuthJdbc(BusiIm.class);
        System.out.println("auth***"+auth);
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
            String date = DateUtils.getDate("yyyy-MM-dd");
            reportParamsVo.setEndTime(date);
        }
        String reporttype = reportParamsVo.getType();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String,Object> params = new HashMap<String,Object>();
        params = JSON.parseObject(JSON.toJSONString(reportParamsVo), new TypeReference<Map<String, Object>>() {
        });
        Page<ShujuReportVo> page = new Page(1,999999);
        IPage<ShujuReportVo> pagelist = busiTaskImHisService.shujuzongbiaolist2(page,params,auth);

        List<ShujuReportVo> records = pagelist.getRecords();
        List list = new ArrayList<>();
        Class clazz = null;
        String tatle = "";

        String type = reportParamsVo.getType();

        for (ShujuReportVo record : records) {
            ShujuZongbiaoReportImport tar = new ShujuZongbiaoReportImport();
            BeanUtils.copyProperties(record,tar);
            list.add(tar);
        }
        tatle = "数据总表";
        clazz = ShujuZongbiaoReportImport.class;

        return exportXls(clazz,list,tatle);
    }
    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @GetMapping(value = "/shujuzongbiaolistDesc")
    public Result<?> shujuzongbiaolistDesc(ReportParamsVo reportParamsVo) throws Exception {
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
            String date = DateUtils.getDate("yyyy-MM-dd");
            reportParamsVo.setEndTime(date);
        }
        String reporttype = reportParamsVo.getType();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String,Object> params = new HashMap<String,Object>();
        params = JSON.parseObject(JSON.toJSONString(reportParamsVo), new TypeReference<Map<String, Object>>() {
        });
        Page<ShujuReportVo> page = new Page(reportParamsVo.getPageNo(),reportParamsVo.getPageSize());
        IPage<ShujuReportVo> pagelist = busiTaskImHisService.shujuzongbiaolistDesc(page,params);
        return Result.OK(pagelist);
    }


    @AutoLog(value = "报表api-获取数据报表分页列表")
    @ApiOperation(value="报表api-获取数据报表分页列表", notes="报表api-获取数据报表分页列表")
    @GetMapping(value = "/shujuzongbiaolist1")
    @PermissionData(pageComponent="wms/repo/ReportTotalList")
    public ResponseEntity<?> shujuzongbiaolist1(ReportParamsVo reportParamsVo) throws Exception {
        String auth = QueryGenerator.installAuthJdbc(BusiIm.class);
        System.out.println("auth***"+auth);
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
            String date = DateUtils.getDate("yyyy-MM-dd");
            reportParamsVo.setEndTime(date);
        }
        String reporttype = reportParamsVo.getType();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String,Object> params = new HashMap<String,Object>();
        params = JSON.parseObject(JSON.toJSONString(reportParamsVo), new TypeReference<Map<String, Object>>() {
        });
        Page<ShujuReportVo> page = new Page(reportParamsVo.getPageNo(),reportParamsVo.getPageSize());
        IPage<ShujuReportVo> pagelist = busiTaskImHisService.shujuzongbiaolist(page,params,auth);
        List<ShujuReportVo> records = pagelist.getRecords();
        Map<String,Object> map = new HashMap<>();
        map.put("data",records);
        map.put("total",(int)Math.ceil(pagelist.getTotal() / (double)reportParamsVo.getPageSize()));
        map.put("count",pagelist.getTotal());
        return new ResponseEntity(map, HttpStatus.OK);
    }

    @AutoLog(value = "报表api-获取作业报表分页列表")
    @ApiOperation(value="报表api-获取作业报表分页列表", notes="报表api-获取作业报表分页列表")
    @GetMapping(value = "/zuoyeguochenglist")
    @PermissionData(pageComponent="wms/repo/ReportjihuaList")
    public Result<?> zuoyeguochenglist(ReportParamsVo reportParamsVo) throws Exception {
        String auth = QueryGenerator.installAuthJdbc(BusiIm.class);
        System.out.println("auth***"+auth);
        if(reportParamsVo.getPageNo()==null){
            reportParamsVo.setPageNo(1);
        }
        if(reportParamsVo.getPageSize()==null){
            reportParamsVo.setPageSize(10);
        }
        if(StringUtils.isBlank(reportParamsVo.getStartTime())){
            Date date = new Date();
            date.setTime(0);
            String s = DateUtils.date2Str(date, DateUtils.datetimeFormat.get());
            reportParamsVo.setStartTime(s);
        }
        if(StringUtils.isBlank(reportParamsVo.getEndTime())){
            String date = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
            reportParamsVo.setEndTime(date);
        }
        Map<String,Object> params = new HashMap<String,Object>();
        params = JSON.parseObject(JSON.toJSONString(reportParamsVo), new TypeReference<Map<String, Object>>() {
        });
        Page<ShujuReportVo> page = new Page(reportParamsVo.getPageNo(),reportParamsVo.getPageSize());
        IPage<ShujuReportVo> pagelist = busiTaskImHisService.zuoyeguochenglist(page,params,auth);
        return Result.OK(pagelist);
    }





    @AutoLog(value = "报表api-获取作业报表分页列表")
    @ApiOperation(value="报表api-获取作业报表分页列表", notes="报表api-获取作业报表分页列表")
    @RequestMapping(value = "/zuoyeguochengExport")
    @PermissionData(pageComponent="wms/repo/ReportjihuaList")
    public ModelAndView zuoyeguochengExport(@RequestBody ReportParamsVo reportParamsVo) throws Exception {
        String auth = QueryGenerator.installAuthJdbc(BusiIm.class);
        System.out.println("auth***"+auth);
        if(reportParamsVo.getPageNo()==null){
            reportParamsVo.setPageNo(1);
        }
        if(reportParamsVo.getPageSize()==null){
            reportParamsVo.setPageSize(9999);
        }
        if(StringUtils.isBlank(reportParamsVo.getStartTime())){
            Date date = new Date();
            date.setTime(0);
            String s = DateUtils.date2Str(date, DateUtils.date_sdf.get());
            reportParamsVo.setStartTime(s);
        }
        if(StringUtils.isBlank(reportParamsVo.getEndTime())){
            String date = DateUtils.getDate("yyyy-MM-dd");
            reportParamsVo.setEndTime(date);
        }
        String reporttype = reportParamsVo.getType();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String,Object> params = new HashMap<String,Object>();
        params = JSON.parseObject(JSON.toJSONString(reportParamsVo), new TypeReference<Map<String, Object>>() {
        });
        Page<ShujuReportVo> page = new Page(reportParamsVo.getPageNo(),reportParamsVo.getPageSize());
        IPage<ShujuReportVo> pagelist = busiTaskImHisService.zuoyeguochenglist(page,params,auth);


        List<ShujuReportVo> records = pagelist.getRecords();
        List list = new ArrayList<>();
        Class clazz = null;
        String tatle = "";

        String type = reportParamsVo.getType();
        if ("shouhuo".equals(type)){
            for (ShujuReportVo record : records) {
                ZuoyeShouhuoReportImport tar = new ZuoyeShouhuoReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "作业过程收货";
            clazz = ZuoyeShouhuoReportImport.class;
        }else if ("shangjia".equals(type)){
            for (ShujuReportVo record : records) {
                ZuoyeShangjiaReportImport tar = new ZuoyeShangjiaReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "作业过程上架";
            clazz = ZuoyeShangjiaReportImport.class;
        }else if ("faliao".equals(type)){
            for (ShujuReportVo record : records) {
                ZuoyeFaliaoReportImport tar = new ZuoyeFaliaoReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "作业过程发料";
            clazz = ZuoyeFaliaoReportImport.class;
        }else if ("fanbao".equals(type)){
            for (ShujuReportVo record : records) {
                ZuoyeFanbaoReportImport tar = new ZuoyeFanbaoReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "作业过程翻包";
            clazz = ZuoyeFanbaoReportImport.class;
        }else if ("jipei".equals(type)){
            for (ShujuReportVo record : records) {
                ZuoyeJipeiReportImport tar = new ZuoyeJipeiReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "作业过程集配";
            clazz = ZuoyeJipeiReportImport.class;
        }else if ("shangxian".equals(type)){
            for (ShujuReportVo record : records) {
                ZuoyeShangxianReportImport tar = new ZuoyeShangxianReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "作业过程上线";
            clazz = ZuoyeShangxianReportImport.class;
        }else if ("jihua".equals(type)){
            for (ShujuReportVo record : records) {
                ZuoyeJihuaReportImport tar = new ZuoyeJihuaReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "作业过程计划";
            clazz = ZuoyeJihuaReportImport.class;
        }else if ("stockhis".equals(type)){
            for (ShujuReportVo record : records) {
                StockHisReportImport tar = new StockHisReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "库龄报表";
            clazz = StockHisReportImport.class;
        }else if ("stockhis".equals(type)){
            for (ShujuReportVo record : records) {
                StockHislwReportImport tar = new StockHislwReportImport();
                BeanUtils.copyProperties(record,tar);
                list.add(tar);
            }
            tatle = "库龄报表-汇总";
            clazz = StockHislwReportImport.class;
        }
        return exportXls(clazz,list,tatle);
    }
    /**
     * 导出excel
     *
     */
    protected ModelAndView exportXls(Class clazz,List exportList, String title) {
        // Step.1 组装查询条件
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            sysUser = new LoginUser();
            sysUser.setRealname(BUSI_DEFAULT_CREATE_BY);
        }
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, title); //此处设置的filename无效 ,前端会重更新设置一下
        mv.addObject(NormalExcelConstants.CLASS, clazz);
        ExportParams  exportParams=new ExportParams(title + "报表", "导出人:" + sysUser.getRealname(), title);
        exportParams.setType(ExcelType.XSSF);
        mv.addObject(NormalExcelConstants.PARAMS,exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
        return mv;
    }

}
