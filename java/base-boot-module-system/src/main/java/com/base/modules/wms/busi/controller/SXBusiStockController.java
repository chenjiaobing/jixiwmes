package com.base.modules.wms.busi.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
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
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: SX库存表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "SX库存表")
@RestController
@RequestMapping("/busi/sxBusiStock")
@Slf4j
public class SXBusiStockController extends BaseController<SXBusiStock, ISXBusiStockService> {

    @Autowired
    private ISXBusiStockService isxBusiStockService;

    @Autowired
    private ISXOnlineOneService onlineOneService;

    @Autowired
    private ISXOnlineTwoService onlineTwoService;

    @Autowired
    private ISXOnlineThreeService onlineThreeService;

    @Autowired
    private ISXOnlineFourService onlineFourService;

    @Autowired
    private IBusiScanLogService busiScanLogService;

    @Autowired
    private IBusiScanLogHisService busiScanLogHisService;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private IBusiOmInfoService busiOmInfoService;

    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiStockFreezeService busiStockFreezeService;

    @Autowired
    private IBusiStockService stockService;

    @Autowired
    private ISysDictItemService sysDictItemService;

    @Autowired
    private IBusiImBoxService busiImBoxService;

    @AutoLog(value = "queryDataFour-分页列表查询")
    @ApiOperation(value = "queryDataFour-分页列表查询", notes = "queryDataFour-分页列表查询")
    @GetMapping(value = "/queryDataFour")
    public Result<?> queryDataFour(ApiEntity apiEntity, HttpServletRequest req) {
        String rowNum = StringUtil.isNotEmpty(apiEntity.getQuery03()) ? apiEntity.getQuery03() : "10";
        BusiStock busiStock = new BusiStock();
        busiStock.setAttr1(rowNum);
        List<BusiStock> stockList = stockService.getStockDetailList(busiStock);
        return Result.OK(stockList);
    }

    @AutoLog(value = "queryDataThree-分页列表查询")
    @ApiOperation(value = "queryDataThree-分页列表查询", notes = "queryDataThree-分页列表查询")
    @GetMapping(value = "/queryDataThree")
    public Result<?> queryDataThree(ApiEntity busiStock, HttpServletRequest req) {
        List<Map> mapList = new ArrayList<>();
        List<DictModel> chanpinzu = sysDictService.getDictItems("chanpinzubi");
        if (CollectionUtil.isEmpty(chanpinzu)) {
            return Result.error("C141(01):请配置数据字典chanpinzubi");
        }
        for (DictModel dictModel : chanpinzu) {
            List<Map> mapList2 = new ArrayList<>();
            Map map = new HashMap();
            map.put("query01", dictModel.getText());
            map.put("query02", dictModel.getValue());
            ApiEntity api = new ApiEntity();
            api.setQuery31(dictModel.getValue());
            BusiStockFreeze sumNum = busiStockFreezeService.querySumNum(api);
            if (Objects.nonNull(sumNum)) {
                String attr1 = sumNum.getAttr1();
                if (StringUtils.isNotEmpty(attr1)) {
                    String[] split = attr1.split(",");
                    LambdaQueryWrapper<BusiStockFreeze> busiStockFreezeLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    busiStockFreezeLambdaQueryWrapper.in(BusiStockFreeze::getAttr1, Arrays.asList(split));
                    List<BusiStockFreeze> list = busiStockFreezeService.list(busiStockFreezeLambdaQueryWrapper);
                    if (CollectionUtil.isNotEmpty(list)) {
                        Map<String, List<BusiStockFreeze>> listMap = list.stream()
                                .collect(Collectors.groupingBy(
                                        item -> item.getFreezeType()
                                ));
                        for (Map.Entry<String, List<BusiStockFreeze>> entry : listMap.entrySet()) {
                            Map map2 = new HashMap();
                            map2.put("query01",  entry.getKey());
                            mapList2.add(map2);
                        }
                    }
                }
            }
            map.put("query03", sumNum.getStockNum());
            map.put("query04", sumNum.getFreezeType());
            map.put("list", mapList2);
            mapList.add(map);
        }
        return Result.OK(mapList);
    }

