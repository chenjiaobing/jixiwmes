package com.base.modules.wms.print.controller;


import com.alibaba.fastjson.JSONObject;
import com.aliyun.oss.common.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseSupBinItem;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseSupBinItemService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.pdaapi.entity.ApiResultEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.print.entity.*;
import com.base.modules.wms.print.service.IPrintLogService;
import com.base.modules.wms.print.service.IPrintServerService;
import com.base.modules.wms.print.service.IPrintTempDetailService;
import com.base.modules.wms.print.service.IPrintTempService;
import com.base.modules.wms.util.WmsBuisUtil;
import com.base.modules.wms.util.WmsCheckUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsPrintUtil;
import com.xkcoding.http.HttpUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 打印接口
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "打印管理")
@RestController
@RequestMapping("/base/print")
@Slf4j
public class ApiPrintController {
    @Autowired
    private IBusiImService busiImService;
    @Autowired
    private IBusiImInfoService busiImInfoService;
    @Autowired
    private IBusiCarSeqService busiCarSeqService;

    @Autowired
    private IPrintServerService printServerService;

    @Autowired
    private IPrintTempService printTempService;
    @Autowired
    private IPrintTempDetailService printTempDetailService;

    @Autowired
    private IBusiTaskImHisService busiTaskImHisServic;
    @Autowired
    private IPrintLogService printLogService;
    @Autowired
    private IBusiTaskImHisService taskImHisService;
    @Autowired
    private WmsPrintUtil wmsPrintUtil;
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBusiOmService busiOmService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBaseSupBinItemService supBinItemService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBusiWorkService workService;
    @Autowired
    private IBusiProcessInfoService processInfoService;
    @Autowired
    private IBusiWorkInfoService workInfoService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBusiDayPlanService busiDayPlanService;

    @Autowired
    private IBaseGoodsService baseGoodsService;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    /**
     * 设备调用，扫描通知
     *
     * @return
     */
    @AutoLog(value = "获取打印数据-获取打印数据")
    @ApiOperation(value = "获取打印数据-获取打印数据", notes = "获取打印数据-获取打印数据")
    @GetMapping(value = "/getPrintData")
    public Result<?> getPrintData(@RequestParam("printType") String printType,
                                  @RequestParam(value = "dataId", required = false) String dataId,
                                  @RequestParam(value = "type", required = false) String type,
                                  @RequestParam(value = "tempNo",required = false) String tempNo,
                                  HttpServletRequest req) {
        log.info("获取打印数据；printType：{},dataId:{},req:{}", printType, dataId, req);
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String username = sysUser.getUsername();
        PrintVO PrintVO = new PrintVO();
        if ("test".equals(printType)) {
            PrintVO = getTestdata();
        }
        if (CommonConstant.TASK_TYPE_NARU.equals(printType)) {//入库单  busi_im
            PrintVO = getBusiIm(printType,dataId);
        }
        if (CommonConstant.TASK_TYPE_OM.equals(printType)) {//出库单  busi_om
            PrintVO = getBusiOm(printType,dataId);
        }
        if (CommonConstant.TASK_TYPE_RUKU.equals(printType)) {//入库回执打印
            PrintVO = getBusiRuku(printType,dataId);
        }
        if (CommonConstant.TASK_TYPE_JIAGONG.equals(printType)) {//打印加工单
            PrintVO = getBusiJiagong(printType,dataId);
        }
        if (CommonConstant.TASK_TYPE_GONGYI.equals(printType)) {//打印工艺单
            PrintVO = getBusiGongyi(printType,dataId);
        }
        if (Arrays.asList(CommonConstant.PRINT_TASK_TYPE_ALL.split(BASE_SYMBOL_DOT)).contains(printType)) {//移动打印
            return Result.OK(getBusiFanBao1(username,printType,dataId));
        }
        if (CommonConstant.TASK_TYPE_PRINT_PC.equals(printType)) {//移动打印
            return Result.OK(getPrintImBox(username,type,dataId));
        }
        if (CommonConstant.TASK_TYPE_ZDXQ.equals(printType)) {//账单打印
            return Result.OK(getBusizdxq(username,printType,dataId));
        }
        if (CommonConstant.PRINT_TYPE_COMM_RFID.equals(printType)) {//rfid打印
            return Result.OK(printRfid(username,dataId,tempNo));
        }
        if (CommonConstant.TASK_TYPE_ECFJ.equals(printType)) { //二次分拣打印
            return Result.OK(getBusiDayPlan(printType,dataId));
        }
        return Result.OK(PrintVO);
    }

    private Object printRfid(String username, String dataId,String tempNo) {
        if (!StringUtils.isNullOrEmpty(dataId)){
            String[] split = dataId.split(BASE_SYMBOL_DOT);
            for (String id : split) {
                wmsPrintUtil.printByHttpOrTcp(username,tempNo,id);
            }
        }
        return "打印成功";
    }

