package com.base.boot.basecloud.wms.inbound.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.CommonUtils;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.entity.InboundsorttaskIm;
import com.base.modules.Hl.service.InboundsorttaskImService;
import com.base.modules.feign.CfcaFeign;
import com.base.modules.feign.CqwzFeign;
import com.base.modules.feign.lwFeign;
import com.base.modules.lwwms.data.entity.LwCusWlData;
import com.base.modules.lwwms.data.service.ILwCusWlDataService;
import com.base.modules.lwwms.pdaapi.LwApiGetControler;
import com.base.modules.lwwms.pdaapi.LwApiPostControler;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.base.service.IBaseUserConfService;
import com.base.modules.wms.base.service.impl.BaseGoodsSupplyServiceImpl;
import com.base.modules.wms.base.service.impl.BaseSupplyServiceImpl;
import com.base.boot.basecloud.wms.inbound.entity.*;
import com.base.boot.basecloud.wms.inbound.pdaapi.entity.ApiEntity;
import com.base.boot.basecloud.wms.inbound.service.*;
import com.base.boot.basecloud.wms.inbound.vo.BusiImBoxBO;
import com.base.boot.basecloud.wms.inbound.vo.BusiImPage;
import com.base.boot.basecloud.wms.inbound.vo.BusiImPrintInfo;
import com.base.boot.basecloud.wms.inbound.webapi.entity.ApiPostPage;
import com.base.boot.basecloud.wms.inbound.webapi.entity.BusiPowq;
import com.base.boot.basecloud.wms.inbound.webapi.entity.BusiStockWv;
import com.base.boot.basecloud.wms.inbound.webapi.service.IBusiPoWqService;
import com.base.boot.basecloud.wms.inbound.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.config.service.IConfWhService;
import com.base.modules.wms.importpage.BusiImImport;
import com.base.modules.wms.util.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 入库主表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "入库主表")
@RestController
@RequestMapping("/busi/busiIm")
@Slf4j
public class BusiImController {
    @Autowired
    private IBaseGoodsService baseGoodsService;
    @Autowired
    private IBaseUserConfService baseUserConfService;
    @Autowired
    private IBusiImService busiImService;
    @Autowired
    private IBusiImInfoService busiImInfoService;
    @Autowired
    private IBusiImBoxService busiImBoxService;
    @Autowired
    private IBusiStockService busiStockService;
    @Autowired
    private IBusiStockWvService busiStockWvService;
    @Autowired
    private IBaseSupplyService supplyService;
    @Autowired
    private IBusiPoWqService busiPoWqService;
    @Autowired
    private IBusiPoIService busiPoIService;

    @Autowired
    private ILwCusWlDataService cusWlDataService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private WmsBusiboxUtil wmsBusiboxUtil;
    @Autowired
    private ISysDictService dictService;
    @Autowired
    private IConfWhPickService confWhPickService;
    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;

    @Autowired
    private IConfWhService confWhService;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private lwFeign lwFeign;

    @Autowired
    private LwApiGetControler lwApiGetControler;

    @Autowired
    private LwApiPostControler lwApiPostControler;

    @Autowired
    private InboundsorttaskImService inboundsorttaskImService;

    @Autowired
    private BaseGoodsSupplyServiceImpl baseGoodsSupplyService;

    @Autowired
    private BaseSupplyServiceImpl baseSupplyService;

    @Value(value = "${base.path.upload}")
    private String uploadpath;

    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;

    @Autowired
    private CqwzFeign cqwzFeign;
    @Autowired
    private RedissonClient redissonClient;

    /**
     * 分页列表查询
     *
     * @param req
     * @return
     */
    @AutoLog(value = "入库主表-分页列表查询")
    @ApiOperation(value = "入库主表-分页列表查询", notes = "入库主表-分页列表查询")
    @GetMapping(value = "/gysquerenshouhuo")
    public Result<?> gysquerenshouhuo(@RequestParam("imNo") String imNo,
                                      HttpServletRequest req) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String workNo = login.getWorkNo();
        BusiIm byImNo = busiImService.getByImNo(imNo);
        if (byImNo != null) {
            byImNo.setQrr(workNo);
            busiImService.updateById(byImNo);
        }
        
        // 取消入库预约时，恢复关联采购订单的未完成数量
        try {
            LambdaQueryWrapper<BusiImInfo> qwImInfo = new LambdaQueryWrapper<>();
            qwImInfo.eq(BusiImInfo::getImNo, imNo);
            List<BusiImInfo> imInfoList = busiImInfoService.list(qwImInfo);
            
            for (BusiImInfo imInfo : imInfoList) {
                String poNo = imInfo.getAttr5(); // 采购订单号
                String poLineItem = imInfo.getAttr4(); // 采购订单行项目
                
                if (StringUtils.isNotBlank(poNo)) {
                    // 查询采购订单明细
                    LambdaQueryWrapper<BusiPoI> qwPoI = new LambdaQueryWrapper<>();
                    qwPoI.eq(BusiPoI::getPoNo, poNo);
                    if (StringUtils.isNotBlank(poLineItem)) {
                        qwPoI.eq(BusiPoI::getPoItem, poLineItem);
                    }
                    List<BusiPoI> poIList = busiPoIService.list(qwPoI);
                    
                    for (BusiPoI poI : poIList) {
                        // 减少已清数量（恢复未完成数量）
                        BigDecimal yqNum = poI.getYqNum();
                        if (yqNum == null) {
                            yqNum = BigDecimal.ZERO;
                        }
                        yqNum = yqNum.subtract(imInfo.getPlanNum());
                        if (yqNum.compareTo(BigDecimal.ZERO) < 0) {
                            yqNum = BigDecimal.ZERO;
                        }
                        poI.setYqNum(yqNum);
                        
                        // 更新状态为未完成
                        poI.setStatus("未完成");
                        busiPoIService.updateById(poI);
                        
                        log.info("取消入库预约恢复采购订单数量：poNo=" + poNo + ", poItem=" + poLineItem + ", 恢复数量=" + imInfo.getPlanNum());
                    }
                }
            }
        } catch (Exception e) {
            log.error("取消入库预约时恢复采购订单数量失败", e);
            // 不阻断主流程，仅记录日志
        }
        
