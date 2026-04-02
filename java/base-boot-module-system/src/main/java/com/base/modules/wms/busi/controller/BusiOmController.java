package com.base.modules.wms.busi.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.fill.FillWrapper;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstant2022;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.entity.VHlKwkc;
import com.base.modules.Hl.service.IHlKwkcService;
import com.base.modules.feign.CfcaFeign;
import com.base.modules.lwwms.data.entity.LwCusWlData;
import com.base.modules.lwwms.data.service.impl.LwCusWlDataServiceImpl;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.lwwms.document.service.ILwDocumentItemService;
import com.base.modules.lwwms.pdaapi.service.ILWWmsPdaService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.service.impl.BdtPushInterface;
import com.base.modules.wms.busi.vo.*;
import com.base.modules.wms.busi.webapi.entity.ApiPostPage;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.config.service.impl.ConfWhServiceImpl;
import com.base.modules.wms.print.entity.PrintTemp;
import com.base.modules.wms.print.service.IPrintTempService;
import com.base.modules.wms.util.*;
import com.google.zxing.WriterException;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.http.entity.ContentType;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstant2022.BUSI_OM_TYPE;
import static com.base.common.constant.CommonConstantHL.*;
import static com.base.common.constant.CommonConstantMSG.BUSI_CANCEL_OM_MSG;
import static com.base.modules.wms.util.ZxingOrCodeUtils.testEncode;