    protected PrintVO getBusiIm(String printType,String dataId) {
        PrintVO PrintVO = new PrintVO();
        //获取数据
        LambdaQueryWrapper<BusiIm> eq = Wrappers.<BusiIm>lambdaQuery().eq(BusiIm::getImNo, dataId);
        BusiIm busiIm = busiImService.getOne(eq, false);
        List<BusiImInfo> busiImInfoList = busiImInfoService.selectByMainId(busiIm.getImNo());
        Integer printNum = busiIm.getPrintNum() != null ? busiIm.getPrintNum() : 0;
        printNum++;
        busiIm.setPrintNum(printNum);
        busiImService.updateById(busiIm);
//        LambdaQueryWrapper<BusiCarSeq> eqcar = Wrappers.<BusiCarSeq>lambdaQuery().eq(BusiCarSeq::getLinkNo, dataId);
//        BusiCarSeq busiCarSeq = busiCarSeqService.getOne(eqcar,false);
        String priority = busiIm.getPriority() != null ? busiIm.getPriority() : "0";
        String s = sysDictService.queryDictTextByKey("priority_level",priority);

        //标题赋值
        PrintVO.setDocTitle("入库单");
        PrintVO.setDocStatus(String.format("优先级:%s", s));
        PrintVO.setQrContent(String.format("%s", busiIm.getImNo()));
        PrintVO.setDocWidth("800px");
        PrintVO.setDocHeight("600px");
        //标题列表
        List<HeaderVO> HeaderVOList = new ArrayList<>();
        for (int i = 0; i <= 2; i++) {
            String content = "";
            HeaderVO HeaderVO = new HeaderVO();
            HeaderVO.setHeaderStyle("font-size: 14pt");
            if (i == 0) {
                String formatstr = "入库单号：%s    客户：%s    仓库：%s  ";
//                String orderTypeText = sysDictService.queryDictTextByKey("order_type", busiIm.getOrderType());
                content = String.format(formatstr, busiIm.getImNo(),  busiIm.getSupplierCode()+"-"+busiIm.getSupplierName(),busiIm.getWarehouseCode()!=null?busiIm.getWarehouseCode():"",formatstr);
                HeaderVO.setHeaderContent(content);
            }
            if (i == 1) {
                String formatstr = "司机联系方式：%s   车牌号：%s   预约到达时间：%s ";
                content = String.format(formatstr,busiIm.getDriverTel()!=null?busiIm.getDriverTel():"", busiIm.getCarNo()!=null?busiIm.getCarNo():"",
                        DateUtils.date2Str(busiIm.getExpectTime(),DateUtils.datetimeFormat.get()));
                HeaderVO.setHeaderContent(content);
            }
            if (i == 2) {
                String formatstr = "理货维度： %s     备注：%s ";
                content = String.format(formatstr, busiIm.getTallyType()!=null?busiIm.getTallyType():"", busiIm.getRemark()!=null?busiIm.getRemark():"");
                HeaderVO.setHeaderContent(content);
            }
            HeaderVO.setHeaderStyle("");
            HeaderVOList.add(HeaderVO);
        }
         //表头标题列表
        List<TableHeader> TableHeaderList = new ArrayList<>();
        for (int i = 0; i <= 9; i++) {
            TableHeader TableHeader = new TableHeader();
            TableHeader.setDataIndex("query0" + i);
            if (i == 0) {
                TableHeader.setHeaderContent("序号");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 1) {
                TableHeader.setHeaderContent("货品ID");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 2) {
                TableHeader.setHeaderContent("条形码");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 3) {
                TableHeader.setHeaderContent("货品名称");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 4) {
                TableHeader.setHeaderContent("数量");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 5) {
                TableHeader.setHeaderContent("单位");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
//            if (i == 5) {
//                TableHeader.setHeaderContent("批次");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("否");
//            }
//            if (i == 5) {
//                TableHeader.setHeaderContent("配送区域");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("否");
//            }
            if (i == 6) {
                TableHeader.setHeaderContent("预占托盘");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
//            if (i == 7) {
//                TableHeader.setHeaderContent("预占仓位");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("否");
//            }
            if (i == 7) {
                TableHeader.setHeaderContent("备注");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 8) {
                TableHeader.setHeaderContent("库存组");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 9) {
                TableHeader.setHeaderContent("二维码");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("是");
            }
            TableHeaderList.add(TableHeader);
        }
        PrintVO.setTableHeaderList(TableHeaderList);
        //表内容
        List<TableRow> TableRowList = new ArrayList<>();
        int i= 0;
        BigDecimal tpcount = new BigDecimal("0");
        for (BusiImInfo busiImInfo : busiImInfoList) {
            TableRow TableRow = new TableRow();
            TableRow.setRowNum(Integer.toString(i));
            List<TableContent> TableContentList = new ArrayList<>();
            for (int j = 0; j <= 9; j++) {
                TableContent TableContent = new TableContent();
                TableContent.setColumNum(Integer.toString(j));
                TableContent.setTableStyle("font-size: 10pt");
                if(j==0){
                    TableContent.setTableContent(Integer.toString(i));
                }
                if(j==1){
                    TableContent.setTableContent(busiImInfo.getMaterialCode());
                }
                if(j==2){
                    LambdaQueryWrapper<BaseGoods> qw2 = new LambdaQueryWrapper<>();
                    qw2.eq(BaseGoods::getMaterialCode,busiImInfo.getMaterialCode());
                    BaseGoods baseGoods = baseGoodsService.getOne(qw2);
                    TableContent.setTableContent(baseGoods.getBarCode());
                }
                if(j==3){
                    TableContent.setTableContent(busiImInfo.getMaterialName());
                }
                if(j==4){
                    TableContent.setTableContent(busiImInfo.getPlanNum().toString());
                }
                if(j==5){
                    TableContent.setTableContent(busiImInfo.getUnit());
                }
//                if(j==5){
//                    TableContent.setTableContent(busiImInfo.getBatchNo());
//                }
                if(j==6){
                    try{
                        BigDecimal tpsum = wmsPrintUtil.countTpsum(busiIm.getWarehouseCode(),"200",busiImInfo.getMaterialCode(),busiIm.getSupplierCode(),busiImInfo.getPlanNum());
                        TableContent.setTableContent(tpsum.toString());
                        tpcount = tpcount.add(tpsum);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }
                if(j==7){
                    TableContent.setTableContent(busiImInfo.getRemark());
                }
                String text = sysDictService.getTextByCode("im_Goods_Type",busiImInfo.getImMaterialType());
                if(j==8){
                    TableContent.setTableContent(text);
                }
                if(j==9){
                    TableContent.setTableContent(busiImInfo.getMaterialCode());
                }
                TableContent.setDataIndex("query0" + j);
                TableContentList.add(TableContent);
            }
            TableRow.setTableContentList(TableContentList);
            TableRowList.add(TableRow);
            i++;
        }

        String content = "";
        HeaderVO HeaderVO = new HeaderVO();
        HeaderVO.setHeaderStyle("font-size: 14pt");
        String formatstr = "储位：签约： %s   已占用：%s   预占：%s     预计超出：%s";

        int supBinFullNum = 0;
        if (!wmsCheckUtil.getProdLw()) {
            supBinFullNum = stockService.getBinIsFull(busiIm.getWarehouseCode(),busiIm.getSupplierCode());
        }else{
            supBinFullNum = stockService.getBinIsFull1(busiIm.getWarehouseCode(),busiIm.getSupplierCode());
        }
        LambdaQueryWrapper<BaseSupBinItem> qwGys = new LambdaQueryWrapper<>();
        qwGys.eq(BaseSupBinItem::getSupplyNo,busiIm.getSupplierCode());
        int binSum = supBinItemService.count(qwGys);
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
        content = String.format(formatstr, qycw,yzhycw,yzhcw,yjcccw);
        HeaderVO.setHeaderContent(content);
        HeaderVO.setHeaderStyle("");
        HeaderVOList.add(HeaderVO);

        PrintVO.setHeaderVOList(HeaderVOList);

        PrintVO.setTableRowList(TableRowList);
        //按钮列表
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<FooterButton> FooterButtonList = getPrintBtnList(user.getUsername(),printType,dataId);

        PrintVO.setFooterButtonList(FooterButtonList);
        return PrintVO;
    }


    protected PrintVO getBusiOm(String printType,String dataId) {
        PrintVO PrintVO = new PrintVO();
        //获取数据
        LambdaQueryWrapper<BusiOm> eq = Wrappers.<BusiOm>lambdaQuery().eq(BusiOm::getOmNo, dataId);
        BusiOm busiOm = busiOmService.getOne(eq, false);
        List<BusiOmInfo> busiOmInfoList = omInfoService.selectByMainId(busiOm.getOmNo());

        Integer printNum = busiOm.getPrintNum() != null ? busiOm.getPrintNum() : 0;
        printNum++;
        busiOm.setPrintNum(printNum);
        busiOmService.updateById(busiOm);
//        LambdaQueryWrapper<BusiCarSeq> eqcar = Wrappers.<BusiCarSeq>lambdaQuery().eq(BusiCarSeq::getLinkNo, dataId);
//        BusiCarSeq busiCarSeq = busiCarSeqService.getOne(eqcar,false);

        //标题赋值
        PrintVO.setDocTitle(String.format("%s-%s-%s", busiOm.getOmNo(), busiOm.getCreateBy(), DateUtils.date2Str(busiOm.getCreateTime(),DateUtils.datetimeFormat.get()) ));
        PrintVO.setDocStatus(String.format("优先级:%s", busiOm.getPriority() != null ? busiOm.getPriority() : "0"));
        PrintVO.setQrContent(String.format("%s", busiOm.getOmNo()));
        PrintVO.setDocWidth("800px");
        PrintVO.setDocHeight("600px");
        //标题列表
        List<HeaderVO> HeaderVOList = new ArrayList<>();
        for (int i = 0; i <= 2; i++) {
            String content = "";
            HeaderVO HeaderVO = new HeaderVO();
            HeaderVO.setHeaderStyle("font-size: 14pt");
            if (i == 0) {
                String formatstr = "计划编号：%s     出库类型：%s       仓库编号：%s  ";
                String orderTypeText = sysDictService.queryDictTextByKey("order_type_all", busiOm.getOmType());
                String planId = busiOm.getPlanId() != null ? busiOm.getPlanId() : "";
                content = String.format(formatstr, planId, orderTypeText, busiOm.getWarehouseCode());
                HeaderVO.setHeaderContent(content);
            }
            if (i == 1) {
                String formatstr = "下达人：%s      下达时间：%s";
                String planUser = busiOm.getPlanUser() != null ? busiOm.getPlanUser() : "";
                content = String.format(formatstr, planUser, DateUtils.date2Str(busiOm.getPlanTime(),DateUtils.datetimeFormat.get()));
                HeaderVO.setHeaderContent(content);
            }
            if (i == 2) {
                String formatstr = "要求交货时间： %s     备注：%s ";
                String remark = busiOm.getRemark() != null ? busiOm.getRemark() : "";
                content = String.format(formatstr, DateUtils.date2Str(busiOm.getEndTime(),DateUtils.datetimeFormat.get()), remark);
                HeaderVO.setHeaderContent(content);
            }
            HeaderVO.setHeaderStyle("");
            HeaderVOList.add(HeaderVO);
        }
        PrintVO.setHeaderVOList(HeaderVOList);
        //表头标题列表
        List<TableHeader> TableHeaderList = new ArrayList<>();
        for (int i = 0; i <= 10; i++) {
            TableHeader TableHeader = new TableHeader();
            TableHeader.setDataIndex("query0" + i);
            if (i == 0) {
                TableHeader.setHeaderContent("序号");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 1) {
                TableHeader.setHeaderContent("物料件号");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 2) {
                TableHeader.setHeaderContent("物料名称");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 3) {
                TableHeader.setHeaderContent("供应商编码");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 4) {
                TableHeader.setHeaderContent("供应商名称");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 5) {
                TableHeader.setHeaderContent("数量");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 6) {
                TableHeader.setHeaderContent("单位");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 7) {
                TableHeader.setHeaderContent("批次");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
//            if (i == 5) {
//                TableHeader.setHeaderContent("配送区域");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("否");
//            }
            if (i == 8) {
                TableHeader.setHeaderContent("预占托盘");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
//            if (i == 7) {
//                TableHeader.setHeaderContent("预占仓位");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("否");
//            }
            if (i == 9) {
                TableHeader.setHeaderContent("备注");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 10) {
                TableHeader.setHeaderContent("二维码");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("是");
            }
            TableHeaderList.add(TableHeader);
        }
        PrintVO.setTableHeaderList(TableHeaderList);
        //表内容
        List<TableRow> TableRowList = new ArrayList<>();
        int i= 0;
        for (BusiOmInfo busiOmInfo : busiOmInfoList) {
            TableRow TableRow = new TableRow();
            TableRow.setRowNum(Integer.toString(i));
            List<TableContent> TableContentList = new ArrayList<>();
            BigDecimal tpcount = new BigDecimal("0");
            for (int j = 0; j <= 10; j++) {
                TableContent TableContent = new TableContent();
                TableContent.setColumNum(Integer.toString(j));
                TableContent.setTableStyle("font-size: 10pt");
                if(j==0){
                    TableContent.setTableContent(Integer.toString(i));
                }
                if(j==1){
                    TableContent.setTableContent(busiOmInfo.getMaterialCode());
                }
                if(j==2){
                    TableContent.setTableContent(busiOmInfo.getMaterialName());
                }
                if(j==3){
                    TableContent.setTableContent(busiOmInfo.getSupplierCode());
                }
                if(j==4){
                    TableContent.setTableContent(busiOmInfo.getSupplierName());
                }
                if(j==5){
                    TableContent.setTableContent(busiOmInfo.getPlanNum().toString());
                }
                if(j==6){
                    TableContent.setTableContent(busiOmInfo.getUnit());
                }
                if(j==7){
                    TableContent.setTableContent(busiOmInfo.getBatchNo());
                }
                if(j==8){
                    try{
                        BigDecimal tpsum = wmsPrintUtil.countTpsum(busiOm.getWarehouseCode(),"200",busiOmInfo.getMaterialCode(),busiOmInfo.getSupplierCode(),busiOmInfo.getPlanNum());
                        TableContent.setTableContent(tpsum.toString());
                        tpcount = tpcount.add(tpsum);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }

                if(j==9){
                    TableContent.setTableContent(busiOmInfo.getRemark());
                }
                if(j==10){
                    TableContent.setTableContent(busiOmInfo.getMaterialCode());
                }

                TableContent.setDataIndex("query0" + j);
                TableContentList.add(TableContent);
            }
            TableRow.setTableContentList(TableContentList);
            TableRowList.add(TableRow);
            i++;
        }
        PrintVO.setTableRowList(TableRowList);
        //按钮列表
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<FooterButton> FooterButtonList = getPrintBtnList(user.getUsername(),printType,dataId);

        PrintVO.setFooterButtonList(FooterButtonList);
        return PrintVO;
    }

    protected List<PrintVO> getBusiDayPlan(String printType,String dataId) {
        List<PrintVO> PrintVOlist = new ArrayList<>();
        //查询源计划数据
        LambdaQueryWrapper<BusiDayPlan> busiDayPlanQw = new LambdaQueryWrapper<>();
        busiDayPlanQw.eq(BusiDayPlan::getBcNo,dataId);
        busiDayPlanQw.groupBy(BusiDayPlan::getOmsOrderid);
        List<BusiDayPlan> list = busiDayPlanService.list(busiDayPlanQw);
        //获取数据
        LambdaQueryWrapper<BusiOm> eq = Wrappers.<BusiOm>lambdaQuery().eq(BusiOm::getOmNo, dataId);
        BusiOm busiOm = busiOmService.getOne(eq, false);
        for (BusiDayPlan busiDayPlan : list) {
            PrintVO PrintVO = new PrintVO();
            LambdaQueryWrapper<BusiDayPlan> busiDayPlanqw = new LambdaQueryWrapper();
            busiDayPlanqw.eq(BusiDayPlan::getBcNo,dataId);
            busiDayPlanqw.eq(BusiDayPlan::getOmsOrderid,busiDayPlan.getOmsOrderid());
            List<BusiDayPlan> busiDayPlanList = busiDayPlanService.list(busiDayPlanqw);

            Integer printNum = busiOm.getPrintNum() != null ? busiOm.getPrintNum() : 0;
            printNum++;
            busiOm.setPrintNum(printNum);
            busiOmService.updateById(busiOm);
//        LambdaQueryWrapper<BusiCarSeq> eqcar = Wrappers.<BusiCarSeq>lambdaQuery().eq(BusiCarSeq::getLinkNo, dataId);
//        BusiCarSeq busiCarSeq = busiCarSeqService.getOne(eqcar,false);

            //标题赋值
            PrintVO.setDocTitle(String.format("%s-%s-%s", busiOm.getOmNo(), busiOm.getCreateBy(), DateUtils.date2Str(busiOm.getCreateTime(),DateUtils.datetimeFormat.get()) ));
            PrintVO.setDocStatus(String.format("优先级:%s", busiOm.getPriority() != null ? busiOm.getPriority() : "0"));
            PrintVO.setQrContent(String.format("%s", busiOm.getOmNo()));
            PrintVO.setDocWidth("800px");
            PrintVO.setDocHeight("600px");
            //标题列表
            List<HeaderVO> HeaderVOList = new ArrayList<>();
            for (int i = 0; i <= 2; i++) {
                String content = "";
                HeaderVO HeaderVO = new HeaderVO();
                HeaderVO.setHeaderStyle("font-size: 14pt");
                if (i == 0) {
                    String formatstr = "计划编号：%s     出库类型：%s       仓库编号：%s       oms订单号：%s                篮子号：%s";
                    String orderTypeText = sysDictService.queryDictTextByKey("order_type_all", busiOm.getOmType());
                    String planId = busiOm.getPlanId() != null ? busiOm.getPlanId() : "";
                    content = String.format(formatstr, planId, orderTypeText, busiOm.getWarehouseCode(), busiDayPlan.getOmsOrderid(),busiDayPlan.getBasketNo());
                    HeaderVO.setHeaderContent(content);
                }
                if (i == 1) {
                    String formatstr = "下达人：%s      下达时间：%s";
                    String planUser = busiOm.getPlanUser() != null ? busiOm.getPlanUser() : "";
                    content = String.format(formatstr, planUser, DateUtils.date2Str(busiOm.getPlanTime(),DateUtils.datetimeFormat.get()));
                    HeaderVO.setHeaderContent(content);
                }
                if (i == 2) {
                    String formatstr = "要求交货时间： %s     备注：%s ";
                    String remark = busiOm.getRemark() != null ? busiOm.getRemark() : "";
                    content = String.format(formatstr, DateUtils.date2Str(busiOm.getEndTime(),DateUtils.datetimeFormat.get()), remark);
                    HeaderVO.setHeaderContent(content);
                }
                HeaderVO.setHeaderStyle("");
                HeaderVOList.add(HeaderVO);
            }
            PrintVO.setHeaderVOList(HeaderVOList);
            //表头标题列表
            List<TableHeader> TableHeaderList = new ArrayList<>();
            for (int i = 0; i <= 8; i++) {
                TableHeader TableHeader = new TableHeader();
                TableHeader.setDataIndex("query0" + i);
                if (i == 0) {
                    TableHeader.setHeaderContent("序号");
                    TableHeader.setHeaderStyle("font-size: 12pt");
                    TableHeader.setIsQrcode("否");
                }
                if (i == 1) {
                    TableHeader.setHeaderContent("物料件号");
                    TableHeader.setHeaderStyle("font-size: 12pt");
                    TableHeader.setIsQrcode("否");
                }
                if (i == 2) {
                    TableHeader.setHeaderContent("物料名称");
                    TableHeader.setHeaderStyle("font-size: 12pt");
                    TableHeader.setIsQrcode("否");
                }
                if (i == 3) {
                    TableHeader.setHeaderContent("供应商编码");
                    TableHeader.setHeaderStyle("font-size: 12pt");
                    TableHeader.setIsQrcode("否");
                }
                if (i == 4) {
                    TableHeader.setHeaderContent("供应商名称");
                    TableHeader.setHeaderStyle("font-size: 12pt");
                    TableHeader.setIsQrcode("否");
                }
                if (i == 5) {
                    TableHeader.setHeaderContent("数量");
                    TableHeader.setHeaderStyle("font-size: 12pt");
                    TableHeader.setIsQrcode("否");
                }
                if (i == 6) {
                    TableHeader.setHeaderContent("单位");
                    TableHeader.setHeaderStyle("font-size: 12pt");
                    TableHeader.setIsQrcode("否");
                }
       /*         if (i == 7) {
                    TableHeader.setHeaderContent("批次");
                    TableHeader.setHeaderStyle("font-size: 12pt");
                    TableHeader.setIsQrcode("否");
                }*/
//            if (i == 5) {
//                TableHeader.setHeaderContent("配送区域");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("否");
//            }
    /*            if (i == 7) {
                    TableHeader.setHeaderContent("预占托盘");
                    TableHeader.setHeaderStyle("font-size: 12pt");
                    TableHeader.setIsQrcode("否");
                }*/
//            if (i == 7) {
//                TableHeader.setHeaderContent("预占仓位");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("否");
//            }
                if (i == 7) {
                    TableHeader.setHeaderContent("备注");
                    TableHeader.setHeaderStyle("font-size: 12pt");
                    TableHeader.setIsQrcode("否");
                }
                if (i == 8) {
                    TableHeader.setHeaderContent("条码");
                    TableHeader.setHeaderStyle("font-size: 12pt");
                    TableHeader.setIsQrcode("是");
                }
                TableHeaderList.add(TableHeader);
            }
            PrintVO.setTableHeaderList(TableHeaderList);
            //表内容
            List<TableRow> TableRowList = new ArrayList<>();
            int i= 0;
            for (BusiDayPlan dayPlan : busiDayPlanList) {
                //查询物料条码
                LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
                qw.eq(BaseGoods::getMaterialCode,dayPlan.getPartCode());
                BaseGoods baseGoods = baseGoodsService.getOne(qw);
                TableRow TableRow = new TableRow();
                TableRow.setRowNum(Integer.toString(i));
                List<TableContent> TableContentList = new ArrayList<>();
                BigDecimal tpcount = new BigDecimal("0");
                for (int j = 0; j <= 8; j++) {
                    TableContent TableContent = new TableContent();
                    TableContent.setColumNum(Integer.toString(j));
                    TableContent.setTableStyle("font-size: 10pt");
                    if(j==0){
                        TableContent.setTableContent(Integer.toString(i));
                    }
                    if(j==1){
                        TableContent.setTableContent(baseGoods.getBarCode());
                    }
                    if(j==2){
                        TableContent.setTableContent(dayPlan.getPartName());
                    }
                    if(j==3){
                        TableContent.setTableContent(dayPlan.getSupCusCode());
                    }
                    if(j==4){
                        TableContent.setTableContent(dayPlan.getSupCusName());
                    }
                    if(j==5){
                        TableContent.setTableContent(dayPlan.getNum().toString());
                    }
                    if(j==6){
                        TableContent.setTableContent(dayPlan.getMeaUnit());
                    }
                    /*if(j==7){
                        TableContent.setTableContent(busiOmInfo.getBatchNo());
                    }*/
                   /* if(j==8){
                        try{
                            BigDecimal tpsum = wmsPrintUtil.countTpsum(busiOm.getWarehouseCode(),"200",busiOmInfo.getMaterialCode(),busiOmInfo.getSupplierCode(),busiOmInfo.getPlanNum());
                            TableContent.setTableContent(tpsum.toString());
                            tpcount = tpcount.add(tpsum);
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }*/

                    if(j==7){
                        TableContent.setTableContent(dayPlan.getRemark());
                    }
                    if(j==8){
                        TableContent.setTableContent(baseGoods.getBarCode());
                    }
                    TableContent.setDataIndex("query0" + j);
                    TableContentList.add(TableContent);
                }
                TableRow.setTableContentList(TableContentList);
                TableRowList.add(TableRow);
                i++;
            }
            PrintVO.setTableRowList(TableRowList);
            //按钮列表
            LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            List<FooterButton> FooterButtonList = getPrintBtnList(user.getUsername(),printType,dataId);
            PrintVO.setFooterButtonList(FooterButtonList);
            PrintVOlist.add(PrintVO);
        }
        return PrintVOlist;
    }



    protected PrintVO getBusiJiagong(String printType,String dataId) {
        PrintVO PrintVO = new PrintVO();
        //获取数据
        BusiWork work = workService.getById(dataId);
        List<BusiWorkInfo> workInfos = workInfoService.selectByMainId(work.getWorkNo());

//        LambdaQueryWrapper<BusiCarSeq> eqcar = Wrappers.<BusiCarSeq>lambdaQuery().eq(BusiCarSeq::getLinkNo, dataId);
//        BusiCarSeq busiCarSeq = busiCarSeqService.getOne(eqcar,false);
//        String  sjddsj  ="";
//        try {
//            sjddsj  = DateUtils.date2Str(busiCarSeq.getCheckTime(),DateUtils.datetimeFormat.get());
//        } catch (Exception e) {
//            e.printStackTrace();
//        }

        //标题赋值
        PrintVO.setDocTitle(String.format("加工单：%s-%s-%s", work.getWorkNo(), work.getCreateBy(), DateUtils.date2Str(work.getPlanTime(),DateUtils.datetimeFormat.get()) ));
        PrintVO.setDocStatus(String.format("优先级:%s", StringUtils.isNullOrEmpty(work.getPriority()) ? "0" : work.getPriority()));
        PrintVO.setQrContent(String.format("%s", work.getWorkNo()));
        PrintVO.setDocWidth("800px");
        PrintVO.setDocHeight("600px");
        //标题列表
        List<HeaderVO> HeaderVOList = new ArrayList<>();
        for (int i = 0; i <= 2; i++) {
            String content = "";
            HeaderVO HeaderVO = new HeaderVO();
            HeaderVO.setHeaderStyle("font-size: 14pt");
            if (i == 0) {
                String formatstr = "件号：%s       名称：%s  ";
                content = String.format(formatstr, work.getWorkGoodsNo(),work.getMaterialName());
                HeaderVO.setHeaderContent(content);
            }
            if (i == 1) {
                String formatstr = "加工数量：%s   单位：%s    备注：%s ";
                content = String.format(formatstr, work.getPlanNum(),"个", StringUtils.isNullOrEmpty(work.getRemark()) ? "" : work.getRemark());
                HeaderVO.setHeaderContent(content);
            }
//            if (i == 2) {
//                String formatstr = "实际到达时间  %s    收货口： %s     超出储位： %s     备注：%s ";
//                String s = busiIm.getRemark() != null ? busiIm.getRemark() : "";
//                String s1 = busiIm.getPlatformCode() != null ? busiIm.getPlatformCode() : "";
//                String num = binService.getOverflowBinNumBySupplyNo(busiIm.getSupplierCode());
//                String s2 = num != null ? num : "0";
//                if (Integer.parseInt(s2) > 0) {
//                    s2 = "0";
//                }else{
//                    s2 = new BigDecimal(s2).negate().intValue() + "";
//                }
//                content = String.format(formatstr,sjddsj, s1,s2 , s);
//                HeaderVO.setHeaderContent(content);
//            }
            HeaderVO.setHeaderStyle("");
            HeaderVOList.add(HeaderVO);
        }
        PrintVO.setHeaderVOList(HeaderVOList);
        //表头标题列表
        List<TableHeader> TableHeaderList = new ArrayList<>();
        TableHeader tableindex = new TableHeader();
        tableindex.setDataIndex("query00");
        tableindex.setHeaderContent("序号");
        tableindex.setHeaderStyle("font-size: 12pt");
        tableindex.setIsQrcode("否");
        TableHeaderList.add(tableindex);
        TableHeader tablecode = new TableHeader();
        tablecode.setDataIndex("query07");
        tablecode.setHeaderContent("二维码");
        tablecode.setHeaderStyle("font-size: 12pt");
        tablecode.setIsQrcode("是");
        TableHeaderList.add(tablecode);
        for (int i = 1; i <= 6; i++) {
            TableHeader TableHeader = new TableHeader();
            TableHeader.setDataIndex("query0" + i);
//            if (i == 0) {
//                TableHeader.setHeaderContent("序号");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("否");
//            }
            if (i == 1) {
                TableHeader.setHeaderContent("物料件号");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 2) {
                TableHeader.setHeaderContent("物料名称");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 3) {
                TableHeader.setHeaderContent("单位");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 4) {
                TableHeader.setHeaderContent("计划数量");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 5) {
                TableHeader.setHeaderContent("供应商编码");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 6) {
                TableHeader.setHeaderContent("供应商名称");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
//            if (i == 7) {
//                TableHeader.setHeaderContent("二维码");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("是");
//            }
            TableHeaderList.add(TableHeader);
        }
        PrintVO.setTableHeaderList(TableHeaderList);
        //表内容
        List<TableRow> TableRowList = new ArrayList<>();
        int i= 0;
        for (BusiWorkInfo busiImInfo : workInfos) {
            TableRow TableRow = new TableRow();
            TableRow.setRowNum(Integer.toString(i));
            List<TableContent> TableContentList = new ArrayList<>();
            for (int j = 0; j <= 7; j++) {
                TableContent TableContent = new TableContent();
                TableContent.setColumNum(Integer.toString(j));
                TableContent.setTableStyle("font-size: 10pt");
                if(j==0){
                    TableContent.setTableContent(Integer.toString(i));
                }
                if(j==1){
                    TableContent.setTableContent(busiImInfo.getMaterialCode());
                }
                if(j==2){
                    TableContent.setTableContent(busiImInfo.getMaterialName());
                }
                if(j==3){
                    TableContent.setTableContent(busiImInfo.getUnit());
                }
                if(j==4){
                    TableContent.setTableContent(busiImInfo.getPlanNum()+ "");
                }
                if(j==5){
                    TableContent.setTableContent(busiImInfo.getSupplierCode());
                }
                if(j==6){//收货数量
                    TableContent.setTableContent(busiImInfo.getSupplierName());
                }
                if(j==7){//收货数量
                    TableContent.setTableContent(busiImInfo.getMaterialCode());
                }

                TableContent.setDataIndex("query0" + j);
                TableContentList.add(TableContent);
            }
            TableRow.setTableContentList(TableContentList);
            TableRowList.add(TableRow);
            i++;
        }
        PrintVO.setTableRowList(TableRowList);
        //按钮列表
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<FooterButton> FooterButtonList = getPrintBtnList(user.getUsername(),printType,dataId);

        PrintVO.setFooterButtonList(FooterButtonList);
        return PrintVO;
    }

    protected PrintVO getBusiGongyi(String printType,String dataId) {
        PrintVO PrintVO = new PrintVO();
        //获取数据
        BusiWork work = workService.getById(dataId);
        List<BusiProcessInfo> processInfos = processInfoService.selectByMainId(work.getWorkNo());

        //标题赋值
        PrintVO.setDocTitle(String.format("工艺单：%s-%s-%s", work.getWorkNo(), work.getCreateBy(), DateUtils.date2Str(work.getPlanTime(),DateUtils.datetimeFormat.get()) ));
        PrintVO.setDocStatus(String.format("优先级:%s", StringUtils.isNullOrEmpty(work.getPriority()) ? "0" : work.getPriority()));
        PrintVO.setQrContent(String.format("%s", work.getWorkNo()));
        PrintVO.setDocWidth("800px");
        PrintVO.setDocHeight("600px");
        //标题列表
        List<HeaderVO> HeaderVOList = new ArrayList<>();
        for (int i = 0; i <= 2; i++) {
            String content = "";
            HeaderVO HeaderVO = new HeaderVO();
            HeaderVO.setHeaderStyle("font-size: 14pt");
            if (i == 0) {
                String formatstr = "件号：%s       名称：%s  ";
                content = String.format(formatstr, work.getWorkGoodsNo(),work.getMaterialName());
                HeaderVO.setHeaderContent(content);
            }
            if (i == 1) {
                String formatstr = "加工数量：%s   单位：%s    备注：%s ";
                content = String.format(formatstr, work.getPlanNum(),"个", StringUtils.isNullOrEmpty(work.getRemark()) ? "" : work.getRemark());
                HeaderVO.setHeaderContent(content);
            }

            HeaderVO.setHeaderStyle("");
            HeaderVOList.add(HeaderVO);
        }
        PrintVO.setHeaderVOList(HeaderVOList);
        //表头标题列表
        List<TableHeader> TableHeaderList = new ArrayList<>();
        TableHeader tableindex = new TableHeader();
        tableindex.setDataIndex("query00");
        tableindex.setHeaderContent("序号");
        tableindex.setHeaderStyle("font-size: 12pt");
        tableindex.setIsQrcode("否");
        TableHeaderList.add(tableindex);
        TableHeader tablecode = new TableHeader();
        tablecode.setDataIndex("query07");
        tablecode.setHeaderContent("二维码");
        tablecode.setHeaderStyle("font-size: 12pt");
        tablecode.setIsQrcode("是");
        TableHeaderList.add(tablecode);
        for (int i = 1; i <= 6; i++) {
            TableHeader TableHeader = new TableHeader();
            TableHeader.setDataIndex("query0" + i);
            if (i == 1) {
                TableHeader.setHeaderContent("订单号");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 2) {
                TableHeader.setHeaderContent("工序");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 3) {
                TableHeader.setHeaderContent("工厂");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 4) {
                TableHeader.setHeaderContent("工作中心");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 5) {
                TableHeader.setHeaderContent("工作中心描述");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 6) {
                TableHeader.setHeaderContent("工序描述");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
//            if (i == 7) {
//                TableHeader.setHeaderContent("二维码");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("是");
//            }
//            if (i == 8) {
//                TableHeader.setHeaderContent("");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("是");
//            }
            TableHeaderList.add(TableHeader);
        }
        PrintVO.setTableHeaderList(TableHeaderList);
        //表内容
        List<TableRow> TableRowList = new ArrayList<>();
        int i= 0;
        for (BusiProcessInfo busiProcessInfo : processInfos) {
            TableRow TableRow = new TableRow();
            TableRow.setRowNum(Integer.toString(i));
            List<TableContent> TableContentList = new ArrayList<>();
            for (int j = 0; j <= 7; j++) {
                TableContent TableContent = new TableContent();
                TableContent.setColumNum(Integer.toString(j));
                TableContent.setTableStyle("font-size: 10pt");
                if(j==0){
                    TableContent.setTableContent(Integer.toString(i));
                }
                if(j==1){
                    TableContent.setTableContent(busiProcessInfo.getQuery01());
                }
                if(j==2){
                    TableContent.setTableContent(busiProcessInfo.getQuery02());
                }
                if(j==3){
                    TableContent.setTableContent(busiProcessInfo.getQuery03());
                }
                if(j==4){
                    TableContent.setTableContent(busiProcessInfo.getQuery04());
                }
                if(j==5){
                    TableContent.setTableContent(busiProcessInfo.getQuery05());
                }
                if(j==6){//收货数量
                    TableContent.setTableContent(busiProcessInfo.getQuery06());
                }
                if(j==7){//收货数量
                    TableContent.setTableContent(busiProcessInfo.getQuery07());
                }

                TableContent.setDataIndex("query0" + j);
                TableContentList.add(TableContent);
            }
            TableRow.setTableContentList(TableContentList);
            TableRowList.add(TableRow);
            i++;
        }
        PrintVO.setTableRowList(TableRowList);
        //按钮列表
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<FooterButton> FooterButtonList = getPrintBtnList(user.getUsername(),printType,dataId);

        PrintVO.setFooterButtonList(FooterButtonList);
        return PrintVO;
    }


    protected PrintVO getBusiRuku(String printType,String dataId) {
        PrintVO PrintVO = new PrintVO();
        //获取数据
        LambdaQueryWrapper<BusiIm> eq = Wrappers.<BusiIm>lambdaQuery().eq(BusiIm::getImNo, dataId);
        BusiIm busiIm = busiImService.getOne(eq, false);
        List<BusiImInfo> busiImInfoList = busiImInfoService.selectByMainId(busiIm.getImNo());

        LambdaQueryWrapper<BusiCarSeq> eqcar = Wrappers.<BusiCarSeq>lambdaQuery().eq(BusiCarSeq::getLinkNo, dataId);
        BusiCarSeq busiCarSeq = busiCarSeqService.getOne(eqcar,false);
        String  sjddsj  ="";
        try {
              sjddsj  = DateUtils.date2Str(busiCarSeq.getCheckTime(),DateUtils.datetimeFormat.get());
        } catch (Exception e) {
            e.printStackTrace();
        }

        //标题赋值
        PrintVO.setDocTitle(String.format("入库回执单：%s-%s-%s", busiIm.getImNo(), busiIm.getCreateBy(), DateUtils.date2Str(busiIm.getCreateTime(),DateUtils.datetimeFormat.get()) ));
        PrintVO.setDocStatus(String.format("优先级:%s", busiIm.getPriority()));
        PrintVO.setQrContent(String.format("%s", busiIm.getImNo()));
        PrintVO.setDocWidth("800px");
        PrintVO.setDocHeight("600px");
        //标题列表
        List<HeaderVO> HeaderVOList = new ArrayList<>();
        for (int i = 0; i <= 3; i++) {
            String content = "";
            HeaderVO HeaderVO = new HeaderVO();
            HeaderVO.setHeaderStyle("font-size: 14pt");
            if (i == 0) {
                String formatstr = "任务类型：%s     供应商：%s    名称：%s ";
                String orderTypeText = sysDictService.queryDictTextByKey("order_type", busiIm.getOrderType());
                content = String.format(formatstr,  orderTypeText, busiIm.getSupplierCode(), busiIm.getSupplierName());
                HeaderVO.setHeaderContent(content);
            }
            if (i == 1) {
                String formatstr = "司机联系方式：%s   车牌号：%s   预约到达时间：%s ";
                content = String.format(formatstr, busiIm.getDriverTel(), busiIm.getCarNo(),
                        DateUtils.date2Str(busiIm.getExpectTime(),DateUtils.datetimeFormat.get()));
                HeaderVO.setHeaderContent(content);
            }
            if (i == 2) {
                String formatstr = "实际到达时间  %s    收货口： %s     超出储位： %s     备注：%s ";
                String s = busiIm.getRemark() != null ? busiIm.getRemark() : "";
                String s1 = busiIm.getPlatformCode() != null ? busiIm.getPlatformCode() : "";
                String num = binService.getOverflowBinNumBySupplyNo(busiIm.getSupplierCode());
                String s2 = num != null ? num : "0";
                if (Integer.parseInt(s2) > 0) {
                    s2 = "0";
                }else{
                    s2 = new BigDecimal(s2).negate().intValue() + "";
                }
                content = String.format(formatstr,sjddsj, s1,s2 , s);
                HeaderVO.setHeaderContent(content);
            }
            if (i == 3) {
                String formatstr = "仓库： %s";
                content = String.format(formatstr, busiIm.getWarehouseCode()!=null?busiIm.getWarehouseCode():"");
                HeaderVO.setHeaderContent(content);
            }
            HeaderVO.setHeaderStyle("");
            HeaderVOList.add(HeaderVO);
        }
        PrintVO.setHeaderVOList(HeaderVOList);
        //表头标题列表
        List<TableHeader> TableHeaderList = new ArrayList<>();
        for (int i = 0; i <= 9; i++) {
            TableHeader TableHeader = new TableHeader();
            TableHeader.setDataIndex("query0" + i);
            if (i == 0) {
                TableHeader.setHeaderContent("序号");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 1) {
                TableHeader.setHeaderContent("物料件号");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 2) {
                TableHeader.setHeaderContent("物料名称");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 3) {
                TableHeader.setHeaderContent("计划数量");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 4) {
                TableHeader.setHeaderContent("单位");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 5) {
                TableHeader.setHeaderContent("生产批次");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 6) {
                TableHeader.setHeaderContent("收货数量");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 7) {
                TableHeader.setHeaderContent("托盘数");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
//            if (i == 7) {
//                TableHeader.setHeaderContent("仓位数量");
//                TableHeader.setHeaderStyle("font-size: 12pt");
//                TableHeader.setIsQrcode("否");
//            }
            if (i == 8) {
                TableHeader.setHeaderContent("备注");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 9) {
                TableHeader.setHeaderContent("二维码");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("是");
            }
            TableHeaderList.add(TableHeader);
        }
        PrintVO.setTableHeaderList(TableHeaderList);
        //表内容
        List<TableRow> TableRowList = new ArrayList<>();
        int i= 0;
        for (BusiImInfo busiImInfo : busiImInfoList) {
            TableRow TableRow = new TableRow();
            TableRow.setRowNum(Integer.toString(i));
            List<TableContent> TableContentList = new ArrayList<>();
            for (int j = 0; j <= 9; j++) {
                TableContent TableContent = new TableContent();
                TableContent.setColumNum(Integer.toString(j));
                TableContent.setTableStyle("font-size: 10pt");
                if(j==0){
                    TableContent.setTableContent(Integer.toString(i));
                }
                if(j==1){
                    TableContent.setTableContent(busiImInfo.getMaterialCode());
                }
                if(j==2){
                    TableContent.setTableContent(busiImInfo.getMaterialName());
                }
                if(j==3){
                    TableContent.setTableContent(busiImInfo.getPlanNum().toString());
                }
                if(j==4){
                    TableContent.setTableContent(busiImInfo.getUnit());
                }
                if(j==5){
                    TableContent.setTableContent(busiImInfo.getBatchNo());
                }
                if(j==6){//收货数量
                    TableContent.setTableContent(getRukuSum(busiImInfo.getImNo(),busiImInfo.getLineItemNo()));
                }
                if(j==7){//托盘数
                    TableContent.setTableContent(getRukuPalletCount(busiImInfo.getImNo(),busiImInfo.getLineItemNo()));

                }
//                if(j==7){// 仓位数量等于托盘数
//                    TableContent.setTableContent(getRukuBinCount(busiImInfo.getImNo(),busiImInfo.getLineItemNo()));
//                }
                if(j==8){
                    TableContent.setTableContent(busiImInfo.getRemark());
                }
                if(j==9){
                    TableContent.setTableContent(busiImInfo.getMaterialCode());
                }

                TableContent.setDataIndex("query0" + j);
                TableContentList.add(TableContent);
            }
            TableRow.setTableContentList(TableContentList);
            TableRowList.add(TableRow);
            i++;
        }
        PrintVO.setTableRowList(TableRowList);
        //按钮列表
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<FooterButton> FooterButtonList = getPrintBtnList(user.getUsername(),printType,dataId);

        PrintVO.setFooterButtonList(FooterButtonList);
        return PrintVO;
    }

    private List<Map<String,Object>> getPrintImBox(String username, String type, String dataId) {
        String[] list = dataId.split(",");
        List<Map<String, Object>> listR = new ArrayList<>();
        String pintType = "print_";
        if ("box".equals(type)) {
            pintType = "print_faliao";
            PrintTemp printTemp = wmsPrintUtil.printZpl(null, pintType);
            Assert.notNull(printTemp,"打印服务未配置！"+pintType);
            for (String id: list) {
                try {
                    String sql = StringUtils.replace(printTemp.getParam1(),"{query01}",id);
                    List<Map<String, Object>> maps = printTempService.getlist2(printTemp.getTempNo(),sql);
                    if (maps != null && !maps.isEmpty()){
                        listR.addAll(maps);
                    }
                } catch (Exception e) {
                }
            }
        }else {
            LambdaQueryWrapper<BusiTaskImHis> qwTaskHis = new LambdaQueryWrapper<>();
            qwTaskHis.in(BusiTaskImHis::getId,Arrays.asList(list));
            List<BusiTaskImHis> taskImHis = busiTaskImHisServic.list(qwTaskHis);
            for (BusiTaskImHis taskImHi : taskImHis) {
                pintType = "print_"+taskImHi.getTaskType();
                PrintTemp printTemp = wmsPrintUtil.printZpl(null, pintType);
                Assert.notNull(printTemp,"打印服务未配置！"+pintType);
                try {
                    String sql = StringUtils.replace(printTemp.getParam1(),"{query01}",taskImHi.getId());
                    List<Map<String, Object>> maps = printTempService.getlist2(printTemp.getTempNo(),sql);
                    if (maps != null && !maps.isEmpty()){
                        listR.addAll(maps);
                    }
                } catch (Exception e) {
                }
            }
        }
        return listR;
    }
    // 通过打印命令模板进行打印
    protected String getBusiFanBao1(String username,String printType,String dataId) {
        username = null;
        PrintTemp printTemp = wmsPrintUtil.printZpl(username, printType);
        Assert.notNull(printTemp,"打印服务未配置！");
        String datacontent = printTemp.getTempData();
        try {
            String sql = StringUtils.replace(printTemp.getParam1(),"{query01}",dataId);
            List<Map<String, Object>> maps = printTempService.getlist2(printTemp.getTempNo(),sql);
            for (Map<String, Object> map : maps) {
                for (Map.Entry<String, Object> entry : map.entrySet()) {
                    datacontent = StringUtils.replace(datacontent, "{" + entry.getKey() + "}", entry.getValue()!=null?entry.getValue().toString():"");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return datacontent;
    }
    // 账单详情打印
    protected String getBusizdxq(String username,String printType,String dataId) {
        //查询打印服务
        PrintServer printServer = printServerService.lambdaQuery().
                                  eq(PrintServer::getTempNo, printType).
                                  eq(PrintServer::getPrintUser, username).one();
        String prtintUrl = "";
        if(printServer!=null){
             prtintUrl = printServer.getPrtintUrl();
        }
        username = null;
        PrintTemp printTemp = wmsPrintUtil.printZpl(username, printType);
        //问价上传路径
        String path = "192.168.0.106:9999"+"/sys/common/static/"+printTemp.getTempAtta();



        String datacontent = printTemp.getTempData();
        try {
            String sql = StringUtils.replace(printTemp.getParam1(),"{query01}",dataId);
            List<ApiResultEntity> apiResultEntities = printTempService.getlist3(printTemp.getTempNo(), sql,dataId);
            //主表数据
            Map map1 = new LinkedHashMap();
            //子表数据
            Map map2 = new LinkedHashMap();
            List<Map> mapList = new ArrayList<>();
            String[] strings = new String[10];

            for (ApiResultEntity apiResultEntity : apiResultEntities) {
                map1.put("conBy2",apiResultEntity.getId());
                map1.put("conBy3",apiResultEntity.getQuery01());
                map1.put("conBy4",apiResultEntity.getQuery02());
                map1.put("conBy5",apiResultEntity.getQuery03());
                map1.put("conBy6",apiResultEntity.getQuery04());
                map1.put("conBy7",apiResultEntity.getQuery05());
                map1.put("conBy8",apiResultEntity.getQuery06());
                map1.put("conBy9",apiResultEntity.getQuery07());
                map1.put("conBy10",apiResultEntity.getQuery08());
                map1.put("conBy11",apiResultEntity.getQuery09());
                //打印模板
                map1.put("contempPath",path);
                //
                map1.put("strings",strings);

                List<ApiEntity> list01 = apiResultEntity.getList01();
                for (ApiEntity apiEntity : list01) {
                    map2.put("query01",apiEntity.getId());
                }
            }
            mapList.add(map2);
            map1.put("tableList",mapList);
            JSONObject jsonObj = new JSONObject(map1);
            String Json = jsonObj.toString();
            String url = "http://"+prtintUrl + "/util/exportpdf";
            //调用打印服务接口
            String post = HttpUtil.post(url, Json);
            System.out.println("++++"+post);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return datacontent;
    }

    /**
     * 对象转化为Map
     *
     * @param obj
     * @return
     * @throws Exception
     */
    public static Map<String, String> objectToMap01(Object obj) throws Exception {
        if (obj == null) {
            return null;
        }
        Map<String, String> map = new HashMap<String, String>();
        Field[] declaredFields = obj.getClass().getDeclaredFields();
        for (Field field : declaredFields) {
            field.setAccessible(true);
            map.put(field.getName(), (String) field.get(obj));
        }
        return map;
    }

    protected  String getRukuSum(String imNo,String Item){
        String result = "0";
        QueryWrapper<BusiTaskImHis> qw4 = new QueryWrapper<>();
        qw4.select("sum(complete_num) complete_num");
        qw4.eq("task_type",CommonConstant.TASK_TYPE_NARU);
        qw4.eq("link_No",imNo);
        qw4.eq("link_Line_Item_No",Item);
        BusiTaskImHis taskImHis = taskImHisService.getOne(qw4);
        BigDecimal completeNum = taskImHis != null ? taskImHis.getCompleteNum() : BigDecimal.ZERO;
        result = completeNum.toString();
        return  result;
    }
    public String getRukuPalletCount(String imNo,String Item){
        String result = "0";
        try{
            QueryWrapper<BusiTaskImHis> qw4 = new QueryWrapper<>();
            qw4.eq("link_No",imNo);
            qw4.eq("task_type",CommonConstant.TASK_TYPE_NARU);
            qw4.eq("link_Line_Item_No",Item);
            qw4.ne("SOURCE_TYPE",CommonConstant.STOCK_STATUS_ZW);
            List<BusiTaskImHis> list = taskImHisService.list(qw4);
            result = Integer.toString(list.size()) ;
        }catch (Exception e){

        }

        return  result;
    }
    protected  String getRukuBinCount(String imNo,String Item){
        String result = "0";
        try{
            QueryWrapper<BusiTaskImHis> qw4 = new QueryWrapper<>();
            qw4.eq("link_No",imNo);
            qw4.eq("task_type",CommonConstant.TASK_TYPE_NARU);
            qw4.eq("link_Line_Item_No",Item);
            List<BusiTaskImHis> list = taskImHisService.list(qw4);
            result = Integer.toString(list.size()) ;
        }catch (Exception e){

        }

        return  result;
    }


    protected PrintVO getTestdata() {
        PrintVO PrintVO = new PrintVO();
        //标题赋值
        PrintVO.setDocTitle("纳入- NR1234568-梅超风-2022-02-18  19:28:36");
        PrintVO.setDocStatus("优先级：一级");
        PrintVO.setQrContent("12345678");
        PrintVO.setDocWidth("800px");
        PrintVO.setDocHeight("600px");
        //标题列表
        List<HeaderVO> HeaderVOList = new ArrayList<>();
        for (int i = 0; i <= 2; i++) {
            HeaderVO HeaderVO = new HeaderVO();
            HeaderVO.setHeaderStyle("font-size: 14pt");
            if (i == 0) {
                HeaderVO.setHeaderContent("供应商单号：12345678  任务类型：有单收货   车牌号：川A12345 预约到达时间：2022-02-18  11:23:22");
            }
            if (i == 1) {
                HeaderVO.setHeaderContent("司机姓名：张三 司机联系方式：13612345678 排队时间：2022-02-19  11:23:22 操作人：张三、李四");
            }
            if (i == 2) {
                HeaderVO.setHeaderContent("收货口：收货口1  备注：我是备注 ");
            }
            HeaderVO.setHeaderStyle("");
            HeaderVOList.add(HeaderVO);
        }
        PrintVO.setHeaderVOList(HeaderVOList);

        //表头标题列表
        List<TableHeader> TableHeaderList = new ArrayList<>();

        for (int i = 0; i <= 9; i++) {
            TableHeader TableHeader = new TableHeader();
            TableHeader.setDataIndex("query0" + i);
            if (i == 0) {
                TableHeader.setHeaderContent("供应商");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 1) {
                TableHeader.setHeaderContent("物料");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 2) {
                TableHeader.setHeaderContent("数量");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 3) {
                TableHeader.setHeaderContent("单位");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 4) {
                TableHeader.setHeaderContent("批次");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 5) {
                TableHeader.setHeaderContent("配送区域");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 6) {
                TableHeader.setHeaderContent("预占托盘");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 7) {
                TableHeader.setHeaderContent("预占仓位");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 8) {
                TableHeader.setHeaderContent("备注");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("否");
            }
            if (i == 9) {
                TableHeader.setHeaderContent("二维码");
                TableHeader.setHeaderStyle("font-size: 12pt");
                TableHeader.setIsQrcode("是");
            }
            TableHeaderList.add(TableHeader);
        }
        PrintVO.setTableHeaderList(TableHeaderList);

        //表内容
        List<TableRow> TableRowList = new ArrayList<>();
        for (int i = 0; i <= 2; i++) {
            TableRow TableRow = new TableRow();
            TableRow.setRowNum(Integer.toString(i));
            List<TableContent> TableContentList = new ArrayList<>();
            for (int j = 0; j <= 9; j++) {
                TableContent TableContent = new TableContent();
                TableContent.setColumNum(Integer.toString(j));
                TableContent.setTableStyle("font-size: 10pt");
                TableContent.setTableContent("表内容" + j);
                TableContent.setDataIndex("query0" + j);
                TableContentList.add(TableContent);
            }
            TableRow.setTableContentList(TableContentList);
            TableRowList.add(TableRow);
        }
        PrintVO.setTableRowList(TableRowList);

        //打印底部内容
        List<FooterContent> FooterContentList = new ArrayList<>();
        for (int i = 0; i <= 0; i++) {
            FooterContent FooterContent = new FooterContent();
            FooterContent.setFooterContent("提醒");
            FooterContent.setFooterStyle("color: #D50001");
            FooterContentList.add(FooterContent);
        }
        PrintVO.setFooterContentList(FooterContentList);
        //按钮列表
        List<FooterButton> FooterButtonList = new ArrayList<>();
        for (int i = 0; i <= 2; i++) {
            FooterButton FooterButton = new FooterButton();
            FooterButton.setBtnContent("打印" + i);
            FooterButton.setBtnStyle("");
            FooterButton.setBtnUrl("https://www.baidu.com");
            FooterButtonList.add(FooterButton);
        }
        PrintVO.setFooterButtonList(FooterButtonList);
        return PrintVO;

    }


    public List<FooterButton> getPrintBtnList(String userName,String funModule,String dataId){
        //按钮列表
        List<FooterButton> FooterButtonList = new ArrayList<>();
        LambdaQueryWrapper<PrintServer> eq = Wrappers.<PrintServer>lambdaQuery().eq(PrintServer::getFunModule,funModule);
//        1，根据用户和模块获取打印服务
        List<PrintServer> printServerList = printServerService.list(eq);
//        2，根据打印服务获取模板
        for (PrintServer printServer : printServerList) {
            LambdaQueryWrapper<PrintTemp> eqtemp = Wrappers.<PrintTemp>lambdaQuery().eq(PrintTemp::getTempNo, printServer.getTempNo());
            List<PrintTemp> list = printTempService.list(eqtemp);
            for (PrintTemp printTemp : list) {
                FooterButton FooterButton = new FooterButton();
                FooterButton.setBtnContent(printTemp.getBtnName());
                if(StringUtil.isEmpty(printTemp.getBtnUrl())){
                    FooterButton.setBtnUrl("");
                }else{
                    FooterButton.setBtnUrl(printTemp.getBtnUrl()+"?dataId="+dataId);

                }

                FooterButtonList.add(FooterButton);
            }

        }
        return FooterButtonList;
    }
}
