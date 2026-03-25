package com.base.modules.wms.busi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.feign.LwDocumentExt;
import com.base.modules.feign.LwDocumentExtpage;
import com.base.modules.feign.LwDocumentItem;
import com.base.modules.lwwms.pdaapi.LWWmsCheckUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseContainerType;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsSupplyService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiImBoxMapper;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.vo.BusiWorkPage;
import com.base.modules.wms.busi.vo.BusiWorkkouliaoPage;
import com.base.modules.wms.busi.webapi.entity.ApiPostPage;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.importpage.BusiWorkVo;
import com.base.modules.wms.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.util.lwutil.constant.ReqTypeConstant.REQ_TYPE_PLD;
import static com.base.common.util.lwutil.constant.ReqTypeConstant.REQ_TYPE_SGTLD;

/**
 * @Description: 加工主表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "产业出荷状态报表")
@RestController
@RequestMapping("/busi/SxPmzChzt")
@Slf4j
public class SxPmzChztsController {


    @Autowired
    ISxpmzChztsService iSxpmzChztsService;

    @Autowired
    IBusiImBoxService iBusiImBoxService;
    @Autowired
    IBusiTaskImService iBusiTaskImService;
    @AutoLog(value = "产业出荷状态报表")
    @ApiOperation(value = "产业出荷状态报表", notes = "产业出荷状态报表")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(SXPMZCHZTS sxpmzchzts,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<SXPMZCHZTS> queryWrapper = QueryGenerator.initQueryWrapper(sxpmzchzts, req.getParameterMap());
        Page<SXPMZCHZTS> page = new Page<SXPMZCHZTS>(pageNo, pageSize);
        IPage<SXPMZCHZTS> pageList = iSxpmzChztsService.page(page, queryWrapper);

        for (SXPMZCHZTS record : pageList.getRecords()) {
            // 查询未装箱的任务
            LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getExpressNo,record.getQuery01());
            busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
            busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus,CommonConstantLW.TASK_STATUS_WWC_EN);
            busiTaskImLambdaQueryWrapper.select(BusiTaskIm::getImBatchNo);
            busiTaskImLambdaQueryWrapper.groupBy(BusiTaskIm::getImBatchNo);
            List<BusiTaskIm> Wlist = iBusiTaskImService.list(busiTaskImLambdaQueryWrapper);
            List<String> collect = Wlist.stream().map(BusiTaskIm::getImBatchNo).collect(Collectors.toList());
            String join = String.join(",", collect);

            LambdaQueryWrapper<BusiImBox> busiImBoxLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiImBoxLambdaQueryWrapper.in(BusiImBox::getCharg, Arrays.asList(join.split(",")));
            busiImBoxLambdaQueryWrapper.eq(BusiImBox::getAttr1,"SXbaocaikouchu");
            List<BusiImBox> BusiImBoxlist1 = iBusiImBoxService.list(busiImBoxLambdaQueryWrapper);


            Map<String, List<BusiImBox>> groupedMap = BusiImBoxlist1.stream()
                .collect(Collectors.groupingBy(BusiImBox::getCharg));
            int WX=0;
            for (Map.Entry<String, List<BusiImBox>> mentry : groupedMap.entrySet()) {
                List<BusiImBox> value = mentry.getValue();
                if(value.size() == 1){
                    BusiImBox busiImBox = value.get(0);
                    if ("X".equals(busiImBox.getDrbs())){
                        WX++;
                    }
                }
            }

            // 查询已装箱的任务
            LambdaQueryWrapper<BusiTaskIm> yQueryWrapper = new LambdaQueryWrapper<>();
            yQueryWrapper.eq(BusiTaskIm::getExpressNo,record.getQuery01());
            yQueryWrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
            yQueryWrapper.eq(BusiTaskIm::getTaskStatus,CommonConstantLW.TASK_STATUS_YWC_EN);
            busiTaskImLambdaQueryWrapper.select(BusiTaskIm::getImBatchNo);
            busiTaskImLambdaQueryWrapper.groupBy(BusiTaskIm::getImBatchNo);
            List<BusiTaskIm> Ylist = iBusiTaskImService.list(yQueryWrapper);
            List<String> collect2 = Ylist.stream().map(BusiTaskIm::getImBatchNo).collect(Collectors.toList());
            String join2 = String.join( ",",collect2);

            LambdaQueryWrapper<BusiImBox> ybusiImBoxLambdaQueryWrapper = new LambdaQueryWrapper<>();
            ybusiImBoxLambdaQueryWrapper.in(BusiImBox::getCharg, Arrays.asList(join2.split(",")));
            ybusiImBoxLambdaQueryWrapper.eq(BusiImBox::getAttr1,"SXbaocaikouchu");
            List<BusiImBox> BusiImBoxlist2 = iBusiImBoxService.list(ybusiImBoxLambdaQueryWrapper);


            Map<String, List<BusiImBox>> groupedMap2 = BusiImBoxlist2.stream()
                    .collect(Collectors.groupingBy(BusiImBox::getCharg));
            int Yx=0;
            for (Map.Entry<String, List<BusiImBox>> mentry : groupedMap2.entrySet()) {
                List<BusiImBox> value = mentry.getValue();
                if(value.size() == 1){
                    BusiImBox busiImBox = value.get(0);
                    if ("X".equals(busiImBox.getDrbs())){
                        Yx++;
                    }
                }
            }
            record.setQuery12(String.valueOf(Yx));
            record.setQuery13(String.valueOf(WX));
        }
        return Result.OK(pageList);
    }



    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, SXPMZCHZTS sxpmzchzts) {
        QueryWrapper<SXPMZCHZTS> queryWrapper = QueryGenerator.initQueryWrapper(sxpmzchzts, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        //Step.2 获取导出数据
        List<SXPMZCHZTS> queryList = iSxpmzChztsService.list(queryWrapper);
        for (SXPMZCHZTS record : queryList) {
            // 查询未装箱的任务
            LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getExpressNo,record.getQuery01());
            busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
            busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus,CommonConstantLW.TASK_STATUS_WWC_EN);
            busiTaskImLambdaQueryWrapper.select(BusiTaskIm::getImBatchNo);
            busiTaskImLambdaQueryWrapper.groupBy(BusiTaskIm::getImBatchNo);
            List<BusiTaskIm> Wlist = iBusiTaskImService.list(busiTaskImLambdaQueryWrapper);
            List<String> collect = Wlist.stream().map(BusiTaskIm::getImBatchNo).collect(Collectors.toList());
            String join = String.join(",", collect);

            LambdaQueryWrapper<BusiImBox> busiImBoxLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiImBoxLambdaQueryWrapper.in(BusiImBox::getCharg, Arrays.asList(join.split(",")));
            busiImBoxLambdaQueryWrapper.eq(BusiImBox::getAttr1,"SXbaocaikouchu");
            List<BusiImBox> BusiImBoxlist1 = iBusiImBoxService.list(busiImBoxLambdaQueryWrapper);


            Map<String, List<BusiImBox>> groupedMap = BusiImBoxlist1.stream()
                    .collect(Collectors.groupingBy(BusiImBox::getCharg));
            int WX=0;
            for (Map.Entry<String, List<BusiImBox>> mentry : groupedMap.entrySet()) {
                List<BusiImBox> value = mentry.getValue();
                if(value.size() == 1){
                    BusiImBox busiImBox = value.get(0);
                    if ("X".equals(busiImBox.getDrbs())){
                        WX++;
                    }
                }
            }

            // 查询已装箱的任务
            LambdaQueryWrapper<BusiTaskIm> yQueryWrapper = new LambdaQueryWrapper<>();
            yQueryWrapper.eq(BusiTaskIm::getExpressNo,record.getQuery01());
            yQueryWrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
            yQueryWrapper.eq(BusiTaskIm::getTaskStatus,CommonConstantLW.TASK_STATUS_YWC_EN);
            busiTaskImLambdaQueryWrapper.select(BusiTaskIm::getImBatchNo);
            busiTaskImLambdaQueryWrapper.groupBy(BusiTaskIm::getImBatchNo);
            List<BusiTaskIm> Ylist = iBusiTaskImService.list(yQueryWrapper);
            List<String> collect2 = Ylist.stream().map(BusiTaskIm::getImBatchNo).collect(Collectors.toList());
            String join2 = String.join( ",",collect2);

            LambdaQueryWrapper<BusiImBox> ybusiImBoxLambdaQueryWrapper = new LambdaQueryWrapper<>();
            ybusiImBoxLambdaQueryWrapper.in(BusiImBox::getCharg, Arrays.asList(join2.split(",")));
            ybusiImBoxLambdaQueryWrapper.eq(BusiImBox::getAttr1,"SXbaocaikouchu");
            List<BusiImBox> BusiImBoxlist2 = iBusiImBoxService.list(ybusiImBoxLambdaQueryWrapper);


            Map<String, List<BusiImBox>> groupedMap2 = BusiImBoxlist2.stream()
                    .collect(Collectors.groupingBy(BusiImBox::getCharg));
            int Yx=0;
            for (Map.Entry<String, List<BusiImBox>> mentry : groupedMap2.entrySet()) {
                List<BusiImBox> value = mentry.getValue();
                if(value.size() == 1){
                    BusiImBox busiImBox = value.get(0);
                    if ("X".equals(busiImBox.getDrbs())){
                        Yx++;
                    }
                }
            }
            record.setQuery12(String.valueOf(Yx));
            record.setQuery13(String.valueOf(WX));
        }
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "序列号库存");
        mv.addObject(NormalExcelConstants.CLASS, SXPMZCHZTS.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("序列号库存", "导出人:" + sysUser.getRealname(), "序列号库存"));
        mv.addObject(NormalExcelConstants.DATA_LIST, queryList);
        return mv;
    }
}
