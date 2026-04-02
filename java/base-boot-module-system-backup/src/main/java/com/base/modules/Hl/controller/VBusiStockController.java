package com.base.modules.Hl.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.entity.*;
import com.base.modules.Hl.service.*;
import com.base.modules.Hl.service.impl.VHlKqkcServiceImpl;
import com.base.modules.Hl.service.impl.VHlKwkcServiceImpl;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskImHis;
import com.base.modules.wms.busi.service.IBusiTaskImHisService;
import com.base.modules.wms.busi.service.impl.BusiTaskImServiceImpl;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import io.swagger.annotations.ApiOperation;
import kotlin.jvm.internal.Lambda;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.EQUIPMENT_EQ_Error;
import static com.base.common.constant.CommonConstantHL.*;

@Slf4j
@RestController
@RequestMapping("/Hl/vBusiStock")
public class VBusiStockController {

    @Autowired
    private VHlKqkcServiceImpl vHlKqkcService;

    @Autowired
    private VHlKwkcServiceImpl vHlKwkcService;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private IHlGoodsGroupService goodsGroupService;

    @Autowired
    private IHlBinGoodsStockService binGoodsStockService;

    @Autowired
    private BslchannelService bslchannelService;

    @Autowired
    private BusiTaskImServiceImpl busiTaskImService;

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;

    @Autowired
    private IVXpgkqkcService ivXpgkqkcService;

    @Autowired
    private EquipmentService equipmentService;