        return Result.OK();
    }


    /**
     * 分页列表查询
     *
     * @param busiIm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "入库主表-分页列表查询")
    @ApiOperation(value = "入库主表-分页列表查询", notes = "入库主表-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "wms/busi/BusiImList")
    public Result<?> queryPageList(BusiIm busiIm,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        Map<String, String[]> map = req.getParameterMap();
        String status = busiIm.getStatus();
        busiIm.setStatus(null);
        QueryWrapper<BusiIm> queryWrapper = QueryGenerator.initQueryWrapper(busiIm, map);
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (TASK_DAYPLAN_STATUS_WWC.equals(status)) {
            queryWrapper.ne("status", TASK_DAYPLAN_STATUS_YWC);
            queryWrapper.ne("status", TASK_DAYPLAN_STATUS_YQX);
        } else if (TASK_DAYPLAN_STATUS_YWC.equals(status)) {
            queryWrapper.eq("status", TASK_DAYPLAN_STATUS_YWC);
        } else if (TASK_DAYPLAN_STATUS_YQX.equals(status)) {
            queryWrapper.eq("status", TASK_DAYPLAN_STATUS_YQX);
        }
        String[] columns = map.get("column");
        if (columns != null) {
            String column = columns[0];
            if (StringUtils.isBlank(column) || !column.contains("imNo")) {
                queryWrapper.orderByDesc("im_no");
            }
        }
        //数据隔离 一对多  多供应商 - 多仓库
        if (StringUtil.isNotEmpty(login.getWarehouseCodes())) {
            queryWrapper.in("warehouse_code", Arrays.asList(login.getWarehouseCodes().split(",")));
        }
        if (StringUtil.isNotEmpty(login.getSupplierCodes()) && !wmsCheckUtil.getProdLw()) {
            queryWrapper.in("supplier_code", Arrays.asList(login.getSupplierCodes().split(",")));
        }
        
        Page<BusiIm> page = new Page<BusiIm>(pageNo, pageSize);
        IPage<BusiIm> pageList = busiImService.page(page, queryWrapper);
        if (CollectionUtil.isNotEmpty(pageList.getRecords())) {
            pageList.getRecords().stream().forEach(item -> {
//                if (StringUtil.isNotEmpty(item.getWarehouseCode())) {
//                    LambdaQueryWrapper<ConfWh> confWhLambdaQueryWrapper = new LambdaQueryWrapper<>();
//                    ConfWh one = confWhService.getOne(confWhLambdaQueryWrapper.eq(ConfWh::getWarehouseCode, item.getWarehouseCode()));
//                    if (Objects.nonNull(one)) {
//                        item.setWarehouseCode(one.getWhName());
//                    }
//                }
                if (wmsCheckUtil.getProdHL()) {
                    LambdaQueryWrapper<InboundsorttaskIm> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(InboundsorttaskIm::getOrdernum, item.getImNo());
                    List<InboundsorttaskIm> list = inboundsorttaskImService.list(wrapper);
                    if (CollectionUtil.isNotEmpty(list)) {
                        item.setIsInTaskIm("已调度");
                    } else {
                        item.setIsInTaskIm("未调度");
                    }
                }
            });
        }
        return Result.OK(pageList);
    }

    /**
     * 分页列表查询
     *
     * @param busiIm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "入库主表-分页列表查询")
    @ApiOperation(value = "入库主表-分页列表查询", notes = "入库主表-分页列表查询")
    @GetMapping(value = "/list1")
    @PermissionData(pageComponent = "wms/busi/BusiImList")
    public Result<?> list1(BusiIm busiIm,
                           @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                           @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                           @RequestParam(name = "jsonObject") String jsonObject,
                           HttpServletRequest req) {
        net.sf.json.JSONObject jsonObject2 = net.sf.json.JSONObject.fromObject(jsonObject);
        String sql = "";
        JSONObject jsonObject1 = new JSONObject();
        for (Object key : jsonObject2.keySet()) {
            if (jsonObject2.get(key) != null) {
                jsonObject1.put((String) key, jsonObject2.get(key));
            }
        }
        for (String key : jsonObject1.keySet()) {
            if (StringUtil.isEmpty(sql)) {
                sql += "json_bdt LIKE" + "'%" + jsonObject1.getString(key) + "%'";
            } else {
                sql += " AND " + "json_bdt LIKE" + "'%" + jsonObject1.getString(key) + "%'";
            }
        }
        String status = busiIm.getStatus();
        busiIm.setStatus(null);
        QueryWrapper<BusiIm> queryWrapper = QueryGenerator.initQueryWrapper(busiIm, req.getParameterMap());
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        
        //数据隔离 一对多  多供应商 - 多仓库
        if (StringUtil.isNotEmpty(login.getWarehouseCodes())) {
            queryWrapper.in("warehouse_code", Arrays.asList(login.getWarehouseCodes().split(",")));
        }
        if (StringUtil.isNotEmpty(login.getSupplierCodes()) && !wmsCheckUtil.getProdLw()) {
            queryWrapper.in("supplier_code", Arrays.asList(login.getSupplierCodes().split(",")));
        }
        if (TASK_DAYPLAN_STATUS_WWC.equals(status)) {
            queryWrapper.ne("status", TASK_DAYPLAN_STATUS_YWC);
            queryWrapper.ne("status", TASK_DAYPLAN_STATUS_YQX);
        } else if (TASK_DAYPLAN_STATUS_YWC.equals(status)) {
            queryWrapper.eq("status", TASK_DAYPLAN_STATUS_YWC);
        } else if (TASK_DAYPLAN_STATUS_YQX.equals(status)) {
            queryWrapper.eq("status", TASK_DAYPLAN_STATUS_YQX);
        }
        if (StringUtil.isNotEmpty(sql)) {
            queryWrapper.apply("(" + sql + ")");
        }
        queryWrapper.orderByDesc("im_no");
        Page<BusiIm> page = new Page<BusiIm>(pageNo, pageSize);
        IPage<BusiIm> pageList = busiImService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param busiImPage
     * @return
     */
    @AutoLog(value = "入库主表-添加")
    @ApiOperation(value = "入库主表-添加", notes = "入库主表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody BusiImPage busiImPage) throws InvocationTargetException, IllegalAccessException {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (Objects.isNull(login)){
            login = new LoginUser();
            login.setUsername(USER_DATA_AUTH_ADMIN);
            login.setWorkNo(USER_DATA_AUTH_ADMIN);
        }
        String key = "WMS:ADD:IM:"+login.getWorkNo();
        RLock lock = redissonClient.getLock(key);
        try {
            boolean b = lock.tryLock(0, 120, TimeUnit.SECONDS);
            if (b) {
                BusiIm busiIm = new BusiIm();
                BeanUtils.copyProperties(busiImPage, busiIm);
                if (CollectionUtils.isEmpty(busiImPage.getBusiImInfoList())) {
                    return Result.error("C093(01):入库主表-添加,物料信息不能为空！");
                }
                //HL 退货入库，损益入库
                if (wmsCheckUtil.getProdHL()) {
                    if ("THRK".equals(busiImPage.getOrderType()) || "SYRK".equals(busiImPage.getOrderType())) {
                        for (int i = 0; i < busiImPage.getBusiImInfoList().size(); i++) {
                            BusiImInfo imInfo = busiImPage.getBusiImInfoList().get(i);
                            if (!imInfo.getImCrenel().equals("人工口")) {
                                return Result.error("C093(02):入库主表-添加,[%s]:物料信息不支持自动口入库！",imInfo.getMaterialCode());
                            }
                            if (!imInfo.getImBinType().equals("Z")) {
                                return Result.error("C093(03):入库主表-添加,[%s]:物料信息只能入皱烟库！",imInfo.getMaterialCode());
                            }
                        }
                    } else if ("CGRK".equals(busiImPage.getOrderType())) {
                        for (int i = 0; i < busiImPage.getBusiImInfoList().size(); i++) {
                            BusiImInfo imInfo = busiImPage.getBusiImInfoList().get(i);
                            BaseGoods one = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, imInfo.getMaterialCode()).one();
                            String eachDBoxNum = "1500";
                            if (Objects.nonNull(one)) {
                                //自然件条数
                                String mtrrateqty = one.getMtrrateqty();
                                //跺型数量
                                String trayProp = one.getTrayProp();
                                if (StringUtil.isEmpty(mtrrateqty)) {
                                    return Result.error( "C093(04):入库主表-添加,[%s]:物料自然件条数不能为空",imInfo.getMaterialCode());
                                }
                                String integerPattern = "\\d+";
                                Pattern pattern = Pattern.compile(integerPattern);
                                Matcher matcher = pattern.matcher(mtrrateqty);
                                if (!matcher.matches()) {
                                    return Result.error( "C093(05):入库主表-添加,[%s]:物料自然件条数只能是整数",imInfo.getMaterialCode());
                                }
                                if (new BigDecimal(mtrrateqty).setScale(0, RoundingMode.HALF_UP).intValue() <= 0) {
                                    return Result.error("C093(06):入库主表-添加,[%s]:物料自然件条数不能小于等于零",imInfo.getMaterialCode());
                                }
                                if (StringUtil.isEmpty(trayProp)) {
                                    return Result.error("C093(07):入库主表-添加,[%s]:物料跺型数量不能为空",imInfo.getMaterialCode());
                                }
                                if (new BigDecimal(trayProp).setScale(0, RoundingMode.HALF_UP).intValue() <= 0) {
                                    return Result.error( "C093(08):入库主表-添加,[%s]:物料跺型数量不能小于等于零",imInfo.getMaterialCode());
                                }

                                try {
                                    int result = new BigDecimal(mtrrateqty).intValue() * new BigDecimal(trayProp).intValue();
                                    System.out.println(result);
                                    eachDBoxNum = String.valueOf(result);
                                } catch (NumberFormatException e) {
                                    return Result.error("C093(09):入库主表-添加,[%s]:物料跺型数量或自然间条数异常",imInfo.getMaterialCode());
                                }

                            }

                            //每托条数
                            LambdaUpdateWrapper<BaseGoodsSupply> wrapper = new LambdaUpdateWrapper<>();
                            wrapper.eq(BaseGoodsSupply::getMaterialCode, imInfo.getMaterialCode());
                            wrapper.set(BaseGoodsSupply::getEachDBoxNum, eachDBoxNum);
                            baseGoodsSupplyService.update(wrapper);
                        }
                    }
                }
                String warehouseCode = busiIm.getWarehouseCode();
                if (StringUtils.isBlank(warehouseCode)) {
                    return Result.error("C093(10):入库主表-添加,仓库编码不能为空！");
                }
                ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(warehouseCode);
                if (whControl == null) {
                    return Result.error("C093(11):入库主表-添加,未找到仓库控制参数！请联系管理员在仓储实施中维护仓库控制参数");
                }
                try {
                    String s = sysDictService.queryDictTextByKey(CommonConstant.DICT_BUSI_IM_TYPE, busiImPage.getOrderType());
                    if (StringUtils.isNotBlank(s)) {
                        busiIm.setAttr2(s);
                    }
                    if ("4,blpthck".contains(busiImPage.getOrderType())) {
                        busiIm.setAttr2("blp");
                    } else if ("2,9".contains(busiImPage.getOrderType())) {
                        busiIm.setAttr2("lp");
                    }
                } catch (Exception e) {
                }
                String isDsf = whControl.getIsDsf();
                if (BUSI_STATUS_ONE.equals(isDsf)) {
                    busiIm.setStatus(TASK_DAYPLAN_STATUS_WWC);
                    busiIm.setIsGenerate(BUSI_STATUS_ONE);
                    busiIm.setImNos(busiImPage.getBusiImInfoList().get(0).getImNo());
                    busiImService.saveMain1(busiIm, busiImPage.getBusiImInfoList(), "Y");
                    List<BusiImInfo> infoList = busiImPage.getBusiImInfoList();
                    Map<String, List<BusiImInfo>> listMap = infoList.stream().collect(Collectors.groupingBy(item -> {
                        StringBuilder sb = new StringBuilder();
                        if (StringUtils.isBlank(item.getMianjianType()) || GOODS_JIANYAN_TYPE_MIANJIAN.equals(item.getMianjianType())) {
                            sb.append(GOODS_JIANYAN_TYPE_MIANJIAN);
                        } else {
                            sb.append(TASK_TYPE_JIANYAN);
                        }
                        return sb.toString();
                    }, Collectors.toList()));
                    // 免检物料直接生成库存
                    List<BusiImInfo> imInfos = listMap.get(GOODS_JIANYAN_TYPE_MIANJIAN);
                    busiImService.generateImDsf(busiIm, imInfos);
                } else {
                    busiIm.setStatus(TASK_DAYPLAN_STATUS_WWC);
                    busiIm.setImNos(busiImPage.getBusiImInfoList().get(0).getImNo());
                    busiImService.saveMain(busiIm, busiImPage.getBusiImInfoList());
                    //慧联 空托盘-》到货审核 -》收货
                    if (wmsCheckUtil.getProdHL()) {
                        if (busiIm.getOrderType().equals("KTPRK")) {
                            //到货审核 -》查询
                            Result<?> actNaruResult = lwApiGetControler.getlist("actNaru", busiIm.getImNo(), "", null, null, null, null, null, null, null, 1, 9999, null);
                            log.info("到货审核 - actNaru:{}", JSON.toJSONString(actNaruResult));
                            Integer code = actNaruResult.getCode();
                            String message = actNaruResult.getMessage();
                            if (code == 200) {
                                Object result = actNaruResult.getResult();
                                JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
                                JSONArray jsonArray = (JSONArray) parseObject.get("records");
                                log.info("到货审核 - actNaru - 结果:{}", JSON.toJSONString(jsonArray));
                                if (jsonArray.size() > 0) {
                                    for (int i = 0; i < jsonArray.size(); i++) {
                                        Object o = jsonArray.get(i);
                                        JSONObject jsonObject = JSONObject.parseObject(JSON.toJSONString(o));
                                        com.base.modules.lwwms.pdaapi.entity.ApiEntity apiEntity = new com.base.modules.lwwms.pdaapi.entity.ApiEntity();
                                        apiEntity.setId(jsonObject.getString("id"));
                                        apiEntity.setListType("actNaru");
                                        apiEntity.setQuery01(jsonObject.getString("query01"));
                                        apiEntity.setQuery02(jsonObject.getString("query02"));
                                        apiEntity.setQuery03(jsonObject.getString("query03"));
                                        apiEntity.setQuery04(jsonObject.getString("query04"));
                                        apiEntity.setQuery30("确认到货");
                                        log.info("到货审核 - actNaru - 确认收货:{}", JSON.toJSONString(apiEntity));
                                        try {
                                            //到货审核 -》 确认收货
                                            Result<?> postdataResult = lwApiPostControler.postdata(apiEntity, null);
                                            log.info("到货审核 - actNaru - 确认收货 - 响应结果:{}", JSON.toJSONString(postdataResult));
                                            Integer code1 = postdataResult.getCode();
                                            String message1 = postdataResult.getMessage();
                                            //收货 -》 查询
                                            if (code1 == 200) {
                                                Result<?> naruResult = lwApiGetControler.getlist("naru", busiIm.getImNo(), "", null, null, null, null, null, null, null, 1, 9999, null);
                                                log.info("到货审核 - actNaru:{}", JSON.toJSONString(naruResult));
                                                Integer code2 = naruResult.getCode();
                                                String message2 = naruResult.getMessage();
                                                if (code2 == 200) {
                                                    Object result1 = naruResult.getResult();
                                                    JSONObject parseObject1 = JSONObject.parseObject(JSON.toJSONString(result1));
                                                    JSONArray jsonArray1 = (JSONArray) parseObject1.get("records");
                                                    log.info("收货 - naru - 结果:{}", JSON.toJSONString(jsonArray1));
                                                    if (jsonArray1.size() > 0) {
                                                        for (int j = 0; j < jsonArray1.size(); j++) {
                                                            Object o1 = jsonArray1.get(j);
                                                            JSONObject jsonObject1 = JSONObject.parseObject(JSON.toJSONString(o1));
                                                            com.base.modules.lwwms.pdaapi.entity.ApiEntity apiEntity1 = new com.base.modules.lwwms.pdaapi.entity.ApiEntity();
                                                            apiEntity1.setListType("naru");
                                                            apiEntity1.setQuery30("确认");
                                                            apiEntity1.setId(jsonObject1.getString("id"));
                                                            apiEntity1.setQuery01(jsonObject1.getString("query01"));
                                                            apiEntity1.setQuery02(jsonObject1.getString("query02"));
                                                            apiEntity1.setQuery03(jsonObject1.getString("query03"));
                                                            apiEntity1.setQuery04(jsonObject1.getString("query04"));
                                                            apiEntity1.setQuery05(jsonObject1.getString("query05"));
                                                            apiEntity1.setQuery06(jsonObject1.getString("query06"));
                                                            apiEntity1.setQuery07(jsonObject1.getString("query07"));
                                                            apiEntity1.setQuery08(jsonObject1.getString("query08"));
                                                            apiEntity1.setQuery09(jsonObject1.getString("query09"));
                                                            apiEntity1.setQuery10(jsonObject1.getString("query10"));
                                                            apiEntity1.setQuery11(jsonObject1.getString("query11"));
                                                            log.info("收货 - naru - 确认收货:{}", JSON.toJSONString(apiEntity1));

                                                            //到货审核 -》 确认收货
                                                            Result<?> postdataNaRuResult = lwApiPostControler.postdata(apiEntity1, null);
                                                            log.info("收货 - naru - 确认收货 - 响应结果:{}", JSON.toJSONString(postdataNaRuResult));
                                                            Integer code3 = postdataNaRuResult.getCode();
                                                            String message3 = postdataNaRuResult.getMessage();
                                                            if (code3 != 200) {
                                                                return Result.error(code3, message3);
                                                            } else {
                                                                LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                                                taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, busiIm.getImNo());
                                                                taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTarStorage);
                                                                taskImLambdaQueryWrapper.eq(BusiTaskIm::getTarType, "300");
                                                                taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, "wwc");
                                                                taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
                                                                List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
                                                                return Result.OK(busiImList);
                                                            }

                                                        }
                                                    }
                                                }
                                            } else {
                                                return Result.error(code1, message1);
                                            }
                                        } catch (Exception e) {
                                            throw new RuntimeException(e);
                                        }
                                    }
                                }
                            } else {
                                return Result.error(code, message);
                            }
                        }
                    }
                }
            }else{
                return Result.error("C093(12):入库主表-添加,请勿重复提交！");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
            if (lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }
        return Result.OK("添加成功！");
    }

    @AutoLog(value = "合成入库单")
    @ApiOperation(value = "合成入库单", notes = "合成入库单")
    @PostMapping(value = "/postHeCheng")
    public Result<?> postHeCheng(@RequestBody ApiPostPage apiPostPage) throws InvocationTargetException, IllegalAccessException {
        List<ApiEntity> list01 = apiPostPage.getList01();
        list01 = list01.stream().filter(item -> item.getId() != null && item.getId() != "").collect(Collectors.toList());
        if (list01.size() < 2) {
            return Result.error("C093(13):合成入库单,选中合成订单数需大于两条！！！");
        }
        BusiIm busiIm = busiImService.lambdaQuery().eq(BusiIm::getImNo, list01.get(0).getId()).one();
        if (Objects.isNull(busiIm)) {
            return Result.error("C093(14):合成入库单,[id:%s]选中合成订单单号未查到源单号！",list01.get(0).getId());
        }
        BusiImPage imPage = new BusiImPage();
//        BeanUtils.copyProperties(busiIm,imPage);
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String formattedDate = formatter.format(date);
        List<BusiImInfo> imInfoList = new ArrayList<>();
        for (ApiEntity entity : list01) {
            List<BusiImInfo> infoList = busiImInfoService.lambdaQuery().eq(BusiImInfo::getImNo, entity.getId()).list();
            for (BusiImInfo info : infoList) {
                BusiImInfo imInfo = new BusiImInfo();
                imInfo.setPlanNum(info.getPlanNum());
                imInfo.setMaterialCode(info.getMaterialCode());
                imInfo.setBatchNo(LocalDate.now().toString());
                imInfo.setProductionTime(formattedDate);
                imInfo.setMaterialName(info.getMaterialName());
                imInfo.setImMaterialType("K");
                imInfo.setImBinType(info.getImBinType());
                imInfo.setImCrenel(info.getImCrenel());
                imInfoList.add(imInfo);
            }
        }
        imInfoList = mergeSupplyPlans(imInfoList);
        imPage.setBusiImInfoList(imInfoList);
        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM, imPage.getOrderType());
        imPage.setImNo("H" + code);
        imPage.setStatus("未完成");
        imPage.setWarehouseCode("A0000001");
        //供应商
        imPage.setOrderType(busiIm.getOrderType());
        imPage.setCarNo(busiIm.getCarNo());
        imPage.setPlatformCode(busiIm.getPlatformCode());
        imPage.setSupplierCode(busiIm.getSupplierCode());
        imPage.setSupplierName(busiIm.getSupplierName());
        imPage.setExpectTime(date);
        busiImService.saveMain(imPage, imPage.getBusiImInfoList());
        BusiIm busiIm1 = busiImService.lambdaQuery().eq(BusiIm::getImNo, imPage.getImNo()).one();
        if (Objects.isNull(busiIm1)) {
            return Result.error("C093(15):合成入库单,合成失败！！！");
        }
        for (ApiEntity entity : list01) {
            LambdaUpdateWrapper<BusiIm> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.in(BusiIm::getImNo, entity.getId());
            updateWrapper.set(BusiIm::getStatus, "已完成");
            busiImService.update(updateWrapper);
        }
        return Result.OK();
    }

    public List<BusiImInfo> mergeSupplyPlans(List<BusiImInfo> busiImInfoList) {
        Map<String, BusiImInfo> mergedMap = new HashMap<>();

        for (BusiImInfo busiImInfo : busiImInfoList) {
            String key = busiImInfo.getMaterialCode();
            mergedMap.merge(key, busiImInfo, (existingPlan, newPlan) -> {
                existingPlan.setPlanNum(existingPlan.getPlanNum().add(newPlan.getPlanNum()));
                return existingPlan;
            });
        }
        return new ArrayList<>(mergedMap.values());
    }

    /**
     * 入库预约
     *
     * @return
     */
    @AutoLog(value = "入库预约-统计")
    @ApiOperation(value = "入库预约-统计", notes = "入库预约-统计")
    @GetMapping(value = "/getStatusTotal")
    @PermissionData(pageComponent = "wms/busi/BusiImList")
    public Result<?> getStatusTotal(@RequestParam(name = "shPlace", required = false) String shPlace,
                                    @RequestParam(name = "orderType", required = false) String orderType) {
        String auth = QueryGenerator.installAuthJdbc();
        System.out.println("auth***" + auth);
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        List<String> supplyNos = new ArrayList<>();
        //数据隔离 一对多  多供应商-多仓库

        if (StringUtil.isNotEmpty(login.getSupplierCodes()) && !wmsCheckUtil.getProdLw()) {
            String[] split = login.getSupplierCodes().split(",");
            supplyNos = Arrays.asList(split);
        }
        Map<String, String> map = busiImService.getStatusTotal(supplyNos, shPlace, auth, orderType);
        if (map == null) {
            map = new HashMap<>();
            map.put(TASK_STATUS_YWC, "0");
            map.put(TASK_STATUS_WWC, "0");
            map.put(TASK_STATUS_YQX, "0");
        }
        return Result.OK(map);
    }

    /**
     * 编辑
     *
     * @param busiImPage
     * @return
     */
    @AutoLog(value = "入库主表-编辑")
    @ApiOperation(value = "入库主表-编辑", notes = "入库主表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody BusiImPage busiImPage) {
        BusiIm busiIm = new BusiIm();
        BeanUtils.copyProperties(busiImPage, busiIm);
        BusiIm busiImEntity = busiImService.getById(busiIm.getId());
        if (busiImEntity == null) {
            return Result.error("C093(16):入库主表-编辑,[id:%s]未找到对应数据",busiIm.getId());
        }
        if (wmsCheckUtil.getProdHL()) {
            if (busiImPage.getOrderType().equals("CGRK") || busiImPage.getOrderType().equals("DBRK")) {
                if (StringUtil.isEmpty(busiImPage.getCarNo())) {
                    return Result.error("C093(17):入库主表-编辑,[imNo:%s]该单据车牌号不能为空！",busiImPage.getImNo());
                }
                if (StringUtil.isEmpty(busiImPage.getPlatformCode())) {
                    return Result.error("C093(18):入库主表-编辑,[imNo:%s]该单据月台不能为空！",busiImPage.getImNo());
                }
                List<InboundsorttaskIm> imList = inboundsorttaskImService.lambdaQuery().eq(InboundsorttaskIm::getOrdernum, busiImPage.getImNo()).eq(InboundsorttaskIm::getScaned, "1").list();
                if (CollectionUtil.isNotEmpty(imList)) {
                    return Result.error("C093(19):入库主表-编辑,[imNo:%s]该单据已扫码，暂不可调度！",busiImPage.getImNo());
                }
                QueryWrapper<InboundsorttaskIm> wrapper = new QueryWrapper<>();
                wrapper.lambda().orderByDesc(InboundsorttaskIm::getField3);
                List<InboundsorttaskIm> im = inboundsorttaskImService.list(wrapper);
                Long countSum = 0L;
                Long countSumPlanNo = 0L;
                if (CollectionUtil.isNotEmpty(im)) {
                    countSum = im.get(0).getField3();
                    if (im.get(0).getPlanno() < 90000) {
                        countSumPlanNo = im.get(0).getPlanno();
                    }
                }
                for (int i = 0; i < busiImPage.getBusiImInfoList().size(); i++) {
                    //新数据
                    BusiImInfo busiImInfo = busiImPage.getBusiImInfoList().get(i);
                    BaseGoods one = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, busiImInfo.getMaterialCode()).one();
                    if (StringUtil.isEmpty(one.getMtrrateqty())) {
                        return Result.error("C093(20):入库主表-编辑,[materialCode:%s]物料自然件条数不能为空",busiImInfo.getMaterialCode());
                    }
                    if (StringUtil.isEmpty(one.getJBar())) {
                        return Result.error("C093(21):入库主表-编辑,[materialCode:%s]物料件码不能为空",busiImInfo.getMaterialCode());
                    }
                    //自然件条数
                    String mtrrateQty = one.getMtrrateqty();
                    String integerPattern = "\\d+";
                    Pattern pattern = Pattern.compile(integerPattern);
                    Matcher matcher = pattern.matcher(mtrrateQty);
                    if (!matcher.matches()) {
                        return Result.error("C093(22):入库主表-编辑,[materialCode:%s]物料自然件条数只能是整数",busiImInfo.getMaterialCode());
                    }
                    if (new BigDecimal(one.getMtrrateqty()).setScale(0, RoundingMode.HALF_UP).intValue() <= 0) {
                        return Result.error("C093(23):入库主表-编辑,[materialCode:%s]物料自然件条数不能小于等于零",busiImInfo.getMaterialCode());
                    }
                    if (StringUtil.isEmpty(one.getAttr1())) {
                        return Result.error("C093(24):入库主表-编辑,[materialCode:%s]物料跺型代码不能为空",busiImInfo.getMaterialCode());
                    }
                    if (new BigDecimal(one.getAttr1()).setScale(0, RoundingMode.HALF_UP).intValue() <= 0) {
                        return Result.error("C093(25):入库主表-编辑,[materialCode:%s]物料跺型代码不能小于等于零",busiImInfo.getMaterialCode());
                    }
                    if (StringUtil.isEmpty(one.getTrayProp())) {
                        return Result.error("C093(26):入库主表-编辑,[materialCode:%s]物料跺型数量不能为空",busiImInfo.getMaterialCode());
                    }
                    if (new BigDecimal(one.getTrayProp()).setScale(0, RoundingMode.HALF_UP).intValue() <= 0) {
                        return Result.error("C093(27):入库主表-编辑,[materialCode:%s]物料跺型数量不能小于等于零",busiImInfo.getMaterialCode());
                    }
                    //跺型代码
                    String attr1 = one.getAttr1();
                    QueryWrapper<BaseGoods> queryWrapper = new QueryWrapper<>();
                    switch (attr1) {
                        case "1": //标准烟（1），垛型数量 30
                            queryWrapper.select("material_code", "material_name")
                                    .ge("KHLONGS", 400)
                                    .le("KHLONGS", 560)
                                    .ge("KHWIDTHS", 215)
                                    .le("KHWIDTHS", 270)
                                    .ge("KHHEIGHS", 400)
                                    .le("KHHEIGHS", 600)
                                    .apply("2 * KHWIDTHS >= KHLONGS")
                                    .apply("2 * KHWIDTHS + KHLONGS <= 1000")
                                    .apply("3 * KHWIDTHS + KHLONGS <= 1250")
                                    .lambda().eq(BaseGoods::getMaterialCode, busiImInfo.getMaterialCode())
                                    .eq(BaseGoods::getAttr1, "1")
                                    .eq(BaseGoods::getTrayProp, "30");
                            BaseGoods baseGoods1 = baseGoodsService.getOne(queryWrapper);
                            if (baseGoods1 == null) {
                                return Result.error("C093(28):入库主表-编辑,[materialCode:%s]该卷烟（标准烟1）尺寸或剁型信息有误，请前往物料主数据维护在做操作！",busiImInfo.getMaterialCode());
                            } else {
                                break;
                            }
                        case "2": //细支烟（2），垛型数量 30
                            queryWrapper.select("material_code", "material_name")
                                    .ge("KHLONGS", 400)
                                    .le("KHLONGS", 580)
                                    .ge("KHWIDTHS", 215)
                                    .le("KHWIDTHS", 312)
                                    .ge("KHHEIGHS", 240)
                                    .le("KHHEIGHS", 331)
                                    .apply("2 * KHWIDTHS >= KHLONGS")
                                    .apply("KHWIDTHS + KHLONGS <= 1000")
                                    .apply("4 * KHWIDTHS <= 1250")
                                    .lambda().eq(BaseGoods::getMaterialCode, busiImInfo.getMaterialCode())
                                    .eq(BaseGoods::getAttr1, "2")
                                    .eq(BaseGoods::getTrayProp, "30");
                            BaseGoods baseGoods2 = baseGoodsService.getOne(queryWrapper);
                            if (baseGoods2 == null) {
                                return Result.error("C093(29):入库主表-编辑,[materialCode:%s]该卷烟（细支烟2）尺寸或剁型信息有误，请前往物料主数据维护在做操作！",busiImInfo.getMaterialCode());
                            } else {
                                break;
                            }
                        case "3": //中支烟（3），垛型数量 20
                            queryWrapper.select("material_code", "material_name")
                                    .ge("KHLONGS", 400)
                                    .le("KHLONGS", 580)
                                    .ge("KHWIDTHS", 313)
                                    .le("KHWIDTHS", 352)
                                    .ge("KHHEIGHS", 280)
                                    .le("KHHEIGHS", 360)
                                    .apply("2 * KHLONGS <= 1250")
                                    .apply("3 * KHWIDTHS <= 1250")
                                    .apply("KHLONGS + KHWIDTHS <= 1000")
                                    .lambda().eq(BaseGoods::getMaterialCode, busiImInfo.getMaterialCode())
                                    .eq(BaseGoods::getAttr1, "3")
                                    .eq(BaseGoods::getTrayProp, "20");
                            BaseGoods baseGoods3 = baseGoodsService.getOne(queryWrapper);
                            if (baseGoods3 == null) {
                                return Result.error("C093(30):入库主表-编辑,[materialCode:%s]该卷烟（中支烟3）尺寸或剁型信息有误，请前往物料主数据维护在做操作！",busiImInfo.getMaterialCode());
                            } else {
                                break;
                            }
                        case "99": //垛型0，垛型数量 0
                            queryWrapper.lambda().
                                    lt(BaseGoods::getKhheighs, 240).or().gt(BaseGoods::getKhheighs, 600).or().
                                    lt(BaseGoods::getKhlongs, 400).or().gt(BaseGoods::getKhlongs, 580).or().
                                    lt(BaseGoods::getWidths, 215).or().gt(BaseGoods::getKhwidths, 350);
                            queryWrapper.lambda().eq(BaseGoods::getMaterialCode, busiImInfo.getMaterialCode());
                            queryWrapper.lambda().eq(BaseGoods::getAttr1, "99");
                            queryWrapper.lambda().eq(BaseGoods::getTrayProp, "30");
                            List<BaseGoods> baseGoods5 = baseGoodsService.list(queryWrapper);
                            baseGoods5 = baseGoods5.stream().filter(item -> item.getMaterialCode().equals(busiImInfo.getMaterialCode())).collect(Collectors.toList());
                            if (CollectionUtil.isEmpty(baseGoods5)) {
                                return Result.error("C093(31):入库主表-编辑,[materialCode:%s]该卷烟（其他99）尺寸或剁型信息有误，请前往物料主数据维护在做操作！",busiImInfo.getMaterialCode());
                            } else {
                                break;
                            }
                        default:
                            return Result.error( "C093(32):入库主表-编辑,[materialCode:%s,attr1:%s]未知的物料垛型代码",busiImInfo.getMaterialCode(),attr1);
                    }
                    if (busiImInfo.getImCrenel().equals("自动口")) {
                        int intValue1 = new BigDecimal(one.getAttr1()).setScale(0, RoundingMode.HALF_UP).intValue();
                        switch (intValue1) {
                            case 1:
                            case 3:
                            case 2:
                                break;
                            default:
                                return Result.error("C093(33):入库主表-编辑,[materialCode:%s]物料码垛类型不支持自动口",busiImInfo.getMaterialCode());
                        }
                    }
                    //箱数=条数除以自然件条数
                    BigDecimal boxNum = busiImInfo.getPlanNum().divide(new BigDecimal(one.getMtrrateqty()), 2, RoundingMode.HALF_UP);
                    //WCS分流
                    List<InboundsorttaskIm> inboundsorttaskImList = new ArrayList<>();

                    // 将取整后的 BigDecimal 转换为 int 类型
                    int roundedBoxNumInt = boxNum.setScale(0, RoundingMode.HALF_UP).intValue();
                    for (int j = 0; j < roundedBoxNumInt; j++) {
                        InboundsorttaskIm inboundsorttaskIm = new InboundsorttaskIm();
                        inboundsorttaskIm.setInbounddate(LocalDate.now().toString());
                        if (StringUtil.isNotEmpty(busiImInfo.getImCrenel())) {
                            inboundsorttaskIm.setDocktype(busiImInfo.getImCrenel());
                        } else {
                            return Result.error("C093(34):入库主表-编辑,[materialCode:%s]物料码垛口不能为空",busiImInfo.getMaterialCode());
                        }
                        if (StringUtil.isNotEmpty(busiImInfo.getImBinType())) {
                            inboundsorttaskIm.setInboundarea(busiImInfo.getImBinType());
                        } else {
                            return Result.error("C093(35):入库主表-编辑,[materialCode:%s]物料存储区域不能为空",busiImInfo.getMaterialCode());
                        }
                        if (StringUtil.isNotEmpty(busiImEntity.getImNo())) {
                            inboundsorttaskIm.setOrdernum(busiImEntity.getImNo());
                        } else {
                            return Result.error("C093(36):入库主表-编辑,[materialCode:%s]入库单号不能为空",busiImInfo.getMaterialCode());
                        }
                        inboundsorttaskIm.setOnecode("0");
                        // 累加顺序号
                        countSum++;
                        countSumPlanNo++;
                        inboundsorttaskIm.setPlanno(countSumPlanNo);
                        inboundsorttaskIm.setField3(countSum);

                        if (StringUtil.isNotEmpty(busiImInfo.getMaterialCode())) {
                            inboundsorttaskIm.setItemid(busiImInfo.getMaterialCode());
                        } else {
                            return Result.error("C093(37):入库主表-编辑,[materialCode:%s]物料代码不能为空",busiImInfo.getMaterialCode());
                        }
                        if (StringUtil.isNotEmpty(busiImInfo.getMaterialName())) {
                            inboundsorttaskIm.setItemname(busiImInfo.getMaterialName());
                        } else {
                            return Result.error("C093(38):入库主表-编辑,[materialCode:%s]物料名称不能为空",busiImInfo.getMaterialName());
                        }
                        if (StringUtil.isNotEmpty(one.getKhlongs().toString())) {
                            if (one.getKhlongs().setScale(0, RoundingMode.HALF_UP).intValue() <= 0) {
                                return Result.error("C093(39):入库主表-编辑,[materialCode:%s]物料每箱长度不能小于等于零",busiImInfo.getMaterialCode());
                            } else {
                                inboundsorttaskIm.setPlength(one.getKhlongs().toString());
                            }
                        } else {
                            return Result.error("C093(40):入库主表-编辑,[materialCode:%s]物料每箱长度不能为空",busiImInfo.getMaterialCode());
                        }
                        if (StringUtil.isNotEmpty(one.getKhwidths().toString())) {
                            if (one.getKhwidths().setScale(0, RoundingMode.HALF_UP).intValue() <= 0) {
                                return Result.error("C093(41):入库主表-编辑,[materialCode:%s]物料每箱宽度不能小于等于零",busiImInfo.getMaterialCode());
                            } else {
                                inboundsorttaskIm.setPwidth(one.getKhwidths().toString());
                            }
                        } else {
                            return Result.error("C093(42):入库主表-编辑,[materialCode:%s]物料每箱宽度不能为空",busiImInfo.getMaterialCode());
                        }
                        if (StringUtil.isNotEmpty(one.getKhheighs().toString())) {
                            if (one.getKhheighs().setScale(0, RoundingMode.HALF_UP).intValue() <= 0) {
                                return Result.error("C093(43):入库主表-编辑,[materialCode:%s]物料每箱高度不能小于等于零",busiImInfo.getMaterialCode());
                            } else {
                                inboundsorttaskIm.setPheigth(one.getKhheighs().toString());
                            }
                        } else {
                            return Result.error("C093(44):入库主表-编辑,[materialCode:%s]物料每箱高度不能为空",busiImInfo.getMaterialCode());
                        }

                        if (StringUtil.isNotEmpty(one.getGw())) {
                            if (new BigDecimal(one.getGw()).setScale(0, RoundingMode.HALF_UP).intValue() <= 0) {
                                return Result.error("C093(45):入库主表-编辑,[materialCode:%s]物料每箱重量不能小于等于零",busiImInfo.getMaterialCode());
                            } else {
                                inboundsorttaskIm.setPweight(one.getGw());
                            }
                        } else {
                            return Result.error("C093(46):入库主表-编辑,[materialCode:%s]物料每箱重量不能为空",busiImInfo.getMaterialCode());
                        }
                        //车牌号
                        inboundsorttaskIm.setField2(busiImPage.getCarNo());
                        //扫描重量
                        inboundsorttaskIm.setScanedweight("0");
                        //件烟码
                        inboundsorttaskIm.setPiecebarcode(one.getJBar());
                        //入库月台
                        inboundsorttaskIm.setPlatId(busiImPage.getPlatformCode());

                        //总箱数
                        inboundsorttaskIm.setItemtotalqty(String.valueOf(roundedBoxNumInt));
                        //当前箱数
                        inboundsorttaskIm.setQty("1");
                        //每托箱数=跺型数量
                        inboundsorttaskIm.setMtrrateqty(one.getMtrrateqty());
                        //每箱条数=自然件条数
                        inboundsorttaskIm.setTrayProp(one.getTrayProp());
                        //跺型
                        inboundsorttaskIm.setTrayType(one.getAttr1());
                        //
                        if (StringUtil.isEmpty(inboundsorttaskIm.getMtrrateqty()) || StringUtil.isEmpty(inboundsorttaskIm.getTrayProp())) {
                            return Result.error("C093(97):入库主表-编辑,[materialCode:%s]物料自然件条数跺型数量不能为空或者不能小于等于零",busiImInfo.getMaterialCode());
                        }
                        LambdaUpdateWrapper<BaseGoodsSupply> updateWrapper = new LambdaUpdateWrapper<>();
                        BigDecimal multiply = new BigDecimal(inboundsorttaskIm.getMtrrateqty()).multiply(new BigDecimal(inboundsorttaskIm.getTrayProp()));
                        int intValue = multiply.setScale(0, RoundingMode.HALF_UP).intValue();
                        updateWrapper.eq(BaseGoodsSupply::getMaterialCode, busiImInfo.getMaterialCode()).set(BaseGoodsSupply::getEachDBoxNum, String.valueOf(intValue));
                        baseGoodsSupplyService.update(updateWrapper);
                        inboundsorttaskImList.add(inboundsorttaskIm);
                    }
                    LambdaQueryWrapper<InboundsorttaskIm> inboundsorttaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    inboundsorttaskImLambdaQueryWrapper.eq(InboundsorttaskIm::getOrdernum, busiImEntity.getImNo());
                    inboundsorttaskImLambdaQueryWrapper.eq(InboundsorttaskIm::getItemid, busiImInfo.getMaterialCode());
                    inboundsorttaskImService.remove(inboundsorttaskImLambdaQueryWrapper);
                    inboundsorttaskImService.saveBatch(inboundsorttaskImList);
                }
            } else if ("THRK".equals(busiImPage.getOrderType())) {
                for (int i = 0; i < busiImPage.getBusiImInfoList().size(); i++) {
                    BusiImInfo busiImInfo = busiImPage.getBusiImInfoList().get(i);
                    if (!busiImInfo.getImCrenel().equals("人工口")) {
                        return Result.error("C093(47):入库主表-编辑,[materialCode:%s]物料单据类型为退货入库，不支持自动口入库",busiImInfo.getMaterialCode());
                    }
                    if (!busiImInfo.getImBinType().equals("Z")) {
                        return Result.error("C093(48):入库主表-编辑,[materialCode:%s]物料单据类型为退货入库，只能入皱烟库",busiImInfo.getMaterialCode());
                    }
                }

            }
        }
        busiImService.updateMain(busiIm, busiImPage.getBusiImInfoList());
        return Result.OK("编辑成功!");
    }

    @AutoLog(value = "入库主表-关闭")
    @ApiOperation(value = "入库主表-关闭", notes = "入库主表-关闭")
    @PostMapping(value = "/closeIm")
    public Result<?> closeIm(@RequestBody BusiImPage busiImPage) {
        BusiIm busiIm = new BusiIm();
        BeanUtils.copyProperties(busiImPage, busiIm);
        BusiIm busiImEntity = busiImService.getById(busiIm.getId());
        if (busiImEntity == null) {
            return Result.error("C093(48):入库主表-关闭,[id:%s]未找到对应数据",busiIm.getId());
        }
        try {
            busiImService.closeIm(busiImEntity);
            return Result.OK("编辑成功!");
        } catch (Exception e) {
            log.error("入库预约取消失败", e);
            return Result.error("C093(49):入库主表-关闭,[id:%s]关闭订单失败!",busiIm.getId());
        }
    }

    /**
     * 点击到货审核生成在线任务单，修改车辆入库信息
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "到货审核")
    @ApiOperation(value = "到货审核", notes = "到货审核")
    @GetMapping(value = "/getdhcheck")
    public Result<?> getdhcheck(@RequestParam(name = "ids") String ids) {
        busiImService.check(ids);
        return Result.OK("审核成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "入库主表-通过id删除")
    @ApiOperation(value = "入库主表-通过id删除", notes = "入库主表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {

        busiImService.delMain(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "入库主表-批量删除")
    @ApiOperation(value = "入库主表-批量删除", notes = "入库主表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        this.busiImService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "入库主表-通过id查询")
    @ApiOperation(value = "入库主表-通过id查询", notes = "入库主表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        LambdaQueryWrapper<BusiIm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiIm::getId, id).or().eq(BusiIm::getImNo, id);
        BusiIm busiIm = busiImService.getOne(queryWrapper, false);
        if (busiIm == null) {
            return Result.error("C093(50):入库主表-通过id查询,[id:%s]未找到对应数据",id);
        }
        return Result.OK(busiIm);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "入库箱标-通过主表ID查询")
    @ApiOperation(value = "入库箱标-通过主表ID查询", notes = "入库箱标-通过主表ID查询")
    @GetMapping(value = "/queryBusiImBoxByMainId")
    public Result<?> queryBusiImBoxListByMainId(@RequestParam(name = "id") String id) {
        List<BusiImBox> busiImBoxList = busiImBoxService.selectByMainId(id);
        IPage<BusiImBox> page = new Page<>();
        page.setRecords(busiImBoxList);
        page.setTotal(busiImBoxList.size());
        return Result.OK(page);
    }

    /**
     * 存储操作
     *
     * @param busiImBox
     * @return
     */
