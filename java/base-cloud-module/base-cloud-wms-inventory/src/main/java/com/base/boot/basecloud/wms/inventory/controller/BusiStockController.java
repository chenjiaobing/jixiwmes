package com.base.boot.basecloud.wms.inventory.controller;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.fill.FillWrapper;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.*;
import com.base.boot.basecloud.wms.inventory.entity.*;
import com.base.boot.basecloud.wms.inventory.webapi.entity.BusiStockWv;
import com.base.boot.basecloud.wms.inventory.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.*;
import com.google.zxing.WriterException;
import org.apache.commons.lang.StringUtils;
import org.apache.http.entity.ContentType;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import com.base.boot.basecloud.wms.inventory.service.IBusiStockService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import com.base.common.system.base.controller.BaseController;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

import static com.base.modules.wms.util.ZxingOrCodeUtils.testEncode;

/**
 * @Description: 库存表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "库存表")
@RestController
@RequestMapping("/busi/busiStock")
@Slf4j
public class BusiStockController extends BaseController<BusiStock, IBusiStockService> {
    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBaseGoodsService baseGoodsService;
    @Autowired
    private IBaseGoodsSupplyService baseGoodsSupplyService;

    @Autowired
    private IBaseContainerTypeService baseContainerTypeService;

    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private IBaseGoodsTransportStorService baseGoodsTransportStorService;

    @Value(value = "${base.path.upload}")
    private String uploadpath;

    @Autowired
    private ISysDictService sysDictService;

    /**
     * 分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表-分页列表查询")
    @ApiOperation(value = "库存表-分页列表查询", notes = "库存表-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "wms/busi/BusiStockList")
    public Result<?> queryPageList(BusiStock busiStock,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<BusiStock> queryWrapper = QueryGenerator.initQueryWrapper(busiStock, req.getParameterMap());
        Page<BusiStock> page = new Page<BusiStock>(pageNo, pageSize);
        IPage<BusiStock> pageList = busiStockService.page(page, queryWrapper);
        List<BusiStock> records = pageList.getRecords();
        pageList.setRecords(records);
        return Result.OK(pageList);
    }


    /**
     * 库存汇总分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表-分页列表查询")
    @ApiOperation(value = "库存表-分页列表查询", notes = "库存表-分页列表查询")
    @GetMapping(value = "/getBusiStockSummary")
    @PermissionData(pageComponent = "wms/busi/BusiStockList")
    public Result<?> getBusiStockSummary(BusiStock busiStock,
                                         @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                         @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                         @RequestParam(name = "materialName", required = false) String materialName,
                                         @RequestParam(name = "supplierCode", required = false) String supplierCode,
                                         @RequestParam(name = "supplierName", required = false) String supplierName,
                                         @RequestParam(name = "materialCode", required = false) String materialCode,
                                         @RequestParam(name = "barCode", required = false) String barCode,
                                         @RequestParam(name = "imBatchNo", required = false) String imBatchNo,
                                         @RequestParam(name = "produceBatchNo", required = false) String produceBatchNo,
                                         HttpServletRequest req) {
        HashMap<String, String> map = new HashMap<>();
        map.put("materialName", materialName);
        map.put("supplierCode", supplierCode);
        map.put("supplierName", supplierName);
        map.put("materialCode", materialCode);
        map.put("barCode", barCode);
        map.put("imBatchNo", imBatchNo);
        map.put("produceBatchNo", produceBatchNo);

        Page<BusiStock> page = new Page<BusiStock>(pageNo, pageSize);
        IPage<BusiStock> stockSummary = busiStockService.getStockSummary(page, map);
        List<BusiStock> records = stockSummary.getRecords();

        for (BusiStock record : records) {
            LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseGoods::getMaterialCode, record.getMaterialCode());
            BaseGoods baseGoods = baseGoodsService.getOne(qw);
            record.setBarCode(baseGoods.getBarCode());
            record.setOccupyNum(record.getStockNum().subtract(record.getUseableNum()));
        }
        stockSummary.setRecords(records);

        return Result.OK(stockSummary);
    }

    /**
     * 分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表视图-分页列表查询")
    @ApiOperation(value = "库存表视图-分页列表查询", notes = "库存表视图-分页列表查询")
    @GetMapping(value = "/getViewPage")
    public Result<?> getViewList(BusiStock busiStock,
                                 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                 HttpServletRequest req) {
        Page<BusiStock> page = new Page<BusiStock>(pageNo, pageSize);
        String storageCode = busiStock.getStorageCode();
        busiStock.setStorageCode(null);
        System.out.println("-----" + storageCode);
        BaseBin bin = binService.getByBinNoOrRfid(storageCode);
        BaseContainerType containerType = baseContainerTypeService.getByStackNo(storageCode);
        if (bin != null) {
            storageCode = bin.getBinNo();
            busiStock.setStorageCode(storageCode);
        }else if (containerType != null) {
            storageCode = containerType.getContainerNo();
            busiStock.setStackNo(storageCode);
        }else{
            busiStock.setStackNo(storageCode);
        }
        IPage<BusiStock> pageList = busiStockService.getViewPage(page, busiStock);
        return Result.OK(pageList);
    }


    /**
     * 分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表视图-分页列表查询")
    @ApiOperation(value = "库存表视图-分页列表查询", notes = "库存表视图-分页列表查询")
    @GetMapping(value = "/getStockTotal")
    public Result<?> getStockTotal(BusiStock busiStock,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        Page<BusiStock> page = new Page<BusiStock>(pageNo, pageSize);
        String storageCode = busiStock.getStorageCode();
        BaseBin bin = binService.getByBinNoOrRfid(storageCode);
        String binNo = "";
        if (bin != null) {
            binNo = bin.getBinNo();
        }
        busiStock.setStorageCode(binNo);
        IPage<BusiStock> pageList = busiStockService.getStockTotal(page, busiStock);
        return Result.OK(pageList);
    }


    /**
     * 分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表视图-分页列表查询")
    @ApiOperation(value = "库存表视图-分页列表查询", notes = "库存表视图-分页列表查询")
    @GetMapping(value = "/getStockTotal1")
    public Result<?> getStockTotal1(BusiStock busiStock,
                                    @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                    HttpServletRequest req) {
        Page<BaseGoodsSupply> page = new Page<BaseGoodsSupply>(pageNo, pageSize);

        LambdaQueryWrapper<BaseGoodsSupply> qwGoodsSup = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(busiStock.getMaterialCode())) {
            qwGoodsSup.like(BaseGoodsSupply::getMaterialCode, busiStock.getMaterialCode());
        }
        if (StringUtils.isNotBlank(busiStock.getMaterialName())) {
            qwGoodsSup.like(BaseGoodsSupply::getMaterialName, busiStock.getMaterialName());
        }
        page = baseGoodsSupplyService.page(page, qwGoodsSup);
        return Result.OK(page);
    }

    /**
     * 分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表视图-分页列表查询近效期库存")
    @ApiOperation(value = "库存表视图-分页列表查询近效期库存", notes = "库存表视图-分页列表查询近效期库存")
    @GetMapping(value = "/getStockJxq")
    public Result<?> getStockJxq(BusiStock busiStock,
                                 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                 HttpServletRequest req) {
        Page<BusiStock> page = new Page<BusiStock>(pageNo, pageSize);
        IPage<BusiStock> pageList = busiStockService.getStockJxq(page, busiStock);
        return Result.OK(pageList);
    }

    /**
     * 分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表视图-分页列表查询")
    @ApiOperation(value = "库存表视图-分页列表查询", notes = "库存表视图-分页列表查询")
    @GetMapping(value = "/getStockListPage")
    public Result<?> getStockListPage(BusiStock busiStock,
                                      @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                      @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                      HttpServletRequest req) {

        String isDJDJ = sysDictService.getTextByCode("is_other_all", "isDJDJ");
        Page<BusiStock> page = new Page<BusiStock>(pageNo, pageSize);
        if (isDJDJ.equals("B")){
            IPage<BusiStock> freezeZero = busiStockService.getSXFreezeZero(page,busiStock);
            return Result.OK(freezeZero);
        }else {
            IPage<BusiStock> pageList = busiStockService.getStockListPage(page, busiStock);
            return Result.OK(pageList);
        }
    }

    /**
     * 分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表视图-分页列表查询")
    @ApiOperation(value = "库存表视图-分页列表查询", notes = "库存表视图-分页列表查询")
    @GetMapping(value = "/getgoodsBystock")
    public Result<?> getgoodsBystock(BusiStock busiStock,
                                     @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                     @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                     HttpServletRequest req) {
        Page<BusiStock> page = new Page<BusiStock>(pageNo, pageSize);
        IPage<BusiStock> pageList = busiStockService.getgoodsBystock(page, busiStock);
        return Result.OK(pageList);
    }

    /**
     * 分页列表查询
     *
     * @param busiStockWv
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表视图-分页列表查询")
    @ApiOperation(value = "库存表视图-分页列表查询", notes = "库存表视图-分页列表查询")
    @GetMapping(value = "/getStockWvListPage")
    @PermissionData(pageComponent = "wms/busi/BusiStockList1")
    public Result<?> getStockWvListPage(BusiStockWv busiStockWv,
                                        @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                        @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                        @RequestParam(name = "isNoZt", defaultValue = "0") String isNoZt,
                                        HttpServletRequest req) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Page<BusiStockWv> page = new Page<BusiStockWv>(pageNo, pageSize);
        QueryWrapper<BusiStockWv> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, req.getParameterMap());
        qwStockWv.gt("STOCK_NUM", 0);
        if (wmsCheckUtil.getProdLw()) {
            qwStockWv.in("storage_type", "lp", "zy");
            qwStockWv.ne("storage_code", "");
            qwStockWv.ne("stor_type_no", "");
            qwStockWv.isNotNull("stor_type_no");
            qwStockWv.isNotNull("storage_code");
        } else {
            if ("1".equals(isNoZt)) {
                qwStockWv.ne("storage_type", "th");
                qwStockWv.ne("storage_type", "zt");
            }
        }

        if (wmsCheckUtil.getProdHL()) {
            qwStockWv.in("storage_type", "lp", "zy");
            qwStockWv.in("stor_type_no", "300", "500", "700");
            qwStockWv.isNotNull("stor_type_no");
            qwStockWv.isNotNull("storage_code");
        }

        String isfupan = sysDictService.getTextByCode("busipandianconf", "ischuku");
        if ("chuku".equals(isfupan)){
                qwStockWv.ne("stor_Type_Name","已出库");
                qwStockWv.ne("stor_Type_Name","装车区");
        }


        if (StringUtil.isNotEmpty(login.getWarehouseCodes())) {
            qwStockWv.in("warehouse_code", login.getWarehouseCodes().split(","));
        }
        if (StringUtil.isNotEmpty(login.getSupplierCodes()) && !wmsCheckUtil.getProdLw()) {
            qwStockWv.in("supplier_code", login.getSupplierCodes().split(","));
        }

        Page<BusiStockWv> pageList = stockWvService.page(page, qwStockWv);
        List<BusiStockWv> records = pageList.getRecords();
        for (BusiStockWv record : records) {
            if (wmsCheckUtil.checkStockFreeze(record.getStackNo())) {
                record.setFreezeStatus("冻结");
            } else {
                record.setFreezeStatus("正常");
            }
        }
        return Result.OK(pageList);
    }


    /**
     * 分页列表查询
     * getmergestock
     *
     * @param busiStockWv
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表视图-分页列表查询")
    @ApiOperation(value = "库存表视图-分页列表查询", notes = "库存表视图-分页列表查询")
    @GetMapping(value = "/stockWvListPage")
    @PermissionData(pageComponent = "wms/busi/BusiStockList1")
    public Result<?> stockWvListPage(BusiStockWv busiStockWv,
                                     @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                     @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                     HttpServletRequest req) {
        Page<BusiStockWv> page = new Page<BusiStockWv>(pageNo, pageSize);
        QueryWrapper<BusiStockWv> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, req.getParameterMap());
        Page<BusiStockWv> pageList = stockWvService.page(page, qwStockWv);
        return Result.OK(pageList);
    }


    /**
     * 分页列表查询
     *
     * @param busiStockWv
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表视图-分页列表查询")
    @ApiOperation(value = "库存表视图-分页列表查询", notes = "库存表视图-分页列表查询")
    @GetMapping(value = "/getStockWvListPageLp")
    public Result<?> getStockWvListPageLp(BusiStockWv busiStockWv,
                                          @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                          @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                          HttpServletRequest req) {
        Page<BusiStockWv> page = new Page<BusiStockWv>(pageNo, pageSize);
        QueryWrapper<BusiStockWv> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, req.getParameterMap());
        qwStockWv.gt("STOCK_NUM", 0);
        qwStockWv.eq("storage_type", "lp");
        Page<BusiStockWv> pageList = stockWvService.page(page, qwStockWv);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param busiStock
     * @return
     */
    @AutoLog(value = "库存表-添加")
    @ApiOperation(value = "库存表-添加", notes = "库存表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody BusiStock busiStock) {
        busiStockService.save(busiStock);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param busiStock
     * @return
     */
    @AutoLog(value = "库存表-编辑")
    @ApiOperation(value = "库存表-编辑", notes = "库存表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody BusiStock busiStock) {
        busiStockService.updateById(busiStock);
        return Result.OK("编辑成功!");
    }


    /**
     * 编辑
     *
     * @return
     */
    @AutoLog(value = "库存表-调账")
    @ApiOperation(value = "库存表-调账", notes = "库存表-调账")
    @PutMapping(value = "/changeStockNum")
    public Result<?> changeStockNum(@RequestBody BusiStockTrimLog stockTrimLog) {
        stockTrimLog.setFreezeStatus(null);
        busiStockService.changeStockNum(stockTrimLog);
        return Result.OK("调账成功!");
    }

    /**
     * 编辑
     *
     * @return
     */
    @AutoLog(value = "库存表-库存调整接口")
    @ApiOperation(value = "库存表-库存调整接口", notes = "库存表-库存调整接口")
    @PostMapping(value = "/changeStock")
    public Result<?> changeStock(@RequestBody BusiStockWv stockWv) {
        String key = "WMS:CHANGE:STOCK:" + stockWv.getUniqueNo();
        stockWv.setFreezeStatus(null);
        RLock lock = redissonClient.getLock(key);
        try {
            boolean b = lock.tryLock(0, 60, TimeUnit.SECONDS);
            if (b) {
                List<BusiStockWv> stockWvs = stockWvService.getByUnique(stockWv.getUniqueNo());
                String start = System.currentTimeMillis() + "";
                if (stockWvs != null && stockWvs.size() > 0) {
                    BigDecimal sum = stockWvs.stream().map(BusiStockWv::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                    for (BusiStockWv wv : stockWvs) {
                        wv.setRemark("库存调整扣除库存");
                        busiStockService.saveFkc(wv, wv.getStockNum(), wv.getUseableNum(), start);
                    }
                    BusiStock stock = new BusiStock();
                    BeanUtils.copyProperties(stockWv, stock);
                    stock.setStockNum(sum);
                    stock.setUseableNum(sum);
                    stock.setImNo(start);
                    stock.setAttr1("库存调整增加库存");
                    String uniqueNo = WmsStockUtil.getUniqueNo(stock);
                    stock.setUniqueNo(uniqueNo);
                    busiStockService.save(stock);
                } else {
                    return Result.error("C107(01):库存表-库存调整接口,未找到库存!");
                }
            } else {
                return Result.error("C107(02):库存表-库存调整接口,请勿重复点击!");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
        return Result.OK("调账成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "库存表-通过id删除")
    @ApiOperation(value = "库存表-通过id删除", notes = "库存表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        busiStockService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "库存表-批量删除")
    @ApiOperation(value = "库存表-批量删除", notes = "库存表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.busiStockService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "库存表-通过id查询")
    @ApiOperation(value = "库存表-通过id查询", notes = "库存表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        BusiStock busiStock = busiStockService.getById(id);
        if (busiStock == null) {
            return Result.error("C107(03):库存表-通过id查询,[id:%s]未找到对应数据",id);
        }
        return Result.OK(busiStock);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param busiStock
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiStock busiStock) {
        return super.exportXls(request, busiStock, BusiStock.class, "库存表");
    }


    /**
     * 导出excel
     *
     * @param request
     * @param busiStockWv
     */
    @RequestMapping(value = "/exportXls1")
    public ModelAndView exportXls1(HttpServletRequest request, BusiStockWv busiStockWv) {
        // Step.1 组装查询条件查询数据
        QueryWrapper<BusiStockWv> queryWrapper = QueryGenerator.initQueryWrapper(busiStockWv, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        queryWrapper.gt("STOCK_NUM", 0);
        if (wmsCheckUtil.getProdLw()) {
            queryWrapper.in("storage_type", "lp", "zy");
            queryWrapper.ne("storage_code", "");
            queryWrapper.ne("stor_type_no", "");
            queryWrapper.isNotNull("stor_type_no");
            queryWrapper.isNotNull("storage_code");
        } else if (wmsCheckUtil.getProdHL()) {
            queryWrapper.in("storage_type", "lp", "zy");
            queryWrapper.isNotNull("stor_type_no");
            queryWrapper.isNotNull("storage_code");
        } else {
            queryWrapper.ne("storage_type", "th");

        }
        String isfupan = sysDictService.getTextByCode("busipandianconf", "ischuku");
        if ("chuku".equals(isfupan)){
            queryWrapper.ne("stor_Type_Name","已出库");
            queryWrapper.ne("stor_Type_Name","装车区");
            queryWrapper.ne("stor_Type_Name","捆包区");
        }
        if (StringUtil.isNotEmpty(sysUser.getWarehouseCodes())) {
            queryWrapper.in("warehouse_code", sysUser.getWarehouseCodes().split(","));
        }
        if (StringUtil.isNotEmpty(sysUser.getSupplierCodes()) && !wmsCheckUtil.getProdLw()) {
            queryWrapper.in("supplier_code", sysUser.getSupplierCodes().split(","));
        }
        //Step.2 获取导出数据
        List<BusiStockWv> queryList = stockWvService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<BusiStockWv> busiStockWvList = new ArrayList<BusiStockWv>();
        if (oConvertUtils.isEmpty(selections)) {
            busiStockWvList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            busiStockWvList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        }
        // Step.3 组装pageList
        List<BusiStockWv> pageList = busiStockWvList;
//      for (BusiPoH main : busiPoHList) {
//          BusiPoHPage vo = new BusiPoHPage();
//          BeanUtils.copyProperties(main, vo);
//          List<BusiPoI> busiPoIList = busiPoIService.selectByMainId(main.getPoNo());
//          vo.setBusiPoIList(busiPoIList);
//          pageList.add(vo);
//      }
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "实时库存表");
        mv.addObject(NormalExcelConstants.CLASS, BusiStockWv.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("实时库存表", "导出人:" + sysUser.getRealname(), "实时库存表"));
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
                List<BusiStock> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiStock.class, params);
                List<BusiStock> listsave = new ArrayList<>();
                //update-begin-author:taoyan date:20190528 for:批量插入数据
                long start = System.currentTimeMillis();

                int i = 0;
                int j = 0;
                for (BusiStock stock : list) {
//					if(StringUtils.isEmpty(stock.getStackNo())||StringUtils.isEmpty(stock.getStorageCode())){
//						continue;
//					}
//					LambdaQueryWrapper<BusiStock> queryWrapper = new LambdaQueryWrapper<>();
//					queryWrapper.eq(BusiStock::getStackNo,stock.getStackNo());
//					BusiStock one = busiStockService.getOne(queryWrapper,false);
//					if(one!=null){
//						i++;
//						MyBeanUtils.copyBeanNotNull2Bean(stock,one);
//						busiStockService.updateById(one);
//					}else{
//						String stockNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_STOCK, CommonConstant.STOCK_UNIQUE_NO);


                    if (StringUtils.isEmpty(stock.getUniqueNo())) {
                        String stockNo = WmsStockUtil.getUniqueNo(stock);
                        stock.setUniqueNo(stockNo);
                        busiStockService.save(stock);
                    } else {
                        LambdaQueryWrapper<BusiStockWv> qwStore = new LambdaQueryWrapper<>();
                        qwStore.eq(BusiStockWv::getUniqueNo, stock.getUniqueNo());
                        qwStore.gt(BusiStockWv::getStockNum, 0);
                        List<BusiStockWv> liststock = stockWvService.list(qwStore);
                        if (!CollectionUtils.isEmpty(liststock)) {
                            // 扣减库存
                            if (stock.getStockNum().compareTo(BigDecimal.ZERO) < 0) {
                                this.busiStockService.saveFkc(liststock.get(0), stock.getStockNum().abs(), "DRKCTZ-" + DateUtils.getDataString(DateUtils.yyyymmddhhmmss.get()));
                            } else {
                                this.busiStockService.saveStock(liststock.get(0), stock.getStockNum().abs(), stock.getStockNum().abs(), stock.getStorageType());
                            }
                        }
                    }
//						listsave.add(stock);
//					}
                    log.info("第" + j++ + "条");
                }
//				busiStockService.saveBatch(listsave);
                //400条 saveBatch消耗时间1592毫秒  循环插入消耗时间1947毫秒
                //1200条  saveBatch消耗时间3687毫秒 循环插入消耗时间5212毫秒
                log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
                //update-end-author:taoyan date:20190528 for:批量插入数据
                return Result.ok("文件导入成功！数据行数：" + list.size() + "修改数据行数：" + i);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C107(04):文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C107(05):文件导入失败！");
    }


    /**
     * 实时库存-导出补货
     *
     * @param req
     * @return
     */
    @AutoLog(value = "出库主表-导出补货")
    @ApiOperation(value = "出库主表-导出补货", notes = "出库主表-导出补货")
    @GetMapping(value = "/exportOmExcel")
    public void exportOmExcel(BusiStock busiStock, HttpServletRequest req, HttpServletResponse response) throws IOException, WriterException {
        log.info("导出excel条件：" + JSON.toJSONString(busiStock));
        LambdaQueryWrapper<BaseGoodsTransportStor> storLambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StringUtil.isNotEmpty(busiStock.getWarehouseCode())) {
            storLambdaQueryWrapper.eq(BaseGoodsTransportStor::getWarehouseCode, busiStock.getWarehouseCode());
        }
        if (StringUtil.isNotEmpty(busiStock.getStorTypeNo())) {
            storLambdaQueryWrapper.eq(BaseGoodsTransportStor::getStorTypeNo, busiStock.getStorTypeNo());
        }
        if (StringUtil.isNotEmpty(busiStock.getMaterialCode())) {
            storLambdaQueryWrapper.eq(BaseGoodsTransportStor::getMaterialCode, busiStock.getMaterialCode());
        }
        List<BaseGoodsTransportStor> transportStorList = baseGoodsTransportStorService.list(storLambdaQueryWrapper);
        BaseGoodsTransportStor transportStor = new BaseGoodsTransportStor();
        if (CollectionUtil.isNotEmpty(transportStorList)) {
            BeanUtils.copyProperties(transportStorList.get(0), transportStor);
        } else {
            throw new JeecgBootException(busiStock.getWarehouseCode() + ":" + busiStock.getStorTypeNo() + ":" + busiStock.getMaterialCode() + "实时库存导出补货出库单异常-BaseGoodsTransportStor-查询为空！");
        }
        List<BusiStock> listtemp = busiStockService.getMergeStock1(transportStor.getWarehouseCode(), transportStor.getMaterialCode(), null, null, transportStor.getStorTypeNo(), null, null, null);
        if (CollectionUtil.isNotEmpty(listtemp)) {
            //根据物料编码进行合并库存数
            listtemp = mergeBusiStocks(listtemp);
            String imgPath = uploadpath;
            String templateFile = null;

            List<Map<String, Object>> dataList = new ArrayList<>();
            for (int i = 0; i < listtemp.size(); i++) {
                BusiStock busiStock1 = listtemp.get(i);
                Map map = new HashMap<>();
                map.put("serialNumber", i + 1);
                map.put("warehouseCode", transportStor.getWarehouseCode());
                map.put("storTypeNo", transportStor.getStorTypeNo());
                map.put("storTypeName", transportStor.getStorTypeName());
                map.put("goodsno", busiStock1.getMaterialCode());
                map.put("goodsname", busiStock1.getMaterialName());
                map.put("maxBin", transportStor.getMaxBin());
                map.put("minBin", transportStor.getMinBin());
                map.put("repNum", transportStor.getRepNum());
                map.put("fixedBin", transportStor.getFixedBin());
                map.put("storageCode", busiStock1.getStorageCode());
                map.put("stackNo", busiStock1.getStackNo());
                map.put("produceBatchNo", busiStock1.getProduceBatchNo());
                map.put("imDate", busiStock1.getImBatchNo());
                map.put("stockNum", busiStock1.getStockNum());

                //源储位二维码
                //二维码文件名
                String imgPathName = UUID.randomUUID() + "qrcode.png";
                testEncode(busiStock1.getStorageCode(), imgPath, imgPathName, true);

                MultipartFile mulFileByPath = getMulFileByPath(imgPath + imgPathName);
                //MultipartFile 文件对象；TemplateExcelUtils.imageCells()里面有图片的一些参数，可以根据自己需要调整图片的起始位置，边框等
                WriteCellData<Void> voidWriteCellData = TemplateExcelUtils.imageCells2(mulFileByPath.getBytes());
                map.put("storageCodeEWM", voidWriteCellData);
                dataList.add(map);
            }
            // 取出模板
            try {
                //最终文件
                String resultFile = uploadpath + "/" + UUID.randomUUID() + ".xls";
                //模板 xls
                templateFile = uploadpath + "/" + "实时库存补货模版.xls";
                Map<String, Object> map = new HashMap<>();
                ExcelWriter excelWriter = EasyExcel.write(TemplateExcelUtils.getOutputStream(resultFile, response)).withTemplate(templateFile).excelType(ExcelTypeEnum.XLS).build();
                WriteSheet writeSheet = EasyExcel.writerSheet().build();
                excelWriter.fill(map, writeSheet);
                excelWriter.fill(new FillWrapper("info", dataList), writeSheet);
                excelWriter.finish();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public List<BusiStock> mergeBusiStocks(List<BusiStock> busiStockList) {
        Map<String, BusiStock> mergedMap = new HashMap<>();

        for (BusiStock busiOmInfo : busiStockList) {
            String key = busiOmInfo.getMaterialCode();
            mergedMap.merge(key, busiOmInfo, (existingPlan, newPlan) -> {
                existingPlan.setStockNum(existingPlan.getStockNum().add(newPlan.getStockNum()));
                return existingPlan;
            });
        }
        return new ArrayList<>(mergedMap.values());
    }

    private static MultipartFile getMulFileByPath(String picPath) throws IOException {
        File file = new File(picPath);
        FileInputStream inputStream = new FileInputStream(file);
        MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(),
                ContentType.APPLICATION_OCTET_STREAM.toString(), inputStream);
        return multipartFile;
    }

}