    /**
     * 分页列表查询
     * VXpgkqkc
     *
     * @param busiStockWv
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "VXpgkqkc-库存表视图-分页列表查询")
    @ApiOperation(value = "VXpgkqkc-库存表视图-分页列表查询", notes = "VXpgkqkc-库存表视图-分页列表查询")
    @GetMapping(value = "/getXpgkqkcPage")
    public Result<?> getXpgkqkcPage(VXpgkqkc busiStockWv,
                                         @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                         @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                         HttpServletRequest req) {
        Page<VXpgkqkc> page = new Page<VXpgkqkc>(pageNo, pageSize);
        String kuqu = busiStockWv.getKuqu();
        busiStockWv.setKuqu(null);
        QueryWrapper<VXpgkqkc> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, req.getParameterMap());
        if (StringUtil.isNotEmpty(kuqu)){
            String[] strings = kuqu.replaceAll("\\*", "").split(",");
            qwStockWv.lambda().in(VXpgkqkc::getKuqu,strings);
        }
        Page<VXpgkqkc> pageList = ivXpgkqkcService.page(page, qwStockWv);
        return Result.OK(pageList);
    }

    @AutoLog(value = "万州所有库区物料详细汇总-库存表视图-分页列表查询")
    @ApiOperation(value = "万州所有库区物料详细汇总-库存表视图-分页列表查询", notes = "万州所有库区物料详细汇总-库存表视图-分页列表查询")
    @GetMapping(value = "/sumGoodsHisStockNum")
    public Result<?> sumGoodsHisStockNum(BusiTaskImHis busiStockWv, HttpServletRequest request) {
        Map map = new HashMap();
        QueryWrapper<BusiTaskImHis> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, request.getParameterMap());
        qwStockWv.lambda().ne(BusiTaskImHis::getMaterialCode,"KTP001");
        List<BusiTaskImHis> pageList = busiTaskImHisService.list(qwStockWv);
        for (BusiTaskImHis record : pageList) {
            try {
                BaseGoods goods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, record.getMaterialCode()).one();
                if (goods.getMaterialCode().equals("KTP001")) {
                    continue;
                }
                //条数(STOCK_NUM)*条支比例(T_SIZE)/件支比例(J_SIZE)=件数
                //条数
                BigDecimal stockNum = record.getCompleteNum();
                //条支比例
                BigDecimal tSize = new BigDecimal(goods.getTSize());
                //件支比例
                BigDecimal jSize = new BigDecimal(goods.getJSize());
                //万支支比例
                BigDecimal wSize = new BigDecimal(goods.getWSize());
                //件数
                BigDecimal divide = stockNum.multiply(tSize).divide(jSize, 3, RoundingMode.DOWN);
                record.setJStockNum(divide);

                //条数*条支比例/万支支比例=万支数
                BigDecimal wStockNum = stockNum.multiply(tSize).divide(wSize, 3, RoundingMode.DOWN);
                record.setWStockNum(wStockNum);
            }catch (Exception e){}
        }
        //总条数
        BigDecimal reduceT = pageList.stream().map(BusiTaskImHis::getCompleteNum).reduce(BigDecimal.ZERO,BigDecimal::add).setScale(3, RoundingMode.HALF_UP);
        map.put("reduceT",reduceT);
        //总件数
        BigDecimal reduceJ = pageList.stream().map(BusiTaskImHis::getJStockNum).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(3, RoundingMode.HALF_UP);
        map.put("reduceJ",reduceJ);
        //总万支数
        BigDecimal reduceW = pageList.stream().map(BusiTaskImHis::getWStockNum).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(4, RoundingMode.HALF_UP);
        map.put("reduceW",reduceW);
        return Result.OK(map);
    }

    @AutoLog(value = "立库库位统计-库存表视图-分页列表查询")
    @ApiOperation(value = "立库库位统计-库存表视图-分页列表查询", notes = "立库库位统计-库存表视图-分页列表查询")
    @GetMapping(value = "/sumBinStockNum")
    public Result<?> sumBinStockNum(VHlBinGoodsStock busiStockWv, HttpServletRequest req) {
        Map map = new HashMap();
        busiStockWv.setIsNotKtp(null);
        String status = "zxz,wwc,dzx";
        String[] statusSplit = status.split(",");
        List<String> collect = new ArrayList<>();
        LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(BusiTaskIm::getTaskStatus, statusSplit);
        queryWrapper.isNotNull(BusiTaskIm::getTarStorage);
        queryWrapper.eq(BusiTaskIm::getTarType,TASK_300);
        List<BusiTaskIm> busiTaskIms = busiTaskImService.list(queryWrapper);
        //分配库位过滤掉在线任务中的库位
        List<String> collect2 = busiTaskIms.stream().map(BusiTaskIm::getTarStorage).collect(Collectors.toList());
        collect.addAll(collect2);
        //过滤出在线任务中深度为二的库位
        List<BusiTaskIm> filteredList = busiTaskIms.stream()
                .filter(im -> im.getTarStorage().endsWith("2"))
                .map(im -> {
                    String tarStorage = im.getTarStorage();
                    int length = tarStorage.length();
                    return im.setTarStorage(tarStorage.substring(0, length - 1) + "1");
                })
                .collect(Collectors.toList());
        //分配库位过滤掉在线任务中的深度为2的外面那个库位
        List<String> collect1 = filteredList.stream().map(BusiTaskIm::getTarStorage).collect(Collectors.toList());
        collect.addAll(collect1);
        List<BusiTaskIm> filteredList2 = filteredList.stream()
                .filter(im -> im.getTarStorage().endsWith("1"))
                .map(im -> {
                    String tarStorage = im.getTarStorage();
                    int length = tarStorage.length();
                    return im.setTarStorage(tarStorage.substring(0, length - 1) + "2");
                })
                .collect(Collectors.toList());
        List<String> collect3 = filteredList2.stream().map(BusiTaskIm::getTarStorage).collect(Collectors.toList());
        collect.addAll(collect3);

        //过滤掉发料任务原储位
        LambdaQueryWrapper<BusiTaskIm> queryWrapper1 = new LambdaQueryWrapper<>();
        queryWrapper1.in(BusiTaskIm::getTaskStatus, statusSplit);
        queryWrapper1.isNotNull(BusiTaskIm::getSourceStorage);
        queryWrapper1.eq(BusiTaskIm::getSourceType,TASK_300);
        List<BusiTaskIm> busiTaskIms1 = busiTaskImService.list(queryWrapper1);
        //分配库位过滤掉在线任务中的库位
        List<String> collect9 = busiTaskIms1.stream().map(BusiTaskIm::getSourceStorage).collect(Collectors.toList());
        collect.addAll(collect9);
        List<BusiTaskIm> filteredList4 = busiTaskIms.stream()
                .filter(im -> im.getSourceStorage().endsWith("2"))
                .map(im -> {
                    String sourceStorage = im.getSourceStorage();
                    int length = sourceStorage.length();
                    return im.setSourceStorage(sourceStorage.substring(0, length - 1) + "1");
                })
                .collect(Collectors.toList());
        List<String> collect7 = filteredList4.stream().map(BusiTaskIm::getSourceStorage).collect(Collectors.toList());
        collect.addAll(collect7);
        List<BusiTaskIm> filteredList5 = filteredList4.stream()
                .filter(im -> im.getSourceStorage().endsWith("1"))
                .map(im -> {
                    String sourceStorage = im.getSourceStorage();
                    int length = sourceStorage.length();
                    return im.setSourceStorage(sourceStorage.substring(0, length - 1) + "2");
                })
                .collect(Collectors.toList());
        List<String> collect8 = filteredList5.stream().map(BusiTaskIm::getSourceStorage).collect(Collectors.toList());
        collect.addAll(collect8);

        List<BaseBin> binslist = baseBinService.lambdaQuery().eq(BaseBin::getStopUsing, TASK_TY_1).list();
        List<String> collect4 = binslist.stream().map(BaseBin::getBinNo).collect(Collectors.toList());
        collect.addAll(collect4);

        LambdaQueryWrapper<Equipment> equipmentLambdaQueryWrapper = new LambdaQueryWrapper<>();
        equipmentLambdaQueryWrapper.eq(Equipment::getStatecode,EQUIPMENT_EQ_Error).or().eq(Equipment::getEquipmentstatus,TASK_TY_1);
        List<Equipment> equipmentList = equipmentService.list(equipmentLambdaQueryWrapper);
        if (CollectionUtil.isNotEmpty(equipmentList)){
            List<Integer> collect5 = equipmentList.stream().map(Equipment::getAttr1).collect(Collectors.toList());
            List<BaseBin> baseBins = baseBinService.lambdaQuery().in(BaseBin::getAxisX0, collect5).list();
            List<String> listStr = baseBins.stream().map(BaseBin::getBinNo).collect(Collectors.toList());
            collect.addAll(listStr);
        }

        LambdaQueryWrapper<VHlBinGoodsStock> lamBin = new LambdaQueryWrapper<>();
        lamBin.eq(VHlBinGoodsStock::getAxisX, "4");
        lamBin.eq(VHlBinGoodsStock::getAxisZ0, "1");
        lamBin.isNotNull(VHlBinGoodsStock::getMaterialCode);
        List<VHlBinGoodsStock> lambinList = binGoodsStockService.list(lamBin);
        List<VHlBinGoodsStock> filteredList3 = lambinList.stream()
                .filter(im -> im.getBinNo().endsWith("1"))
                .map(im -> {
                    String tarStorage = im.getBinNo();
                    int length = tarStorage.length();
                    return im.setBinNo(tarStorage.substring(0, length - 1) + "2");
                })
                .collect(Collectors.toList());
        List<String> collect5 = filteredList3.stream().map(VHlBinGoodsStock::getBinNo).collect(Collectors.toList());
        collect.addAll(collect5);

        List<VHlBinGoodsStock> vHlBinGoodsStockList = binGoodsStockService.lambdaQuery().isNotNull(VHlBinGoodsStock::getMaterialCode).list();
        List<String> collect6 = vHlBinGoodsStockList.stream().map(VHlBinGoodsStock::getBinNo).collect(Collectors.toList());
        collect.addAll(collect6);

        Set<String> hashSet = new HashSet<>(collect);
        //立库总库位数
        int count = baseBinService.lambdaQuery().eq(BaseBin::getBinType,TASK_BIN_H).count();
        //不可用库位数
        int size = hashSet.size();
        int i1 = count - size;
        i1 = i1 -4;

        //禁用储位
        LambdaQueryWrapper<VHlBinGoodsStock> stockLambdaQueryWrapper1 = new LambdaQueryWrapper<>();
        stockLambdaQueryWrapper1.eq(VHlBinGoodsStock::getStopUsing,"1");
        List<VHlBinGoodsStock> stockList1 = binGoodsStockService.list(stockLambdaQueryWrapper1);

        LambdaQueryWrapper<VHlBinGoodsStock> goodsStockLambdaQueryWrapper = new LambdaQueryWrapper<>();
        goodsStockLambdaQueryWrapper.isNotNull(VHlBinGoodsStock::getMaterialCode);
        goodsStockLambdaQueryWrapper.ne(VHlBinGoodsStock::getMaterialCode,"KTP001");
        List<VHlBinGoodsStock> stockList2 = binGoodsStockService.list(goodsStockLambdaQueryWrapper);

        //立库总条数
        BigDecimal reduceT = stockList2.stream().map(VHlBinGoodsStock::getStockNum).reduce(BigDecimal.ZERO,BigDecimal::add).setScale(3, RoundingMode.HALF_UP);
        map.put("reduceT",reduceT);
        //立库总件数
        BigDecimal reduceJ = stockList2.stream().map(VHlBinGoodsStock::getJstocknum).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(3, RoundingMode.HALF_UP);
        map.put("reduceJ",reduceJ);
        //立库总万支数
        BigDecimal reduceW = stockList2.stream().map(VHlBinGoodsStock::getWstocknum).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(4, RoundingMode.HALF_UP);
        map.put("reduceW",reduceW);

        //总数
        map.put("countBinNo",binGoodsStockService.list().size());
        map.put("countBinNoStop",i1 < 1 ? 0 : i1);
        map.put("countNotBinNoStop",stockList1.size());
        return Result.OK(map);
    }

    /**
     * 分页列表查询
     * 立库库位库存
     *
     * @param busiStockWv
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "立库库位库存-库存表视图-分页列表查询")
    @ApiOperation(value = "立库库位库存-库存表视图-分页列表查询", notes = "立库库位库存-库存表视图-分页列表查询")
    @GetMapping(value = "/getBinGoodsListPage")
    public Result<?> getBinGoodsListPage(VHlBinGoodsStock busiStockWv,
                                         @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                         @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                         HttpServletRequest req) {
        Page<VHlBinGoodsStock> page = new Page<VHlBinGoodsStock>(pageNo, pageSize);
        String axisX = busiStockWv.getAxisX();
        busiStockWv.setAxisX(null);
        QueryWrapper<VHlBinGoodsStock> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, req.getParameterMap());
        if (StringUtil.isNotEmpty(axisX)){
            String[] strings = axisX.replaceAll("\\*", "").split(",");
            qwStockWv.lambda().in(VHlBinGoodsStock::getAxisX,strings);
        }
        if (StringUtil.isNotEmpty(busiStockWv.getIsNullBin()) && busiStockWv.getIsNullBin().contains("1")){
            qwStockWv.lambda().isNull(VHlBinGoodsStock::getMaterialCode);
        }
        if (StringUtil.isNotEmpty(busiStockWv.getIsNotKtp()) && busiStockWv.getIsNotKtp().contains("1")){
            qwStockWv.lambda().eq(VHlBinGoodsStock::getMaterialCode,"KTP001");
        }
        Page<VHlBinGoodsStock> pageList = binGoodsStockService.page(page, qwStockWv);
        if (CollectionUtil.isEmpty(pageList.getRecords())){
            return Result.OK(new ArrayList<VHlBinGoodsStock>());
        }
        return Result.OK(pageList);
    }

    /**
     * 分页列表查询
     * 万州所有库区物料详细汇总
     *
     * @param busiStockWv
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "万州所有库区物料详细汇总-库存表视图-分页列表查询")
    @ApiOperation(value = "万州所有库区物料详细汇总-库存表视图-分页列表查询", notes = "万州所有库区物料详细汇总-库存表视图-分页列表查询")
    @GetMapping(value = "/getGoodsListPage")
    public Result<?> getGoodsListPage(VHlGoodsGroup busiStockWv,
                                      @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                      @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                      HttpServletRequest req) {
        Page<VHlGoodsGroup> page = new Page<VHlGoodsGroup>(pageNo, pageSize);
        String kuqu = busiStockWv.getKuqu();
        busiStockWv.setKuqu(null);
        QueryWrapper<VHlGoodsGroup> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, req.getParameterMap());
        if (StringUtil.isNotEmpty(kuqu)){
            String[] strings = kuqu.replaceAll("\\*", "").split(",");
            qwStockWv.lambda().in(VHlGoodsGroup::getKuqu,strings);
        }
        Page<VHlGoodsGroup> pageList = goodsGroupService.page(page, qwStockWv);
        return Result.OK(pageList);
    }

    @AutoLog(value = "万州所有库区物料详细汇总-库存表视图-分页列表查询")
    @ApiOperation(value = "万州所有库区物料详细汇总-库存表视图-分页列表查询", notes = "万州所有库区物料详细汇总-库存表视图-分页列表查询")
    @GetMapping(value = "/sumGoodsStockNum")
    public Result<?> sumGoodsStockNum(VHlGoodsGroup busiStockWv,HttpServletRequest request) {
        Map map = new HashMap();
        String kuqu = busiStockWv.getKuqu();
        busiStockWv.setKuqu(null);
        QueryWrapper<VHlGoodsGroup> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, request.getParameterMap());
        if (StringUtil.isNotEmpty(kuqu)){
            String[] strings = kuqu.replaceAll("\\*", "").split(",");
            qwStockWv.lambda().in(VHlGoodsGroup::getKuqu,strings);
        }
        qwStockWv.lambda().ne(VHlGoodsGroup::getProductcode,"KTP001");
        List<VHlGoodsGroup> pageList = goodsGroupService.list(qwStockWv);
        //库区总条数
        BigDecimal reduceT = pageList.stream().map(VHlGoodsGroup::getQty).reduce(BigDecimal.ZERO,BigDecimal::add).setScale(3, RoundingMode.HALF_UP);
        map.put("reduceT",reduceT);
        //库区总件数
        BigDecimal reduceJ = pageList.stream().map(VHlGoodsGroup::getJstocknum).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(3, RoundingMode.HALF_UP);
        map.put("reduceJ",reduceJ);
        //库区总万支数
        BigDecimal reduceW = pageList.stream().map(VHlGoodsGroup::getWstocknum).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(4, RoundingMode.HALF_UP);
        map.put("reduceW",reduceW);
        return Result.OK(map);
    }


    /**
     * 分页列表查询
     * 库区库存
     *
     * @param busiStockWv
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库区库存-库存表视图-分页列表查询")
    @ApiOperation(value = "库区库存-库存表视图-分页列表查询", notes = "库区库存-库存表视图-分页列表查询")
    @GetMapping(value = "/getVQKKCStockWvListPage")
    public Result<?> getVQKKCStockWvListPage(VHlKqkc busiStockWv,
                                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                             @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                             HttpServletRequest req) {
        Page<VHlKqkc> page = new Page<VHlKqkc>(pageNo, pageSize);
        QueryWrapper<VHlKqkc> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, req.getParameterMap());
        if (StringUtil.isNotEmpty(busiStockWv.getIsNotGoodsKtp()) && busiStockWv.getIsNotGoodsKtp() == 0) {
            qwStockWv.lambda().ne(VHlKqkc::getMaterialCode, "KTP001");
        }
        Page<VHlKqkc> pageList = vHlKqkcService.page(page, qwStockWv);
        for (VHlKqkc record : pageList.getRecords()) {
            BaseGoods goods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, record.getMaterialCode()).one();
            if (goods.getMaterialCode().equals("KTP001")) {
                continue;
            }
            //条数(STOCK_NUM)*条支比例(T_SIZE)/件支比例(J_SIZE)=件数
            //条数
            BigDecimal stockNum = record.getStockNum();
            //条支比例
            BigDecimal tSize = new BigDecimal(goods.getTSize());
            //件支比例
            BigDecimal jSize = new BigDecimal(goods.getJSize());
            //万支支比例
            BigDecimal wSize = new BigDecimal(goods.getWSize());
            //件数
            BigDecimal divide = stockNum.multiply(tSize).divide(jSize, 3, RoundingMode.DOWN);
            record.setJStockNum(divide);

            //条数*条支比例/万支支比例=万支数
            BigDecimal wStockNum = stockNum.multiply(tSize).divide(wSize, 4, RoundingMode.DOWN);
            record.setWStockNum(wStockNum);
        }
        return Result.OK(pageList);
    }

    /**
     * 分页列表查询
     * 库位库存
     *
     * @param busiStockWv
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库位库存-库存表视图-分页列表查询")
    @ApiOperation(value = "库位库存-库存表视图-分页列表查询", notes = "库位库存-库存表视图-分页列表查询")
    @GetMapping(value = "/getVKWKCStockWvListPage")
    public Result<?> getVKWKCStockWvListPage(VHlKwkc busiStockWv,
                                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                             @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                             HttpServletRequest req) {
        Page<VHlKwkc> page = new Page<VHlKwkc>(pageNo, pageSize);
        String storTypeNo = busiStockWv.getStorTypeNo();
        busiStockWv.setStorTypeNo(null);
        String axisX = busiStockWv.getAxisX();
        busiStockWv.setAxisX(null);
        QueryWrapper<VHlKwkc> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, req.getParameterMap());
        if (StringUtil.isNotEmpty(storTypeNo)){
            String[] strings = storTypeNo.replaceAll("\\*", "").split(",");
            qwStockWv.lambda().in(VHlKwkc::getStorTypeNo,strings);
        }
        if (StringUtil.isNotEmpty(axisX)){
            String[] strings = axisX.replaceAll("\\*", "").split(",");
            qwStockWv.lambda().in(VHlKwkc::getAxisX,strings);
        }
        if (StringUtil.isNotEmpty(busiStockWv.getIsNotGoodsKtp()) && busiStockWv.getIsNotGoodsKtp() == 0) {
            qwStockWv.lambda().ne(VHlKwkc::getMaterialCode, "KTP001");
        }
        Page<VHlKwkc> pageList = vHlKwkcService.page(page, qwStockWv);
        return Result.OK(pageList);
    }

    @RequestMapping(value = "/exportXls4")
    public ModelAndView exportXls4(HttpServletRequest request, VHlBinGoodsStock busiStockWv) {
        // Step.1 组装查询条件查询数据
        String axisX = busiStockWv.getAxisX();
        busiStockWv.setAxisX(null);
        QueryWrapper<VHlBinGoodsStock> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, request.getParameterMap());
        if (StringUtil.isNotEmpty(axisX)){
            String[] strings = axisX.replaceAll("\\*", "").split(",");
            qwStockWv.lambda().in(VHlBinGoodsStock::getAxisX,strings);
        }
        if (StringUtil.isNotEmpty(busiStockWv.getIsNullBin()) && busiStockWv.getIsNullBin().equals("1")){
            qwStockWv.lambda().isNotNull(VHlBinGoodsStock::getMaterialCode);
        }
        if (StringUtil.isNotEmpty(busiStockWv.getIsNotKtp()) && busiStockWv.getIsNotKtp().equals("1")){
            qwStockWv.lambda().ne(VHlBinGoodsStock::getMaterialCode,"KTP001");
        }
        //Step.2 获取导出数据
        List<VHlBinGoodsStock> queryList = binGoodsStockService.list(qwStockWv);
        List<VHlBinGoodsStock> pageList = queryList;
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "立库库位库存");
        mv.addObject(NormalExcelConstants.CLASS, VHlBinGoodsStock.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("立库库位库存", "导出人:" + "管理员", "立库库位库存"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }

    @RequestMapping(value = "/exportXls1")
    public ModelAndView exportXls1(HttpServletRequest request, VHlKwkc busiStockWv) {
        // Step.1 组装查询条件查询数据
        String storTypeNo = busiStockWv.getStorTypeNo();
        busiStockWv.setStorTypeNo(null);
        String axisX = busiStockWv.getAxisX();
        busiStockWv.setAxisX(null);
        QueryWrapper<VHlKwkc> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, request.getParameterMap());
        if (StringUtil.isNotEmpty(busiStockWv.getIsNotGoodsKtp()) && busiStockWv.getIsNotGoodsKtp() == 0) {
            qwStockWv.lambda().ne(VHlKwkc::getMaterialCode, "KTP001");
        }
        if (StringUtil.isNotEmpty(storTypeNo)){
            String[] strings = storTypeNo.replaceAll("\\*", "").split(",");
            qwStockWv.lambda().in(VHlKwkc::getStorTypeNo,strings);
        }
        if (StringUtil.isNotEmpty(axisX)){
            String[] strings = axisX.replaceAll("\\*", "").split(",");
            qwStockWv.lambda().in(VHlKwkc::getAxisX,strings);
        }
        //Step.2 获取导出数据
        List<VHlKwkc> queryList = vHlKwkcService.list(qwStockWv);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<VHlKwkc> busiStockWvList = new ArrayList<VHlKwkc>();
        List<VHlKwkc> pageList = queryList;
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "库位库存");
        mv.addObject(NormalExcelConstants.CLASS, VHlKwkc.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("库位库存", "导出人:" + "管理员", "库位库存"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }

    @RequestMapping(value = "/exportXls2")
    public ModelAndView exportXls2(HttpServletRequest request, VHlKqkc busiStockWv) {
        // Step.1 组装查询条件查询数据
        QueryWrapper<VHlKqkc> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, request.getParameterMap());
        if (StringUtil.isNotEmpty(busiStockWv.getIsNotGoodsKtp()) && busiStockWv.getIsNotGoodsKtp() == 0) {
            qwStockWv.lambda().ne(VHlKqkc::getMaterialCode, "KTP001");
        }
        //Step.2 获取导出数据
        List<VHlKqkc> queryList = vHlKqkcService.list(qwStockWv);
        for (VHlKqkc record : queryList) {
            BaseGoods goods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, record.getMaterialCode()).one();
            if (goods.getMaterialCode().equals("KTP001")) {
                continue;
            }
            //条数(STOCK_NUM)*条支比例(T_SIZE)/件支比例(J_SIZE)=件数
            //条数
            BigDecimal stockNum = record.getStockNum();
            //条支比例
            BigDecimal tSize = new BigDecimal(goods.getTSize());
            //件支比例
            BigDecimal jSize = new BigDecimal(goods.getJSize());
            //万支支比例
            BigDecimal wSize = new BigDecimal(goods.getWSize());
            //件数
            BigDecimal divide = stockNum.multiply(tSize).divide(jSize, 3, RoundingMode.DOWN);
            record.setJStockNum(divide);

            //条数*条支比例/万支支比例=万支数
            BigDecimal wStockNum = stockNum.multiply(tSize).divide(wSize, 4, RoundingMode.DOWN);
            record.setWStockNum(wStockNum);
        }
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<VHlKqkc> pageList = queryList;
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "库区库存");
        mv.addObject(NormalExcelConstants.CLASS, VHlKqkc.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("库区库存", "导出人:" + "管理员", "库区库存"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }

    @RequestMapping(value = "/exportXls3")
    public ModelAndView exportXls3(HttpServletRequest request, VHlGoodsGroup busiStockWv) {
        // Step.1 组装查询条件查询数据
        String kuqu = busiStockWv.getKuqu();
        busiStockWv.setKuqu(null);
        QueryWrapper<VHlGoodsGroup> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, request.getParameterMap());
        if (StringUtil.isNotEmpty(kuqu)){
            String[] strings = kuqu.replaceAll("\\*", "").split(",");
            qwStockWv.lambda().in(VHlGoodsGroup::getKuqu,strings);
        }
        //Step.2 获取导出数据
        List<VHlGoodsGroup> queryList = goodsGroupService.list(qwStockWv);
        List<VHlGoodsGroup> pageList = queryList;
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "万州所有库区物料详细汇总");
        mv.addObject(NormalExcelConstants.CLASS, VHlGoodsGroup.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("万州所有库区物料详细汇总", "导出人:" + "管理员", "万州所有库区物料详细汇总"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }

    @RequestMapping(value = "/exportXlsVXpgkqkc")
    public ModelAndView exportXlsVXpgkqkc(HttpServletRequest request, VXpgkqkc busiStockWv) {
        String kuqu = busiStockWv.getKuqu();
        busiStockWv.setKuqu(null);
        // Step.1 组装查询条件查询数据
        QueryWrapper<VXpgkqkc> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, request.getParameterMap());
        if (StringUtil.isNotEmpty(kuqu)){
            String[] strings = kuqu.replaceAll("\\*", "").split(",");
            qwStockWv.lambda().in(VXpgkqkc::getKuqu,strings);
        }
        //Step.2 获取导出数据
        List<VXpgkqkc> queryList = ivXpgkqkcService.list(qwStockWv);
        List<VXpgkqkc> pageList = queryList;
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "盘点库存清单");
        mv.addObject(NormalExcelConstants.CLASS, VXpgkqkc.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("盘点库存清单", "导出人:" + "管理员", "盘点库存清单"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }


}