//    @AutoLog(value = "箱标-存储操作")
    @ApiOperation(value = "入库箱标-存储操作", notes = "入库箱标-存储操作")
    @PostMapping(value = "/saveBusiImBox")
    public Result<?> saveBusiImBox(@RequestBody BusiImBox busiImBox) {
        String boxNo = busiImBox.getBoxNo();
        BusiImBox ret = busiImBoxService.queryByBoxNo(boxNo);
        if (ret != null) {
            return Result.error("C093(51):入库箱标-存储操作,[boxNo:%s]箱码已存在",boxNo);
        } else {
            busiImBoxService.save(busiImBox);
            return Result.OK("调用成功");
        }
    }

    //    @AutoLog(value = "箱标-存储操作")
    @ApiOperation(value = "入库箱标-存储操作", notes = "入库箱标-存储操作")
    @PostMapping(value = "/saveBusiImBoxList")
    public Result<?> saveBusiImBoxList(@RequestBody BusiImBoxBO busiImBoxs) {
        List<BusiImBox> list = busiImBoxs.getList();
//        return wmsBusiboxUtil.importBox(list,"");

        Map<String, String> repeatMap = new HashMap<>();
        String checkBoxRepeat = dictService.getTextByCode("BusiImBoxConfig", "checkBoxRepeat");
        String batchSave = dictService.getTextByCode("BusiImBoxConfig", "batchSave");
        String defaultDesc = dictService.getTextByCode("BusiImBoxConfig", "defaultDesc");
        if (StringUtils.isBlank(defaultDesc)){
            defaultDesc = "";
        }
        Map<String, String> repeatMapdrbs = new HashMap<>();

        try {
            for (BusiImBox busiImBox : list) {
                busiImBox.setDrzt("S");
                if ("batch".equals(batchSave)) {
                    if (StringUtil.isEmpty(busiImBox.getDrbs())) {
                        busiImBox.setLoekz("E");
                        busiImBox.setDrzt("E" + busiImBox.getBoxNo() + ":此行导入标识为空");
                    }
                    if (repeatMapdrbs.get(busiImBox.getDrbs()) != null) {
                        busiImBox.setLoekz("E");
                        busiImBox.setDrzt("E" + busiImBox.getBoxNo() + ":此行导入标识重复");
                    }
                    repeatMapdrbs.put(busiImBox.getDrbs(), busiImBox.getDrbs());
                }
                if (!StringUtil.isEmpty(busiImBox.getDrbs())) {
                    BusiImBox retdrbs = wmsBusiboxUtil.queryBydrbs(busiImBox.getDrbs());
                    if (retdrbs != null) {
                        if (!"batch".equals(batchSave)) {
                            return Result.error( "C093(52):入库箱标-存储操作,[boxNo:%s]此行导入标识已存在",busiImBox.getBoxNo());
                        } else {
                            busiImBox.setLoekz("E");
                            busiImBox.setDrzt("E" + busiImBox.getBoxNo() + ":此行导入标识已存在:" + busiImBox.getDrbs());
                        }
                    }
                }
                //删除
                if (StringUtil.isNotEmpty(busiImBox.getLoekz())) {
                    if (StringUtil.isNotEmpty(busiImBox.getBoxNo())) {
                        if (busiImBox.getType().contains("ruku")) {
                            BusiImBox ret = wmsBusiboxUtil.queryByBoxNoLinkNoType(busiImBox.getBoxNo(), "", busiImBox.getType());
                            if (ret != null) {
                                LambdaQueryWrapper<BusiTaskIm> qwUser = new LambdaQueryWrapper<>();
                                qwUser.eq(BusiTaskIm::getStackNo, busiImBox.getBoxNo());
                                List<BusiTaskIm> list1 = busiTaskImService.list(qwUser);
                                boolean isdel = true;
                                for (BusiTaskIm busiTaskIm : list1) {
                                    if (!busiTaskIm.getTaskStatus().equals(TASK_STATUS_WWC)) {
                                        isdel = false;
                                        if (!"batch".equals(batchSave)) {
                                            return Result.error("C093(53):入库箱标-存储操作,任务不等于未完成，无法删除");
                                        } else {
                                            busiImBox.setLoekz("E");
                                            busiImBox.setDrzt("E" + ":任务不等于未完成，无法删除");
                                            break;
                                        }
                                    }
                                }
                                if (isdel) {
                                    for (BusiTaskIm busiTaskIm : list1) {
                                        busiTaskIm.setTaskStatus(TASK_STATUS_YQX);
                                        busiTaskImService.updateById(busiTaskIm);
                                    }
                                    ret.setAttr2(TASK_STATUS_YQX);
                                    busiImBoxService.updateById(ret);
                                }
                            } else {
                                if (!"batch".equals(batchSave)) {
                                    return Result.error("C093(54):入库箱标-存储操作,此类型箱码不存在");
                                } else {
                                    busiImBox.setLoekz("E");
                                    busiImBox.setDrzt("E" + ":此类型箱码不存在");
                                }
                            }
                        } else {
                            if (!"batch".equals(batchSave)) {
                                return Result.error("C093(55):入库箱标-存储操作,类型包含ruku才能删除");
                            } else {
                                busiImBox.setLoekz("E");
                                busiImBox.setDrzt("E" + ":类型包含ruku才能删除");
                            }
                        }
                    } else {
                        if (!"batch".equals(batchSave)) {
                            return Result.error("C093(56):入库箱标-存储操作,删除时，箱码不能为空");
                        } else {
                            busiImBox.setLoekz("E");
                            busiImBox.setDrzt("E" + ":删除时，箱码不能为空");
                        }
                    }
                }
                String type = "";
                type = busiImBox.getType();
                if ("1".equals(checkBoxRepeat) && !defaultDesc.contains(type)) {
                    if (!type.contains("touliao") && StringUtil.isEmpty(busiImBox.getLoekz())) {
                        if (repeatMap.get(busiImBox.getBoxNo()) != null) {
                            if (!"batch".equals(batchSave)) {
                                return Result.error("C093(57):入库箱标-存储操作,[boxNo:%s]此箱码重复",busiImBox.getBoxNo());
                            } else {
                                busiImBox.setLoekz("E");
                                busiImBox.setDrzt("E" + busiImBox.getBoxNo() + ":此箱码重复");
                            }
                        }

                        BusiImBox ret = wmsBusiboxUtil.queryByBoxNoLinkNoType(busiImBox.getBoxNo(), "", busiImBox.getType());
                        if (ret != null) {
                            if (!"batch".equals(batchSave)) {
                                return Result.error("C093(58):入库箱标-存储操作,[boxNo1:%s]此箱码已存在:[boxNo2:%s]" , busiImBox.getBoxNo(),busiImBox.getBoxNo());
                            } else {
                                busiImBox.setLoekz("E");
                                busiImBox.setDrzt("E" + busiImBox.getBoxNo() + ":此箱码已存在:" + busiImBox.getBoxNo());
                            }
                        }

                        BusiImBox ret2 = wmsBusiboxUtil.queryByBoxNoLinkNoType(busiImBox.getBoxNo() + "-1", "", busiImBox.getType());
                        if (ret2 != null) {
                            if (!"batch".equals(batchSave)) {
                                return Result.error("C093(59):入库箱标-存储操作,[boxNo1:%s] -1此箱码已存在:[boxNo2:%s] -1" ,busiImBox.getBoxNo() , busiImBox.getBoxNo());
                            } else {
                                busiImBox.setLoekz("E");
                                busiImBox.setDrzt("E" + busiImBox.getBoxNo() + "-1" + ":此箱码已存在:" + busiImBox.getBoxNo() + "-1");
                            }
                        }
                    }
                }
                if (defaultDesc.contains(type)){
                    // 获取当前库存信息作为退料的默认值
                    String boxNo = busiImBox.getBoxNo();
                    List<BusiStockWv> stockWvs = stockWvService.getByStackNo(boxNo, STOCK_STATUS_LP);
                    if (stockWvs != null && !stockWvs.isEmpty()){
                        BusiStockWv stockWv = stockWvs.get(0);
                        if (!busiImBox.getMaterialCode().equals(stockWv.getMaterialCode())){
                            return Result.error("C093(98):入库箱标-存储操作,[boxNo1:%s]此箱码已存在:[boxNo2:%s] 物料编码不一致:[materialCode:%s]", busiImBox.getBoxNo() , busiImBox.getBoxNo(),stockWv.getMaterialCode());
                        }
                        busiImBox.setCharg(stockWv.getImBatchNo());
                        busiImBox.setProcharg(stockWv.getProduceBatchNo());
                        busiImBox.setRkrq(stockWv.getImDate());
                        busiImBox.setBinv(stockWv.getBinv());
                        busiImBox.setUnit(stockWv.getUnit()); // userType
                        busiImBox.setBinNo(stockWv.getStorageCode());
                        busiImBox.setSupplierCode(stockWv.getSupplierCode());
                        busiImBox.setSupplierName(stockWv.getSupplierName());
                        busiImBox.setTempField1(stockWv.getUniqueNo());
                    }else {
                        BusiImBox ret = wmsBusiboxUtil.queryByBoxNoLinkNoType(busiImBox.getBoxNo(), "", "ruku");
                        if (ret != null) {
                            if (!busiImBox.getMaterialCode().equals(ret.getMaterialCode())){
                                return Result.error("C093(60):入库箱标-存储操作,[boxNo1:%s]此箱码已存在:[boxNo2:%s] 物料编码不一致:[materialCode:%s]", busiImBox.getBoxNo() , busiImBox.getBoxNo(),ret.getMaterialCode());
                            }
                            busiImBox.setCharg(ret.getCharg());
                            busiImBox.setProcharg(ret.getProcharg());
                            busiImBox.setRkrq(DateUtils.date2Str(new Date(), DateUtils.date_sdf.get()));
                            busiImBox.setBinv(ret.getBinv());
                            busiImBox.setUnit(ret.getUnit()); // userType
                            busiImBox.setBinNo(ret.getBinNo());
                            busiImBox.setSupplierCode(ret.getSupplierCode());
                        }
                    }
                }
                if (type.contains("touliao") || type.contains("jianyan")) {

                    LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    confWhPickLambdaQueryWrapper.eq(ConfWhPick::getFactory, busiImBox.getFactory());
                    confWhPickLambdaQueryWrapper.eq(ConfWhPick::getAddrNo, busiImBox.getLgort());
                    ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
                    String warehouseCode = "test";
                    if (one != null) {
                        warehouseCode = one.getWarehouseCode();
                    }
                    LambdaQueryWrapper<BusiStockWv> qwStore = new LambdaQueryWrapper<>();
                    qwStore.eq(BusiStockWv::getMaterialCode, busiImBox.getMaterialCode());
                    qwStore.eq(BusiStockWv::getWarehouseCode, warehouseCode);
                    qwStore.eq(BusiStockWv::getStackNo, busiImBox.getBoxNo());
                    qwStore.eq(BusiStockWv::getStorageType, "lp");
                    qwStore.gt(BusiStockWv::getStockNum, 0);
                    List<BusiStockWv> liststock = stockWvService.list(qwStore);
                    if (CollectionUtils.isEmpty(liststock)) {
                        if (!"batch".equals(batchSave)) {
                            return Result.error("C093(61):入库箱标-存储操作,[boxNo1:%s] 箱码 [materialCode:%s]:物料查询不到库存",busiImBox.getBoxNo(),busiImBox.getMaterialCode());
                        } else {
                            busiImBox.setLoekz("E");
                            busiImBox.setDrzt("E" + busiImBox.getBoxNo() + ":箱码" + busiImBox.getMaterialCode() + ":物料查询不到库存");
                        }
                    }

                }
                repeatMap.put(busiImBox.getBoxNo(), "1");
                BaseGoods goods = wmsGoodsUtil.getGoods(busiImBox.getMaterialCode());
                if (goods == null) {
                    if (!"batch".equals(batchSave)) {
                        return Result.error("C093(62):入库箱标-存储操作,[materialCode:%s]此行物料在WMS中不存在",busiImBox.getMaterialCode());
                    } else {
                        busiImBox.setLoekz("E");
                        busiImBox.setDrzt("E" + busiImBox.getMaterialCode() + ":此行物料在WMS中不存在");
                    }
                } else {
                    if (!busiImBox.getUnit().equals(goods.getBasicUnit())) {
                        if (!"batch".equals(batchSave)) {
                            return Result.error("C093(63):入库箱标-存储操作,此行物料[materialCode:%s]单位为[unit1:%s]物料主数据单位为[unit2:%s]" ,busiImBox.getMaterialCode(),busiImBox.getUnit(),goods.getBasicUnit());
                        } else {
                            busiImBox.setLoekz("E");
                            busiImBox.setDrzt("E" + ":此行物料(" + busiImBox.getMaterialCode() + ")单位为" + busiImBox.getUnit() + "物料主数据单位为：" + goods.getBasicUnit());
                        }
                    }
                }
                if ((busiImBox.getType().contains("ruku")) && StringUtil.isEmpty(busiImBox.getLoekz())) {
                    try {
                        BigDecimal stackNum = busiStockService.getSumStockNumByStackNo(null, null, busiImBox.getBoxNo());
                        if (stackNum.compareTo(BigDecimal.ZERO) > 0) {
                            if (!"batch".equals(batchSave)) {
                                return Result.error("C093(64):入库箱标-存储操作,[boxNo:%s]箱码数量存在库存",busiImBox.getBoxNo());
                            } else {
                                busiImBox.setLoekz("E");
                                busiImBox.setDrzt("E" + busiImBox.getBoxNo() + ":箱码数量存在库存");
                            }

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }
                if ("ruku".equals(busiImBox.getType())) {
                } else if ("touliao".equals(busiImBox.getType())) {
                    if (StringUtil.isNotEmpty(busiImBox.getRsnum())) {
                        busiImBox.setLineLinkItemNo(busiImBox.getRsnum() + busiImBox.getRspos());
                    }
                } else if ("tuiliao".equals(busiImBox.getType())) {
                    if (StringUtil.isNotEmpty(busiImBox.getRsnum())) {
                        busiImBox.setLineLinkItemNo(busiImBox.getRsnum() + busiImBox.getRspos());
                    }
                }
                if (StringUtil.isEmpty(busiImBox.getLinkNo())) {
                    busiImBox.setLinkNo(busiImBox.getProcode());
                }
            }
        } catch (Exception e) {
        }
        busiImBoxService.saveBatch(list);
        String type = "ruku";
        try {
            type = list.get(0).getType();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (type.contains("ruku")) {//入库
            long start = System.currentTimeMillis();
            log.info("sBoxNoApi入库类型开始时间:{}", start);
            wmsBusiboxUtil.generateStockByBox(list, BUSI_STATUS_ONE, type, "");
            long end = System.currentTimeMillis();
            log.info("sBoxNoApi入库类型耗时:{} 开始时间:{}", end - start, start);
        } else if (type.contains("touliao") || type.contains("jianyan")) {//投料减少库存
            long start = System.currentTimeMillis();
            log.info("sBoxNoApi投料类型开始时间:{}", start);
            wmsBusiboxUtil.generateStockfkByBox(list, BUSI_STATUS_ONE);
            long end = System.currentTimeMillis();
            log.info("sBoxNoApi投料类型耗时:{} 开始时间:{}", end - start, start);
        } else if (type.contains("tuiliao")) {   //工位退料增加库存
            long start = System.currentTimeMillis();
            log.info("sBoxNoApi退料类型开始时间:{}", start);
            wmsBusiboxUtil.generateStockByBox(list, BUSI_STATUS_ZERO, type, "");
            long end = System.currentTimeMillis();
            log.info("sBoxNoApi退料类型耗时:{} 开始时间:{}", end - start, start);
        }
        if (!"batch".equals(batchSave)) {
            return Result.OK("操作成功");
        } else {
            return Result.OK(list);
        }

    }

    /**
     * 存储操作
     *
     * @param busiImBox
     * @return
     */
    @AutoLog(value = "箱标-查询")
    @ApiOperation(value = "入库箱标-查询", notes = "入库箱标-查询")
    @PostMapping(value = "/queryBusiImBox")
    public Result<?> queryBusiImBox(@RequestBody BusiImBox busiImBox) {
        String boxNo = busiImBox.getBoxNo();
        BusiImBox ret = busiImBoxService.queryByBoxNo(boxNo);
        if (ret != null) {
            return Result.OK(ret);
        } else {
//			busiImBoxService.save(busiImBox);
            return Result.OK(new BusiImBox());
        }
    }

    /**
     * 存储操作
     *
     * @param busiImBox
     * @return
     */
//    @AutoLog(value = "箱标-查询")
    @ApiOperation(value = "入库箱标-查询", notes = "入库箱标-查询")
    @PostMapping(value = "/queryListBusiImBox")
    public Result<?> queryListBusiImBox(@RequestBody BusiImBox busiImBox) {
        String boxNo = busiImBox.getBoxNo();
        List<BusiImBox> busiImBoxes = busiImBoxService.queryListByBoxNo(boxNo);
        if (!CollectionUtils.isEmpty(busiImBoxes)) {
            return Result.OK(busiImBoxes);
        } else {
            return Result.error("C093(99):[boxNo:%s]此箱码查询不到库存",boxNo);
        }
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
//    @AutoLog(value = "入库详细表-通过主表ID查询")
    @ApiOperation(value = "入库详细表-通过主表ID查询", notes = "入库详细表-通过主表ID查询")
    @GetMapping(value = "/queryBusiImInfoByMainId1")
    public Result<?> queryBusiImInfoByMainId1(@RequestParam(name = "id") String id,
                                              @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                              @RequestParam(name = "pageSize", defaultValue = "5") Integer pageSize) {
        LambdaQueryWrapper<BusiImInfo> qwImInfo = new LambdaQueryWrapper<>();
        qwImInfo.eq(BusiImInfo::getImNo, id);
        Page<BusiImInfo> page = new Page<>(pageNo, pageSize);
        page = busiImInfoService.page(page, qwImInfo);
        return Result.OK(page);
    }

    /**
     * 通过id查询
     *
     * @param imNo
     * @return
     */
//    @AutoLog(value = "入库详细表-通过主表ID查询")
    @ApiOperation(value = "入库详细表-通过主表ID查询", notes = "入库详细表-通过主表ID查询")
    @GetMapping(value = "/queryBusiImInfoByMainId2")
    public Result<?> queryBusiImInfoByMainId2(@RequestParam(name = "imNo") String imNo) {
        BusiImPrintInfo printInfo = new BusiImPrintInfo();
        BusiIm main = busiImService.getByImNo(imNo);
        if (main == null) {
            return Result.OK(printInfo);
        }
        BeanUtils.copyProperties(main, printInfo);
        List<BusiImInfo> infos = busiImInfoService.selectByMainId(imNo);
        for (BusiImInfo info : infos) {
            BaseGoods baseGoods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, info.getMaterialCode()).one();
            if (baseGoods != null) {
                info.setSpecs(baseGoods.getGroes());
                info.setMaterialName(baseGoods.getMaterialName());
                info.setImMaterialType(baseGoods.getMaterialType());
            }
            List<BusiImBox> boxs = busiImBoxService.lambdaQuery()
                    .eq(BusiImBox::getLinkNo, info.getImNo())
                    .eq(BusiImBox::getLineLinkItemNo, info.getLineItemNo()).list();
            StringBuffer boxNos = new StringBuffer();
            for (BusiImBox box : boxs) {
                if (boxNos.indexOf(box.getBoxNo()) == -1) {
                    boxNos.append(box.getBoxNo() + " ");
                }
            }
            if (boxNos.length() > 0) {
                boxNos.setLength(boxNos.length() - 1);
            }
            info.setBoxNo(boxNos.toString());
        }
        printInfo.setInfos(infos);
        return Result.OK(printInfo);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
//    @AutoLog(value = "入库详细表-通过主表ID查询")
    @ApiOperation(value = "入库详细表-通过主表ID查询", notes = "入库详细表-通过主表ID查询")
    @GetMapping(value = "/queryBusiImBoxByMainId2")
    public Result<?> queryBusiImBoxByMainId2(@RequestParam(name = "id") String id,
                                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                             @RequestParam(name = "pageSize", defaultValue = "5") Integer pageSize) {
        LambdaQueryWrapper<BusiImBox> qwImInfo = new LambdaQueryWrapper<>();
        qwImInfo.eq(BusiImBox::getImInfoId, id);
        Page<BusiImBox> page = new Page<>(pageNo, pageSize);
        page = busiImBoxService.page(page, qwImInfo);
        return Result.OK(page);
    }

    /**
     * 查询入库表join详细表
     *
     * @return
     */
//    @AutoLog(value = "入库详细表-查询入库表join详细表")
    @ApiOperation(value = "入库详细表-查询入库表join详细表", notes = "入库详细表-查询入库表join详细表")
    @GetMapping(value = "/getImInfoJoinImList")
    public Result<?> getImInfoJoinImList(BusiImInfo imInfo,
                                         @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                         @RequestParam(name = "pageSize", defaultValue = "5") Integer pageSize) {
        Page<BusiImInfo> page = new Page<>(pageNo, pageSize);
        page = busiImInfoService.getImInfoJoinImList(page, imInfo);
        return Result.OK(page);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
//    @AutoLog(value = "入库箱标-通过主表ID查询")
    @ApiOperation(value = "入库箱标-通过主表ID查询", notes = "入库箱标-通过主表ID查询")
    @GetMapping(value = "/queryBusiImBoxByMainId1")
    public Result<?> queryBusiImBoxByMainId1(@RequestParam(name = "id") String id) {
        QueryWrapper<BusiImBox> qwBox = new QueryWrapper<>();
        qwBox.select("distinct stack_no,stack_num,link_no,link_type,line_link_item_no,suply_code,suply_name,material_code,material_name,unit");
        qwBox.eq("im_info_id", id);
        List<BusiImBox> busiImBoxList = busiImBoxService.list(qwBox);
        IPage<BusiImBox> page = new Page<>();
        page.setRecords(busiImBoxList);
        page.setTotal(busiImBoxList.size());
        return Result.OK(page);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
//    @AutoLog(value = "入库详细表-通过主表ID查询")
    @ApiOperation(value = "入库详细表-通过主表ID查询", notes = "入库详细表-通过主表ID查询")
    @GetMapping(value = "/queryBusiImInfoByMainId")
    public Result<?> queryBusiImInfoListByMainId(@RequestParam(name = "id") String id) {
        List<BusiImInfo> busiImInfoList = busiImInfoService.selectByMainId(id);
        IPage<BusiImInfo> page = new Page<>();
        page.setRecords(busiImInfoList);
        page.setTotal(busiImInfoList.size());
        return Result.OK(page);
    }


    /**
     * 导出excel
     *
     * @param request
     * @param busiIm
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiIm busiIm) {
        // Step.1 组装查询条件查询数据
        QueryWrapper<BusiIm> queryWrapper = QueryGenerator.initQueryWrapper(busiIm, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        //Step.2 获取导出数据
        List<BusiIm> queryList = busiImService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<BusiIm> busiImList = new ArrayList<BusiIm>();
        if (oConvertUtils.isEmpty(selections)) {
            busiImList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            busiImList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        }

        // Step.3 组装pageList
        List<BusiImPage> pageList = new ArrayList<BusiImPage>();
        for (BusiIm main : busiImList) {
            BusiImPage vo = new BusiImPage();
            BeanUtils.copyProperties(main, vo);
            List<BusiImInfo> busiImInfoList = busiImInfoService.selectByMainId(main.getImNo());
            vo.setBusiImInfoList(busiImInfoList);
            pageList.add(vo);
        }

        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "入库主表列表");
        mv.addObject(NormalExcelConstants.CLASS, BusiImPage.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("入库主表数据", "导出人:" + sysUser.getRealname(), "入库主表"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }

    /**
     * 导出模板
     *
     * @param request
     * @param busiIm
     */
    @RequestMapping(value = "/exportXls1")
    public ModelAndView exportXls1(HttpServletRequest request, BusiIm busiIm) {
        // Step.1 组装查询条件查询数据
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        // Step.3 组装pageList
        List<BusiImImport> pageList = new ArrayList<BusiImImport>();

        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "入库主表列表");
        mv.addObject(NormalExcelConstants.CLASS, BusiImImport.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams());
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }


    /**
     * 导出未清采购订单
     *
     * @param request
     */
    @RequestMapping(value = "/exportXls2")
    public ModelAndView exportXls2(HttpServletRequest request, BusiPowq busiPowq) {
        // Step.1 组装查询条件查询数据
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        //Step.2 获取导出数据
        QueryWrapper<BusiPowq> queryWrapper = QueryGenerator.initQueryWrapper(busiPowq, request.getParameterMap());
        queryWrapper.gt("wq_num", 0);
        List<BusiPowq> pageList = busiPoWqService.list(queryWrapper);

        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<BusiImImport> busiImList = new ArrayList<BusiImImport>();
        if (oConvertUtils.isEmpty(selections)) {

        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            pageList = pageList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        }

        // Step.3 组装pageList
        List<BusiImImport> list = new ArrayList<>();
        for (BusiPowq main : pageList) {
            BusiImImport vo = new BusiImImport();
            BeanUtils.copyProperties(main, vo);
            vo.setPlanTime(DateUtils.date2Str(main.getPlanTime(), DateUtils.hhmmss.get()));
            vo.setPlanDate(DateUtils.date2Str(main.getPlanTime(), DateUtils.yyyyMMdd.get()));
            list.add(vo);
        }

        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "未清采购订单");
        mv.addObject(NormalExcelConstants.CLASS, BusiImImport.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("未清采购订单", "导出人:" + sysUser.getRealname(), "入库主表"));
        mv.addObject(NormalExcelConstants.DATA_LIST, list);
        return mv;
    }


    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/importExcelUrlall", method = RequestMethod.POST)
    public Result<?> importExcelUrlall(HttpServletRequest request, HttpServletResponse response) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            MultipartFile file = entity.getValue();// 获取上传文件对象
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            try {
                Integer index = 0;
                Map<String, String> repeatMap = new HashMap<>();
                List<BusiImPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiImPage.class, params);
                for (BusiImPage work : list) {
                    index++;
                    if (StringUtil.isEmpty(work.getImNo())) {
                        return Result.error("C093(66):通过excel导入数据,[index:%s]此行计划编号为空",index);
                    }
                    if (StringUtil.isEmpty(work.getTypeoforder())) {
                        return Result.error("C093(67):通过excel导入数据,[index:%s]此行订单类型为空",index);
                    }
                    List<BusiIm> works = busiImService.lambdaQuery().eq(BusiIm::getImNo, work.getImNo()).list();
                    if (works != null && works.size() > 0) {
                        return Result.error("C093(68):通过excel导入数据,[index:%s]此行编号已存在",index);
                    }
                    List<BusiImInfo> busiImInfoList = work.getBusiImInfoList();
                    Long l = 1L;
                    for (BusiImInfo busiImInfo : busiImInfoList) {
                        BaseGoods materialCode = baseGoodsService.getByGoodsNo(busiImInfo.getMaterialCode());
                        if (materialCode == null) {
                            return Result.error("C093(69):通过excel导入数据,物料信息不存在[materialCode:%s]" , busiImInfo.getMaterialCode());
                        }
                        if (StringUtil.isEmpty(busiImInfo.getUnit())) {
                            return Result.error("C093(70):通过excel导入数据,[index:%s]此行单位为空",l++);
                        }
                    }
                    work.setOrderType(work.getTypeoforder());
                }
                for (BusiImPage work : list) {
                    BusiIm busiWork = new BusiIm();
                    com.base.common.system.util.BeanUtils.copyBeanNotNull2Bean(work, busiWork);
                    busiImService.saveMain1(busiWork, work.getBusiImInfoList(), "N");
                }
                return Result.OK("文件导入成功！数据行数:" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C093(71):通过excel导入数据,文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C093(72):通过excel导入数据,文件导入失败！");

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
                List<BusiImImport> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiImImport.class, params);
                List<ApiEntity> list01 = new ArrayList<>();
                List<BusiImImport> list02 = new ArrayList<>();
                for (BusiImImport busiImImport : list) {
                    BaseGoods materialCode = baseGoodsService.getByGoodsNo(busiImImport.getMaterialCode());
                    if (materialCode == null) {
                        return Result.error("C093(73):物料信息不存在[materialCode:%s]" , busiImImport.getMaterialCode());
                    }
                    ApiEntity apiEntity = new ApiEntity();
                    if (StringUtils.isBlank(busiImImport.getId())) {
                        if (StringUtils.isBlank(busiImImport.getImMaterialType()) || StringUtils.isBlank(busiImImport.getBatchNo()) || StringUtils.isBlank(busiImImport.getShPlace())) {
                            return Result.error("C093(74):[ImMaterialType:%s,BatchNo:%s,ShPlace:%s]必填字段不能为空",busiImImport.getImMaterialType(),busiImImport.getBatchNo(),busiImImport.getShPlace());
                        }
                        list02.add(busiImImport);
                    } else {
                        if (StringUtils.isBlank(busiImImport.getImMaterialType()) || StringUtils.isBlank(busiImImport.getBatchNo()) || StringUtils.isBlank(busiImImport.getShPlace())) {
                            return Result.error("C093(75):[ImMaterialType:%s,BatchNo:%s,ShPlace:%s]必填字段不能为空",busiImImport.getImMaterialType(),busiImImport.getBatchNo(),busiImImport.getShPlace());
                        }
                        apiEntity.setId(busiImImport.getId());
                        apiEntity.setQuery01(busiImImport.getPoNum().intValue() + "");
                        apiEntity.setQuery02(busiImImport.getBatchNo());
                        apiEntity.setQuery03(busiImImport.getImMaterialType());
                        list01.add(apiEntity);
                    }
                }
                busiImService.generateImByPoDr(list02);
                busiImService.generateImByPo(list01);
                return Result.OK("文件导入成功！数据行数:" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C093(76):文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C093(77):文件导入失败！");
    }

    /**
     * 导出excel
     *
     * @param request
     */
    @RequestMapping(value = "/exportXlsbox")
    public ModelAndView exportXlsbox(HttpServletRequest request, BusiImBox busiImBox) {
        // Step.1 组装查询条件查询数据
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        QueryWrapper<BusiImBox> queryWrapper = QueryGenerator.initQueryWrapper(busiImBox, request.getParameterMap());
        //Step.2 获取导出数据
        List<BusiImBox> queryList = busiImBoxService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<BusiImBox> busiImList = new ArrayList<BusiImBox>();
        if (oConvertUtils.isEmpty(selections)) {
            busiImList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            busiImList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        }
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        ExportParams exportParams = new ExportParams("箱码列表", "导出人:" + sysUser.getRealname(), "箱码列表");
        exportParams.setType(ExcelType.XSSF);
        mv.addObject(NormalExcelConstants.FILE_NAME, "箱码列表");
        mv.addObject(NormalExcelConstants.CLASS, BusiImBox.class);
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, busiImList);
        return mv;


    }

    @RequestMapping(value = "/importExcelbox", method = RequestMethod.POST)
    public Result<?> importExcelbox(HttpServletRequest request, HttpServletResponse response) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            MultipartFile file = entity.getValue();// 获取上传文件对象
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            List<BusiImBox> list = null;
            try {
                list = ExcelImportUtil.importExcel(file.getInputStream(), BusiImBox.class, params);
                return wmsBusiboxUtil.importBox(list, "", "");
            } catch (Exception e) {
                return Result.error(e.getMessage());
            }

        }
        return Result.error("C093(78):文件导入失败！");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
//    @AutoLog(value = "箱标-批量删除")
    @ApiOperation(value = "箱标-批量删除", notes = "箱标-批量删除")
    @DeleteMapping(value = "/deleteBatchBox")
    public Result<?> deleteBatchBox(@RequestParam(name = "ids") String ids, HttpServletRequest req) {
        QueryWrapper<BusiImBox> busiImBoxQueryWrapper = new QueryWrapper<>();
        busiImBoxQueryWrapper.lambda().in(BusiImBox::getId, Arrays.asList(ids.split(",")));
        List<BusiImBox> boxs = busiImBoxService.list(busiImBoxQueryWrapper);
        for (BusiImBox box : boxs) {
            if (box.getType() != null && box.getType().equals("ruku")) {
                QueryWrapper<BusiTaskImHis> busiTaskImHisQueryWrapper = new QueryWrapper<>();
                busiTaskImHisQueryWrapper.lambda().eq(BusiTaskImHis::getStackNo, box.getBoxNo());
                List<BusiTaskImHis> busiTaskImHisList = busiTaskImHisService.list(busiTaskImHisQueryWrapper);
                boolean allowDelete = true;
                for (BusiTaskImHis busiTaskImHis : busiTaskImHisList) {
                    if (busiTaskImHis.getTaskType().equals("shangjia")) {
                        allowDelete = false;
                        break;
                    }
                }
                if (allowDelete) {
                    this.busiImBoxService.removeById(box.getId());
                } else {
                    return Result.error("C093(79):[box:%s]该箱码已经上架不允许删除!",box);
                }
            } else {
                return Result.error("C093(80):非ruku类型箱码不允许删除！");
            }
        }
        return Result.OK("箱标批量删除成功！");
    }

    /**
     * 编辑
     *
     * @param busiImBox
     * @return
     */
//    @AutoLog(value = "入库主表-编辑")
    @ApiOperation(value = "入库主表-编辑", notes = "入库主表-编辑")
    @PutMapping(value = "/editbox")
    public Result<?> edit(@RequestBody BusiImBox busiImBox) {
        BusiImBox busiImBox1 = busiImBoxService.getById(busiImBox.getId());
        if (busiImBox1 == null) {
            return Result.error("C093(81):入库主表-编辑,[id:%s]未找到对应数据",busiImBox.getId());
        }
        busiImBoxService.updateById(busiImBox);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
//    @AutoLog(value = "BOX-通过id查询")
    @ApiOperation(value = "BOX-通过id查询", notes = "BOX-通过id查询")
    @GetMapping(value = "/queryByIdbox")
    public Result<?> queryByIdbox(@RequestParam(name = "id") String id) {
        LambdaQueryWrapper<BusiImBox> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiImBox::getId, id).or().eq(BusiImBox::getId, id);
        BusiImBox busiImBox = busiImBoxService.getOne(queryWrapper, false);
        if (busiImBox == null) {
            return Result.error("C093(82):BOX-通过id查询,[id:%s]未找到对应数据",id);
        }
        return Result.OK(busiImBox);

    }

    /**
     * 通过id查询
     *
     * @param busiImBox
     * @return
     */
//    @AutoLog(value = "箱标-通过主表ID查询")
    @ApiOperation(value = "箱标-通过主表ID查询", notes = "箱标-通过主表ID查询")
    @GetMapping(value = "/queryBusiImBoxList")
    public Result<?> queryBusiImBoxList(BusiImBox busiImBox,
                                        @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                        @RequestParam(name = "pageSize", defaultValue = "5") Integer pageSize,
                                        HttpServletRequest req) {
        QueryWrapper<BusiImBox> queryWrapper = QueryGenerator.initQueryWrapper(busiImBox, req.getParameterMap());
        Page<BusiImBox> page = new Page<>(pageNo, pageSize);
        page = busiImBoxService.page(page, queryWrapper);
        List<BusiImBox> list = page.getRecords();
        List<BusiImBox> listnew = new ArrayList<>();
        for (BusiImBox imBox : list) {
            List<BusiStockWv> lp = busiStockWvService.getByStackNo(imBox.getBoxNo(), "lp");
            if (!CollectionUtils.isEmpty(lp)) {
                imBox.setPdNum(lp.get(0).getUseableNum());
            }
            BaseGoods goods = wmsGoodsUtil.getGoods(imBox.getMaterialCode());
            if (goods != null) {
                imBox.setScft(goods.getGroes());
            }
            if (StringUtil.isEmpty(busiImBox.getAttr5())) {
                List<LwCusWlData> cusWls = new ArrayList<>();
                //箱码历史表 Oracle : 无效的列类型: 1111
                if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
                    if (StringUtil.isNotEmpty(busiImBox.getMaterialCode())) {
                        cusWls = cusWlDataService.lambdaQuery().eq(LwCusWlData::getMatnr, busiImBox.getMaterialCode()).list();
                    }
                } else {
                    cusWls = cusWlDataService.lambdaQuery().eq(LwCusWlData::getMatnr, busiImBox.getMaterialCode()).list();
                }
                if (!CollectionUtils.isEmpty(cusWls)) {
                    busiImBox.setAttr5(cusWls.get(0).getKdmat());
                }
            }
            listnew.add(imBox);
        }
        page.setRecords(listnew);
        return Result.OK(page);
    }

    //    @AutoLog(value = "箱码打印")
    @ApiOperation(value = "箱码打印", notes = "箱码打印")
    @GetMapping(value = "/labelPrints3")
    public Result<?> labelPrints3(@RequestParam(name = "id") String id,
                                  @RequestParam(name = "type") String type,
                                  @RequestParam(name = "pageType") String pageType,
                                  HttpServletResponse response) throws InterruptedException, IllegalAccessException {

        if ("KCBQ".equals(pageType)) {
            LambdaQueryWrapper<BusiImBox> busiTaskImHisLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiTaskImHisLambdaQueryWrapper.orderByDesc(BusiImBox::getCreateTime);
            busiTaskImHisLambdaQueryWrapper.in(BusiImBox::getBoxNo, (Object) id.split(","));
            List<BusiImBox> busiTaskImHis = busiImBoxService.list(busiTaskImHisLambdaQueryWrapper);
            Map<String, String> map = new HashMap<>();
            for (BusiImBox busiTaskImHi : busiTaskImHis) {
                String s = map.get(busiTaskImHi.getBoxNo());
                if (StringUtil.isEmpty(s)) {
                    map.put(busiTaskImHi.getBoxNo(), busiTaskImHi.getId());
                }
            }
            if (!map.isEmpty()) {
                // 使用StringJoiner拼接值
                StringJoiner joiner = new StringJoiner(",");
                for (String value : map.values()) {
                    joiner.add(value);
                }
                id = joiner.toString();
            }
        }
        List<BusiImBox> busiImBoxes = busiImBoxService.listByIds(Arrays.asList(id.split(",")));
//        Map<String, String> custWlMap = new HashMap<>();
        for (BusiImBox busiImBox : busiImBoxes) {
            List<BusiStockWv> lp = busiStockWvService.getByStackNo(busiImBox.getBoxNo(), "lp,zy");
            if (!CollectionUtils.isEmpty(lp)) {
                BigDecimal menge = lp.stream().map(item -> item.getStockNum()).reduce(BigDecimal.ZERO, BigDecimal::add);
                busiImBox.setBoxNum(menge);
                if (StringUtil.isNotEmpty(busiImBox.getSupplierCode())) {
                    LambdaQueryWrapper<BaseSupply> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(BaseSupply::getSupplyNo, busiImBox.getSupplierCode());
                    BaseSupply one = supplyService.getOne(queryWrapper, false);
                    if (one != null) {
                        busiImBox.setSupplierName(one.getSupplyZhName());
                        busiImBox.setSupplierCode(one.getSupplyNo());
                    }
                }
                if (StringUtil.isEmpty(busiImBox.getCharg())) {
                    busiImBox.setCharg(lp.get(0).getImBatchNo());
                }
                if (StringUtil.isEmpty(busiImBox.getProcharg())) {
                    busiImBox.setProcharg(lp.get(0).getProduceBatchNo());
                }
            }
            BaseGoods goods = wmsGoodsUtil.getGoods(busiImBox.getMaterialCode());
            if (goods != null) {
                busiImBox.setScft(goods.getGroes());
            }
            if (StringUtil.isEmpty(busiImBox.getAttr5())) {
                List<LwCusWlData> cusWls = cusWlDataService.lambdaQuery().eq(LwCusWlData::getMatnr, busiImBox.getMaterialCode()).list();
                if (!CollectionUtils.isEmpty(cusWls)) {
                    busiImBox.setAttr5(cusWls.get(0).getKdmat());
                }
            }
        }
        List<Map<String, Object>> list = new ArrayList<>();
        for (BusiImBox busiImBox : busiImBoxes) {
            Map<String, Object> map = toMap(busiImBox);
            list.add(map);
        }
        return Result.OK(list);
    }

    public static Map<String, Object> toMap(Object obj) throws IllegalAccessException {
        Map<String, Object> map = new HashMap<>();
        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            map.put(field.getName(), field.get(obj));
        }
        return map;
    }

    @ApiOperation(value = "修改调度信息", notes = "修改调度信息")
    @PostMapping(value = "/updateInByOrderNum")
    public Result<?> updateInByOrderNum(@RequestBody BusiIm busiIm) {
        if (StringUtil.isNotEmpty(busiIm.getImNo()) && StringUtil.isNotEmpty(busiIm.getOmsOrderid())) {
            Integer count1 = busiImService.lambdaQuery().eq(BusiIm::getImNo, busiIm.getImNo()).count();
            Integer count2 = inboundsorttaskImService.lambdaQuery().eq(InboundsorttaskIm::getOrdernum, busiIm.getOmsOrderid()).count();
            if (count1 == 0 || count2 > 0){
                return Result.error("C093(83):修改调度信息失败,请核对源单号或目标单号是否存在系统内或已调度！");
            }
            LambdaUpdateWrapper<InboundsorttaskIm> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(InboundsorttaskIm::getOrdernum, busiIm.getImNo());
            updateWrapper.set(InboundsorttaskIm::getOrdernum, busiIm.getOmsOrderid());
            boolean update = inboundsorttaskImService.update(updateWrapper);
            if (update) {
                return Result.OK("修改调度信息成功");
            } else {
                return Result.error("C093(84):[imNo:%s,orderNum:%s]修改调度信息失败",busiIm.getImNo(),busiIm.getOmsOrderid());
            }
        } else {
            return Result.error("C093(85):[imNo,orderNum]修改记录不能为空");
        }
    }


    @Autowired
    private CfcaFeign cfcaFeign;

    @ApiOperation(value = "入库-申请生成仓单状态", notes = "入库-申请生成仓单状态")
    @PostMapping(value = "/updateBusiImById")
    public Result<?> updateBusiImById(@RequestBody BusiIm busiIm) {
        if (StringUtil.isNotEmpty(busiIm.getId())) {
            LambdaUpdateWrapper<BusiIm> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(BusiIm::getId, busiIm.getId());
            //attr5仓单状态：1申请中，2待审核，3通过
            updateWrapper.set(BusiIm::getWhStatus, 2);
            boolean update = busiImService.update(updateWrapper);
            if (update) {
                return Result.OK("申请成功");
            } else {
                return Result.error("C093(86):入库-申请生成仓单状态,申请失败");
            }
        } else {
            return Result.error("C093(87):入库-申请生成仓单状态,修改记录ID不能为空");
        }
    }

    @ApiOperation(value = "入库-审批生成仓单状态", notes = "入库-审批生成仓单状态")
    @PostMapping(value = "/updateBusiImByIdAttr5")
    public Result<?> updateBusiImByIdAttr5(@RequestBody BusiIm busiIm) {
        if (StringUtil.isNotEmpty(busiIm.getId())) {
            LambdaUpdateWrapper<BusiIm> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(BusiIm::getId, busiIm.getId());
            //attr5仓单状态：1申请中，2已审批
            updateWrapper.set(BusiIm::getWhStatus, 3);
            boolean update = busiImService.update(updateWrapper);
            if (update) {
                return Result.OK("审批成功");
            } else {
                return Result.error("C093(88):入库-审批生成仓单状态,审批失败");
            }
        } else {
            return Result.error("C093(89):入库-审批生成仓单状态,修改记录ID不能为空");
        }
    }

    @ApiOperation(value = "入库-生成仓单", notes = "入库-生成仓单")
    @PostMapping(value = "/generateContract")
    public Result<?> generateContract(@RequestBody BusiIm busiIm) throws DocumentException, IOException {
        if (StringUtil.isNotEmpty(busiIm.getImNo())) {
            LambdaQueryWrapper<BusiIm> busiImLambdaQueryWrapper = new LambdaQueryWrapper<>();
            BusiIm one = busiImService.getOne(busiImLambdaQueryWrapper.eq(BusiIm::getImNo, busiIm.getImNo()));
            if (Objects.nonNull(one)) {
                BusiImPage busiImPage = new BusiImPage();
                BeanUtils.copyProperties(one, busiImPage);
                LambdaQueryWrapper<BusiImInfo> busiImInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                List<BusiImInfo> infoList = busiImInfoService.list(busiImInfoLambdaQueryWrapper.eq(BusiImInfo::getImNo, one.getImNo()));
                if (CollectionUtil.isNotEmpty(infoList)) {
                    busiImPage.setBusiImInfoList(infoList);
                    BaseSupply baseSupply = new BaseSupply();
                    //仓库
                    if (StringUtil.isNotEmpty(one.getWarehouseCode())) {
                        ConfWh confWh = confWhService.lambdaQuery().eq(ConfWh::getWarehouseCode, one.getWarehouseCode()).one();
                        if (Objects.nonNull(confWh)) {
                            busiImPage.setWarehouseCode(confWh.getWhName());
                            LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
                            //仓储方
                            BaseSupply supply = baseSupplyService.lambdaQuery().eq(BaseSupply::getPhoneNum1, confWh.getPhoneNumber()).list().get(0);
                            BeanUtils.copyProperties(supply, baseSupply);
                            if (Objects.nonNull(supply)) {
                                busiImPage.setQrr(supply.getSupplyZhName());
                            } else {
                                busiImPage.setQrr("");
                            }
                        } else {
                            busiImPage.setWarehouseCode("-");
                        }
                    }


                    //pdf文件名
                    String fileName = busiIm.getImNo() + "-" + UUID.randomUUID() + ".pdf";
                    //pdf文件输出路径
                    String out = uploadpath + "\\" + fileName;
                    File file = new File(out);
                    file.getParentFile().mkdirs();
                    new BusiImController().dataToPdfTwo(out, busiImPage);

                    //TODO 出质人 获取安心签响应合同编码
                    Result<?> result = cfcaFeign.cfca3203(out, baseSupply.getAttr2(), baseSupply.getAttr3(), "CD");
                    System.out.println(JSON.toJSONString(result));
                    log.info("上传合同并签署-{}{}", result);
                    Result ret = JSONObject.parseObject(JSON.toJSONString(result)).toJavaObject(Result.class);
                    if (ret.getCode() == 200) {
                        Object result1 = ret.getResult();
                        net.sf.json.JSONObject jsonObject1 = net.sf.json.JSONObject.fromObject(result1);
                        net.sf.json.JSONObject contract = jsonObject1.getJSONObject("contract");
                        String contractNo = contract.getString("contractNo");
                        System.out.println(contractNo);

                        if (StringUtils.isNotEmpty(contractNo)) {
                            log.info("合同编号{}", contractNo);
                            Result<?> res1 = cfcaFeign.cfcaDownload(contractNo);
                            if (res1.getCode() == 200) {
                                String res3 = contractNo + ".pdf";
                                LambdaUpdateWrapper<BusiIm> updateWrapper = new LambdaUpdateWrapper<>();
                                updateWrapper.eq(BusiIm::getImNo, busiIm.getImNo()).set(BusiIm::getWhAttach, res3).set(BusiIm::getWhStatus, "4");
                                boolean u = busiImService.update(updateWrapper);
                                if (!u) {
                                    return Result.error("C093(90):入库-生成仓单,[imNo:%s]状态修改失败",busiIm.getImNo());
                                } else {
                                    return Result.OK("执行成功");
                                }
                            } else {
                                return Result.error("C093(91):入库-生成仓单,[contractNo:%s]合同下载失败",contractNo);
                            }
                        } else {
                            return Result.error("C093(92):入库-生成仓单,合同签署失败");
                        }
                    } else {
                        return Result.error("C093(93):入库-生成仓单,合同签署失败");
                    }
                } else {
                    return Result.error("C093(94):入库-生成仓单,单据详情无物料");
                }
            } else {
                return Result.error("C093(95):入库-生成仓单,单据不存在");
            }
        } else {
            return Result.error("C093(96):入库-生成仓单,订单ID为空");
        }

    }

    public void dataToPdfTwo(String dest, BusiImPage busiIm) throws IOException, DocumentException {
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
        cell = new PdfPCell(new Phrase("No：" + busiIm.getImNo(), font));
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
        cell = new PdfPCell(new Phrase(busiIm.getSupplierName(), font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);


        //start 物料信息
        for (int i = 0; i < busiIm.getBusiImInfoList().size(); i++) {
            BusiImInfo busiImInfo = busiIm.getBusiImInfoList().get(i);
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
        cell = new PdfPCell(new Phrase(busiIm.getQrr(), font));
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
        cell = new PdfPCell(new Phrase(busiIm.getWarehouseCode(), font));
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
        cell = new PdfPCell(new Phrase("无", font));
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

        cell = new PdfPCell(new Phrase(busiIm.getQrr(), font));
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
}