    @AutoLog(value = "queryDataThree-分页列表查询")
    @ApiOperation(value = "queryDataThree-分页列表查询", notes = "queryDataThree-分页列表查询")
    @GetMapping(value = "/queryDataFive")
    public Result<?> queryDataFive(ApiEntity busiStock, HttpServletRequest req) {
        List<Map> mapList = new ArrayList<>();
        LambdaQueryWrapper<SysDictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDictItem::getDictId, "1785149392351940621");
        List<SysDictItem> itemList = sysDictItemService.list(wrapper);
        if (CollectionUtil.isEmpty(itemList)) {
            return Result.error("C141(02):请配置数据字典chanpinzubi");
        }
        long l = 1;
        for (SysDictItem dictModel : itemList) {
            Map map = new HashMap();
            map.put("query01", dictModel.getItemText());
            map.put("query02", dictModel.getItemValue());
            map.put("query03", dictModel.getDescription());
            ApiEntity api = new ApiEntity();
            api.setQuery01(dictModel.getDescription());
            api.setQuery31(dictModel.getItemValue());
            BusiImBox sumNum = busiImBoxService.selectBySum(api);
            map.put("query00" + l, sumNum.getAttr1());
            mapList.add(map);
        }
        return Result.OK(mapList);
    }

    @AutoLog(value = "queryDataOne-分页列表查询")
    @ApiOperation(value = "queryDataOne-分页列表查询", notes = "queryDataOne-分页列表查询")
    @GetMapping(value = "/queryDataOne")
    public Result<?> queryDataOne(ApiEntity busiStock, HttpServletRequest req) {
        //仓库
        String warehouseCode = StringUtil.isNotEmpty(busiStock.getQuery03()) ? busiStock.getQuery03() : "PMC";
        ApiEntity api2 = new ApiEntity();
        api2.setQuery01(warehouseCode);
        LocalDate currentDate = LocalDate.now();
        String endTime = currentDate + "";
        LocalDate localDate = currentDate.minusDays(29);
        String startTime = localDate + "";
        api2.setQuery02(startTime);
        api2.setQuery03(endTime);
        List<BusiImBox> busiImBoxes = busiImBoxService.selectgetStockNum(api2);
        int daysInMonth = 30;
        List<Map> apiEntityList = new ArrayList<>();
        for (int i = 1; i <= daysInMonth; i++) {
            Map map = new HashMap();
            //本月第几天
            map.put("query01", i);
            LocalDate localDate1 = currentDate.minusDays(30 - i);
            String s = localDate1 + "";
            map.put("query03", s);
            List<BusiImBox> collect = busiImBoxes.stream().filter(item -> item.getAttr2().equals(s)).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(collect)) {
                String attr11 = collect.get(0).getAttr1();
                map.put("query02", attr11);
            }else {
                map.put("query02", 0);
            }
            apiEntityList.add(map);
        }
        return Result.OK(apiEntityList);
    }


    /**
     * queryOnlineFiveList
     *
     * @param busiStock
     * @param req
     * @return
     */
    @AutoLog(value = "queryOnlineFiveList-分页列表查询")
    @ApiOperation(value = "queryOnlineFiveList-分页列表查询", notes = "queryOnlineFiveList-分页列表查询")
    @GetMapping(value = "/queryOnlineFiveList")
    public Result<?> queryOnlineFiveList(SXOnlineFive busiStock, HttpServletRequest req) {
        LocalDate currentDate = LocalDate.now();
        int year = currentDate.getYear();
        int month = currentDate.getMonthValue();
        int daysInMonth = currentDate.lengthOfMonth();
        List<String> stringList = Collections.singletonList("C200,A100");
        List<DictModel> chanpinzu = sysDictService.getDictItems("chanpinzu");
        if (CollectionUtil.isEmpty(chanpinzu)) {
            return Result.error("C141(03):请配置数据字典busipandianconf");
        }
        List<HashMap> listw = new ArrayList<>();
        for (DictModel dictModel : chanpinzu) {
            HashMap map = new HashMap();
            map.put("SPZ", dictModel.getText());
            List<HashMap> listq = new ArrayList<>();
            String Str = "入库,出库,退库,在库";
            String[] split = Str.split(",");
            for (String s : split) {
                HashMap map3 = new HashMap();
                map3.put("SPZ", dictModel.getText());
                map3.put("type", s);
                listq.add(map3);
            }
//            [{SPZ:'aa',data:[{type:'s1'},{type:'s2'},{type:'s3'},{type:'s4'},]}]
            for (int i = 1; i <= daysInMonth; i++) {
                LocalDate day = LocalDate.of(year, month, i);
                if (day.isBefore(LocalDate.now())) {
                    break;
                }
                LocalDate plus = day.plusDays(1);
                busiStock.setBeginTime(day + " 00:00:00");
                busiStock.setEndTime(plus + " 00:00:00");
                busiStock.setIds(stringList);
                busiStock.setIdsStr(dictModel.getValue());
                List<SXOnlineFive> list = baseGoodsService.queryOnlineFiveList(busiStock);
                Integer index = 0;
                for (SXOnlineFive sxOnlineFive : list) {
                    String s = split[index];
                    HashMap hashMap = listq.get(index);
//                    {type:'s1' query1:1000 query2:1000}
//                    {type:'s2' query1:1000}
//                    {type:'s3' query1:1000}
//                    {type:'s4' query1:1000}
                    String query01 = list.get(index).getQuery01();
                    hashMap.put("query" + i, query01);
                    listq.set(index, hashMap);
                    index++;
                }
            }
            map.put("data", listq);
            listw.add(map);
        }
        return Result.OK(listw);
    }

    /**
     * queryOnlineTwoPageList分页列表查询
     *
     * @param busiStock
     * @param req
     * @return
     */
    @AutoLog(value = "queryOnlineTwoPageList库存表-分页列表查询")
    @ApiOperation(value = "queryOnlineTwoPageList库存表-分页列表查询", notes = "queryOnlineTwoPageList库存表-分页列表查询")
    @GetMapping(value = "/queryOnlineTwoPageList")
    public Result<?> queryOnlineTwoPageList(SXOnlineTwo busiStock, HttpServletRequest req) {
        String query02 = busiStock.getQuery02();
        String[] split = null;
        if (StringUtils.isNotEmpty(query02)) {
            if (query02.contains(",")) {
                split = query02.split(",");
                busiStock.setQuery02(null);
            }
        }
        QueryWrapper<SXOnlineTwo> queryWrapper = QueryGenerator.initQueryWrapper(busiStock, req.getParameterMap());
        if (Optional.ofNullable(split).isPresent()) {
            queryWrapper.lambda().in(SXOnlineTwo::getQuery02, Arrays.asList(split));
        }
        List<SXOnlineTwo> list = onlineTwoService.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return Result.OK(list);
        }
        list = mergeSupplyPlans(busiStock, list);
        if (StringUtils.isNotBlank(busiStock.getQuery03())) {
            SXOnlineTwo two = new SXOnlineTwo();
            //机种
//            two.setQuery02(list.get(0).getQuery02());
            //数量
            BigDecimal query06Total = list.stream().map(SXOnlineTwo::getQuery06).map(BigDecimal::new) // 将字符串转换为 BigDecimal
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            two.setQuery06(query06Total.setScale(3, RoundingMode.HALF_UP).toString());
            //系统重量
            BigDecimal query07Total = list.stream().map(SXOnlineTwo::getQuery07).map(BigDecimal::new) // 将字符串转换为 BigDecimal
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            two.setQuery07(query07Total.setScale(3, RoundingMode.HALF_UP).toString());
            //实际重量
            BigDecimal query08Total = list.stream().map(SXOnlineTwo::getQuery08).map(BigDecimal::new) // 将字符串转换为 BigDecimal
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            two.setQuery08(query08Total.toString());
            BigDecimal query09Div = query08Total.subtract(query07Total);
            BigDecimal divide = query09Div.divide(query07Total, 3, RoundingMode.HALF_UP);
            two.setQuery09(divide.multiply(new BigDecimal(100)).toString());
            list.add(two);
        }
        return Result.OK(list);
    }

    public List<SXOnlineTwo> mergeSupplyPlans(SXOnlineTwo busiStock, List<SXOnlineTwo> busiOmInfoList) {
        Map<String, List<SXOnlineTwo>> groupedMap = new HashMap<>();

        // 首先根据 key 将 SXOnlineTwo 对象分组
        for (SXOnlineTwo busiOmInfo : busiOmInfoList) {
            String key = busiOmInfo.getQuery01() + "-" + busiOmInfo.getQuery05();
            groupedMap.computeIfAbsent(key, k -> new ArrayList<>()).add(busiOmInfo);
        }

        // 遍历分组后的结果，对每个分组进行合并，并将最后一条之外的 query06 和 query07 的值设为零
        List<SXOnlineTwo> mergedList = new ArrayList<>();
        List<BigDecimal> bigDecimalList = new ArrayList<>();
        for (List<SXOnlineTwo> group : groupedMap.values()) {

            int groupSize = group.size();
            for (int i = 0; i < groupSize; i++) {
                SXOnlineTwo busiOmInfo = group.get(i);
                bigDecimalList.add(new BigDecimal(busiOmInfo.getQuery07()));
                busiOmInfo.setQuery072(busiOmInfo.getQuery07());
                System.out.println(busiOmInfo.getQuery02());
                System.out.println(busiOmInfo.getQuery07());
                System.out.println(busiOmInfo.getQuery08());
                System.out.println("======" + busiOmInfo.getQuery14());
                if (i == groupSize - 1) {
                    try {
                        // 如果是最后一条，则不修改 query06 和 query07 的值
                        BigDecimal sum = bigDecimalList.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                        BigDecimal query13 = new BigDecimal(StringUtils.isNotEmpty(busiOmInfo.getQuery13()) ? busiOmInfo.getQuery13() : "0");
                        busiOmInfo.setQuery07(sum.add(query13).setScale(3, RoundingMode.HALF_UP).toString());

                        String sjsl = busiOmInfo.getQuery08();
                        if (new BigDecimal(sjsl).compareTo(new BigDecimal(0)) > 0) {
                            busiOmInfo.setQuery08(busiOmInfo.getQuery08());
                        } else {
                            String query14 = busiOmInfo.getQuery14();
                            //结转前
                            QueryWrapper<BusiScanLog> logQueryWrapper = new QueryWrapper<>();
                            logQueryWrapper.select(" top 1 CAST(ISNULL(ATTR2,0) AS FLOAT) attr2 ");
                            logQueryWrapper.lambda().in(BusiScanLog::getLinkNo, Arrays.asList(query14.split(",")));
                            logQueryWrapper.lambda().eq(BusiScanLog::getAttr4, busiOmInfo.getQuery02());
                            logQueryWrapper.lambda().orderByDesc(BusiScanLog::getAttr2);
                            List<BusiScanLog> scanLogList = busiScanLogService.list(logQueryWrapper);
                            if (CollectionUtil.isNotEmpty(scanLogList)) {
                                //实际重量
                                busiOmInfo.setQuery08(scanLogList.get(0).getAttr2());
                            } else {
                                //结转后
                                QueryWrapper<BusiScanLogHis> logHisQueryWrapper = new QueryWrapper<>();
                                logHisQueryWrapper.select(" top 1 CAST(ISNULL(ATTR2,0) AS FLOAT) attr2 ");
                                logHisQueryWrapper.lambda().in(BusiScanLogHis::getLinkNo, Arrays.asList(query14.split(",")));
                                logHisQueryWrapper.lambda().eq(BusiScanLogHis::getAttr4, busiOmInfo.getQuery02());
                                logHisQueryWrapper.lambda().orderByDesc(BusiScanLogHis::getAttr2);
                                List<BusiScanLogHis> scanLogHisList = busiScanLogHisService.list(logHisQueryWrapper);
                                if (CollectionUtil.isNotEmpty(scanLogHisList)) {
                                    //实际重量
                                    busiOmInfo.setQuery08(scanLogHisList.get(0).getAttr2());
                                } else {
                                    //实际重量
                                    busiOmInfo.setQuery08("0");
                                }
                            }
                        }


                        BigDecimal subtract = new BigDecimal(busiOmInfo.getQuery08()).subtract(new BigDecimal(busiOmInfo.getQuery07()));
                        BigDecimal abs = subtract.divide(new BigDecimal(busiOmInfo.getQuery07()), 3, RoundingMode.HALF_UP);
                        busiOmInfo.setQuery09(abs.multiply(new BigDecimal(100)).toString());
                        mergedList.add(busiOmInfo);
                        bigDecimalList.clear();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                } else {
                    try {
                        // 如果不是最后一条，则将 query06 和 query07 的值设为零
//                        String query13 = busiOmInfo.getQuery13();
//                        String query07 = busiOmInfo.getQuery07();
//                        BigDecimal setScale = new BigDecimal(query13).add(new BigDecimal(query07)).setScale(3, BigDecimal.ROUND_HALF_UP);
//                        busiOmInfo.setQuery07(setScale.toString());
                        busiOmInfo.setQuery07("0");

                        busiOmInfo.setQuery08("0");
                        busiOmInfo.setQuery09("0");
                        mergedList.add(busiOmInfo);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }
            }
        }
        return new ArrayList<>(mergedList);
    }


    @RequestMapping(value = "/exportXlsOnlineTwo")
    public ModelAndView exportXlsOnlineTwo(HttpServletRequest request, SXOnlineTwo busiStock) {
        String query02 = busiStock.getQuery02();
        String[] split = null;
        if (StringUtils.isNotEmpty(query02)) {
            if (query02.contains(",")) {
                split = query02.split(",");
                busiStock.setQuery02(null);
            }
        }
        // Step.1 组装查询条件查询数据
        QueryWrapper<SXOnlineTwo> queryWrapper = QueryGenerator.initQueryWrapper(busiStock, request.getParameterMap());
        if (Optional.ofNullable(split).isPresent()) {
            queryWrapper.lambda().in(SXOnlineTwo::getQuery02, Arrays.asList(split));
        }
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        //Step.2 获取导出数据
        List<SXOnlineTwo> list = onlineTwoService.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            log.info("未获去到数据！！！");
            return null;
        }
        list = mergeSupplyPlans(busiStock, list);
        if (StringUtils.isNotBlank(busiStock.getQuery03())) {
            SXOnlineTwo two = new SXOnlineTwo();
            //数量
            BigDecimal query06Total = list.stream().map(SXOnlineTwo::getQuery06).map(BigDecimal::new) // 将字符串转换为 BigDecimal
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            two.setQuery06(query06Total.setScale(3, RoundingMode.HALF_UP).toString());
            //系统重量
            BigDecimal query07Total = list.stream().map(SXOnlineTwo::getQuery07).map(BigDecimal::new) // 将字符串转换为 BigDecimal
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            two.setQuery07(query07Total.setScale(3, RoundingMode.HALF_UP).toString());
            //实际重量
            BigDecimal query08Total = list.stream().map(SXOnlineTwo::getQuery08).map(BigDecimal::new) // 将字符串转换为 BigDecimal
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            two.setQuery08(query08Total.toString());
            BigDecimal query09Div = query08Total.subtract(query07Total);
            BigDecimal divide = query09Div.divide(query07Total, 3, RoundingMode.HALF_UP);
            two.setQuery09(divide.toString());
            list.add(two);
        }
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "称重报表");
        mv.addObject(NormalExcelConstants.CLASS, SXOnlineTwo.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("称重报表", "导出人:" + sysUser.getRealname(), "称重报表"));
        mv.addObject(NormalExcelConstants.DATA_LIST, list);
        return mv;
    }

    /**
     * queryOnlineThreePageList分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "queryOnlineThreePageList库存表-分页列表查询")
    @ApiOperation(value = "queryOnlineThreePageList库存表-分页列表查询", notes = "queryOnlineThreePageList库存表-分页列表查询")
    @GetMapping(value = "/queryOnlineThreePageList")
    public Result<?> queryOnlineThreePageList(SXOnlineThree busiStock, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
        String query03 = busiStock.getQuery03();
        String[] split = null;
        if (StringUtils.isNotEmpty(query03)) {
            if (query03.contains(",")) {
                split = query03.split(",");
                busiStock.setQuery03(null);
            }
        }
        QueryWrapper<SXOnlineThree> queryWrapper = QueryGenerator.initQueryWrapper(busiStock, req.getParameterMap());
        if (Optional.ofNullable(split).isPresent()) {
            queryWrapper.lambda().in(SXOnlineThree::getQuery03, Arrays.asList(split));
        }
        Page<SXOnlineThree> page = new Page<SXOnlineThree>(pageNo, pageSize);
        IPage<SXOnlineThree> pageList = onlineThreeService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @RequestMapping(value = "/exportXlsOnlineThree")
    public ModelAndView exportXlsOnlineThree(HttpServletRequest request, SXOnlineThree busiStock) {
        String query03 = busiStock.getQuery03();
        String[] split = null;
        if (StringUtils.isNotEmpty(query03)) {
            if (query03.contains(",")) {
                split = query03.split(",");
                busiStock.setQuery03(null);
            }
        }
        // Step.1 组装查询条件查询数据
        QueryWrapper<SXOnlineThree> queryWrapper = QueryGenerator.initQueryWrapper(busiStock, request.getParameterMap());
        if (Optional.ofNullable(split).isPresent()) {
            queryWrapper.lambda().in(SXOnlineThree::getQuery03, Arrays.asList(split));
        }
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        //Step.2 获取导出数据
        List<SXOnlineThree> list = onlineThreeService.list(queryWrapper);
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "差货报表");
        mv.addObject(NormalExcelConstants.CLASS, SXOnlineThree.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("差货报表", "导出人:" + sysUser.getRealname(), "差货报表"));
        mv.addObject(NormalExcelConstants.DATA_LIST, list);
        return mv;
    }

    /**
     * queryOnlineOnePageList分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "queryOnlineOnePageList库存表-分页列表查询")
    @ApiOperation(value = "queryOnlineOnePageList库存表-分页列表查询", notes = "queryOnlineOnePageList库存表-分页列表查询")
    @GetMapping(value = "/queryOnlineOnePageList")
    public Result<?> queryOnlineOnePageList(SXOnlineOne busiStock, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
        busiStock.setQuery02(null);
        String query04 = busiStock.getQuery04();
        String[] split = null;
        if (StringUtils.isNotEmpty(query04)) {
            if (query04.contains(",")) {
                split = query04.split(",");
                busiStock.setQuery04(null);
            }
        }
        QueryWrapper<SXOnlineOne> queryWrapper = QueryGenerator.initQueryWrapper(busiStock, req.getParameterMap());
        if (StringUtils.isNotBlank(busiStock.getQuery02Begin())) {
            queryWrapper.lambda().ge(SXOnlineOne::getQuery02, busiStock.getQuery02Begin());
        }
        if (StringUtils.isNotBlank(busiStock.getQuery02End())) {
            queryWrapper.lambda().le(SXOnlineOne::getQuery02, busiStock.getQuery02End());
        }
        if (Optional.ofNullable(split).isPresent()) {
            queryWrapper.lambda().in(SXOnlineOne::getQuery04, Arrays.asList(split));
        }
        Page<SXOnlineOne> page = new Page<SXOnlineOne>(pageNo, pageSize);
        IPage<SXOnlineOne> pageList = onlineOneService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @RequestMapping(value = "/exportXlsOnlineOne")
    public ModelAndView exportXlsOnlineFour(HttpServletRequest request, SXOnlineOne busiStock) {
        // Step.1 组装查询条件查询数据
        busiStock.setQuery02(null);
        String query04 = busiStock.getQuery04();
        String[] split = null;
        if (StringUtils.isNotEmpty(query04)) {
            if (query04.contains(",")) {
                split = query04.split(",");
                busiStock.setQuery04(null);
            }
        }
        QueryWrapper<SXOnlineOne> queryWrapper = QueryGenerator.initQueryWrapper(busiStock, request.getParameterMap());
        if (StringUtils.isNotBlank(busiStock.getQuery02Begin())) {
            queryWrapper.lambda().ge(SXOnlineOne::getQuery02, busiStock.getQuery02Begin());
        }
        if (StringUtils.isNotBlank(busiStock.getQuery02End())) {
            queryWrapper.lambda().le(SXOnlineOne::getQuery02, busiStock.getQuery02End());
        }
        if (Optional.ofNullable(split).isPresent()) {
            queryWrapper.lambda().in(SXOnlineOne::getQuery04, Arrays.asList(split));
        }
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        //Step.2 获取导出数据
        List<SXOnlineOne> list = onlineOneService.list(queryWrapper);
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "序列号状态");
        mv.addObject(NormalExcelConstants.CLASS, SXOnlineOne.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("序列号状态", "导出人:" + sysUser.getRealname(), "序列号状态"));
        mv.addObject(NormalExcelConstants.DATA_LIST, list);
        return mv;
    }

    /**
     * queryOnlineOnePageList分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "queryOnlineFourPageList库存表-分页列表查询")
    @ApiOperation(value = "queryOnlineFourPageList库存表-分页列表查询", notes = "queryOnlineFourPageList库存表-分页列表查询")
    @GetMapping(value = "/queryOnlineFourPageList")
    public Result<?> queryOnlineFourPageList(SXOnlineFour busiStock, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
        String query10 = busiStock.getQuery10();
        String[] split = null;
        if (StringUtils.isNotEmpty(query10)) {
            if (query10.contains(",")) {
                split = query10.split(",");
                busiStock.setQuery10(null);
            }
        }
        QueryWrapper<SXOnlineFour> queryWrapper = QueryGenerator.initQueryWrapper(busiStock, req.getParameterMap());
        Page<SXOnlineFour> page = new Page<SXOnlineFour>(pageNo, pageSize);
        if (Optional.ofNullable(split).isPresent()) {
            queryWrapper.lambda().in(SXOnlineFour::getQuery10, Arrays.asList(split));
        }
        IPage<SXOnlineFour> pageList = onlineFourService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @RequestMapping(value = "/exportXlsOnlineFour")
    public ModelAndView exportXlsOnlineFour(HttpServletRequest request, SXOnlineFour busiStock) {
        // Step.1 组装查询条件查询数据
        String query10 = busiStock.getQuery10();
        String[] split = null;
        if (StringUtils.isNotEmpty(query10)) {
            if (query10.contains(",")) {
                split = query10.split(",");
                busiStock.setQuery10(null);
            }
        }
        QueryWrapper<SXOnlineFour> queryWrapper = QueryGenerator.initQueryWrapper(busiStock, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (Optional.ofNullable(split).isPresent()) {
            queryWrapper.lambda().in(SXOnlineFour::getQuery10, Arrays.asList(split));
        }
        //Step.2 获取导出数据
        List<SXOnlineFour> list = onlineFourService.list(queryWrapper);
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "盘点表");
        mv.addObject(NormalExcelConstants.CLASS, SXOnlineFour.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("盘点表", "导出人:" + sysUser.getRealname(), "盘点表"));
        mv.addObject(NormalExcelConstants.DATA_LIST, list);
        return mv;
    }


    /**
     * list分页列表查询
     *
     * @param busiStock
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "list库存表-分页列表查询")
    @ApiOperation(value = "list库存表-分页列表查询", notes = "list库存表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(SXBusiStock busiStock, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
        String query06 = busiStock.getQuery06();
        String[] split = null;
        if (StringUtils.isNotEmpty(query06)) {
            if (query06.contains(",")) {
                split = query06.split(",");
                busiStock.setQuery06(null);
            }
        }
        QueryWrapper<SXBusiStock> queryWrapper = QueryGenerator.initQueryWrapper(busiStock, req.getParameterMap());
        Page<SXBusiStock> page = new Page<SXBusiStock>(pageNo, pageSize);
        if (Optional.ofNullable(split).isPresent()) {
            queryWrapper.lambda().in(SXBusiStock::getQuery06, Arrays.asList(split));
        }
        IPage<SXBusiStock> pageList = isxBusiStockService.page(page, queryWrapper);
        return Result.OK(pageList);
    }


    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, SXBusiStock sxBusiStock) {
        String materialCode = sxBusiStock.getQuery06();
        sxBusiStock.setQuery06("");
        // Step.1 组装查询条件查询数据
        QueryWrapper<SXBusiStock> queryWrapper = QueryGenerator.initQueryWrapper(sxBusiStock, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isNotEmpty(materialCode)) {
            materialCode = materialCode.replace("*", "");
            if (materialCode.contains(",")) {
                String[] split = materialCode.split(",");
                queryWrapper.in("material_code", split);
            } else {
                queryWrapper.eq("material_code", materialCode);
            }
        }
        //Step.2 获取导出数据
        List<SXBusiStock> queryList = isxBusiStockService.list(queryWrapper);
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "叉板在库库存");
        mv.addObject(NormalExcelConstants.CLASS, SXBusiStock.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("叉板在库库存", "导出人:" + sysUser.getRealname(), "箱码库存"));
        mv.addObject(NormalExcelConstants.DATA_LIST, queryList);
        return mv;
    }

}