/**
 * @Description: 出库主表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "出库主表")
@RestController
@RequestMapping("/busi/busiOm")
@Slf4j
public class BusiOmController {
    @Autowired
    private IBusiOmService busiOmService;
    @Autowired
    private IBusiOmInfoService busiOmInfoService;
    @Autowired
    private IBaseUserConfService baseUserConfService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBaseAuthManaService authManaService;
    @Autowired
    private IBusiDayPlanService busiDayPlanService;
    @Autowired
    private IBaseGoodsService baseGoodsService;
    @Autowired
    private IBaseContainerService baseContainerService;
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;
    @Autowired
    private IBusiResourcePlanService busiResourcePlanService;

    @Autowired
    private WmsContainerUtil wmsContainerUtil;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    @Autowired
    public RedisUtil redisUtil;

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private WmsRedisUtil wmsRedisUtil;

    @Autowired
    private BdtPushInterface bdtPushInterface;

    @Autowired
    private WmsGoodsUtil goodsUtil;

    @Autowired
    private IBaseContainerTypeService containerTypeService;
    @Autowired
    private LwCusWlDataServiceImpl cusWlDataService;

    @Autowired
    private IBaseSupplyService supplyService;

    @Autowired
    private ConfWhServiceImpl confWhService;

    @Autowired
    private CfcaFeign cfcaFeign;

    @Autowired
    private ILwDocumentItemService documentItemService;

    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IHlKwkcService hlKwkcService;

    @Value(value = "${base.path.upload}")
    private String uploadpath;

    @Autowired
    private ILWWmsPdaService ilwWmsPdaService;

    @Autowired
    private ISysDictService dictService;

    @Autowired
    private IPrintTempService printTempService;

    @AutoLog(value = "出库主表-导出补货出库单")
    @ApiOperation(value = "出库主表-导出补货单", notes = "出库主表-导出补货出库单")
    @GetMapping(value = "/exportOmExcel")
    public void exportOmExcel(BusiOm busiOm, HttpServletRequest req, HttpServletResponse response) throws IOException, WriterException {
        log.info("导出补货出库单：" + JSON.toJSONString(busiOm.getOmNo()));
        if (StringUtil.isNotEmpty(busiOm.getOmNo())) {
            //需合并波次的单号
            String[] strings = busiOm.getOmNo().split(",");
            LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(BusiOm::getId, Arrays.asList(strings));
            wrapper.ne(BusiOm::getStatus, "已完成");
            List<BusiOm> list = busiOmService.list(wrapper);
            List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
            for (BusiOm om : list) {
                LambdaQueryWrapper<BusiOmInfo> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(BusiOmInfo::getOmNo, om.getOmNo());
                List<BusiOmInfo> infoList = busiOmInfoService.list(queryWrapper);
                infoList = infoList.stream().filter(item -> item.getPlanNum().intValue() > item.getGenNum().intValue()).collect(Collectors.toList());
                busiOmInfoList.addAll(infoList);
            }
            String imgPath = uploadpath;
            String templateFile = null;

            //根据materialCode和expressNo分组合并planNum,genNum
            busiOmInfoList = mergeSupplyPlans(busiOmInfoList);

            List<Map<String, Object>> dataList = new ArrayList<>();
            for (int i = 0; i < busiOmInfoList.size(); i++) {
                BusiOmInfo omInfo = busiOmInfoList.get(i);
                Map map = new HashMap<>();
                map.put("goodsno", omInfo.getMaterialCode());
                map.put("goodsname", omInfo.getMaterialName());
                map.put("planNum", omInfo.getPlanNum().subtract(omInfo.getGenNum()));
                dataList.add(map);
            }
            // 取出模板
            try {
                //最终文件
                String resultFile = uploadpath + "/" + UUID.randomUUID() + ".xls";
                //模板 xls
                templateFile = uploadpath + "/" + "补货出库单模版.xls";
                Map<String, Object> map = new HashMap<>();
                map.put("warehouseCode", "这里填仓库(必填)");
                map.put("orderType", "DBCK2B/DBCK1B");

                ExcelWriter excelWriter = EasyExcel.write(TemplateExcelUtils.getOutputStream(resultFile, response)).withTemplate(templateFile).excelType(ExcelTypeEnum.XLS).build();

                WriteSheet writeSheet = EasyExcel.writerSheet().build();
                excelWriter.fill(map, writeSheet);
                excelWriter.fill(new FillWrapper("infos", dataList), writeSheet);
                excelWriter.finish();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 出库主表-导出补货单
     *
     * @param busiOm
     * @param req
     * @return
     */
    @AutoLog(value = "出库主表-导出补货单")
    @ApiOperation(value = "出库主表-导出补货单", notes = "出库主表-导出补货单")
    @GetMapping(value = "/exportExpressExcel")
    public void exportExpressExcel(BusiOm busiOm, HttpServletRequest req, HttpServletResponse response) throws IOException, WriterException {
        log.info("导出excel：" + JSON.toJSONString(busiOm.getOmNo()));
        if (StringUtil.isNotEmpty(busiOm.getOmNo())) {
            //需合并波次的单号
            String[] strings = busiOm.getOmNo().split(",");
            LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(BusiOm::getId, Arrays.asList(strings));
            wrapper.ne(BusiOm::getStatus, "已完成");
            List<BusiOm> list = busiOmService.list(wrapper);
            if (CollectionUtil.isEmpty(list)) {
                log.info("暂不需要补货");
            }
            List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
            for (BusiOm om : list) {
                LambdaQueryWrapper<BusiOmInfo> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(BusiOmInfo::getOmNo, om.getOmNo());
                List<BusiOmInfo> infoList = busiOmInfoService.list(queryWrapper);
                infoList = infoList.stream().filter(item -> item.getPlanNum().intValue() > item.getGenNum().intValue()).collect(Collectors.toList());
                busiOmInfoList.addAll(infoList);
            }
            //根据materialCode和expressNo分组合并planNum,genNum
            busiOmInfoList = mergeSupplyPlans(busiOmInfoList);
            //生成二维码 注意参数不支持中文
            //生成二维码根目录
            String imgPath = uploadpath;
            String templateFile = null;

            List<Map<String, Object>> dataList = new ArrayList<>();
            for (int i = 0; i < busiOmInfoList.size(); i++) {
                BusiOmInfo omInfo = busiOmInfoList.get(i);
                if (StringUtil.isEmpty(omInfo.getExpressNo())) {
                    log.info("面单号不能为空！！！");
                    break;
                }
                Map map = new HashMap<>();

                //源储位
                List<BusiStock> listtemp = busiStockService.getMergeStock1(busiOm.getWarehouseCode(), omInfo.getMaterialCode(), null, null, "10011003", null, null, null);
                String sourceStorage = "";
                // 使用Comparator.comparing()
                if (CollectionUtil.isNotEmpty(listtemp)) {
                    listtemp = listtemp.stream().filter(item -> StringUtil.isNotEmpty(item.getTarStorage())).collect(Collectors.toList());
                    listtemp.sort(Comparator.comparing(BusiStock::getImDate));
                    sourceStorage = listtemp.get(0).getTarStorage();

                    //二维码文件名
                    String imgPathName = UUID.randomUUID() + "qrcode.png";
                    testEncode(omInfo.getExpressNo(), imgPath, imgPathName, true);

                    MultipartFile mulFileByPath = getMulFileByPath(imgPath + imgPathName);
                    //MultipartFile 文件对象；TemplateExcelUtils.imageCells()里面有图片的一些参数，可以根据自己需要调整图片的起始位置，边框等
                    WriteCellData<Void> voidWriteCellData = TemplateExcelUtils.imageCells2(mulFileByPath.getBytes());
                    map.put("expressNo", sourceStorage);
                    map.put("attr4", voidWriteCellData);
                }else {
                    map.put("expressNo", "");
                    map.put("attr4", "");
                }
                map.put("serialNumber", i + 1);
                map.put("goodsno", omInfo.getMaterialCode());
                map.put("goodsname", omInfo.getMaterialName());
                map.put("unit", omInfo.getUnit());
                map.put("planNum", omInfo.getPlanNum().subtract(omInfo.getGenNum()));
                map.put("batchNo", omInfo.getBatchNo());
                //目标储位
                LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(BusiTaskIm::getMaterialCode, omInfo.getMaterialCode());
                queryWrapper.isNotNull(BusiTaskIm::getSourceStorage);
                queryWrapper.orderByDesc(BusiTaskIm::getCreateTime);
                List<BusiTaskIm> taskImList = busiTaskImService.list(queryWrapper);
                String tarStorage = "";
                if (CollectionUtil.isNotEmpty(taskImList)) {
                    tarStorage = taskImList.get(0).getSourceStorage();
                }
                map.put("attr5", tarStorage);
                dataList.add(map);
            }
            // 取出模板
            try {
                //最终文件
                String resultFile = uploadpath + "/" + UUID.randomUUID() + ".xls";
                //模板 xls
                templateFile = uploadpath + "/" + "补货模版.xls";
                Map<String, Object> map = new HashMap<>();
                ExcelWriter excelWriter = EasyExcel.write(TemplateExcelUtils.getOutputStream(resultFile, response)).withTemplate(templateFile).excelType(ExcelTypeEnum.XLS).build();

                WriteSheet writeSheet = EasyExcel.writerSheet().build();
                excelWriter.fill(map, writeSheet);
                //根据储位进行升序
                dataList.sort((o1, o2) -> ((String) o1.get("expressNo")).compareTo((String) o2.get("expressNo")));
                excelWriter.fill(new FillWrapper("infos", dataList), writeSheet);
                excelWriter.finish();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * 出库主表-打印合并拣货单
     *
     * @param busiOm
     * @param req
     * @return
     */
    @AutoLog(value = "出库主表-打印合并拣货单")
    @ApiOperation(value = "出库主表-打印合并拣货单", notes = "出库主表-打印合并拣货单")
    @PostMapping(value = "/printExpressBcNo")
    public Result<?> printExpressBcNo(@RequestBody BusiOm busiOm, HttpServletRequest req) {
        log.info("合并波次号：" + JSON.toJSONString(busiOm.getOmNo()));
        if (StringUtil.isEmpty(busiOm.getOmNo())) {
            return Result.error("需合打印合并拣货单单号不能为空！");
        }
        //需合并波次的单号
        String[] strings = busiOm.getOmNo().split(",");
        LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(BusiOm::getId, Arrays.asList(strings));
        List<BusiOm> list = busiOmService.list(wrapper);
        for (BusiOm om : list) {
            if (Objects.isNull(om)) {
                return Result.error("C097(01):出库主表-打印合并拣货单,[omNo:%s]该订单不存在！！！",om.getOmNo());
            }
            if (StringUtil.isEmpty(om.getBcNo())) {
                return Result.error("C097(02):出库主表-打印合并拣货单,[omNo:%s]打印合并拣货单该订单波次号不能为空！！！",om.getOmNo());
            }
        }
        List<BusiOmInfo> infoBcNo = busiOmInfoService.getBusiOmInfoBcNo(Arrays.asList(strings));
        if (CollectionUtil.isEmpty(infoBcNo)) {
            return Result.error("C097(03):出库主表-打印合并拣货单,合并拣货单详情不能为空！！！");
        }
        BusiOmPage om = new BusiOmPage();
        BeanUtils.copyProperties(list.get(0), om);
        om.setBusiOmInfoList(infoBcNo);

        return Result.OK(om);
    }


    /**
     * 出库主表-合并波次
     *
     * @param busiOm
     * @param req
     * @return
     */
    @AutoLog(value = "出库主表-合并波次")
    @ApiOperation(value = "出库主表-合并波次", notes = "出库主表-合并波次")
    @PostMapping(value = "/updateBcNo")
    public Result<?> updateBcNo(@RequestBody BusiOm busiOm, HttpServletRequest req) {
        log.info("合并波次号：" + JSON.toJSONString(busiOm.getOmNo()));
        if (StringUtil.isEmpty(busiOm.getOmNo())) {
            return Result.error("C097(04):出库主表-合并波次,需合并波次单号不能为空！");
        }
        if (StringUtil.isEmpty(busiOm.getTypeoforder())) {
            return Result.error("C097(05):出库主表-合并波次,需合并波次类型不能为空！");
        }
        //需合并波次的单号
        String[] strings = busiOm.getOmNo().split(",");
        //需合并波次的出库类型
        String outmType = busiOm.getTypeoforder();
        LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(BusiOm::getId, Arrays.asList(strings));
        List<BusiOm> list = busiOmService.list(wrapper);

        List<String> collect = list.stream().map(BusiOm::getOmNo).collect(Collectors.toList());
        String[] stringsStr = collect.toArray(new String[collect.size()]);
        LambdaQueryWrapper<BusiOmInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(BusiOmInfo::getOmNo, Arrays.asList(stringsStr));
        List<BusiOmInfo> omInfoList = busiOmInfoService.list(queryWrapper);
        omInfoList = mergeSupplyPlans2(omInfoList);
        for (BusiOmInfo info : omInfoList) {
            List<BusiStock> listtemp = busiStockService.getMergeStock1(busiOm.getWarehouseCode(), info.getMaterialCode(), null, null, "10011010,10011009,10012001,10011004", null, null, null);
            BigDecimal bigDecimal = listtemp.stream().map(BusiStock::getStockNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            System.out.println(info.getPlanNum());
            System.out.println(bigDecimal);
            if (info.getPlanNum().intValue() > bigDecimal.intValue()) {
                return Result.error("C097(06):出库主表-合并波次,[materialCode:%s]该物料库存不足，暂不可合成波次！",info.getMaterialCode());
            }
        }

        List<String> bcNoList = new ArrayList<>();
        for (BusiOm om : list) {
            if (Objects.isNull(om)) {
                return Result.error("C097(07):出库主表-合并波次,[omNo:%s]该订单不存在！！！",om.getOmNo());
            }
            if (StringUtil.isNotEmpty(outmType)) {
                if (!outmType.equals(om.getOutmType())) {
                    return Result.error("C097(08):出库主表-合并波次,选中订单中出库类型不一致！！！");
                }
            } else {
                return Result.error("C097(09):出库主表-合并波次,[omNo:%s]该订单出库类型不存在！！！",om.getOmNo());
            }
            if (StringUtil.isEmpty(om.getExpressNo())) {
                return Result.error("C097(10):出库主表-合并波次,[omNo:%s]该订单波次号不能为空！！！",om.getOmNo());
            }
            if (StringUtil.isNotEmpty(om.getBcNo())) {
                return Result.error("C097(11):出库主表-合并波次,[omNo:%s]该订单已合成波次号！！！",om.getOmNo());
            }
            bcNoList.add(om.getExpressNo());
        }

        String joinedString = String.join(",", bcNoList);
        for (int i = 0; i < strings.length; i++) {
            LambdaUpdateWrapper<BusiOm> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(BusiOm::getId, strings[i]);
            updateWrapper.set(BusiOm::getBcNo, joinedString);
            updateWrapper.set(BusiOm::getAttr2, i + 1);
            busiOmService.update(updateWrapper);
        }
        return Result.OK();
    }

    /**
     * 分页列表查询
     *
     * @param busiOm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "出库主表-分页列表查询")
    @ApiOperation(value = "出库主表-分页列表查询", notes = "出库主表-分页列表查询")
    @GetMapping(value = "/list2")
    @PermissionData(pageComponent = "wms/busi/BusiOmList")
    public Result<?> queryPageList2(BusiOm busiOm,
                                    @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                    HttpServletRequest req) {
        String status = busiOm.getStatus();
        String attr1 = busiOm.getAttr1();
        busiOm.setAttr1(null);
        if (CommonConstant.TASK_DAYPLAN_STATUS_BFQX.equals(status)) {
            busiOm.setStatus(null);
        }
        QueryWrapper<BusiOm> queryWrapper = QueryGenerator.initQueryWrapper(busiOm, req.getParameterMap());
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isNotBlank(attr1)) {
            attr1 = attr1.replace("*", "%");
            String sql = "select 1 from busi_om_info a where a.om_no = busi_om.om_no and a.material_code like '" + attr1 + "'";
            queryWrapper.exists(sql);
        }
        //数据隔离 一对多  多供应商-多仓库
        if (StringUtil.isNotEmpty(login.getWarehouseCodes())) {
            queryWrapper.in("warehouse_code", login.getWarehouseCodes().split(","));
        }
        String supplyNo = "";
        if (StringUtil.isNotEmpty(login.getSupplierCodes()) && !wmsCheckUtil.getProdLw()) {
            supplyNo = login.getSupplierCodes();
        }

        if (!StringUtils.isBlank(supplyNo) && !wmsCheckUtil.getProdLw()) {
            List<String> supplyNos = Arrays.asList(supplyNo.split(","));
//			queryWrapper.in("suply_code",supplyNos);
            if (!supplyNos.contains(CommonConstant.USER_DATA_AUTH_ADMIN)) {
                String sql = "select 1 from busi_om_info boi where boi.suply_code in ( ";
                StringBuilder sb = new StringBuilder();
                for (String supplyNo1 : supplyNos) {
                    if (StringUtils.isNotBlank(sb.toString())) {
                        sb.append(",");
                    }
                    sb.append("'" + supplyNo1 + "'");
                }
                sql = sql + sb + ") and busi_om.om_no = boi.om_no";
                queryWrapper.exists(sql);
            }
        }

        if (CommonConstant.TASK_DAYPLAN_STATUS_BFQX.equals(status)) {
            String sql = "select 1 from busi_om_info boi where busi_om.om_no = boi.om_no and (boi.clear_num < 0 and boi.plan_num > 0)z";
            queryWrapper.exists(sql);
        }
        queryWrapper.lambda().eq(BusiOm::getOmType, "HPD");
        Page<BusiOm> page = new Page<BusiOm>(pageNo, pageSize);
        IPage<BusiOm> pageList = busiOmService.page(page, queryWrapper);
        for (BusiOm record : pageList.getRecords()) {
            LambdaQueryWrapper<BusiOmInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiOmInfo::getOmNo, record.getOmNo());
            List<BusiOmInfo> list = busiOmInfoService.list(wrapper);
            BigDecimal sumPlanNum = list.stream().map(BusiOmInfo::getPlanNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            record.setSumPlanNum(sumPlanNum);
            BigDecimal ywcSumPlanNum = list.stream().map(BusiOmInfo::getCompleteNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            record.setSumYwcPlanNum(ywcSumPlanNum);
            BigDecimal subtract = sumPlanNum.subtract(ywcSumPlanNum);
            record.setSumWwcPlanNum(subtract);
            BigDecimal sumGenNum = list.stream().map(BusiOmInfo::getGenNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            record.setSumYscPlanNum(sumGenNum);
        }
        return Result.OK(pageList);
    }

    /**
     * 分页列表查询
     *
     * @param busiOm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "出库主表-分页列表查询")
    @ApiOperation(value = "出库主表-分页列表查询", notes = "出库主表-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "wms/busi/BusiOmList")
    public Result<?> queryPageList(BusiOm busiOm,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        String status = busiOm.getStatus();
        String attr1 = busiOm.getAttr1();
        busiOm.setAttr1(null);
        if (CommonConstant.TASK_DAYPLAN_STATUS_BFQX.equals(status)) {
            busiOm.setStatus(null);
        }
        QueryWrapper<BusiOm> queryWrapper = QueryGenerator.initQueryWrapper(busiOm, req.getParameterMap());
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isNotBlank(attr1)) {
            attr1 = attr1.replace("*", "%");
            String sql = "select 1 from busi_om_info a where a.om_no = busi_om.om_no and a.material_code like '" + attr1 + "'";
            queryWrapper.exists(sql);
        }
        //数据隔离 一对多  多供应商-多仓库
        if (StringUtil.isNotEmpty(login.getWarehouseCodes())) {
            queryWrapper.in("warehouse_code", login.getWarehouseCodes().split(","));
        }
        String supplyNo = "";
        if (StringUtil.isNotEmpty(login.getSupplierCodes()) && !wmsCheckUtil.getProdLw()) {
            supplyNo = login.getSupplierCodes();
        }

        if (!StringUtils.isBlank(supplyNo) && !wmsCheckUtil.getProdLw()) {
            List<String> supplyNos = Arrays.asList(supplyNo.split(","));
//			queryWrapper.in("suply_code",supplyNos);
            if (!supplyNos.contains(CommonConstant.USER_DATA_AUTH_ADMIN)) {
                String sql = "select 1 from busi_om_info boi where boi.suply_code in ( ";
                StringBuilder sb = new StringBuilder();
                for (String supplyNo1 : supplyNos) {
                    if (StringUtils.isNotBlank(sb.toString())) {
                        sb.append(",");
                    }
                    sb.append("'" + supplyNo1 + "'");
                }
                sql = sql + sb + ") and busi_om.om_no = boi.om_no";
                queryWrapper.exists(sql);
            }
        }

        if (CommonConstant.TASK_DAYPLAN_STATUS_BFQX.equals(status)) {
            String sql = "select 1 from busi_om_info boi where busi_om.om_no = boi.om_no and (boi.clear_num < 0 and boi.plan_num > 0)z";
            queryWrapper.exists(sql);
        }

        if (wmsCheckUtil.getProdHL()) {
            queryWrapper.lambda().ne(BusiOm::getOmType, TASK_OM_HPD);
            queryWrapper.lambda().notIn(BusiOm::getOmType, TASK_OM_DBCK2B, TASK_OM_DBCKYK, TASK_OM_ZYK, TASK_OM_KTPCK);
        }

        Page<BusiOm> page = new Page<BusiOm>(pageNo, pageSize);
        IPage<BusiOm> pageList = busiOmService.page(page, queryWrapper);
        for (BusiOm record : pageList.getRecords()) {
            try {
                LambdaQueryWrapper<BusiOmInfo> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(BusiOmInfo::getOmNo, record.getOmNo());
                List<BusiOmInfo> list = busiOmInfoService.list(wrapper);
                BigDecimal sumPlanNum = list.stream().map(BusiOmInfo::getPlanNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                record.setSumPlanNum(sumPlanNum);
                BigDecimal ywcSumPlanNum = list.stream().map(BusiOmInfo::getCompleteNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                record.setSumYwcPlanNum(ywcSumPlanNum);
                BigDecimal subtract = sumPlanNum.subtract(ywcSumPlanNum);
                record.setSumWwcPlanNum(subtract);
                BigDecimal sumGenNum = list.stream().map(BusiOmInfo::getGenNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                record.setSumYscPlanNum(sumGenNum);
            } catch (Exception e) {
            }
        }
        return Result.OK(pageList);
    }


    /**
     * 出库信息 wms
     *
     * @return
     */
    @AutoLog(value = "出库信息-统计")
    @ApiOperation(value = "出库信息-统计", notes = "出库信息-统计")
    @GetMapping(value = "/getStatusTotal")
    @PermissionData(pageComponent = "wms/busi/BusiOmList")
    public Result<?> getStatusTotal(@RequestParam(required = false, name = "omType") String omType,
                                    HttpServletRequest req) {
        String auth = QueryGenerator.installAuthJdbc();
        System.out.println("auth***" + auth);
        List<String> list = null;
        if (StringUtils.isNotBlank(omType)) {
            list = Arrays.asList(omType.split(","));
        }
        String sql = busiOmService.getExistsSql();
        Map<String, String> map = busiOmService.getStatusTotal(list, auth, sql);
        if (map == null) {
            map = new HashMap<>();
            map.put(TASK_STATUS_YWC, "0");
            map.put(TASK_STATUS_WWC, "0");
            map.put(TASK_STATUS_YQX, "0");
            map.put(TASK_STATUS_BFQX, "0");
            map.put(TASK_STATUS_YGB, "0");
        } else {
            try {
                BusiOm om = new BusiOm();
                om.setStatus(TASK_DAYPLAN_STATUS_BFQX);
                Result<?> result = queryPageList(om, 1, 1, req);
                IPage<BusiOm> page = (IPage<BusiOm>) result.getResult();
                long total = page.getTotal();
                map.put(TASK_STATUS_BFQX, total + "");
            } catch (Exception e) {
            }
        }
        return Result.OK(map);
    }

    /**
     * 分页列表查询
     *
     * @param busiOm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "出库主表-分页列表查询返修出库")
    @ApiOperation(value = "出库主表-分页列表查询返修出库", notes = "出库主表-分页列表查询返修出库")
    @GetMapping(value = "/listfxck")
    public Result<?> listfxck(BusiOm busiOm,
                              @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                              @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                              HttpServletRequest req) {
        String omType = busiOm.getOmType();
        busiOm.setOmType(null);
        QueryWrapper<BusiOm> queryWrapper = QueryGenerator.initQueryWrapper(busiOm, req.getParameterMap());

        List<String> omTypes = Arrays.asList(omType.split(","));

        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        //数据隔离 一对多  多供应商-多仓库
        if (StringUtil.isNotEmpty(login.getWarehouseCodes())) {
            queryWrapper.in("warehouse_code", login.getWarehouseCodes().split(","));
        }
        if (StringUtil.isNotEmpty(login.getSupplierCodes()) && !wmsCheckUtil.getProdLw()) {
            queryWrapper.in("supplier_code", login.getSupplierCodes().split(","));
        }
        if (!omTypes.isEmpty() && !wmsCheckUtil.getProdLw()) {
            queryWrapper.in("OM_TYPE", omTypes);
        }
        Page<BusiOm> page = new Page<BusiOm>(pageNo, pageSize);
        IPage<BusiOm> pageList = busiOmService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param busiOmPage
     * @return
     */
    @AutoLog(value = "出库主表-添加")
    @ApiOperation(value = "出库主表-添加", notes = "出库主表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody BusiOmPage busiOmPage) throws Exception {
        busiOmPage.setStatus(TASK_DAYPLAN_STATUS_WWC);
        if (wmsCheckUtil.getProdHL()) {
            if (StringUtil.isEmpty(busiOmPage.getOmNo())) {
                String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, busiOmPage.getOmType());
                busiOmPage.setOmNo(code);
            }
            if (busiOmPage.getOmType().equals(TASK_OM_DBCK2B)) {
                if (StringUtil.isEmpty(busiOmPage.getAttr1())) {
                    return Result.error("C097(12):出库主表-添加,该移库单目标库区不能为空！");
                } else {
                    if (busiOmPage.getAttr1().equals(TASK_BIN_H)) {
                        return Result.error("C097(13):出库主表-添加,该移库单目标库区不能移出库区一致！");
                    }
                }
            }
            if (busiOmPage.getOmType().equals(TASK_OM_DBCKYK)) {
                if (StringUtil.isEmpty(busiOmPage.getAttr1())) {
                    return Result.error("C097(14):出库主表-添加,该移库单目标库区不能为空！");
                } else {
                    switch (busiOmPage.getAttr1()) {
                        case TASK_BIN_H:
                            break;
                        case TASK_BIN_Z:
                            break;
                        default:
                            return Result.error("C097(15):出库主表-添加,该移库单目标库区只能是立库或者皱烟库！");
                    }
                }
            } else if (busiOmPage.getOmType().equals(TASK_OM_HPD)) {
                if (StringUtil.isNotEmpty(busiOmPage.getAttr1())) {
                    if (!busiOmPage.getAttr1().equals(TASK_BIN_P)) {
                        return Result.error("C097(16):出库主表-添加,该盘点单目标库区只能是盘点区！");
                    }
                }
                busiOmPage.setAttr1(TASK_BIN_P);
                //盘点储位
                String storageCode = busiOmPage.getAttr3();
                //校验是否是立库库位
                BaseBin bin = baseBinService.lambdaQuery().eq(BaseBin::getBinNo, storageCode).one();
                if (Objects.isNull(bin)) {
                    return Result.error("C097(17):出库主表-添加,该盘点单盘点储位错误，储位表无该仓位！");
                }
                if (StringUtil.isEmpty(storageCode) || StringUtil.isEmpty(bin.getBinType()) || !bin.getBinType().equals(TASK_BIN_H)) {
                    return Result.error("C097(18):出库主表-添加,该盘点单盘点储位不能空并只能是立库储位，请核对储位类型！");
                }
                //校验该库位是否有物料
                VHlKwkc stockStorageCode = hlKwkcService.lambdaQuery().eq(VHlKwkc::getStorageCode, storageCode).one();
                if (Objects.isNull(stockStorageCode)) {
                    return Result.error( "C097(19):出库主表-添加,该储位暂无库存！",storageCode);
                }
                //校验选择盘点库位深度
                boolean endsWith2 = storageCode.endsWith("2");
                if (endsWith2) {
                    //如果为2，校验深度为1的是否有物料并库存是lp，zy
                    storageCode = storageCode.substring(0, storageCode.length() - 1) + "1";
                    VHlKwkc queryStock = hlKwkcService.lambdaQuery().eq(VHlKwkc::getStorageCode, storageCode).one();
                    if (Objects.nonNull(queryStock)) {
                        return Result.error("C097(20):出库主表-添加,该储位为二巷道深度为二的储位,[storageCode:%s]深度唯一的已有物料，暂无法生成盘点任务！",storageCode);
                    }
                }
                //根据储位添加物料详情
                List<BusiOmInfo> omInfoList = new ArrayList<>();
                BusiOmInfo info = new BusiOmInfo();
                info.setMaterialCode(stockStorageCode.getMaterialCode());
                info.setMaterialName(stockStorageCode.getMaterialName());
                info.setSupplierCode(stockStorageCode.getSupplierCode());
                info.setPlanNum(stockStorageCode.getStockNum());
                omInfoList.add(info);
                busiOmPage.setBusiOmInfoList(omInfoList);
            } else if (busiOmPage.getOmType().equals(TASK_OM_ZYK)) {
                if (StringUtil.isEmpty(busiOmPage.getAttr1())) {
                    return Result.error("C097(21):出库主表-添加,皱烟库移库单目标库区不能为空！");
                } else {
                    switch (busiOmPage.getAttr1()) {
                        case TASK_BIN_L:
                            break;
                        default:
                            return Result.error("C097(22):出库主表-添加,皱烟库移库单只能是小品规库！");
                    }
                }
            }
        } else {
            String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, busiOmPage.getOmType());
            busiOmPage.setOmNo(code);
        }
        busiOmPage.setIsGenerate(BUSI_DEFAULT_STATUS_0);


        String idCard = busiOmPage.getIdCard();
        if (StringUtils.isNotBlank(idCard)) {
            BaseAuthMana authMana = authManaService.getByIdCard(idCard);
            if (authMana == null) {
                return Result.error("C097(23):出库主表-添加,授权人不存在！");
            }
            long time = authMana.getAuthExpi().getTime();
            if (System.currentTimeMillis() > time) {
                return Result.error("C097(24):出库主表-添加,授权人已到期！");
            }
        }
        if (CollectionUtils.isEmpty(busiOmPage.getBusiOmInfoList())) {
            return Result.error("C097(25):出库主表-添加,出库详细表不能为空！");
        }
        BusiOm busiOm = new BusiOm();
        BeanUtils.copyProperties(busiOmPage, busiOm);
        Integer lineItemNo = 0;
        List<BusiOmInfo> busiOmInfoList = busiOmPage.getBusiOmInfoList();
        for (BusiOmInfo info : busiOmInfoList) {
            if (StringUtil.isEmpty(info.getMaterialCode())) {
                return Result.error("C097(26):出库主表-添加,物料件号不能为空");
            } else {
                if (wmsCheckUtil.getProdHL()) {
                    List<BaseGoods> goodsList = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, info.getMaterialCode()).list();
                    if (CollectionUtil.isEmpty(goodsList)) {
                        return Result.error("C097(27):出库主表-添加,[materialCode:%s]该卷烟编码不存在WMS物料主数据中，请先维护物料主数据！",info.getMaterialCode());
                    }
                }
            }
//            if (info.getPlanNum() == null) {
//                return Result.error("计划数量不能为空");
//            }
//            if (info.getPlanNum().compareTo(BigDecimal.ZERO) <= 0) {
//                return Result.error("计划数量必须大于0");
//            }
            lineItemNo += 10;
            info.setLineItemNo(lineItemNo + "");

            String orderTypeDict = dictService.getTextByCode("is_om_check_stock", "Y");
            if (orderTypeDict.equals(BUSI_OM_TYPE_CHECK_STOCK)) {
                List<BusiStock> listtemp = busiStockService.getMergeStock1(busiOm.getWarehouseCode(), info.getMaterialCode(), null, null, "10011010,10011009,10012001,10011004", null, null, null);
                BigDecimal bigDecimal = listtemp.stream().map(BusiStock::getStockNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                System.out.println(info.getPlanNum());
                System.out.println(bigDecimal);
                if (info.getPlanNum().intValue() > bigDecimal.intValue()) {
                    return Result.error("C097(28):[omsOrderId:%s,materialCode:%s]该物料库存不足!",busiOmPage.getOmsOrderid(), info.getMaterialCode());
                }
            }

            if (wmsCheckUtil.getProdHL()) {
                if (StringUtil.isEmpty(info.getSupplierCode())) {
                    info.setSupplierCode(TASK_SUPPLY_NO);
                }
                if (busiOm.getOmType().equals(TASK_OM_DBCK2B)) {
                    List<BusiStock> listtemp = busiStockService.getMergeStock1(busiOm.getWarehouseCode(), info.getMaterialCode(), null, "K", TASK_300, null, TASK_SUPPLY_NO, null);
                    if (CollectionUtil.isEmpty(listtemp)) {
                        return Result.error("C097(29):[materialCode:%s]立库出移库数量不足，生成移库单失败",info.getMaterialCode());
                    } else {
                        //TODO 这里没有考虑深度2的 库存数
                        Integer reduce = listtemp.stream().map(item -> item.getStockNum().intValue()).reduce(0, Integer::sum);
                        if (info.getPlanNum().intValue() <= reduce) {
                            info.setAttr3("0");
                            busiOmPage.setContAct("PH0");
                        } else {
                            return Result.error("C097(30):[materialCode:%s]立库出移库数量不足，生成移库单失败",info.getMaterialCode());
                        }
                    }
                } else if (busiOm.getOmType().equals(TASK_OM_DBCKYK)) {
                    List<BusiStock> listtempL = busiStockService.getMergeStock1(busiOm.getWarehouseCode(), info.getMaterialCode(), null, "K", TASK_500, null, TASK_SUPPLY_NO, null);
                    if (CollectionUtil.isNotEmpty(listtempL)) {
                        //库存数
                        Integer reduce = listtempL.stream().map(item -> item.getStockNum().intValue()).reduce(0, Integer::sum);
                        if (info.getPlanNum().intValue() <= reduce) {
                            info.setAttr3("0");
                            busiOmPage.setContAct("PH0");
                        } else {
                            return Result.error("C097(31):[materialCode:%s]小品规出移库数量不足，生成移库单失败",info.getMaterialCode());
                        }
                    } else {
                        return Result.error("C097(32):[materialCode:%s]小品规出移库数量不足，生成移库单失败",info.getMaterialCode());
                    }
                } else if (busiOm.getOmType().equals(TASK_OM_ZYK)) {
                    List<BusiStock> listtempZ = busiStockService.getMergeStock1(busiOm.getWarehouseCode(), info.getMaterialCode(), null, "K", TASK_700, null, TASK_SUPPLY_NO, null);
                    if (CollectionUtil.isNotEmpty(listtempZ)) {
                        //库存数
                        Integer reduce = listtempZ.stream().map(item -> item.getStockNum().intValue()).reduce(0, Integer::sum);
                        if (info.getPlanNum().intValue() <= reduce) {
                            info.setAttr3("0");
                            busiOmPage.setContAct("PH0");
                        } else {
                            return Result.error("C097(33):[materialCode:%s]皱烟库出移库数量不足，暂不可生成移库单",info.getMaterialCode());
                        }
                    } else {
                        return Result.error("C097(34):[materialCode:%s]皱烟库出移库数量不足，暂不可生成移库单",info.getMaterialCode());
                    }
                }
            }
        }
        busiOmService.saveMain(busiOm, busiOmInfoList);
        String orderTypeDict = dictService.getTextByCode("is_om_check_stock", "A");
        if (orderTypeDict.equals(BUSI_OM_TYPE_GENERATE_FALIAO)) {
            boolean b = wmsGenerateTaskUtil.generateFaliaobyOm(busiOm.getOmNo());
            log.info("新跃自动生成发料结果：" + b);
        }

        //货权转移-生成发料任务   系统
        if (StringUtils.isNotEmpty(busiOm.getOmType()) && "HQZY".equals(busiOm.getOmType())) {
            LambdaUpdateWrapper<BusiOm> busiOmLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            busiOmLambdaUpdateWrapper.eq(BusiOm::getId, busiOm.getId()).set(BusiOm::getStatus, "已签署");
            boolean update = busiOmService.update(busiOmLambdaUpdateWrapper);
            if (update) {
                LambdaUpdateWrapper<BusiOmInfo> busiOmInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                busiOmInfoLambdaUpdateWrapper.eq(BusiOmInfo::getOmNo, busiOm.getOmNo()).set(BusiOmInfo::getStatus, "已签署");
                boolean b = busiOmInfoService.update(busiOmInfoLambdaUpdateWrapper);
                if (b) {
                    List<ApiEntity> list01 = new ArrayList<>();
                    ApiEntity apiEntity = new ApiEntity();
                    ApiPostPage api = new ApiPostPage();
                    String sourceType = "faliao";
                    String omNo = busiOm.getOmNo();
                    api.setSourceType(sourceType);
                    apiEntity.setId(omNo);
                    list01.add(apiEntity);
                    api.setList01(list01);
                    Result<?> result = postdata(api);
                    if (result.getCode() == 200) {
                        return Result.OK("成功", omNo);
                    } else {
                        return Result.error("C097(35):失败");
                    }
                } else {
                    return Result.error("C097(36):出库详情错误");
                }
            } else {
                return Result.error("C097(37):失败");
            }
        }
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param busiOmPage
     * @return
     */
    @AutoLog(value = "出库主表-编辑")
    @ApiOperation(value = "出库主表-编辑", notes = "出库主表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody BusiOmPage busiOmPage) {
        BusiOm busiOm = new BusiOm();
        BeanUtils.copyProperties(busiOmPage, busiOm);
        BusiOm busiOmEntity = busiOmService.getById(busiOm.getId());
        if (busiOmEntity == null) {
            return Result.error("C097(38):出库主表-编辑,[id:%s]未找到对应数据",busiOm.getId());
        }
        // TODO: 2023/8/25 增加数据字典判断，那种单据可以再次生成
//        if ("1".equals(busiOmEntity.getIsGenerate()) || "是".equals(busiOmEntity.getIsGenerate())) {
//            return Result.error("当前记录已生成发料任务");
//        }
        LambdaQueryWrapper<BusiOmInfo> busiImInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        busiImInfoLambdaQueryWrapper.eq(BusiOmInfo::getOmNo, busiOmEntity.getOmNo());
        List<BusiOmInfo> busiOmInfos = busiOmInfoService.list(busiImInfoLambdaQueryWrapper);

        Integer lineItemNo = 0;
        List<BusiOmInfo> busiOmInfoList = busiOmPage.getBusiOmInfoList();

        List<BusiOmInfo> collect = busiOmInfoList.stream()
                .collect(Collectors.collectingAndThen(Collectors.toCollection(() ->
                        new TreeSet<>(Comparator.comparing(o -> o.getMaterialCode()))), ArrayList::new));

        List<BusiOmInfo> collect1 = busiOmInfos.stream()
                .collect(Collectors.collectingAndThen(Collectors.toCollection(() ->
                        new TreeSet<>(Comparator.comparing(o -> o.getMaterialCode()))), ArrayList::new));

        System.out.println("合并去重后的数据" + collect);
        if (collect1.size() != collect.size()) {
            return Result.error("C097(39):出库主表-编辑,请输入已有物料");
        }
        for (BusiOmInfo info : busiOmInfoList) {

            if (StringUtil.isEmpty(info.getMaterialCode())) {
                return Result.error("C097(40):出库主表-编辑,物料件号不能为空");
            }
            /*if (info.getPlanNum() == null) {
                return Result.error("计划数量不能为空");
            }
            if (info.getPlanNum().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("计划数量必须大于0");
            }*/
            if (StringUtils.isBlank(info.getLineItemNo())) {
                lineItemNo += 10;
                info.setLineItemNo(lineItemNo + "");
            }
            if (StringUtil.isEmpty(info.getMaterialName())) {
                BaseGoods goods = wmsGoodsUtil.getGoods(info.getMaterialCode());
                info.setMaterialName(goods.getMaterialName());
                info.setUnit(goods.getBasicUnit());
            }
            if (StringUtil.isNotEmpty(busiOmPage.getExpressNo())) {
                info.setExpressNo(busiOmPage.getExpressNo());
            }

        }
        busiOmService.updateMain(busiOm, busiOmInfoList);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "出库主表-通过id删除")
    @ApiOperation(value = "出库主表-通过id删除", notes = "出库主表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        String[] omIds = id.split(",");
        for (String omId : omIds) {
            BusiOm om = busiOmService.getById(omId);
            String omNo = om.getOmNo();
            List<BusiOmInfo> omInfos = busiOmInfoService.selectByMainId(omNo);
            if (omInfos == null || omInfos.size() == 0) {
                om.setStatus(TASK_DAYPLAN_STATUS_YQX);
                busiOmService.updateById(om);
                return Result.OK(TASK_DAYPLAN_STATUS_YQX);
            }
            BusiOmInfo omInfo = omInfos.get(0);
            String bcNo = omInfo.getBcNo();
            if (StringUtils.isBlank(bcNo)) {
                boolean flag = false;
                List<BusiOmInfo> omInfos1 = new ArrayList<>();
                for (BusiOmInfo info : omInfos) {
                    if (BUSI_DEFAULT_STATUS_1.equals(info.getIsGenerate())) {
                        omInfos1.add(info);
                    } else {
                        flag = true;
                        info.setStatus("已取消");
                        info.setClearNum(info.getPlanNum());
                        info.setPlanNum(BigDecimal.ZERO);
                        busiOmInfoService.updateById(info);
                    }
                }
                if (omInfos1.isEmpty()) {
                    om.setStatus(TASK_DAYPLAN_STATUS_BFQX);
                    busiOmService.updateById(om);
                    return Result.OK("出库已取消");
                }

                Map<String, List<BusiOmInfo>> map = omInfos1.stream().collect(Collectors.groupingBy(BusiOmInfo::getMaterialCode, Collectors.toList()));
                for (Map.Entry<String, List<BusiOmInfo>> entry : map.entrySet()) {
                    List<BusiOmInfo> value = entry.getValue();
                    BusiOmInfo info = value.get(0);
                    BigDecimal planNum = info.getPlanNum();
                    BigDecimal big = busiDayPlanService.checkCancelOmInfo(value, planNum, "000");
                    if (planNum.compareTo(big) > 0) {
                        if (flag) {
                            return Result.error("C097(41):出库主表-编辑,部分取消成功");
                        }
                        return Result.error("C097(42):出库主表-编辑,出库已完成不能取消");
                    }
                }

                for (Map.Entry<String, List<BusiOmInfo>> entry : map.entrySet()) {
                    busiDayPlanService.cancelOmInfo(entry.getValue(), null, user.getWorkNo(), null, "000");
                }
                om.setStatus(TASK_DAYPLAN_STATUS_YQX);
                busiOmService.updateById(om);
            } else {
                return Result.error(BUSI_CANCEL_OM_MSG);
            }
        }
        return Result.OK(TASK_DAYPLAN_STATUS_YQX);
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "出库主表-通过id删除")
    @ApiOperation(value = "出库主表-通过id删除", notes = "出库主表-通过id删除")
    @GetMapping(value = "/cancelOm")
    public Result<?> cancelOm(@RequestParam(name = "id", required = true) String id,
                              @RequestParam(name = "cancelNum", required = true) BigDecimal cancelNum) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        BusiOmInfo omInfo = busiOmInfoService.getById(id);
        List<BusiOmInfo> list = new ArrayList<>();
        list.add(omInfo);
        busiDayPlanService.cancelOmInfo(list, cancelNum, user.getWorkNo(), null, "000");
        return Result.OK(TASK_DAYPLAN_STATUS_YQX);
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "出库主表-批量删除")
    @ApiOperation(value = "出库主表-批量删除", notes = "出库主表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.busiOmService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 通过id关闭
     *
     * @param id
     * @return
     */
    @AutoLog(value = "出库主表-通过id关闭")
    @ApiOperation(value = "出库主表-通过id关闭", notes = "出库主表-通过id关闭")
    @GetMapping(value = "/close")
    public Result<?> close(@RequestParam(name = "id", required = true) String id) {
        BusiOm om = busiOmService.getById(id);
        if (om == null) {
            return Result.error("C097(43):出库主表-通过id关闭,出库单不存在");
        }
        if (TASK_DAYPLAN_STATUS_YWC.equals(om.getStatus())) {
            return Result.error("C097(44):出库主表-通过id关闭,出库单已完成");
        }
        if (TASK_DAYPLAN_STATUS_YGB.equals(om.getStatus())) {
            return Result.error("C097(45):出库主表-通过id关闭,出库单已关闭");
        }
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtil.isNotEmpty(om.getCreateBy())) {
            if (!StringUtil.equals(om.getCreateBy(), user.getUsername())) {
                return Result.error("C097(46):出库主表-通过id关闭,出库单非本人创建，不可关闭");
            }
        } else if (StringUtil.isNotEmpty(om.getUpdateBy())) {
            if (!StringUtil.equals(om.getUpdateBy(), user.getUsername())) {
                return Result.error("C097(47):出库主表-通过id关闭,出库单非本人最后更新，不可关闭");
            }
        }
        Integer count = busiTaskImService.lambdaQuery().eq(BusiTaskIm::getLinkNo, om.getOmNo()).ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YQX).count();
        if (count > 0) {
            return Result.error("C097(48):出库主表-通过id关闭,在线任务未取消");
        }
        om.setStatus(TASK_DAYPLAN_STATUS_YGB);
        busiOmService.updateById(om);
        return Result.OK(TASK_DAYPLAN_STATUS_YGB);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "出库主表-通过id查询")
    @ApiOperation(value = "出库主表-通过id查询", notes = "出库主表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        BusiOm busiOm = busiOmService.getById(id);
        if (busiOm == null) {
            return Result.error("C097(49):出库主表-通过id查询,[id:%s]未找到对应数据",id);
        }
        return Result.OK(busiOm);

    }


    /**
     * 查询出库表join详细表
     *
     * @return
     */
    @AutoLog(value = "入库详细表-查询出库表join详细表")
    @ApiOperation(value = "入库详细表-查询出库表join详细表", notes = "入库详细表-查询出库表join详细表")
    @GetMapping(value = "/getOmInfoJoinOmList")
    public Result<?> getOmInfoJoinOmList(BusiOmInfo omInfo,
                                         @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                         @RequestParam(name = "pageSize", defaultValue = "5") Integer pageSize) {
        Page<BusiOmInfo> page = new Page<>(pageNo, pageSize);
        page = busiOmInfoService.getOmInfoJoinOmList(page, omInfo);
        return Result.OK(page);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "出库详细表-通过主表ID查询")
    @ApiOperation(value = "出库详细表-通过主表ID查询", notes = "出库详细表-通过主表ID查询")
    @GetMapping(value = "/queryBusiOmInfoByMainId")
    public Result<?> queryBusiOmInfoListByMainId(@RequestParam(name = "id", required = true) String id) {
        List<BusiOmInfo> busiOmInfoList = busiOmInfoService.selectByMainId(id);
        this.buildNumInfo(busiOmInfoList);
        IPage<BusiOmInfo> page = new Page<>();
        page.setRecords(busiOmInfoList);
        page.setTotal(busiOmInfoList.size());
        return Result.OK(page);
    }

    private void buildNumInfo(List<BusiOmInfo> busiOmInfoList) {
        String OmIsJiuSuan = sysDictService.getTextByCode("SXluoji", "OmIsJiuSuan");
        if ("Y".equals(OmIsJiuSuan)) {
            return;
        }

        if (busiOmInfoList == null || busiOmInfoList.size() == 0) {
            return;
        }
        String omNo = busiOmInfoList.get(0).getOmNo();
        BusiOm busiOm = busiOmService.lambdaQuery().eq(BusiOm::getOmNo, omNo).one();
        if (busiOm == null || StringUtil.isEmpty(busiOm.getOmType())) {
            return;
        }
        Map<String, BigDecimal> genNumMap = new HashMap<>(); // 已生成数量
        Map<String, BigDecimal> comNumMap = new HashMap<>(); // 已完成数量
        List<BusiTaskIm> taskIms = busiTaskImService.lambdaQuery().eq(BusiTaskIm::getLinkNo, omNo).list();
        if (taskIms != null && taskIms.size() > 0) {
            List<String> genNumFlags = new ArrayList<>();
            String genNumFlag = sysDictService.getTextByCode("BusiNumConfig", busiOm.getOmType() + "genNum");
            if (StringUtil.isNotEmpty(genNumFlag)) {
                genNumFlags = Arrays.asList(genNumFlag.split(","));
            }
            for (BusiTaskIm taskIm : taskIms) {

                if (genNumFlags.size() > 0 && !genNumFlags.contains(taskIm.getTaskType())) {
                    continue;
                }
                if (StringUtil.isEmpty(taskIm.getLinkLineItemNo())) {
                    taskIm.setLinkLineItemNo("");
                }
                String key = taskIm.getMaterialCode() + "_" + taskIm.getLinkLineItemNo();
                BigDecimal genNum = genNumMap.get(key);
                if (genNum == null) {
                    genNum = BigDecimal.ZERO;
                }
                if (TASK_STATUS_YQX.equals(taskIm.getTaskStatus())) {
                    genNumMap.put(key, genNum.add(taskIm.getCompleteNum()));
                }
                {
                    genNumMap.put(key, genNum.add(taskIm.getTaskNum()));
                }


//                BigDecimal comNum = comNumMap.get(key);
//                if (comNum == null) {
//                    comNum = BigDecimal.ZERO;
//                }
//                comNumMap.put(key, comNum.add(taskIm.getCompleteNum()));
            }
        }
        List<BusiTaskImHis> taskImHiss = busiTaskImHisService.lambdaQuery().eq(BusiTaskImHis::getLinkNo, omNo).list();
        if (taskImHiss != null && taskImHiss.size() > 0) {
            List<String> comNumFlags = new ArrayList<>();
            String comNumFlag = sysDictService.getTextByCode("BusiNumConfig", busiOm.getOmType() + "comNum");
            if (StringUtil.isNotEmpty(comNumFlag)) {
                comNumFlags = Arrays.asList(comNumFlag.split(","));
            }
            for (BusiTaskImHis taskImHis : taskImHiss) {
                if (comNumFlags.size() > 0 && !comNumFlags.contains(taskImHis.getTaskType())) {
                    continue;
                }
                if (StringUtil.isEmpty(taskImHis.getLinkLineItemNo())) {
                    taskImHis.setLinkLineItemNo("");
                }
                String key = taskImHis.getMaterialCode() + "_" + taskImHis.getLinkLineItemNo();
                BigDecimal comNum = comNumMap.get(key);
                if (comNum == null) {
                    comNum = BigDecimal.ZERO;
                }
                comNumMap.put(key, comNum.add(taskImHis.getCompleteNum()));
            }
        }
        for (BusiOmInfo busiOmInfo : busiOmInfoList) {
            busiOmInfo.setStatus("未完成");
            if (StringUtil.isEmpty(busiOmInfo.getLineItemNo())) {
                busiOmInfo.setLineItemNo("");
            }
            String key = busiOmInfo.getMaterialCode() + "_" + busiOmInfo.getLineItemNo();
            BigDecimal genNum = genNumMap.get(key);
            if (genNum != null) {
                busiOmInfo.setGenNum(genNum);
            }
            BigDecimal comNum = comNumMap.get(key);
            if (comNum != null) {
                busiOmInfo.setCompleteNum(comNum);
                if (comNum.compareTo(busiOmInfo.getPlanNum()) >= 0) {
                    busiOmInfo.setStatus("已完成");
                }
            }
        }
    }

    /**
     * 获取打印信息
     *
     * @param omNo 出库单号
     * @param type 打印类型
     * @return
     */
    @AutoLog(value = "出库详细表-通过主表ID查询")
    @ApiOperation(value = "出库详细表-通过主表ID查询", notes = "出库详细表-通过主表ID查询")
    @GetMapping(value = "/getBusiOmPrintInfo")
    public Result<?> getBusiOmPrintInfo(@RequestParam(name = "omNo", required = true) String omNo, @RequestParam(name = "type", required = true) String type) {
        BusiOmPrintInfo printInfo = new BusiOmPrintInfo();
        BusiOm main = busiOmService.getByOmNo(omNo);
        if (main == null) {
            return Result.OK(printInfo);
        }
        BeanUtils.copyProperties(main, printInfo);
        List<BusiOmInfo> infos = busiOmInfoService.selectByMainId(omNo);
        for (BusiOmInfo info : infos) {
            BaseGoods baseGoods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, info.getMaterialCode()).one();
            if (printInfo.getOmType().equals(("DBCK")) || printInfo.getOmType().contains("XSFH")  || printInfo.getOmType().contains("XSTH")) {
                //标准箱体积
                BigDecimal volume = BigDecimal.ZERO;
                try {
                    if (baseGoods != null && baseGoods.getVolume() != null) {
                        volume = new BigDecimal(baseGoods.getVolume());
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
                BigDecimal gennum = BigDecimal.ZERO;
                if (info.getGenNum() != null) {
                    gennum = new BigDecimal(String.valueOf(info.getGenNum()));
                }
                BigDecimal sumVolume = volume.multiply(gennum);  // 计算总体积数
                info.setSumvolume(sumVolume);
                //标准箱数量
                BigDecimal volum = BigDecimal.ZERO;
                if (baseGoods != null && baseGoods.getVolum() != null) {
                    volum = new BigDecimal(baseGoods.getVolum());
                }
                try {
                    BigDecimal sumVolum = gennum.divide(volum, 0, RoundingMode.CEILING).multiply(volume);
                    info.setSumvolume(sumVolum);
                }catch (Exception e){
                    e.printStackTrace();
                }
            }

            if (baseGoods != null) {
                info.setSpecs(baseGoods.getGroes());
            }

            if (StringUtil.isEmpty(printInfo.getAttr5()) || printInfo.getAttr5().equals("补货")) {
                List<LwCusWlData> cusWls = cusWlDataService.lambdaQuery().eq(LwCusWlData::getMatnr, info.getMaterialCode()).list();
                if (!org.springframework.util.CollectionUtils.isEmpty(cusWls)) {
                    info.setAttr5(cusWls.get(0).getKdmat());
                }

            }
//            if ("jhd".equals(type)) {
            // 拣货单
            StringBuffer sourceStorages = new StringBuffer();
            StringBuffer imBatchs = new StringBuffer();
            List<BusiTaskIm> taskImlist = busiTaskImService.lambdaQuery()
                    .eq(BusiTaskIm::getLinkNo, info.getOmNo())
                    .eq(BusiTaskIm::getLinkLineItemNo, info.getLineItemNo())
                    .list();
            for (BusiTaskIm taskIm : taskImlist) {
                if (sourceStorages.indexOf(taskIm.getSourceStorage()) == -1) {
                    sourceStorages.append(taskIm.getSourceStorage() + ",");
                }
                if (imBatchs.indexOf(taskIm.getImBatchNo()) == -1) {
                    imBatchs.append(taskIm.getImBatchNo() + ",");
                }
            }
            if (sourceStorages.length() > 0) {
                sourceStorages.setLength(sourceStorages.length() - 1);
            }
            if (imBatchs.length() > 0) {
                imBatchs.setLength(imBatchs.length() - 1);
            }
            info.setUniqueNo(sourceStorages.toString());
            info.setBatchNo(imBatchs.toString());
//            }
            if (wmsCheckUtil.getProdHL()) {
                try {
                    if (baseGoods.getMaterialCode().equals("KTP001")) {
                        continue;
                    }
                    //条数(STOCK_NUM)*条支比例(T_SIZE)/件支比例(J_SIZE)=件数
                    //条数
                    BigDecimal stockNum = info.getPlanNum();
                    //条支比例
                    BigDecimal tSize = new BigDecimal(baseGoods.getTSize());
                    //件支比例
                    BigDecimal jSize = new BigDecimal(baseGoods.getJSize());
                    //万支支比例
                    BigDecimal wSize = new BigDecimal(baseGoods.getWSize());
                    //件数
                    BigDecimal divide = stockNum.multiply(tSize).divide(jSize, 3, RoundingMode.DOWN);
                    info.setJStockNum(divide);

                    //条数*条支比例/万支支比例=万支数
                    BigDecimal wStockNum = stockNum.multiply(tSize).divide(wSize, 3, RoundingMode.DOWN);
                    info.setWStockNum(wStockNum);
                } catch (Exception e) {
                }
            }
        }
        this.buildNumInfo(infos);

        printInfo.setInfos(infos);

        if (StringUtils.isNotEmpty(printInfo.getOmType()) && printInfo.getOmType().equals("HQZY")) {
            //需求方   needDept
            if (StringUtils.isNotEmpty(printInfo.getNeedDept())) {
                LambdaQueryWrapper<BaseSupply> wrapper = new LambdaQueryWrapper<>();
                BaseSupply two = supplyService.getOne(wrapper.eq(BaseSupply::getSupplyNo, printInfo.getNeedDept()));
                printInfo.setAttr1(two.getSupplyZhName());
            }
        }
        return Result.OK(printInfo);
    }

    /**
     * 获取打印信息，合同
     *
     * @param omNo 出库单号
     * @param type 打印类型
     * @return
     */
    @AutoLog(value = "出库详细表-通过主表ID查询-合同")
    @ApiOperation(value = "出库详细表-通过主表ID查询", notes = "出库详细表-通过主表ID查询-合同")
    @GetMapping(value = "/getBusiOmPrintInfoContract")
    public Result<?> getBusiOmPrintInfoContract(@RequestParam(name = "omNo", required = true) String omNo, @RequestParam(name = "needDept", required = false) String needDept,
                                                @RequestParam(name = "type", required = false) String type) throws Exception {
        if (StringUtils.isEmpty(omNo)) {
            return Result.error("C097(50):缺少必要参数[omNo]！！！");
        }
        BusiOmPrintInfo printInfo = new BusiOmPrintInfo();
        BusiOm main = busiOmService.getByOmNo(omNo);
        if (main == null) {
            return Result.error("C097(51):[omNo:%s]无订单",omNo);
        }
        if ("SF".equals(type)) {
            if (StringUtils.isNotEmpty(needDept)) {
                LambdaUpdateWrapper<BusiOm> objectLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                objectLambdaUpdateWrapper.eq(BusiOm::getOmNo, omNo).set(BusiOm::getNeedDept, needDept);
                boolean update = busiOmService.update(objectLambdaUpdateWrapper);
                if (update) {
                    main.setNeedDept(needDept);
                }
            } else {
                return Result.error("C097(52):调入货主不能为空needDept");
            }
        }

        BeanUtils.copyProperties(main, printInfo);
        List<BusiOmInfo> infos = busiOmInfoService.selectByMainId(omNo);
        for (BusiOmInfo info : infos) {
            BaseGoods baseGoods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, info.getMaterialCode()).one();
            if (baseGoods != null) {
                info.setSpecs(baseGoods.getGroes());
            }

            if (StringUtil.isEmpty(printInfo.getAttr5())) {
                List<LwCusWlData> cusWls = cusWlDataService.lambdaQuery().eq(LwCusWlData::getMatnr, info.getMaterialCode()).list();
                if (!org.springframework.util.CollectionUtils.isEmpty(cusWls)) {
                    info.setAttr5(cusWls.get(0).getKdmat());
                }
            }
            // 拣货单
            StringBuffer sourceStorages = new StringBuffer();
            StringBuffer imBatchs = new StringBuffer();
            List<BusiTaskIm> taskImlist = busiTaskImService.lambdaQuery()
                    .eq(BusiTaskIm::getLinkNo, info.getOmNo())
                    .eq(BusiTaskIm::getLinkLineItemNo, info.getLineItemNo())
                    .list();
            for (BusiTaskIm taskIm : taskImlist) {
                if (sourceStorages.indexOf(taskIm.getSourceStorage()) == -1) {
                    sourceStorages.append(taskIm.getSourceStorage() + ",");
                }
                if (imBatchs.indexOf(taskIm.getImBatchNo()) == -1) {
                    imBatchs.append(taskIm.getImBatchNo() + ",");
                }
            }
            if (sourceStorages.length() > 0) {
                sourceStorages.setLength(sourceStorages.length() - 1);
            }
            if (imBatchs.length() > 0) {
                imBatchs.setLength(imBatchs.length() - 1);
            }
            info.setUniqueNo(sourceStorages.toString());
            info.setBatchNo(imBatchs.toString());
//            }
        }
        this.buildNumInfo(infos);

        printInfo.setInfos(infos);
        //TODO long 2023-7-28
        //供应商  货主
        if (StringUtils.isNotEmpty(printInfo.getWarehouseCode())) {
            LambdaQueryWrapper<BaseSupply> wrapper = new LambdaQueryWrapper<>();
            BaseSupply one = supplyService.getOne(wrapper.eq(BaseSupply::getSupplyNo, printInfo.getInfos().get(0).getSupplierCode()));
            printInfo.setBaseSupplyOne(one);
        }
        //需求方   needDept
        if (StringUtils.isNotEmpty(printInfo.getNeedDept())) {
            LambdaQueryWrapper<BaseSupply> wrapper = new LambdaQueryWrapper<>();
            BaseSupply two = supplyService.getOne(wrapper.eq(BaseSupply::getSupplyNo, printInfo.getNeedDept()));
            printInfo.setBaseSupplyTwo(two);
        }
        if (StringUtil.isNotEmpty(printInfo.getWarehouseCode())) {
            LambdaQueryWrapper<ConfWh> confWhLambdaQueryWrapper = new LambdaQueryWrapper<>();
            ConfWh one = confWhService.getOne(confWhLambdaQueryWrapper.eq(ConfWh::getWarehouseCode, printInfo.getWarehouseCode()));
            printInfo.setWarehouseCode(one.getWhName());
        }
        String createTime = new SimpleDateFormat("yyyy年MM月dd日").format(printInfo.getCreateTime());
        printInfo.setUpdateBy(createTime);

        //平台
        if (!"html".equals(type)) {
            //合同重复签署
            if ("SF".equals(type)) {
                //pdf文件名
                String fileName = printInfo.getOmNo() + "-" + UUID.randomUUID() + ".pdf";
                //pdf文件输出路径
                String out = uploadpath + "\\" + fileName;

                try {
                    if (StringUtils.isEmpty(printInfo.getBaseSupplyOne().getAttr2()) || StringUtils.isEmpty(printInfo.getBaseSupplyOne().getAttr3())) {
                        return Result.error("C097(53):合同签署USERID或项目编码不能为空");
                    }
                    File file = new File(out);
                    file.getParentFile().mkdirs();
                    new BusiOmController().dataToPdf(out, printInfo);
                    //TODO 出质人 获取安心签响应合同编码
                    Result<?> result = cfcaFeign.cfca3203(out, printInfo.getBaseSupplyOne().getAttr2(), printInfo.getBaseSupplyOne().getAttr3(), "HQZY");
                    log.info("上传合同并签署-{}" + result);
                    Result ret = JSONObject.parseObject(JSON.toJSONString(result)).toJavaObject(Result.class);
                    if (ret.getCode() == 200) {
                        Object result1 = ret.getResult();
                        net.sf.json.JSONObject jsonObject1 = net.sf.json.JSONObject.fromObject(result1);
                        net.sf.json.JSONObject contract = jsonObject1.getJSONObject("contract");
                        String contractNo = contract.getString("contractNo");
                        System.out.println(contractNo);

                        if (StringUtils.isNotEmpty(contractNo)) {
                            log.info("合同编号" + contractNo);
                            LambdaUpdateWrapper<BusiOm> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                            lambdaUpdateWrapper.eq(BusiOm::getOmNo, omNo).set(BusiOm::getAttr4, contractNo);
                            boolean update = busiOmService.update(lambdaUpdateWrapper);
                            if (update) {
                                Result<?> res1 = cfcaFeign.cfcaDownload(contractNo);
                                if (res1.getCode() == 200) {
                                    String res3 = contractNo + ".pdf";
                                    LambdaUpdateWrapper<BusiOm> updateWrapper = new LambdaUpdateWrapper<>();
                                    updateWrapper.eq(BusiOm::getOmNo, omNo).set(BusiOm::getAttr3, res3);
                                    boolean u = busiOmService.update(updateWrapper);
                                }
                            }
                        } else {
                            return Result.error(result.getMessage());
                        }
                    } else {
//                return result;
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                } catch (DocumentException e) {
                    throw new RuntimeException(e);
                } catch (Exception e) {
                    log.info("上传合同并签署-" + e);
                }
            }

            if ("SF".equals(type) && StringUtils.isNotEmpty(needDept)) {
                //货权转移-下架归位
                List<ApiEntity> list01 = new ArrayList<>();
                ApiEntity apiEntity = new ApiEntity();
                ApiPostPage api1 = new ApiPostPage();

                String sourceType1 = "xiajia";
                String id = printInfo.getId();
                apiEntity.setId(id);
                api1.setSourceType(sourceType1);
                list01.add(apiEntity);
                api1.setList01(list01);
                Result<?> result1 = postdata(api1);
                if (result1.getCode() != 200) {
                    return Result.error("C097(54):下架失败");
                }

                List<ApiEntity> list02 = new ArrayList<>();
                ApiEntity apiEntity2 = new ApiEntity();
                ApiPostPage api2 = new ApiPostPage();
                String sourceType2 = "jipei";
                api2.setSourceType(sourceType2);
                apiEntity2.setId(id);
                list02.add(apiEntity2);
                api2.setList01(list02);
                Result<?> result2 = postdata(api2);
                if (result2.getCode() != 200) {
                    return Result.error("C097(55):归位失败");
                }
            }
        } else if ("html".equals(type)) { //系统
            if (StringUtils.isEmpty(printInfo.getAttr3()) && StringUtils.isEmpty(printInfo.getAttr4())) {
                //pdf文件名
                String fileName = printInfo.getOmNo() + "-" + UUID.randomUUID() + ".pdf";
                //pdf文件输出路径
                String out = uploadpath + "\\" + fileName;

                try {
                    if (StringUtils.isEmpty(printInfo.getBaseSupplyOne().getAttr2()) || StringUtils.isEmpty(printInfo.getBaseSupplyOne().getAttr3())) {
                        return Result.error("C097(56):合同签署USERID或项目编码不能为空");
                    }
                    File file = new File(out);
                    file.getParentFile().mkdirs();
                    new BusiOmController().dataToPdf(out, printInfo);
                    //TODO 出质人 获取安心签响应合同编码
                    Result<?> result = cfcaFeign.cfca3203(out, printInfo.getBaseSupplyOne().getAttr2(), printInfo.getBaseSupplyOne().getAttr3(), "HQZY");
                    System.out.println(JSON.toJSONString(result));
                    log.info("上传合同并签署-{}" + result);
                    Result ret = JSONObject.parseObject(JSON.toJSONString(result)).toJavaObject(Result.class);
                    if (ret.getCode() == 200) {
                        Object result1 = ret.getResult();
                        net.sf.json.JSONObject jsonObject1 = net.sf.json.JSONObject.fromObject(result1);
                        net.sf.json.JSONObject contract = jsonObject1.getJSONObject("contract");
                        String contractNo = contract.getString("contractNo");
                        System.out.println(contractNo);

                        if (StringUtils.isNotEmpty(contractNo)) {
                            log.info("合同编号" + contractNo);
                            LambdaUpdateWrapper<BusiOm> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                            lambdaUpdateWrapper.eq(BusiOm::getOmNo, omNo).set(BusiOm::getAttr4, contractNo);
                            boolean update = busiOmService.update(lambdaUpdateWrapper);
                            if (update) {
                                Result<?> res1 = cfcaFeign.cfcaDownload(contractNo);
                                if (res1.getCode() == 200) {
                                    String res3 = contractNo + ".pdf";
                                    LambdaUpdateWrapper<BusiOm> updateWrapper = new LambdaUpdateWrapper<>();
                                    updateWrapper.eq(BusiOm::getOmNo, omNo).set(BusiOm::getAttr3, res3);
                                    boolean u = busiOmService.update(updateWrapper);
                                    if (u) {
                                        if (StringUtils.isNotEmpty(printInfo.getNeedDept())) {
                                            //货权转移-下架归位
                                            List<ApiEntity> list01 = new ArrayList<>();
                                            ApiEntity apiEntity = new ApiEntity();
                                            ApiPostPage api1 = new ApiPostPage();

                                            String sourceType1 = "xiajia";
                                            String id = printInfo.getId();
                                            apiEntity.setId(id);
                                            api1.setSourceType(sourceType1);
                                            list01.add(apiEntity);
                                            api1.setList01(list01);
                                            Result<?> res5 = postdata(api1);
                                            if (res5.getCode() != 200) {
                                                return Result.error("C097(57):下架失败");
                                            }

                                            List<ApiEntity> list02 = new ArrayList<>();
                                            ApiEntity apiEntity2 = new ApiEntity();
                                            ApiPostPage api2 = new ApiPostPage();
                                            String sourceType2 = "jipei";
                                            api2.setSourceType(sourceType2);
                                            apiEntity2.setId(id);
                                            list02.add(apiEntity2);
                                            api2.setList01(list02);
                                            Result<?> res6 = postdata(api2);
                                            if (res6.getCode() != 200) {
                                                return Result.error("C097(58):归位失败");
                                            }
                                        } else {
                                            return Result.error("C097(59):客户不能为空");
                                        }
                                    }
                                }
                            }
                        } else {
                            return Result.error(result.getMessage());
                        }
                    } else {
//                return result;
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                } catch (DocumentException e) {
                    throw new RuntimeException(e);
                } catch (Exception e) {
                    log.info("上传合同并签署-" + e);
                }
            }
        }

        return Result.OK(printInfo);
    }

    /**
     * 出库详细表-通过主表ID查询-供应商
     *
     * @param id
     * @return
     */
    @AutoLog(value = "出库详细表-通过主表ID查询-供应商")
    @ApiOperation(value = "出库详细表-通过主表ID查询-供应商", notes = "出库详细表-通过主表ID查询-供应商")
    @GetMapping(value = "/queryBusiOmAndSupply")
    public Result<?> queryBusiOmAndSupply(@RequestParam(value = "id", required = false) String id) {
        System.out.println("id = " + id);
        BusiOmPrintInfo printInfo = new BusiOmPrintInfo();
        BusiOm byId = busiOmService.getById(id);
        BeanUtils.copyProperties(byId, printInfo);
        //供应商  warehouseCode
        if (StringUtils.isNotEmpty(byId.getWarehouseCode())) {
            LambdaQueryWrapper<BaseSupply> wrapper = new LambdaQueryWrapper<>();
            BaseSupply one = supplyService.getOne(wrapper.eq(BaseSupply::getSupplyNo, printInfo.getWarehouseCode()));
            printInfo.setBaseSupplyOne(one);
        }
        //需求方   needDept
        if (StringUtils.isNotEmpty(byId.getNeedDept())) {
            LambdaQueryWrapper<BaseSupply> wrapper = new LambdaQueryWrapper<>();
            BaseSupply two = supplyService.getOne(wrapper.eq(BaseSupply::getSupplyNo, printInfo.getNeedDept()));
            printInfo.setBaseSupplyTwo(two);
        }
        return Result.OK(printInfo);
    }

    /**
     * 通过id查询
     *
     * @return
     */
    @AutoLog(value = "出库详细表-通过主表ID查询")
    @ApiOperation(value = "出库详细表-通过主表ID查询", notes = "出库详细表-通过主表ID查询")
    @GetMapping(value = "/queryBusiOmInfo")
    public Result<?> queryBusiOmInfo(BusiOmInfo busiOm,
                                     @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                     @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                     HttpServletRequest req) {
        Page<BusiOmInfo> page = new Page<>(pageNo, pageSize);
        page = busiOmInfoService.getBusiOmInfoPage(page, busiOm);
        return Result.OK(page);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param busiOm
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiOm busiOm) {
        // Step.1 组装查询条件查询数据
        QueryWrapper<BusiOm> queryWrapper = QueryGenerator.initQueryWrapper(busiOm, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        //Step.2 获取导出数据
        List<BusiOm> queryList = busiOmService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<BusiOm> busiOmList = new ArrayList<BusiOm>();
        if (oConvertUtils.isEmpty(selections)) {
            busiOmList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            busiOmList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        }

        if (wmsCheckUtil.getZdjy()) {
            // Step.3 组装pageList
            List<BusiOmImportPage> pageList = new ArrayList<BusiOmImportPage>();
            for (BusiOm main : busiOmList) {
                BusiOmImportPage vo = new BusiOmImportPage();
                BeanUtils.copyProperties(main, vo);
                List<BusiOmInfo> busiOmInfoList = busiOmInfoService.selectByMainId(main.getOmNo());
                this.buildNumInfo(busiOmInfoList);

                List<BusiOmImportInfo> busiOmImportInfos = new ArrayList<>();
                for (BusiOmInfo busiOmInfo : busiOmInfoList) {
                    BusiOmImportInfo busiOmImportInfo = new BusiOmImportInfo();
                    BeanUtils.copyProperties(busiOmInfo, busiOmImportInfo);
                    busiOmImportInfos.add(busiOmImportInfo);
                }
                vo.setBusiOmInfoList(busiOmImportInfos);
                pageList.add(vo);
            }

            // Step.4 AutoPoi 导出Excel
            ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
            mv.addObject(NormalExcelConstants.FILE_NAME, "出库主表列表");
            mv.addObject(NormalExcelConstants.CLASS, BusiOmImportPage.class);
            mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("出库主表数据", "导出人:" + sysUser.getRealname(), "出库主表"));
            mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
            return mv;
        } else {
            return exportXlsRb(busiOmList);
        }
    }

    public ModelAndView exportXlsRb(List<BusiOm> busiOmList) {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        // Step.3 组装pageList
        List<BusiOmImportRbPage> pageList = new ArrayList<BusiOmImportRbPage>();
        for (BusiOm main : busiOmList) {
            BusiOmImportRbPage vo = new BusiOmImportRbPage();
            BeanUtils.copyProperties(main, vo);
            vo.setAttr2("0");
            List<BusiOmInfo> busiOmInfoList = busiOmInfoService.selectByMainId(main.getOmNo());
            this.buildNumInfo(busiOmInfoList);

            List<BusiOmImportInfoRb> busiOmImportInfos = new ArrayList<>();
            for (BusiOmInfo busiOmInfo : busiOmInfoList) {
                BusiOmImportInfoRb busiOmImportInfo = new BusiOmImportInfoRb();
                BeanUtils.copyProperties(busiOmInfo, busiOmImportInfo);
                busiOmImportInfos.add(busiOmImportInfo);
            }
            vo.setBusiOmInfoList(busiOmImportInfos);
            pageList.add(vo);
        }

        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "出库主表列表");
        mv.addObject(NormalExcelConstants.CLASS, BusiOmImportRbPage.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("出库主表数据", "导出人:" + sysUser.getRealname(), "出库主表"));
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
                int size = 0;
                if (wmsCheckUtil.getZdjy()) {
                    List<BusiOmImportPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiOmImportPage.class, params);
                    for (BusiOmImportPage page : list) {
                        BusiOm po = new BusiOm();
                        BeanUtils.copyProperties(page, po);
                        po.setStatus(TASK_DAYPLAN_STATUS_WWC);
                        po.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, po.getOmType());
                        po.setOmNo(code);
                        List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
                        for (BusiOmImportInfo info : page.getBusiOmInfoList()) {
                            BusiOmInfo busiOmInfo = new BusiOmInfo();
                            BeanUtils.copyProperties(info, busiOmInfo);
                            busiOmInfoList.add(busiOmInfo);
                        }
                        busiOmService.saveMain(po, busiOmInfoList);
                    }
                    size = list.size();
                } else {
                    List<BusiOmImportRbPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiOmImportRbPage.class, params);
                    for (BusiOmImportRbPage page : list) {
                        if (StringUtil.isEmpty(page.getWarehouseCode())) {
                            return Result.error("C097(60):仓库编号不能为空");
                        }
                        if (StringUtil.isEmpty(page.getOmType())) {
                            return Result.error("C097(61):计划类型不能为空");
                        }
                        if (page.getBusiOmInfoList() == null || page.getBusiOmInfoList().size() == 0) {
                            return Result.error("C097(62):出库详细不能为空");
                        }
                        for (BusiOmImportInfoRb info : page.getBusiOmInfoList()) {
                            if (StringUtil.isEmpty(info.getMaterialCode())) {
                                return Result.error("C097(63):物料件号不能为空");
                            }
                            if (info.getPlanNum() == null) {
                                return Result.error("C097(64):计划数量不能为空");
                            }
//                            if (info.getPlanNum().compareTo(BigDecimal.ZERO) <= 0) {
//                                return Result.error("计划数量必须大于0");
//                            }
                        }
                    }
                    Long l = 1L;
                    for (BusiOmImportRbPage page : list) {
                        BusiOm po = new BusiOm();
                        BeanUtils.copyProperties(page, po);
                        po.setStatus(TASK_DAYPLAN_STATUS_WWC);
                        po.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, po.getOmType());
                        if (StringUtil.isNotEmpty(po.getOmNo())) {
                            if (StringUtil.isEmpty(page.getOmNo())) {
                                return Result.error("C097(65):[index:%s]此行计划编号为空",l++);
                            }
                            if (StringUtil.isEmpty(page.getOmType())) {
                                return Result.error("C097(66):[index:%s]此行订单类型为空",l++);
                            }
                            List<BusiOm> works = busiOmService.lambdaQuery().eq(BusiOm::getOmNo, page.getOmNo()).list();
                            if (works != null && works.size() > 0) {
                                return Result.error("C097(67):[index:%s]此行编号已存在",l++);
                            }
                        } else {
                            po.setOmNo(code);
                        }
                        List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
                        for (BusiOmImportInfoRb info : page.getBusiOmInfoList()) {
                            BusiOmInfo busiOmInfo = new BusiOmInfo();
                            BeanUtils.copyProperties(info, busiOmInfo);
                            BaseGoodsSupply goodsSup = goodsUtil.getGoodsSup(po.getWarehouseCode(), busiOmInfo.getMaterialCode(), busiOmInfo.getSupplierCode());
                            if (goodsSup != null) {
                                busiOmInfo.setMaterialName(goodsSup.getMaterialName());
                                busiOmInfo.setSupplierName(goodsSup.getSupplierName());
                            }
                            BaseGoods materialCode = baseGoodsService.getByGoodsNo(info.getMaterialCode());
                            if (materialCode == null) {
                                return Result.error("C097(68):[materialCode:%s]物料信息不存在" , info.getMaterialCode());
                            } else {
                                busiOmInfo.setUnit(materialCode.getBasicUnit());
                            }
                            busiOmInfoList.add(busiOmInfo);
                        }
                        busiOmService.saveMain(po, busiOmInfoList);
                    }
                    size = list.size();
                }
                return Result.OK("文件导入成功！数据行数:" + size);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C097(69):文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C097(70):文件导入失败！");
    }


    /**
     * 根据单号查找盛具
     *
     * @param
     * @return
     */
    @AutoLog(value = "根据单号查找盛具")
    @ApiOperation(value = "根据单号查找盛具", notes = "根据单号查找盛具")
    @GetMapping(value = "/getexpressno")
    public Result<?> getexpressno(@RequestParam(name = "expressNo", required = true) String expressNo) {
        List<BusiTaskIm> busiTaskImlist = busiTaskImService.lambdaQuery().and(
                        item -> item.eq(BusiTaskIm::getExpressNo, expressNo)
                                .or().eq(BusiTaskIm::getOmsOrderid, expressNo)
                                .or().eq(BusiTaskIm::getWarehouseCode, expressNo)
                                .or().eq(BusiTaskIm::getStackNo, expressNo))
                .eq(BusiTaskIm::getTaskType, "fanbao")
                .list();
        //查询出推荐包材
        List<BusiResourcePlan> fanbaoResPlan2 = busiResourcePlanService.getFanbaoResPlan2(busiTaskImlist.get(0).getLinkNo(), busiTaskImlist.get(0).getLinkType());
        //面单总体重
        BigDecimal sumztnw = BigDecimal.ZERO;
        //面单总体积
        BigDecimal sumvolume = BigDecimal.ZERO;
        for (BusiTaskIm busiTaskIm : busiTaskImlist) {
            BaseGoods baseGoods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, busiTaskIm.getMaterialCode()).one();
            //物料净重
            BigDecimal nw = null;
            if (StringUtils.isEmpty(baseGoods.getNw())) {
                nw = new BigDecimal(baseGoods.getNw());
            }
            //计划数量
            BigDecimal num = new BigDecimal(String.valueOf(busiTaskIm.getTaskNum()));
            //重量
            BigDecimal ztnw = nw.multiply(num);
            //长
            BigDecimal longs = new BigDecimal(String.valueOf(baseGoods.getLongs()));
            //宽
            BigDecimal widths = new BigDecimal(String.valueOf(baseGoods.getWidths()));
            //高
            BigDecimal hight = new BigDecimal(String.valueOf(baseGoods.getHeighs()));
            //体积
            BigDecimal volume = longs.multiply(widths).multiply(hight).multiply(num);
            //单个物料总体重
            sumztnw = sumztnw.add(ztnw);
            //单个物料总体积
            sumvolume = sumvolume.add(volume);
        }
        String s = String.valueOf(sumvolume);
        Page<BaseContainer> page = new Page<BaseContainer>(1, 4);
        QueryWrapper<BaseContainer> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().ge(BaseContainer::getVolume, s).

                orderByAsc(BaseContainer::getCapacity);
        IPage<BaseContainer> pageList = baseContainerService.page(page, queryWrapper);
        List<BaseContainer> records = pageList.getRecords();
        //根据资源使用计划类型查询出盛具主表
        for (BusiResourcePlan busiResourcePlan : fanbaoResPlan2) {
            LambdaQueryWrapper<BaseContainer> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseContainer::getContainerType, busiResourcePlan.getResourceType());
            qw.eq(BaseContainer::getContainerGenre, "1");
            List<BaseContainer> list = baseContainerService.list(qw);
            if (CollectionUtils.isNotEmpty(list)) {
                records.add(list.get(0));
            }
        }
        return Result.OK(records);
    }


    /**
     * 根据物流单号查询任务
     *
     * @param
     * @return
     */
    @AutoLog(value = "根据物流单号查询任务")
    @ApiOperation(value = "根据物流单号查询任务", notes = "根据物流单号查询任务")
    @GetMapping(value = "/getTaskImexpressno")
    public Result<?> getTaskImexpressno(@RequestParam(name = "expressNo", required = false) String expressNo,
                                        @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                        @RequestParam(name = "taskType", required = false) String taskType,
                                        @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                        @RequestParam(name = "linkNo", required = false) String linkNo) {

        Page<BusiTaskIm> page = new Page<BusiTaskIm>(pageNo, pageSize);
        HashMap map = new HashMap();
        map.put("expressNo", expressNo);//快递单号或者仓储单号
        map.put("linkNo", linkNo);
        map.put("taskType", taskType);
        IPage<BusiTaskIm> taskListexpressNo = busiTaskImService.getTaskListexpressNo(page, map);
        List<BusiTaskIm> records = taskListexpressNo.getRecords();
        for (BusiTaskIm busiTaskIms : records) {
            List<BusiTaskIm> busiTaskImlist = busiTaskImService.lambdaQuery()
                    .and(item -> item.eq(BusiTaskIm::getExpressNo, busiTaskIms.getExpressNo())
                            .or().eq(BusiTaskIm::getOmsOrderid, busiTaskIms.getOmsOrderid())).
                    eq(BusiTaskIm::getTaskType, taskType).
                    eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC).list();
            //查询源计划单
            QueryWrapper<BusiDayPlan> busiDayPlanqw = new QueryWrapper<>();
            busiDayPlanqw.select("MAX(typeoforder) AS typeoforder,MAX(warehouse_code) AS warehouse_code");
            busiDayPlanqw.eq("bc_no", busiTaskIms.getLinkNo());
            busiDayPlanqw.groupBy("bc_no");
            BusiDayPlan busiDayPlan = busiDayPlanService.getOne(busiDayPlanqw, false);
            if (busiDayPlan != null) {
                busiTaskIms.setTypeoforder(busiDayPlan.getTypeoforder());
                busiTaskIms.setWarehouseCode(busiDayPlan.getWarehouseCode());
            }
            //面单总体重
            BigDecimal sumztnw = BigDecimal.ZERO;
            //面单总体积
            BigDecimal sumvolume = BigDecimal.ZERO;
            for (BusiTaskIm busiTaskIm : busiTaskImlist) {
                BaseGoods baseGoods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, busiTaskIm.getMaterialCode()).one();
                //物料净重
                if (baseGoods != null) {
                    BigDecimal nw = new BigDecimal("0");
                    BigDecimal num = new BigDecimal("0");
                    BigDecimal longs = new BigDecimal("0");
                    BigDecimal widths = new BigDecimal("0");
                    BigDecimal hight = new BigDecimal("0");
                    if (StringUtils.isNotEmpty(baseGoods.getNw())) {
                        nw = new BigDecimal(baseGoods.getNw());
                    }
                    //计划数量
                    if (busiTaskIm.getTaskNum() != null) {
                        num = new BigDecimal(String.valueOf(busiTaskIm.getTaskNum()));
                    }
                    //重量
                    BigDecimal ztnw = nw.multiply(num);
                    //长
                    if (baseGoods.getLongs() != null) {
                        longs = new BigDecimal(String.valueOf(baseGoods.getLongs()));
                    }
                    //宽
                    if (baseGoods.getWidths() != null) {
                        widths = new BigDecimal(String.valueOf(baseGoods.getWidths()));
                    }
                    //高
                    if (baseGoods.getHeighs() != null) {
                        hight = new BigDecimal(String.valueOf(baseGoods.getHeighs()));
                    }
                    //体积
                    BigDecimal volume = longs.multiply(widths).multiply(hight).multiply(num);
                    //单个物料总体重
                    sumztnw = sumztnw.add(ztnw);
                    //单个物料总体积
                    sumvolume = sumvolume.add(volume);
                }
            }
            busiTaskIms.setSumvolume(String.valueOf(sumvolume));
            busiTaskIms.setSumztnw(String.valueOf(sumztnw));
        }
        System.out.println("1111");
        return Result.OK(taskListexpressNo);
    }


    /**
     * 根据物流单号查询任务详情
     *
     * @param
     * @return
     */
    @AutoLog(value = "根据物流单号查询任务详情")
    @ApiOperation(value = "根据物流单号查询任务详情", notes = "根据物流单号查询任务详情")
    @GetMapping(value = "/getTaskImexpressnoxq")
    public Result<?> getTaskImexpressnoxq(@RequestParam(name = "expressNo", required = true) String expressNo,
                                          @RequestParam(name = "taskType", required = false) String taskType,
                                          @RequestParam(name = "linkNo", required = false) String linkNo) {

        HashMap map = new HashMap();
        map.put("expressNo", expressNo);
        map.put("linkNo", linkNo);
        map.put("taskType", taskType);
        List<BusiTaskIm> taskList = busiTaskImService.getTaskListexpressNo2(map);

        return Result.ok(String.valueOf(taskList));
    }


    /**
     * 根据单号查询出二次分拣任务
     *
     * @param linkNo   单号
     * @param taskType 任务类型
     * @param materialCode  物料编码
     * @return
     */
    @AutoLog(value = "根据单号查询出二次分拣")
    @ApiOperation(value = "根据单号查询出二次分拣", notes = "根据单号查询出二次分拣")
    @GetMapping(value = "/getTaskListecfj")
    public Result<?> getTaskListecfj(@RequestParam(name = "linkNo", required = true) String linkNo,
                                     @RequestParam(name = "taskType", required = false) String taskType,
                                     @RequestParam(name = "materialCode", required = false) String materialCode) {

        HashMap map = new HashMap();
        map.put("linkNo", linkNo);
        map.put("taskType", taskType);
        map.put("materialCode", materialCode);
        List<BusiTaskIm> taskList = busiTaskImService.getTaskListecfj(map);

        return Result.ok(String.valueOf(taskList));
    }

    /**
     * 根据单号查询出二次分拣详情
     *
     * @param linkNo   单号
     * @param taskType 任务类型
     * @param materialCode  物料编码	public Result<?> getTaskListecfjxq(@RequestParam(name="linkNo",required=true) String linkNo,
     * @return
     */
    @AutoLog(value = "根据单号查询出二次分拣详情")
    @ApiOperation(value = "根据单号查询出二次分拣详情", notes = "根据单号查询出二次分拣详情")
    @GetMapping(value = "/getTaskListecfjxq")
    public Result<?> getTaskListecfjxq(@RequestParam(name = "linkNo", required = true) String linkNo,
                                       @RequestParam(name = "taskType", required = false) String taskType,
                                       @RequestParam(name = "materialCode", required = false) String materialCode) {
        List<BusiDayPlan> result = new ArrayList<>();
        //查询出库主表
        LambdaQueryWrapper<BusiOm> qw2 = new LambdaQueryWrapper<>();
        qw2.eq(BusiOm::getOmNo, linkNo);
        BusiOm busiOm = busiOmService.getOne(qw2, false);
        if (BUSI_OM_TYPE.equals(busiOm.getOmType())) {
            //预包装数量
            int sum = Integer.parseInt(busiOm.getNumberOfPrepackages());
            //根据单号查询出库子表
            LambdaQueryWrapper<BusiOmInfo> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiOmInfo::getOmNo, busiOm.getOmNo());
            List<BusiOmInfo> list = busiOmInfoService.list(qw);
            int nextStack = 1;
            for (int i = 0; i < sum; i++) {
                //String stackno = "AA" + StringUtil.leftPad(nextStack, 4, '0')+"-"+busiOm.getOmNo();
                String stackno = StringUtil.leftPad(nextStack, 2, '0') + "-" + busiOm.getOmNo();
                getAndAddStack(stackno);

                String stackno2 = "MD" + StringUtil.leftPad(nextStack, 4, '0') + "-" + busiOm.getOmNo();
                getAndAddStack(stackno2);

                nextStack = nextStack + 1;
                for (BusiOmInfo busiOmInfo : list) {
                    BigDecimal planNums = new BigDecimal(busiOmInfo.getPlanNum().toString());
                    BigDecimal sums = new BigDecimal(sum);
                    BigDecimal sum2 = planNums.divide(sums, 6, RoundingMode.UP);
                    BusiDayPlan busiDayPlan = new BusiDayPlan();
                    busiDayPlan.setBcNo(linkNo);
                    busiDayPlan.setPartCode(busiOmInfo.getMaterialCode());
                    busiDayPlan.setPartName(busiOmInfo.getMaterialName());
                    busiDayPlan.setStaCode(stackno);
                    busiDayPlan.setOmsOrderid(busiOmInfo.getOmsOrderid());
                    busiDayPlan.setExpressNo(stackno2);
                    String sum3 = String.valueOf(sum2);
                    busiDayPlan.setNum(Integer.parseInt(sum3.substring(0, sum3.lastIndexOf("."))));
                    result.add(busiDayPlan);
                }
            }
        } else {
            HashMap<String, String> map = new HashMap();
            HashMap<String, String> mapquery = new HashMap();
            mapquery.put("linkNo", linkNo);
            //map.put("taskType",taskType);
            mapquery.put("materialCode", materialCode);
            List<BusiDayPlan> taskList = new ArrayList<>();
            //查询仓库是否开启了状态审批
            ConfWhControl confWhControl = (ConfWhControl) wmsRedisUtil.queryConfTableType("conf_wh_control", busiOm.getWarehouseCode(), null, null, null, null, null, null, null, null, null);
            if (confWhControl != null) {
                if (StringUtils.isNotEmpty(confWhControl.getTallyType()) && BUSI_STATUS_ONE.equals(confWhControl.getTallyType())) {
                    taskList = busiTaskImService.getTaskListecfjxq2(mapquery);
                } else {
                    taskList = busiTaskImService.getTaskListecfjxq(mapquery);
                }
            } else {
                taskList = busiTaskImService.getTaskListecfjxq(mapquery);
            }
            int nextStack = 1;
            LambdaQueryWrapper<BusiTaskIm> qwTaskImstack = new LambdaQueryWrapper<>();
            qwTaskImstack.eq(BusiTaskIm::getLinkNo, linkNo);
            qwTaskImstack.eq(BusiTaskIm::getTaskType, "fanbao");
            List<BusiTaskIm> liststack = busiTaskImService.list(qwTaskImstack);
            List<BusiDayPlan> liststackres = new ArrayList<>();
            /*for (BusiTaskIm taskIm : liststack) {
                map.put(taskIm.getExpressNo(), taskIm.getStackNo());
            }*/
            nextStack = map.size() + 1;
            for (BusiDayPlan busiDayPlan : taskList) {
                map.put(busiDayPlan.getExpressNo(), busiDayPlan.getBasketNo());
                busiDayPlan.setStaCode("");

                String expressNo = busiDayPlan.getExpressNo();
                try {
                    String StackNo = map.get(expressNo);
                    if (StringUtil.isNotEmpty(StackNo)) {
                        busiDayPlan.setStaCode(StackNo);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                liststackres.add(busiDayPlan);
            }

            for (BusiDayPlan liststackre : liststackres) {
                if (StringUtil.isEmpty(liststackre.getStaCode())) {
                    String expressNo = liststackre.getExpressNo();
                    try {
                        String StackNo = map.get(expressNo);
                        if (StringUtil.isNotEmpty(StackNo)) {
                            liststackre.setStaCode(StackNo);
                        } else {
                            //String stackno = "AA" + StringUtil.leftPad(nextStack, 4, '0')+"-"+busiOm.getOmNo();
                            String stackno = StringUtil.leftPad(nextStack, 2, '0') + "-" + busiOm.getOmNo();
                            getAndAddStack(stackno);
                            nextStack = nextStack + 1;
                            map.put(expressNo, stackno);
                            liststackre.setStaCode(stackno);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                result.add(liststackre);
            }
        }
        return Result.ok(result.toString());
    }

    private void getAndAddStack(String StackNo) {
        BaseContainerType baseContainerType = wmsContainerUtil.getByStackNo(StackNo);
        if (baseContainerType == null) {
            baseContainerType = new BaseContainerType();
            baseContainerType.setContainerNo(StackNo);
            baseContainerType.setRemark(StackNo);
            baseContainerType.setRfid(StackNo);
            baseContainerType.setIsActive("1");
            baseContainerType.setIsUse("0");
            baseContainerType.setStartDate(new Date());
            baseContainerType.setPrice(new BigDecimal("0"));
            baseContainerType.setContainerType(BUSI_COMT_TYPE_CODE);
            baseContainerType.setGpsId("");
            containerTypeService.save(baseContainerType);
        }

    }

    /**
     * 根据任务单号查询任务
     *
     * @param taskNo 任务单号
     * @return
     */
    @AutoLog(value = "根据任务单号查询任务")
    @ApiOperation(value = "根据任务单号查询任务", notes = "根据任务单号查询任务")
    @GetMapping(value = "/getTaskNo")
    public Result<?> getTaskNo(@RequestParam(name = "taskNo", required = true) String taskNo
    ) {
        LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
        qw.eq(BusiTaskIm::getTaskNo, taskNo);
        BusiTaskIm busiTaskIm = busiTaskImService.getOne(qw);
        BigDecimal a = new BigDecimal(1);
        busiTaskIm.setScanNum(busiTaskIm.getScanNum().add(a));
        return Result.ok(String.valueOf(busiTaskImService.updateById(busiTaskIm)));
    }

    /**
     * 查询已出库完成的任务
     *
     * @return
     */
    @AutoLog(value = "查询已出库完成的任务")
    @ApiOperation(value = "查询已出库完成的任务", notes = "查询已出库完成的任务")
    @GetMapping(value = "/getchukuywc")
    public Result<?> getchukuywc(@RequestParam(name = "time", required = false) String time,
                                 @RequestParam(name = "stackNo", required = false) String stackNo,
                                 @RequestParam(name = "omsOrderid", required = false) String omsOrderid,
                                 @RequestParam(name = "expressNo", required = false) String expressNo,
                                 @RequestParam(name = "warehouseCode", required = false) String warehouseCode,
                                 @RequestParam(name = "productLink", required = false) String productLink,
                                 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<BusiTaskIm> page = new Page<BusiTaskIm>(pageNo, pageSize);
        HashMap map = new HashMap();
        map.put("updateTime", time);
        map.put("stackNo", stackNo);
        map.put("omsOrderid", omsOrderid);
        map.put("expressNo", expressNo);
        map.put("warehouseCode", warehouseCode);
        map.put("productLink", productLink);
        IPage<BusiTaskIm> allChukuYwc = busiTaskImService.getAllChukuYwc(page, map);
        return Result.ok(String.valueOf(allChukuYwc));
    }


    /**
     * 根据袋子号修改任务使用状态
     *
     * @return
     */
    @AutoLog(value = "查询已出库完成的任务")
    @ApiOperation(value = "查询已出库完成的任务", notes = "查询已出库完成的任务")
    @GetMapping(value = "/getuseStackNo")
    public Result<?> getuseStackNo(@RequestParam(name = "StackNo", required = true) String StackNo
    ) {
        LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
        qw.eq(BusiTaskIm::getStackNo, StackNo);
        qw.eq(BusiTaskIm::getUseType, "wsy");
        List<BusiTaskIm> list = busiTaskImService.list(qw);
        if (CollectionUtils.isEmpty(list)) {
            throw new JeecgBootException("袋子已使用");
        } else {
            for (BusiTaskIm busiTaskIm : list) {
                busiTaskIm.setUseType("ysy");
                busiTaskImService.updateById(busiTaskIm);
            }

            BaseContainerType baseContainerType = wmsContainerUtil.getByStackNo(StackNo);

            baseContainerType.setAttr1("已结束");
            if (baseContainerType != null) {
                containerTypeService.updateById(baseContainerType);
            }
        }
        bdtPushInterface.pushzhuangdai(StackNo);
        return Result.ok();
    }

    @AutoLog(value = "出库主表-添加")
    @ApiOperation(value = "出库主表-添加", notes = "出库主表-添加")
    @PostMapping(value = "/adds")
    public Result<?> adds(@RequestBody BusiOmPage busiOmPage) {
        BusiDayPlan busiPlan = new BusiDayPlan();
        busiOmPage.setStatus(TASK_DAYPLAN_STATUS_WSC);
        busiOmPage.setIsGenerate(BUSI_DEFAULT_STATUS_0);
        busiPlan.setWhCusCode(busiOmPage.getWarehouseCode());//仓库编码
        BeanUtils.copyProperties(busiOmPage, busiPlan);
        busiPlan.setSysOrgCode(busiOmPage.getSysOrgCode());//所属部门
        busiPlan.setFaliaoDate(busiOmPage.getPlanTime());//发料时间
        busiPlan.setFacAddr(busiOmPage.getOmsReceiverAddr());//收获人详细地址
        busiPlan.setExpressNo(busiOmPage.getOmsShipmentsTrackingNumber());//物流单号
        busiPlan.setRemark(busiOmPage.getRemark());//备注
        busiPlan.setWarehouseCode(busiOmPage.getWarehouseCode());//仓库编号
        busiPlan.setPlanType(busiOmPage.getOmType());//出库类型
        busiPlan.setOmsOrderid(busiOmPage.getPlanUser());//oms订单号
        busiPlan.setPlanId(busiOmPage.getPlanUser());//采购计划号
        busiPlan.setPlanType(BUSI_DEFAULT_STATUS_1);//计划类型
        busiPlan.setPickingType(BUSI_DEFAULT_STATUS_1);//提货类型
        Date d = new Date();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dd = format.format(d);
        try {
            busiPlan.setArriDate(format.parse(dd));//
        } catch (ParseException e) {
            e.printStackTrace();
        }
        busiPlan.setMeaUnit("PCS");//
        if (StringUtils.isNotEmpty(busiOmPage.getTypeoforder())) {
            busiPlan.setTypeoforder(busiOmPage.getTypeoforder());//订单类型
        }
        busiPlan.setTqzbDate(BUSI_DEFAULT_STATUS_1);//oms订单号
        busiPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);// 置为已生成
        String idCard = busiOmPage.getIdCard();
        if (StringUtils.isNotBlank(idCard)) {
            BaseAuthMana authMana = authManaService.getByIdCard(idCard);
            if (authMana == null) {
                return Result.error("C097(71):授权人不存在！");
            }
            long time = authMana.getAuthExpi().getTime();
            if (System.currentTimeMillis() > time) {
                return Result.error("C097(72):授权人已到期！");
            }
        }
        if (CollectionUtils.isEmpty(busiOmPage.getBusiOmInfoList())) {
            return Result.error("C097(73):出库详细表不能为空！");
        }
        BusiOm busiOm = new BusiOm();
        BeanUtils.copyProperties(busiOmPage, busiOm);
        busiDayPlanService.saveMain(busiPlan, busiOmPage.getBusiOmInfoList());
        return Result.OK("添加成功！");
    }

    /**
     * 尾程打印信息查询
     *
     * @param bcNo
     * @param req
     * @return
     */
    @AutoLog(value = "出库主表-尾程打印信息查询")
    @ApiOperation(value = "出库主表-尾程打印信息查询", notes = "出库主表-尾程打印信息查询")
    @GetMapping(value = "/printInfo")
    @PermissionData(pageComponent = "wms/busi/BusiOmList")
    public Result<?> queryPrintInfo(@RequestParam(name = "bcNo") String bcNo,
                                    HttpServletRequest req) {

        LambdaQueryWrapper<BusiDayPlan> queryWrapper = new LambdaQueryWrapper<BusiDayPlan>();
        queryWrapper.eq(BusiDayPlan::getBcNo, bcNo);
        List<BusiDayPlan> busiDayPlanList = busiDayPlanService.list(queryWrapper);
        StringBuffer orderCodes = new StringBuffer();
        busiDayPlanList.forEach(d -> {
            orderCodes.append(d.getOmsOrderid() + ",");
        });
        if (orderCodes.length() > 0) {
            orderCodes.deleteCharAt(orderCodes.length() - 1);
            JSONObject json = bdtPushInterface.findTocPrintInfo(orderCodes.toString());
            return Result.OK(json.get("data"));
        }
        return Result.OK("成功");
    }


    /**
     * 尾程打印信息查询-pdd相关数据
     *
     * @param orderCodeList
     * @param req
     * @return
     */
    @AutoLog(value = "出库主表-尾程打印信息查询-pdd相关数据")
    @ApiOperation(value = "出库主表-尾程打印信息查询-pdd相关数据", notes = "出库主表-尾程打印信息查询-pdd相关数据")
    @GetMapping(value = "/printInfoPdd")
    @PermissionData(pageComponent = "wms/busi/BusiOmList")
    public Result<?> queryPrintInfoPdd(@RequestParam(name = "orderCodeList") String orderCodeList,
                                       HttpServletRequest req) {

        JSONObject json = bdtPushInterface.findTocPrintInfoPdd(orderCodeList);
        return Result.OK(json.get("data"));
    }

    /**
     * 打印模板查询
     *
     * @param id
     * @param req
     * @return
     */
    @AutoLog(value = "出库主表-打印模板查询")
    @ApiOperation(value = "出库主表-打印模板查询", notes = "出库主表-打印模板查询")
    @GetMapping(value = "/tocPrintTemplate")
    @PermissionData(pageComponent = "wms/busi/BusiOmList")
    public Result<?> queryPrintTemplate(@RequestParam(name = "id") String id,
                                        HttpServletRequest req) {
        JSONObject json = bdtPushInterface.findTocPrintTemplate(id);
        return Result.OK(json.get("data"));
    }

    /**
     * 合同签署完，修改状态为已签署
     *
     * @param busiOm
     * @return
     */
    @PostMapping("/updateByIdBusiOm")
    public Result<?> updateByIdBusiOm(@RequestBody BusiOm busiOm) {
        LambdaUpdateWrapper<BusiOm> busiOmLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        busiOmLambdaUpdateWrapper.eq(BusiOm::getId, busiOm.getId()).set(BusiOm::getStatus, "已签署");
        boolean update = busiOmService.update(busiOmLambdaUpdateWrapper);
        if (update) {
//            return Result.OK("成功");
            LambdaUpdateWrapper<BusiOmInfo> busiOmInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            busiOmInfoLambdaUpdateWrapper.eq(BusiOmInfo::getOmNo, busiOm.getOmNo()).set(BusiOmInfo::getStatus, "已签署");
            boolean b = busiOmInfoService.update(busiOmInfoLambdaUpdateWrapper);
            if (b) {
                return Result.OK("成功");
            } else {
                return Result.error("C097(74):出库详情错误");
            }
        } else {
            return Result.error("C097(75):失败");
        }
    }

    @AutoLog(value = "出库主表-添加-库存显示")
    @ApiOperation(value = "出库主表-添加-库存显示", notes = "出库主表-添加-库存显示")
    @GetMapping("/getBaseUserConf")
    public Result<?> getBaseUserConf() {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        LambdaQueryWrapper<BaseUserConf> qwUser = new LambdaQueryWrapper<>();
        qwUser.eq(BaseUserConf::getUserNo, login.getUsername());
        qwUser.eq(BaseUserConf::getConfItemType, CommonConstant.USER_CONF_TYPE_DATA_AUTH); // dataAuth
        BaseUserConf baseUserConf = baseUserConfService.getOne(qwUser);
        return Result.OK(baseUserConf);
    }


    /**
     * 数据转pdf
     *
     * @param dest
     * @throws IOException
     * @throws DocumentException
     */
    public void dataToPdf(String dest, BusiOmPrintInfo busiOmPrintInfo) throws IOException, DocumentException {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(dest));
        document.open();

        // 使用语言包字体
        BaseFont abf = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
        //字体
        Font font = new Font(abf, 8);

        String omNo = busiOmPrintInfo.getOmNo();
        String warehouseCode = busiOmPrintInfo.getWarehouseCode();
        String chuzhiren = busiOmPrintInfo.getBaseSupplyOne().getSupplyZhName();
        String zhiquanren = busiOmPrintInfo.getBaseSupplyTwo().getSupplyZhName();
        String planNum = busiOmPrintInfo.getInfos().get(0).getPlanNum().toString();
        String materialCode = busiOmPrintInfo.getInfos().get(0).getMaterialCode();
        String materialName = busiOmPrintInfo.getInfos().get(0).getMaterialName();
        String unit = busiOmPrintInfo.getInfos().get(0).getUnit();
        if (omNo.isEmpty()) {
            omNo = "-";
        }
        if (warehouseCode.isEmpty()) {
            warehouseCode = "-";
        }
        String createTime = new SimpleDateFormat("yyyy年MM月dd日").format(busiOmPrintInfo.getCreateTime());
        if (Objects.isNull(busiOmPrintInfo.getBaseSupplyOne())) {
            chuzhiren = "-";
        }
        if (Objects.isNull(busiOmPrintInfo.getBaseSupplyTwo())) {
            zhiquanren = "-";
        }
        if (CollectionUtils.isEmpty(busiOmPrintInfo.getInfos())) {
            planNum = "-";
            materialCode = "-";
            materialName = "-";
            unit = "-";
        }


        //段落
        //斜体加粗：Font.BOLDITALIC
        //斜体：Font.ITALIC
        Paragraph p = new Paragraph("广州乾锦数字智能技术有限公司:数字仓库生态", new Font(abf, 6, Font.ITALIC));
        //设置左侧缩进为52
        p.setIndentationLeft(52);
        //居左：Paragraph.ALIGN_LEFT
        //居右：Paragraph.ALIGN_RIGHT
        //居中：Paragraph.ALIGN_CENTER
        p.setAlignment(Paragraph.ALIGN_LEFT);
        document.add(p);

        //表格
        //numcolumns:列数
        PdfPTable table = new PdfPTable(2);
        //表格与上面段落的空隙
        table.setSpacingBefore(5f);


        //表格列创建并赋值
        PdfPCell cell = new PdfPCell(new Phrase("数字仓单（货权）转移指令", new Font(abf, 12, Font.BOLD)));
        //居中
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        //边框全去
        cell.disableBorderSide(15);
        //合并列数
        cell.setColspan(2);
        table.addCell(cell);

        //start 单号
        cell = new PdfPCell(new Phrase("No：" + omNo, font));
        //居中
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        //边框全去
        cell.disableBorderSide(15);
        //合并列数
        cell.setColspan(2);
        table.addCell(cell);
        //end 单号

        //start 仓储方
        cell = new PdfPCell(new Phrase("致：" + warehouseCode + "（仓储方）", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        //边框全去
        cell.disableBorderSide(15);
        //合并列数
        cell.setColspan(2);
        table.addCell(cell);
        //end 仓储方

        //start
        cell = new PdfPCell(new Phrase("          我公司（数字仓单（货权）出让方）现将以下数字仓单（货权），转让给" + zhiquanren + "（数字仓单（货权）受让方），" +
                "请贵司办理相关的数字仓单（货权）转移手续；", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        //边框全去
        cell.disableBorderSide(15);
        //合并列数
        cell.setColspan(2);
        table.addCell(cell);
        //end

        //start
        cell = new PdfPCell(new Phrase("          需转移数字仓单（货权）明细如下：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        //边框全去
        cell.disableBorderSide(15);
        //合并列数
        cell.setColspan(2);
        table.addCell(cell);
        //end

        cell = new PdfPCell(new Phrase("物料名称：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase(materialName, font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("物料数量：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase(planNum, font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("数量单位：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase(unit, font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("规格：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("-", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("材质：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("-", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("产地：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("-", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        //end 物料信息

        cell = new PdfPCell(new Phrase("仓储方：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase(chuzhiren, font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("仓储合同编号：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("-", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("仓库：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase(warehouseCode, font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

//        String kh = "KH202308260001";
        String kh = "-";
        System.out.println(kh.length());
        cell = new PdfPCell(new Phrase("堆放卡号： " + kh, font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        //隐藏右边框
        cell.disableBorderSide(8);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("（混堆货物可空）", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        //隐藏左边框
        cell.disableBorderSide(4);
        table.addCell(cell);
        //end 仓库信息

        cell = new PdfPCell(new Phrase("数字仓单（货权）受让日期：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase(createTime, font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("数字仓单（货权）出让方签章：", font));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.disableBorderSide(14);
        cell.setColspan(2);
        cell.setRowspan(3);
        cell.setPadding(15f);
        //往右移30
        cell.setRightIndent(30f);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase(chuzhiren, font));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.disableBorderSide(14);
        //合并列数
        cell.setColspan(3);
        //往右移30
        cell.setRightIndent(30f);
        //往上移5
        cell.setPaddingTop(-5f);
        //隐藏边框
        cell.setBorder(PdfPCell.NO_BORDER);
        table.addCell(cell);


        Font descrFont = new Font(abf, 6);

        cell = new PdfPCell(new Phrase("备注：", new Font(abf, 7)));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        cell.setColspan(2);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("1、", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("如货权受让方需提货出库，则出库费用由货权受让方承担；", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_LEFT);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        cell.setColspan(2);
        table.addCell(cell);

        document.add(table);
        document.close();
    }


    public Result<?> postdata(@RequestBody ApiPostPage apiPostPage) throws Exception {
        String sourceType = apiPostPage.getSourceType();
        List<ApiEntity> list01 = apiPostPage.getList01();
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if ("xiajia".equals(sourceType)) {

            for (ApiEntity apiEntity : list01) {
                BusiOm byId = busiOmService.getById(apiEntity.getId());
                String linkNo = byId.getOmNo();
                busiTaskImService.BatchOpTaskType(linkNo, "admin", TASK_TYPE_FALIAO);
            }

        }
        if ("jipei".equals(sourceType)) {

            for (ApiEntity apiEntity : list01) {
                BusiOm byId = busiOmService.getById(apiEntity.getId());
                String linkNo = byId.getOmNo();
                busiTaskImService.BatchOpTaskType(linkNo, "admin", TASK_TYPE_JIPEI);
            }

        }
        if ("faliao".equals(sourceType)) {
            int i = 0;
            int j = 0;
            StringBuffer errmsgs = new StringBuffer();
            String checkPLD = sysDictService.getTextByCode("generateFaliao", "CheckPLD");
            for (ApiEntity apiEntity : list01) {
                String omNo = apiEntity.getId();//采购订单行项目号
                BusiOm om = busiOmService.getByOmNo(omNo);
                if (!wmsCheckUtil.getProdLw()) {
                    if (BUSI_DEFAULT_STATUS_1.equals(om.getIsGenerate()) || TASK_DAYPLAN_STATUS_YQX.equals(om.getStatus())) {
                        continue;
                    }
                }
                if (TASK_DAYPLAN_STATUS_YGB.equals(om.getStatus())) {
                    errmsgs.append("已关闭的单据：" + omNo + ";\n");
                    continue;
                }
                String omType = om.getOmType();
                if ("blpthck".equals(omType) || "2".equals(omType) || "4".equals(omType) || "9".equals(omType)) {
                    // 返修出库生成发料
                    boolean b = wmsGenerateTaskUtil.generateFaliaobyOmCk(omNo);
                    if (!b) {
                        i++;
                        continue;
                    }
                } else {
                    if ("PLD".equals(omType) && "1".equals(checkPLD)) {
                        // 校验配料单
                        List<BusiOmInfo> omList = busiOmInfoService.lambdaQuery().eq(BusiOmInfo::getOmNo, omNo).list();
                        if (omList == null || omList.size() == 0) {
                            errmsgs.append("无出库详细表：" + omNo + ";\n");
                            i++;
                            continue;
                        }
                        BigDecimal planNum = BigDecimal.ZERO;
                        for (BusiOmInfo omInfo : omList) {
                            planNum = planNum.add(omInfo.getPlanNum()).setScale(2, RoundingMode.HALF_UP);
                        }
                        BigDecimal menge = BigDecimal.ZERO;
                        List<LwDocumentItem> diList = documentItemService.lambdaQuery().eq(LwDocumentItem::getAsscode, omNo).list();
                        if (diList != null && diList.size() > 0) {
                            for (LwDocumentItem diItem : diList) {
                                BigDecimal itemMenge = BigDecimal.ZERO;
                                try {
                                    itemMenge = new BigDecimal(diItem.getMenge());
                                } catch (Exception e) {
                                    itemMenge = BigDecimal.ZERO;
                                    e.printStackTrace();
                                }
                                menge = menge.add(itemMenge).setScale(2, RoundingMode.HALF_UP);
                            }
                        }
                        if (menge.subtract(planNum).compareTo(BigDecimal.ONE) > 0) {
                            // 单据数量与计划数量只差大于1,则表示未全部生成
                            errmsgs.append("出库详细未全部生成：" + omNo + ";\n");
                            i++;
                            continue;
                        }
                    }
                    boolean b = wmsGenerateTaskUtil.generateFaliaobyOm(omNo);
                    if (!b) {
                        i++;
                        continue;
                    }
                }
                j++;
            }
            if (errmsgs.length() > 0) {
                errmsgs.append("请联系管理员");
            }
            String msg = "成功生成:" + j + ";失败:" + i + ";\n" + errmsgs;
            Result<Object> ok = Result.OK();
            ok.setMessage(msg);
            return ok;
        }
        return Result.OK("提交成功");
        // TODO: 2022/4/25 入库信息生成任务  ，加工生成入库，采购订单生成
    }


    @ApiOperation(value = "入库-申请生成仓单状态", notes = "入库-申请生成仓单状态")
    @PostMapping(value = "/updateBusiOmById")
    public Result<?> updateBusiOmById(@RequestBody BusiOm busiOm) {
        if (StringUtil.isNotEmpty(busiOm.getId())) {
            LambdaUpdateWrapper<BusiOm> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(BusiOm::getId, busiOm.getId());
            //attr5仓单状态：1申请中，2待审核，3通过
            updateWrapper.set(BusiOm::getWhStatus, 2);
            boolean update = busiOmService.update(updateWrapper);
            if (update) {
                return Result.OK("申请成功");
            } else {
                return Result.error("C097(76):申请失败");
            }
        } else {
            return Result.error("C097(77):修改记录ID不能为空");
        }
    }

    @ApiOperation(value = "入库-审批生成仓单状态", notes = "入库-审批生成仓单状态")
    @PostMapping(value = "/updateBusiOmByIdAttr5")
    public Result<?> updateBusiOmByIdAttr5(@RequestBody BusiOm busiOm) {
        if (StringUtil.isNotEmpty(busiOm.getId())) {
            LambdaUpdateWrapper<BusiOm> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(BusiOm::getId, busiOm.getId());
            //attr5仓单状态：1申请中，2已审批
            updateWrapper.set(BusiOm::getWhStatus, 3);
            boolean update = busiOmService.update(updateWrapper);
            if (update) {
                return Result.OK("审批成功");
            } else {
                return Result.error("C097(78):审批失败");
            }
        } else {
            return Result.error("C097(79):修改记录ID不能为空");
        }
    }

    @ApiOperation(value = "入库-生成仓单", notes = "入库-生成仓单")
    @PostMapping(value = "/generateContract")
    public Result<?> generateContract(@RequestBody BusiOm busiOm) throws DocumentException, IOException {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtil.isNotEmpty(busiOm.getOmNo())) {
            LambdaQueryWrapper<BusiOm> busiImLambdaQueryWrapper = new LambdaQueryWrapper<>();
            BusiOm one = busiOmService.getOne(busiImLambdaQueryWrapper.eq(BusiOm::getOmNo, busiOm.getOmNo()));
            if (Objects.nonNull(one)) {
                BusiOmPage busiImPage = new BusiOmPage();
                BeanUtils.copyProperties(one, busiImPage);
                if (StringUtils.isNotEmpty(one.getNeedDept())) {
                    BaseSupply supply = supplyService.lambdaQuery().eq(BaseSupply::getSupplyNo, one.getNeedDept()).list().get(0);
                    busiImPage.setSupplierName(supply.getSupplyZhName());
                } else {
                    return Result.error("C097(80):调入货主不能为空");
                }
                LambdaQueryWrapper<BusiOmInfo> busiImInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                List<BusiOmInfo> infoList = busiOmInfoService.list(busiImInfoLambdaQueryWrapper.eq(BusiOmInfo::getOmNo, one.getOmNo()));
                if (CollectionUtil.isNotEmpty(infoList)) {
                    busiImPage.setBusiOmInfoList(infoList);
                    BaseSupply baseSupply = new BaseSupply();
                    //仓库
                    if (StringUtil.isNotEmpty(one.getWarehouseCode())) {
                        ConfWh confWh = confWhService.lambdaQuery().eq(ConfWh::getWarehouseCode, one.getWarehouseCode()).one();
                        if (Objects.nonNull(confWh)) {
                            busiImPage.setWarehouseCode(confWh.getWhName());
                            //仓储方
                            BaseSupply supply = supplyService.lambdaQuery().eq(BaseSupply::getPhoneNum1, confWh.getPhoneNumber()).list().get(0);
                            BeanUtils.copyProperties(supply, baseSupply);
                            if (Objects.nonNull(supply)) {
                                busiImPage.setRemark(supply.getSupplyZhName());
                            } else {
                                busiImPage.setRemark("");
                            }
                        } else {
                            busiImPage.setWarehouseCode("-");
                        }
                    }

                    BusiOmInfo busiOmInfo = busiImPage.getBusiOmInfoList().get(0);
                    if (Objects.nonNull(busiOmInfo)) {
                        busiImPage.setAttr5(busiOmInfo.getSupplierName());
                    } else {
                        return Result.error("C097(81):用户为绑定货主");
                    }

                    //pdf文件名
                    String fileName = busiOm.getOmNo() + "-" + UUID.randomUUID() + ".pdf";
                    //pdf文件输出路径
                    String out = uploadpath + "\\" + fileName;
                    File file = new File(out);
                    file.getParentFile().mkdirs();
                    new BusiOmController().dataToPdfTwo(out, busiImPage);

                    //TODO 出质人 获取安心签响应合同编码
                    Result<?> result = cfcaFeign.cfca3203(out, baseSupply.getAttr2(), baseSupply.getAttr3(), "CD");
                    System.out.println(JSON.toJSONString(result));
                    log.info("上传合同并签署-{}" + result);
                    Result ret = JSONObject.parseObject(JSON.toJSONString(result)).toJavaObject(Result.class);
                    if (ret.getCode() == 200) {
                        Object result1 = ret.getResult();
                        net.sf.json.JSONObject jsonObject1 = net.sf.json.JSONObject.fromObject(result1);
                        net.sf.json.JSONObject contract = jsonObject1.getJSONObject("contract");
                        String contractNo = contract.getString("contractNo");
                        System.out.println(contractNo);

                        if (StringUtils.isNotEmpty(contractNo)) {
                            log.info("合同编号" + contractNo);
                            Result<?> res1 = cfcaFeign.cfcaDownload(contractNo);
                            if (res1.getCode() == 200) {
                                String res3 = contractNo + ".pdf";
                                LambdaUpdateWrapper<BusiOm> updateWrapper = new LambdaUpdateWrapper<>();
                                updateWrapper.eq(BusiOm::getOmNo, busiOm.getOmNo()).set(BusiOm::getWhAttach, res3).set(BusiOm::getWhStatus, "4");
                                boolean u = busiOmService.update(updateWrapper);
                                if (!u) {
                                    return Result.error("C097(82):状态修改失败");
                                } else {
                                    return Result.OK("执行成功");
                                }
                            } else {
                                return Result.error("C097(83):合同下载失败");
                            }
                        } else {
                            return Result.error("C097(84):合同签署失败");
                        }
                    } else {
                        return Result.error("C097(85):合同签署失败");
                    }
                } else {
                    return Result.error("C097(86):单据详情无物料");
                }
            } else {
                return Result.error("C097(87):单据不存在");
            }
        } else {
            return Result.error("C097(88):订单ID为空");
        }

    }

    public void dataToPdfTwo(String dest, BusiOmPage busiOm) throws IOException, DocumentException {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(dest));
        document.open();

        // 使用语言包字体
        BaseFont abf = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
        //字体
        Font font = new Font(abf, 8);


        //段落
        //斜体加粗：Font.BOLDITALIC
        //斜体：Font.ITALIC
        Paragraph p = new Paragraph("广州乾锦数字智能技术有限公司:数字仓库生态", new Font(abf, 6, Font.ITALIC));
        //设置左侧缩进为52
        p.setIndentationLeft(52);
        //居左：Paragraph.ALIGN_LEFT
        //居右：Paragraph.ALIGN_RIGHT
        //居中：Paragraph.ALIGN_CENTER
        p.setAlignment(Paragraph.ALIGN_LEFT);
        document.add(p);

        //表格
        //numcolumns:列数
        PdfPTable table = new PdfPTable(3);
        //表格与上面段落的空隙
        table.setSpacingBefore(5f);


        //表格列创建并赋值
        PdfPCell cell = new PdfPCell(new Phrase("数字仓单（货权）凭证", new Font(abf, 12, Font.BOLD)));
        //居中
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        //边框全去
        cell.disableBorderSide(15);
        //合并列数
        cell.setColspan(3);
        table.addCell(cell);


        //start 单号
        cell = new PdfPCell(new Phrase("No：" + busiOm.getOmNo(), font));
        //居中
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        //边框全去
        cell.disableBorderSide(15);
        //合并列数
        cell.setColspan(3);
        table.addCell(cell);
        //end 单号

        //首行
        cell = new PdfPCell(new Phrase("货主信息", font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("数字仓单（货权）持有人：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase(busiOm.getSupplierName(), font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);


        //start 物料信息
        for (int i = 0; i < busiOm.getBusiOmInfoList().size(); i++) {
            BusiOmInfo busiImInfo = busiOm.getBusiOmInfoList().get(i);
            cell = new PdfPCell(new Phrase("物料信息", font));
            cell.setPadding(25f);
            cell.setVerticalAlignment(Element.ALIGN_CENTER);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setRowspan(6);
            cell.setColspan(1);
            table.addCell(cell);

            cell = new PdfPCell(new Phrase("物料名称：", font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);
            cell = new PdfPCell(new Phrase(busiImInfo.getMaterialName(), font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);

            cell = new PdfPCell(new Phrase("物料数量：", font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);
            cell = new PdfPCell(new Phrase(String.valueOf(busiImInfo.getPlanNum()), font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);

            cell = new PdfPCell(new Phrase("数量单位：", font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);
            cell = new PdfPCell(new Phrase(busiImInfo.getUnit(), font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);

            cell = new PdfPCell(new Phrase("规格：", font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);
            cell = new PdfPCell(new Phrase("", font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);

            cell = new PdfPCell(new Phrase("材质：", font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);
            cell = new PdfPCell(new Phrase("", font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);

            cell = new PdfPCell(new Phrase("产地：", font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);
            cell = new PdfPCell(new Phrase("", font));
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);
            //end 物料信息
        }


        //start 仓库信息
        cell = new PdfPCell(new Phrase("仓库信息", font));
        cell.setPadding(17f);
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setRowspan(4);
        cell.setColspan(1);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("仓储方：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase(busiOm.getRemark(), font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("仓储合同编号：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("仓库：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase(busiOm.getWarehouseCode(), font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("堆放卡号： " + "-", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        //隐藏右边框
        cell.disableBorderSide(8);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("（混堆货物可空）", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        //隐藏左边框
        cell.disableBorderSide(4);
        table.addCell(cell);
        //end 仓库信息

        //start 其他信息
        cell = new PdfPCell(new Phrase("其他信息", font));
        cell.setPadding(7f);
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setRowspan(2);
        cell.setColspan(1);
        table.addCell(cell);


        cell = new PdfPCell(new Phrase("数字仓单（货权）受让日期：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")), font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("原货主：", font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase(busiOm.getAttr5(), font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
        //end 其他信息

        cell = new PdfPCell(new Phrase("仓储方签章:", font));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.disableBorderSide(14);
        cell.setColspan(3);
        cell.setRowspan(3);
        cell.setPadding(15f);
        cell.setRightIndent(80f);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase(busiOm.getRemark(), font));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.disableBorderSide(14);
        //合并列数
        cell.setColspan(3);
        //往右移30
        cell.setRightIndent(30f);
        //往上移5
        cell.setPaddingTop(-5f);
        //隐藏边框
        cell.setBorder(PdfPCell.NO_BORDER);
        table.addCell(cell);


        Font descrFont = new Font(abf, 6);

        cell = new PdfPCell(new Phrase("备注：", new Font(abf, 7)));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        cell.setColspan(2);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("1、", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("本数字仓单（货权）凭证的效用，依附于原货主对仓储方的“货权转让”指令；", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        cell.setColspan(2);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("2、", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("本数字仓单（货权）凭证加盖仓储方的有效签章后生效；", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        cell.setColspan(2);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("3、", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("本数字仓单（货权）凭证的数量可以拆分，可以通知仓储方转让给新货主；", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        cell.setColspan(2);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("4、", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        table.addCell(cell);
        cell = new PdfPCell(new Phrase("本数字仓单（货权）凭证不可质押；", descrFont));
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.disableBorderSide(14);
        cell.setColspan(2);
        table.addCell(cell);

        document.add(table);
        document.close();
    }

    /**
     * 移库出库分页列表查询
     *
     * @param busiOm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "移库出库分页列表查询出库主表-分页列表查询")
    @ApiOperation(value = "移库出库分页列表查询出库主表-分页列表查询", notes = "移库出库分页列表查询出库主表-分页列表查询")
    @GetMapping(value = "/list3")
    @PermissionData(pageComponent = "wms/busi/BusiOmList")
    public Result<?> list3(BusiOm busiOm,
                           @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                           @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                           HttpServletRequest req) {
        String status = busiOm.getStatus();
        String attr1 = busiOm.getAttr1();
        busiOm.setAttr1(null);
        if (CommonConstant.TASK_DAYPLAN_STATUS_BFQX.equals(status)) {
            busiOm.setStatus(null);
        }
        QueryWrapper<BusiOm> queryWrapper = QueryGenerator.initQueryWrapper(busiOm, req.getParameterMap());
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isNotBlank(attr1)) {
            attr1 = attr1.replace("*", "%");
            String sql = "select 1 from busi_om_info a where a.om_no = busi_om.om_no and a.material_code like '" + attr1 + "'";
            queryWrapper.exists(sql);
        }
        //数据隔离 一对多  多供应商-多仓库
        if (StringUtil.isNotEmpty(login.getWarehouseCodes())) {
            queryWrapper.in("warehouse_code", login.getWarehouseCodes().split(","));
        }
        String supplyNo = "";
        if (StringUtil.isNotEmpty(login.getSupplierCodes()) && !wmsCheckUtil.getProdLw()) {
            supplyNo = login.getSupplierCodes();
        }

        if (!StringUtils.isBlank(supplyNo) && !wmsCheckUtil.getProdLw()) {
            List<String> supplyNos = Arrays.asList(supplyNo.split(","));
//			queryWrapper.in("suply_code",supplyNos);
            if (!supplyNos.contains(CommonConstant.USER_DATA_AUTH_ADMIN)) {
                String sql = "select 1 from busi_om_info boi where boi.suply_code in ( ";
                StringBuilder sb = new StringBuilder();
                for (String supplyNo1 : supplyNos) {
                    if (StringUtils.isNotBlank(sb.toString())) {
                        sb.append(",");
                    }
                    sb.append("'" + supplyNo1 + "'");
                }
                sql = sql + sb + ") and busi_om.om_no = boi.om_no";
                queryWrapper.exists(sql);
            }
        }

        if (CommonConstant.TASK_DAYPLAN_STATUS_BFQX.equals(status)) {
            String sql = "select 1 from busi_om_info boi where busi_om.om_no = boi.om_no and (boi.clear_num < 0 and boi.plan_num > 0)z";
            queryWrapper.exists(sql);
        }

        if (wmsCheckUtil.getProdHL()) {
            queryWrapper.lambda().ne(BusiOm::getOmType, TASK_OM_HPD);
            queryWrapper.lambda().in(BusiOm::getOmType, TASK_OM_DBCK2B, TASK_OM_DBCKYK, TASK_OM_ZYK, TASK_OM_KTPCK);
        }

        Page<BusiOm> page = new Page<BusiOm>(pageNo, pageSize);
        IPage<BusiOm> pageList = busiOmService.page(page, queryWrapper);
        for (BusiOm record : pageList.getRecords()) {
            LambdaQueryWrapper<BusiOmInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiOmInfo::getOmNo, record.getOmNo());
            List<BusiOmInfo> list = busiOmInfoService.list(wrapper);
            List<String> collect1 = list.stream().map(BusiOmInfo::getMaterialCode).collect(Collectors.toList());
            record.setMaterialCodeStr(String.join(",", collect1));
            List<String> collect2 = list.stream().map(BusiOmInfo::getMaterialName).collect(Collectors.toList());
            record.setMaterialNameStr(String.join(",", collect2));
            BigDecimal sumPlanNum = list.stream().map(BusiOmInfo::getPlanNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            record.setSumPlanNum(sumPlanNum);
            BigDecimal ywcSumPlanNum = list.stream().map(BusiOmInfo::getCompleteNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            record.setSumYwcPlanNum(ywcSumPlanNum);
            BigDecimal subtract = sumPlanNum.subtract(ywcSumPlanNum);
            record.setSumWwcPlanNum(subtract);
            BigDecimal sumGenNum = list.stream().map(BusiOmInfo::getGenNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            record.setSumYscPlanNum(sumGenNum);
        }
        return Result.OK(pageList);
    }

    /**
     * @throws Exception
     */
    @GetMapping("/downPdf")
    public Result<?> downPdf(BusiOm busiOmPage) throws Exception {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtil.isEmpty(busiOmPage.getOmNo())) {
            return Result.error("C097(89):需打印面单不能为空");
        }
        String[] split = busiOmPage.getOmNo().split(",");
        for (String s : split) {
            LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiOm::getId, s);
            BusiOm one = busiOmService.getOne(wrapper);
            if (Objects.isNull(one)) {
                return Result.error("C097(90):[id:%s]出库单不存在！！！",s);
            }
            if (StringUtil.isEmpty(one.getWhAttach())) {
                return Result.error("C097(91):面单URL不能为空");
            }
        }

        //打印次数
        for (String s : split) {
            LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiOm::getId, s);
            BusiOm one = busiOmService.getOne(wrapper);
            LambdaUpdateWrapper<BusiOm> busiOmLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            busiOmLambdaUpdateWrapper.eq(BusiOm::getId, s);
            busiOmLambdaUpdateWrapper.set(BusiOm::getPrintNum, one.getPrintNum() == null ? 1 : one.getPrintNum() + 1);
            busiOmService.update(busiOmLambdaUpdateWrapper);

            com.base.modules.lwwms.pdaapi.entity.ApiEntity apiEntity = new com.base.modules.lwwms.pdaapi.entity.ApiEntity();
            apiEntity.setListType("yundan");
            apiEntity.setUserNO(login.getUsername());
            ilwWmsPdaService.pdaPrint(apiEntity, one.getOmNo());
        }
        return Result.OK("打印成功");
    }

    @GetMapping("/downPdfI")
    public String downPdfI(BusiOm busiOmPage) throws Exception {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtil.isEmpty(busiOmPage.getOmNo())) {
            return "需打印面单不能为空";
        }
        String[] split = busiOmPage.getOmNo().split(",");
        BusiOm om = new BusiOm();
        for (String s : split) {
            LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiOm::getId, s);
            BusiOm one = busiOmService.getOne(wrapper);
            if (Objects.isNull(one)) {
                return "出库单不存在";
            }
            if (StringUtil.isEmpty(one.getWhAttach())) {
                return "面单URL不能为空";
            }
            BeanUtils.copyProperties(one, om);
        }

        //pdf文件名
        String fileName = UUID.randomUUID() + ".pdf";
        String urlPdf = "/sys/common/static/" + fileName;
        //pdf文件输出路径
        String out = "D:/opt/" + fileName;
        File file = new File(out);
        file.getParentFile().mkdirs();
        new BusiOmController().dataToPdfThree(out, om);

        String ip = null;

        LambdaQueryWrapper<PrintTemp> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(PrintTemp::getTempName, "打印运单序号,");
        wrapper.eq(PrintTemp::getTempNo, "yundanxuhao");
        PrintTemp printTemp = printTempService.getOne(wrapper);
        if (Objects.nonNull(printTemp) && StringUtil.isNotEmpty(printTemp.getTempNo())) {
            int lastCommaIndex = printTemp.getTempName().lastIndexOf(',');
            if (lastCommaIndex != -1) { // 确保字符串中有逗号
                ip = printTemp.getTempName().substring(lastCommaIndex + 1);
            } else {
                ip = oConvertUtils.getIp();
            }
        } else {
            ip = oConvertUtils.getIp();
        }
        log.info("序号下载IP地址：" + ip);
        LambdaUpdateWrapper<BusiOm> busiOmLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        busiOmLambdaUpdateWrapper.eq(BusiOm::getId, om.getId());
//        busiOmLambdaUpdateWrapper.set(BusiOm::getAttr4, "http://8.134.145.122:9999/sys/common/static/a02cb406-8113-4e4f-b603-5d3f8d3eb056.pdf");
//        busiOmLambdaUpdateWrapper.set(BusiOm::getAttr4, "http://" + ip + ":9999" + urlPdf);
        busiOmLambdaUpdateWrapper.set(BusiOm::getAttr4, "http://" + ip + ":9999" + "/sys/common/static/" + om.getAttr2() + ".pdf");
        busiOmService.update(busiOmLambdaUpdateWrapper);

        com.base.modules.lwwms.pdaapi.entity.ApiEntity apiEntity = new com.base.modules.lwwms.pdaapi.entity.ApiEntity();
        apiEntity.setListType("yundanxuhao");
        apiEntity.setUserNO(login.getUsername());
        ilwWmsPdaService.pdaPrint(apiEntity, om.getOmNo());
        return "成功";
    }

    @GetMapping("/getTableList")
    public Result<?> getTableList() {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<Map> mapList = new ArrayList<>();
        LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(BusiOm::getAttr1);
        wrapper.isNotNull(BusiOm::getAttr1);
        wrapper.groupBy(BusiOm::getAttr1);
        List<BusiOm> list = busiOmService.list(wrapper);
        Long l = 2L;

        Map map2 = new HashMap();
        map2.put("titel", "状态");
        map2.put("key", "query1");
        mapList.add(map2);
        for (BusiOm om : list) {
            Map map = new HashMap();
            map.put("titel", om.getAttr1());
            map.put("key", "query" + l++);
            mapList.add(map);
        }
        return Result.OK(mapList);
    }

    @GetMapping("/getTableListInfo")
    public Result<?> getTableListInfo() {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<Map> mapList = new ArrayList<>();
        List<Map> mapList1 = new ArrayList<>();
        LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(BusiOm::getAttr1);
        wrapper.isNotNull(BusiOm::getAttr1);
        wrapper.groupBy(BusiOm::getAttr1);
        List<BusiOm> list = busiOmService.list(wrapper);
        Long l = 1L;
        for (BusiOm om : list) {
            Map map = new HashMap();
            map.put("titel", om.getAttr1());
            map.put("key", "query" + l++);
            mapList.add(map);
        }

        List<String> stringList = Arrays.asList("执行中", "已完成", "缺货", "挂起", "可以波次", "已经波次", "补货");
        for (String s : stringList) {
            Map map1 = new HashMap();
            map1.put("query1", s);
            Long l1 = 2L;
            for (Map map : mapList) {
                String titel = map.get("titel").toString();
                LambdaQueryWrapper<BusiOm> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(BusiOm::getAttr1, titel);
                queryWrapper.in(BusiOm::getOmType, Arrays.asList("DBCK2B", "DBCK1B"));
                switch (s) {
                    case "执行中":
                        queryWrapper.eq(BusiOm::getStatus, "未完成");
                        List<BusiOm> omList1 = busiOmService.list(queryWrapper);
                        map1.put("query" + l1++, omList1.size());
                        break;
                    case "已完成":
                        queryWrapper.eq(BusiOm::getStatus, "已完成");
                        List<BusiOm> omList2 = busiOmService.list(queryWrapper);
                        map1.put("query" + l1++, omList2.size());
                        break;
                    case "缺货":
                        queryWrapper.eq(BusiOm::getStatus, "缺货");
                        List<BusiOm> omList3 = busiOmService.list(queryWrapper);
                        map1.put("query" + l1++, omList3.size());
                        break;
                    case "挂起":
                        queryWrapper.eq(BusiOm::getStatus, "挂起");
                        List<BusiOm> omList4 = busiOmService.list(queryWrapper);
                        map1.put("query" + l1++, omList4.size());
                        break;
                    case "可以波次":
                        queryWrapper.isNull(BusiOm::getBcNo);
                        List<BusiOm> omList5 = busiOmService.list(queryWrapper);
                        map1.put("query" + l1++, omList5.size());
                        break;
                    case "已经波次":
                        queryWrapper.isNotNull(BusiOm::getBcNo);
                        List<BusiOm> omList6 = busiOmService.list(queryWrapper);
                        map1.put("query" + l1++, omList6.size());
                        break;
                    case "补货":
                        queryWrapper.eq(BusiOm::getAttr5, "补货");
                        List<BusiOm> omList7 = busiOmService.list(queryWrapper);
                        map1.put("query" + l1++, omList7.size());
                        break;
                    default:
                        break;
                }
            }
            mapList1.add(map1);
        }

        return Result.OK(mapList1);
    }


    public void dataToPdfThree(String dest, BusiOm om) throws IOException, DocumentException {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(dest));
        document.open();

        // 使用语言包字体
        BaseFont abf = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
        //字体
        Font font = new Font(abf, 8);

        //表格
        //numcolumns:列数
        PdfPTable table = new PdfPTable(3);
        //表格与上面段落的空隙
        table.setSpacingBefore(5f);


        //表格列创建并赋值
        PdfPCell cell = new PdfPCell(new Phrase(om.getAttr2(), new Font(abf, 12, Font.BOLD)));
        //居中
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        //边框全去
        cell.disableBorderSide(15);
        //合并列数
        cell.setColspan(3);
        table.addCell(cell);


        document.add(table);
        document.close();
    }

    //直接打印pdf
//    public static void main(String[] args) {
//        try {
//            // 加载PDF文件
//            PDDocument document = PDDocument.load(new File("D:\\opt\\upFiles\\MM20240122000035991.pdf"));
//
//            // 获取默认打印机
//            PrintService defaultPrinter = PrintServiceLookup.lookupDefaultPrintService();
//
//            // 创建打印任务
//            PrinterJob printerJob = PrinterJob.getPrinterJob();
//            printerJob.setPageable(new PDFPageable(document));
//            printerJob.setPrintService(defaultPrinter);
//
//            // 打印PDF文件
//            printerJob.print();
//
//            // 关闭文档
//            document.close();
//        } catch (IOException | PrinterException e) {
//            e.printStackTrace();
//        }
//    }

    private static MultipartFile getMulFileByPath(String picPath) throws IOException {
        File file = new File(picPath);
        FileInputStream inputStream = new FileInputStream(file);
        MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(),
                ContentType.APPLICATION_OCTET_STREAM.toString(), inputStream);
        return multipartFile;
    }

    public List<BusiOmInfo> mergeSupplyPlans(List<BusiOmInfo> busiOmInfoList) {
        Map<String, BusiOmInfo> mergedMap = new HashMap<>();

        for (BusiOmInfo busiOmInfo : busiOmInfoList) {
            String key = busiOmInfo.getMaterialCode() + "-" + busiOmInfo.getExpressNo();
            mergedMap.merge(key, busiOmInfo, (existingPlan, newPlan) -> {
                existingPlan.setPlanNum(existingPlan.getPlanNum().add(newPlan.getPlanNum()));
                existingPlan.setGenNum(existingPlan.getGenNum().add(newPlan.getGenNum()));
                return existingPlan;
            });
        }
        return new ArrayList<>(mergedMap.values());
    }

    public List<BusiOmInfo> mergeSupplyPlans2(List<BusiOmInfo> busiOmInfoList) {
        Map<String, BusiOmInfo> mergedMap = new HashMap<>();

        for (BusiOmInfo busiOmInfo : busiOmInfoList) {
            String key = busiOmInfo.getMaterialCode();
            mergedMap.merge(key, busiOmInfo, (existingPlan, newPlan) -> {
                existingPlan.setPlanNum(existingPlan.getPlanNum().add(newPlan.getPlanNum()));
                return existingPlan;
            });
        }
        return new ArrayList<>(mergedMap.values());
    }

    @AutoLog(value = "出库主表-添加")
    @ApiOperation(value = "出库主表-添加", notes = "出库主表-添加")
    @PostMapping(value = "/addAndInfo")
    public Result<?> addAndInfo(@RequestBody BusiOmPage busiOmPage) {
        BusiOm busiOm = new BusiOm();
        BeanUtils.copyProperties(busiOmPage,busiOm);
        busiOmService.saveMain(busiOm,busiOmPage.getBusiOmInfoList());
        return Result.OK();
    }

}
