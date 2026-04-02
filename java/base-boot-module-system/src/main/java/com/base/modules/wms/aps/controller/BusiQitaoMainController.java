package com.base.modules.wms.aps.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import java.io.IOException;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.RedisUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.aps.entity.BusiQtResourcePlan;
import com.base.modules.wms.aps.service.IBusiQtResourcePlanService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.IBaseContainerService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseGoodsTransportStorService;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.service.IBusiImService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.util.WmsBuisUtil;
import com.base.modules.wms.util.WmsRedisUtil;
import com.base.modules.wms.util.WmsUtil;
import org.apache.commons.lang3.StringUtils;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.vo.LoginUser;
import org.apache.shiro.SecurityUtils;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import com.base.modules.wms.aps.entity.BusiQitaoItem1;
import com.base.modules.wms.aps.entity.BusiQitaoItem2;
import com.base.modules.wms.aps.entity.BusiQitaoMain;
import com.base.modules.wms.aps.vo.BusiQitaoMainPage;
import com.base.modules.wms.aps.service.IBusiQitaoMainService;
import com.base.modules.wms.aps.service.IBusiQitaoItem1Service;
import com.base.modules.wms.aps.service.IBusiQitaoItem2Service;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 齐套
 * @Author: base-boot
 * @Date: 2022-10-12
 * @Version: V1.0
 */
@Api(tags = "齐套")
@RestController
@RequestMapping("/aps/busiQitaoMain")
@Slf4j
public class BusiQitaoMainController {
    @Autowired
    private IBusiQitaoMainService busiQitaoMainService;
    @Autowired
    private IBusiQitaoItem1Service busiQitaoItem1Service;
    @Autowired
    private IBusiQitaoItem2Service busiQitaoItem2Service;
    @Autowired
    private IBusiStockService busiStockService;
    @Autowired
    private IBaseGoodsTransportStorService transportStorService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBaseGoodsService goodsService;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBusiQtResourcePlanService busiQtResourcePlanService;
    @Autowired
    private IBaseContainerService containerService;
    @Autowired
    private ISysDictService dictService;
    @Autowired
    public RedisUtil redisUtil;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    /**
     * 分页列表查询
     *
     * @param busiQitaoMain
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "齐套-分页列表查询")
    @ApiOperation(value = "齐套-分页列表查询", notes = "齐套-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(BusiQitaoMain busiQitaoMain,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<BusiQitaoMain> queryWrapper = QueryGenerator.initQueryWrapper(busiQitaoMain, req.getParameterMap());
        Page<BusiQitaoMain> page = new Page<BusiQitaoMain>(pageNo, pageSize);
        IPage<BusiQitaoMain> pageList = busiQitaoMainService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param busiQitaoMainPage
     * @return
     */
    @AutoLog(value = "齐套-添加")
    @ApiOperation(value = "齐套-添加", notes = "齐套-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody BusiQitaoMainPage busiQitaoMainPage) {
        BusiQitaoMain busiQitaoMain = new BusiQitaoMain();
        BeanUtils.copyProperties(busiQitaoMainPage, busiQitaoMain);
        busiQitaoMainService.saveMain(busiQitaoMain, busiQitaoMainPage.getBusiQitaoItem1List(), busiQitaoMainPage.getBusiQitaoItem2List());
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param busiQitaoMainPage
     * @return
     */
    @AutoLog(value = "齐套-编辑")
    @ApiOperation(value = "齐套-编辑", notes = "齐套-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody BusiQitaoMainPage busiQitaoMainPage) {
        BusiQitaoMain busiQitaoMain = new BusiQitaoMain();
        BeanUtils.copyProperties(busiQitaoMainPage, busiQitaoMain);
        BusiQitaoMain busiQitaoMainEntity = busiQitaoMainService.getById(busiQitaoMain.getId());
        if (busiQitaoMainEntity == null) {
            return Result.error("C052(01):齐套-编辑,未找到对应数据");
        }
        busiQitaoMainService.updateMain(busiQitaoMain, busiQitaoMainPage.getBusiQitaoItem1List(), busiQitaoMainPage.getBusiQitaoItem2List());
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "齐套-通过id删除")
    @ApiOperation(value = "齐套-通过id删除", notes = "齐套-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        busiQitaoMainService.delMain(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "齐套-批量删除")
    @ApiOperation(value = "齐套-批量删除", notes = "齐套-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.busiQitaoMainService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "齐套-通过id查询")
    @ApiOperation(value = "齐套-通过id查询", notes = "齐套-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        BusiQitaoMain busiQitaoMain = busiQitaoMainService.getById(id);
        if (busiQitaoMain == null) {
            return Result.error("C052(02):齐套-通过id查询,未找到对应数据");
        }
        return Result.OK(busiQitaoMain);

    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "需求详情-通过主表ID查询")
    @ApiOperation(value = "需求详情-通过主表ID查询", notes = "需求详情-通过主表ID查询")
    @GetMapping(value = "/queryBusiQitaoItem1ByMainId")
    public Result<?> queryBusiQitaoItem1ListByMainId(@RequestParam(name = "id", required = true) String id,
                                                     @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                     @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        BusiQitaoMain busiQitaoMain = busiQitaoMainService.getById(id);

        Page<BusiQitaoItem1> page = new Page<>(pageNo,pageSize);
        LambdaQueryWrapper<BusiQitaoItem1> qwItem1 = new LambdaQueryWrapper<>();
        qwItem1.eq(BusiQitaoItem1::getQtmNo,busiQitaoMain.getQtmNo());
        page = busiQitaoItem1Service.page(page, qwItem1);
        return Result.OK(page);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "齐套资源计划表-通过主表ID查询")
    @ApiOperation(value="齐套资源计划表-通过主表ID查询", notes="齐套资源计划表-通过主表ID查询")
    @GetMapping(value = "/queryBusiQtResourcePlanByMainId")
    public Result<?> queryBusiQtResourcePlanListByMainId(@RequestParam(name="id",required=true) String id,
                                                         @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                         @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        BusiQitaoMain busiQitaoMain = busiQitaoMainService.getById(id);

        Page<BusiQtResourcePlan> page = new Page<>(pageNo,pageSize);
        LambdaQueryWrapper<BusiQtResourcePlan> qwRe = new LambdaQueryWrapper<>();
        qwRe.eq(BusiQtResourcePlan::getQtmno,busiQitaoMain.getQtmNo());
        page = busiQtResourcePlanService.page(page, qwRe);
        return Result.OK(page);
    }
    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "齐套详情-通过主表ID查询")
    @ApiOperation(value = "齐套详情-通过主表ID查询", notes = "齐套详情-通过主表ID查询")
    @GetMapping(value = "/queryBusiQitaoItem2ByMainId")
    public Result<?> queryBusiQitaoItem2ListByMainId(@RequestParam(name = "id", required = true) String id,
                                                     @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                     @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        BusiQitaoMain busiQitaoMain = busiQitaoMainService.getById(id);

        Page<BusiQitaoItem2> page = new Page<>(pageNo,pageSize);
        LambdaQueryWrapper<BusiQitaoItem2> qwItem2 = new LambdaQueryWrapper<>();
        qwItem2.eq(BusiQitaoItem2::getQtmNo,busiQitaoMain.getQtmNo());
        page = busiQitaoItem2Service.page(page, qwItem2);
        return Result.OK(page);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param busiQitaoMain
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiQitaoMain busiQitaoMain) {
        // Step.1 组装查询条件查询数据
        QueryWrapper<BusiQitaoMain> queryWrapper = QueryGenerator.initQueryWrapper(busiQitaoMain, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        //Step.2 获取导出数据
        List<BusiQitaoMain> queryList = busiQitaoMainService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<BusiQitaoMain> busiQitaoMainList = new ArrayList<BusiQitaoMain>();
        if (oConvertUtils.isEmpty(selections)) {
            busiQitaoMainList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            busiQitaoMainList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        }

        // Step.3 组装pageList
        List<BusiQitaoMainPage> pageList = new ArrayList<BusiQitaoMainPage>();
        for (BusiQitaoMain main : busiQitaoMainList) {
            BusiQitaoMainPage vo = new BusiQitaoMainPage();
            BeanUtils.copyProperties(main, vo);
            List<BusiQitaoItem1> busiQitaoItem1List = busiQitaoItem1Service.selectByMainId(main.getQtmNo());
            vo.setBusiQitaoItem1List(busiQitaoItem1List);
            List<BusiQitaoItem2> busiQitaoItem2List = busiQitaoItem2Service.selectByMainId(main.getQtmNo());
            vo.setBusiQitaoItem2List(busiQitaoItem2List);
            List<BusiQtResourcePlan> busiQtResourcePlanList = busiQtResourcePlanService.selectByMainId(main.getQtmNo());
            vo.setBusiQtResourcePlanList(busiQtResourcePlanList);
            pageList.add(vo);
        }

        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "齐套列表");
        mv.addObject(NormalExcelConstants.CLASS, BusiQitaoMainPage.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("齐套数据", "导出人:" + sysUser.getRealname(), "齐套"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }

    /**
     * 齐套计算
     *
     * @param request
     * @param busiQitaoMain
     */
    @RequestMapping(value = "/qitaojisuan")
    public Result<?> qitaojisuan(HttpServletRequest request, BusiQitaoMain busiQitaoMain) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String qttype = request.getParameter("type");
        if (redisUtil.hasKey(REDIS_QITAOJISUAN)) {
            int jisuancishu = 0;
            try {
                jisuancishu = Integer.parseInt(redisUtil.get("qitaojisuan-cs").toString());
                jisuancishu = jisuancishu + 1;
                redisUtil.set("qitaojisuan-cs", jisuancishu);
                if (jisuancishu == 4) {
                    redisUtil.removeAll(REDIS_QITAOJISUAN);
                    return Result.error("C052(03):齐套计算,再点击一次试试");

                }
            } catch (Exception e) {
                redisUtil.set("qitaojisuan-cs", 1);
                e.printStackTrace();
            }

            return Result.error("C052(04):齐套计算只允许单人计算,当前计算人:%s" , redisUtil.get(REDIS_QITAOJISUAN).toString());
        } else {
            redisUtil.set(REDIS_QITAOJISUAN, login.getUsername());
            redisUtil.expire(REDIS_QITAOJISUAN, 60 * 10);
        }
        // Step.1 组装查询条件查询数据
        QueryWrapper<BusiQitaoMain> queryWrapper = QueryGenerator.initQueryWrapper(busiQitaoMain, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        //Step.2 获取导出数据
        queryWrapper.orderByAsc("attr1");
        List<BusiQitaoMain> queryList = busiQitaoMainService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<BusiQitaoMain> busiQitaoMainList = new ArrayList<BusiQitaoMain>();
        if (oConvertUtils.isEmpty(selections)) {
            busiQitaoMainList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            busiQitaoMainList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        }

        // Step.3 计算齐套

        // 获取总库存 TASK_QTTYPE_CQ 查缺  TASK_QTTYPE_KC 库存

//		 如果查缺则按照现在逻辑
//				 如果库存 1，计算最小齐套数量 暂时计算不保存 2，根据最小齐套占用 走查缺逻辑

        List<BusiStock> list = busiStockService.getMergeStock1("","", "", "","","","","");
        Map<String, List<BusiStock>> collect = list.stream().collect(Collectors.groupingBy(item -> {
            StringBuilder sb = new StringBuilder();
            sb.append(item.getMaterialCode());
            log.info("最终合并条件：{}", sb);
            return sb.toString();
        }));
        for (BusiQitaoMain qitaoMain : busiQitaoMainList) {
            Map<String, List<BusiStock>> collecttemp = new HashMap<>();
            collecttemp.putAll(collect);
            //计算需求数量
            Double plannum = 0.00;
            if (qttype.equals(TASK_QTTYPE_KC)) {
                plannum = 1.00;
            } else {
                plannum = Double.parseDouble(qitaoMain.getPlannum());
            }
            if (plannum < 0.01) {
                updatebusiQTmai(qitaoMain, plannum);
                continue;
            }
            Double qtnummain = 0.00;
            int i = 0;
            List<BusiQitaoItem1> busiQitaoItem1List = busiQitaoItem1Service.selectByMainId(qitaoMain.getQtmNo());
            for (BusiQitaoItem1 busiQitaoItem1 : busiQitaoItem1List) {
                //齐套计算
                double omcount = 0.00;//需求数量
                double omcountwq = 0.00;
                double omcountok = 0.00;
                double omcountsave = 0.00;
                String qtStatus = "";
                omcount = Double.parseDouble(busiQitaoItem1.getUnitNum()) * plannum;
                omcountwq = omcount;
                String stockkey = busiQitaoItem1.getMaterialCode();
                List<BusiStock> listrun = collect.get(stockkey);
                if (CollectionUtils.isEmpty(listrun)) {
                    qtnummain = 0.00;
                    continue;
                }
                i++;
                List<BusiStock> listrunzy = new ArrayList<>();
                BusiStock listrunlasttemp = null;
                BusiStock listrunlast = null;

                boolean isqitao = false;
                for (int j = 0; j < listrun.size(); j++) {
                    BusiStock busiStock = listrun.get(j);
                    boolean isbreak = false;
                    //可用库存
                    double nowuse = 0.00;
                    double stockuseablenum = Double.parseDouble(busiStock.getUseableNum().toString());
                    nowuse = omcountwq;
                    omcountwq = nowuse - stockuseablenum;
                    if (omcountwq > 0.01) {//说明还需要下一个库存信息
                        omcountsave = stockuseablenum;
                        qtStatus = TASK_QTSTATUS_BQT;
                        listrunzy.add(busiStock);
                    } else {
                        isbreak = true;
                        omcountsave = nowuse;
                        qtStatus = TASK_QTSTATUS_QT;
                        listrunlast = busiStock;
                        listrunzy.add(busiStock);

                        BeanUtils.copyProperties(busiStock, listrunlast);
                        Double useablenum = stockuseablenum - nowuse;
                        listrunlast.setUseableNum(new BigDecimal(useablenum));

                    }
                    omcountok = omcountok + omcountsave;
                    //保存计算好的需求
                    savebusiqitaoitem2(busiQitaoItem1, busiStock, qtStatus, omcountsave);

                    //更新库存
                    if (!CollectionUtils.isEmpty(listrunzy)) {
                        for (BusiStock stock : listrunzy) {
                            listrun.remove(stock);
                        }
                    }
                    if (listrunlast != null) {
                        listrun.add(listrunlast);
                    }
                    collect.remove(stockkey);
                    if (!CollectionUtils.isEmpty(listrun)) {
                        collect.put(stockkey, listrun);
                    }
                    if (isbreak) {
                        break;
                    }
                    //更新库存
                }

                //  加上一个资源占用计划  仓位，工时，盛具  详细到每个环节
                //  更新总的资源占用情况合并每个环节的占用  仓位，工时，盛具
                //更新需求表 begin
                busiQitaoItem1.setZyNum(Double.toString(omcountok));
                Double qtnum = omcountok / Double.parseDouble(busiQitaoItem1.getUnitNum());
                if (i == 1) {
                    qtnummain = qtnum;
                } else {
                    if (qtnummain > qtnum) {
                        qtnummain = qtnum;
                    }
                }
                busiQitaoItem1.setQtNum(Double.toString(qtnum));
                busiQitaoItem1.setQtStatus(qtStatus);


                busiQitaoItem1Service.updateById(busiQitaoItem1);
                //更新需求表结束
            }

            savebusiresourcePlan(busiQitaoItem1List);
            updatebusiQTmai(qitaoMain, qtnummain);

        }
        redisUtil.removeAll(REDIS_QITAOJISUAN);
        return Result.OK("齐套计算完成，请导出查询结果");
    }

    private void savebusiresourcePlan(List<BusiQitaoItem1> list1) {

        List<BusiQtResourcePlan> list = new ArrayList<>();


        LambdaQueryWrapper<BaseGoodsTransportStor> qwTra = new LambdaQueryWrapper<>();
        qwTra.in(BaseGoodsTransportStor::getStorTypeNo, "300","600", BASE_STORETYPE_JIPEI, "900", BASE_STORETYPE_XIANBIAN);
        qwTra.orderByAsc(BaseGoodsTransportStor::getStorTypeNo);
        List<BaseGoodsTransportStor> tras = transportStorService.list(qwTra);
        Map<String, List<BaseGoodsTransportStor>> goodsMap = tras.stream().collect(Collectors.groupingBy(BaseGoodsTransportStor::getMaterialCode, Collectors.toList()));

        BusiQitaoItem1 item1 = list1.get(0);

        LambdaQueryWrapper<BusiQtResourcePlan> qwPlan = new LambdaQueryWrapper<>();
        qwPlan.eq(BusiQtResourcePlan::getQtmno,item1.getQtmNo());
        busiQtResourcePlanService.remove(qwPlan);

        BaseGoods goods1 = goodsService.getByGoodsNo(item1.getMaterialCode());

        LambdaQueryWrapper<BaseGoods> qwGoods = new LambdaQueryWrapper<>();
        qwGoods.eq(BaseGoods::getWarehouseCode,goods1.getWarehouseCode());
        List<BaseGoods> goodss = goodsService.list();
        Map<String, List<BaseGoods>> goodMap = goodss.stream().collect(Collectors.groupingBy(BaseGoods::getMaterialCode, Collectors.toList()));

        List<BaseContainer> containers = containerService.list();
        Map<String, List<BaseContainer>> conMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(containers)){
            conMap = containers.stream().collect(Collectors.groupingBy(BaseContainer::getContainerType, Collectors.toList()));
        }

        String defaultUnit = "";

        for (BusiQitaoItem1 busiQitaoItem1 : list1) {
            BigDecimal planNum = new BigDecimal(busiQitaoItem1.getTotalNum());
            String materialCode = busiQitaoItem1.getMaterialCode();
            String materialName = busiQitaoItem1.getMaterialName();
            String supplierCode = busiQitaoItem1.getSupplierCode();
            String supplierName = busiQitaoItem1.getSupplierName();

            List<BaseGoods> baseGoods = goodMap.get(materialCode);

            if (CollectionUtils.isEmpty(baseGoods)){
                continue;
            }
            BaseGoods goods = baseGoods.get(0);
            if (goods == null) {
                continue;
            }
            String goodsType = goods.getGoodsType();
            String warehouseCode = goods.getWarehouseCode();
            if (StringUtils.isEmpty(defaultUnit)) {
                defaultUnit = wmsBuisUtil.getDefaultUnit(warehouseCode);
            }
            // 1拿到物料发料后的所有运输节点
            // 2拿到物料每个任务类型对应的工时配置
            // 3开始计算
            List<BaseGoodsTransportStor> baseGoodsTransportStors = goodsMap.get(materialCode);
            if (CollectionUtils.isEmpty(baseGoodsTransportStors)){
                continue;
            }
            Map<Integer, List<BaseGoodsTransportStor>> listMap = baseGoodsTransportStors.stream().collect(Collectors.groupingBy(item -> Integer.parseInt(item.getStorTypeNo()), Collectors.toList()));
            TreeMap<Integer, List<BaseGoodsTransportStor>> treeMap = new TreeMap<>(listMap);

            BaseGoodsTransportStor preTra = null;

            Double cwNum = 0.00;
            Double gsNum = 0.00;
            Double sjNum = 0.00;
            for (Map.Entry<Integer, List<BaseGoodsTransportStor>> entry : treeMap.entrySet()) {
                BaseGoodsTransportStor tra = entry.getValue().get(0);
                Integer tarType = entry.getKey();

                String transportName1 = tra.getTransportName1();
                BigDecimal transportNum1 = new BigDecimal(tra.getTransportNum1());
                BigDecimal divide = planNum.divide(transportNum1, BigDecimal.ROUND_UP, RoundingMode.UP);
                // 这里判断是否换装  换装的才生成计划
                if (preTra == null || !preTra.getTransportName1().equals(transportName1)) {

                    List<BaseContainer> baseContainers = conMap.get(transportName1);

                    String lb = "";
                    String lbName = "";
                    if (!CollectionUtils.isEmpty(baseContainers)){
                        BaseContainer container = baseContainers.get(0);
                        lb = container.getContainerLb();
                        lbName = dictService.queryDictTextByKey(CommonConstant.BASE_DICT_CONTAINER_LB,lb);
                    }

                    sjNum = sjNum + divide.doubleValue();

                    log.info("生成盛具计划数据开始==>>物料对应装运信息：{}", tra);
                    BusiQtResourcePlan plan = new BusiQtResourcePlan();
                    plan.setResourcetype(RESOURCE_TYPE_SJ);
                    plan.setResourcename(transportName1);
                    plan.setPlannum(divide.toString());
                    plan.setQtstatus(busiQitaoItem1.getQtStatus());
                    plan.setQtmno(busiQitaoItem1.getQtmNo());
                    plan.setGoodsno(materialCode);
                    plan.setGoodsname(materialName);
                    plan.setSuplycode(supplierCode);
                    plan.setSuplyname(supplierName);
                    plan.setGoodsType(goodsType);
                    plan.setStorTypeNo(tra.getStorTypeNo());
                    plan.setAttr1(lbName);
                    list.add(plan);
                }

                if (tarType == 300){
                    continue;
                }

                // 仓位数量 仓位占用
                BigDecimal num = divide;
                cwNum = cwNum + num.doubleValue();
                BusiQtResourcePlan plan = new BusiQtResourcePlan();
                plan.setResourcetype(RESOURCE_TYPE_CW);
                plan.setResourcename(tarType+"");
                plan.setPlannum(num.toString());
                plan.setQtstatus(busiQitaoItem1.getQtStatus());
                plan.setQtmno(busiQitaoItem1.getQtmNo());
                plan.setGoodsno(materialCode);
                plan.setGoodsname(materialName);
                plan.setSuplycode(supplierCode);
                plan.setSuplyname(supplierName);
                plan.setGoodsType(goodsType);
                plan.setStorTypeNo(tra.getStorTypeNo());
                list.add(plan);

                // 工时数量 工时占用
                if (preTra == null) {

                    BaseWorkTime workTime = wmsRedisUtil.queryWorkTime(materialCode, goodsType, TASK_TYPE_FALIAO);
                    if (workTime == null) {
                        continue;
                    }
                    log.info("任务总数量:{}", planNum);
                    // 每工时能做的基础数量
                    BigDecimal hourNum = workTime.getStandardHour();
                    // 根据计划数量计算工时数量
                    BigDecimal divide1 = planNum.divide(hourNum, BigDecimal.ROUND_CEILING, RoundingMode.DOWN);
                    long time = WmsUtil.computeWorkHours(defaultUnit, divide1);
                    // 操作类型

                    gsNum = gsNum + time;

                    String flowType = workTime.getFlowType();
                    BusiQtResourcePlan plan1 = new BusiQtResourcePlan();
                    plan1.setResourcetype(RESOURCE_TYPE_GS);
                    plan1.setResourcename(flowType);
                    plan1.setPlannum(time + "");
                    plan1.setQtstatus(busiQitaoItem1.getQtStatus());
                    plan1.setQtmno(busiQitaoItem1.getQtmNo());
                    plan1.setGoodsno(materialCode);
                    plan1.setGoodsname(materialName);
                    plan1.setSuplycode(supplierCode);
                    plan1.setSuplyname(supplierName);
                    plan1.setGoodsType(goodsType);
                    plan1.setStorTypeNo(tra.getStorTypeNo());
                    list.add(plan1);
                }

                ConfStorType confStorType = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", warehouseCode, tarType+"", null, null, null, null, null, null, null, null);
                if (confStorType == null) {
                    continue;
                }
                BaseWorkTime workTime = (BaseWorkTime) wmsRedisUtil.queryConfTableType("base_work_time", materialCode, goodsType, confStorType.getOmTaskType(), null, null, null, null, null, null, null);
                if (workTime == null) {
                    continue;
                }
                log.info("任务总数量:{}", planNum);
                // 每工时能做的基础数量
                BigDecimal hourNum = workTime.getStandardHour();
                // 根据计划数量计算工时数量
                BigDecimal divide1 = planNum.divide(hourNum, BigDecimal.ROUND_CEILING, RoundingMode.DOWN);
                long time = WmsUtil.computeWorkHours(defaultUnit, divide1);
                // 操作类型

                gsNum = gsNum + time;

                String flowType = workTime.getFlowType();
                BusiQtResourcePlan plan1 = new BusiQtResourcePlan();
                plan1.setResourcetype(RESOURCE_TYPE_GS);
                plan1.setResourcename(flowType);
                plan1.setPlannum(time + "");
                plan1.setQtstatus(busiQitaoItem1.getQtStatus());
                plan1.setQtmno(busiQitaoItem1.getQtmNo());
                plan1.setGoodsno(materialCode);
                plan1.setGoodsname(materialName);
                plan1.setSuplycode(supplierCode);
                plan1.setSuplyname(supplierName);
                plan1.setGoodsType(goodsType);
                plan1.setStorTypeNo(tra.getStorTypeNo());
                list.add(plan1);

                preTra = tra;
            }

            busiQitaoItem1.setCwNum(cwNum + "");
            busiQitaoItem1.setGsNum(gsNum + "");
            busiQitaoItem1.setSjNum(sjNum + "");
            busiQitaoItem1Service.updateById(busiQitaoItem1);
        }

		busiQtResourcePlanService.saveBatch(list);
    }

    public void updatebusiQTmai(BusiQitaoMain qitaoMain, double qtnummain) {
        qitaoMain.setQtnum(Double.toString(qtnummain));
        Double plannum = Double.parseDouble(qitaoMain.getPlannum());
        double bqtnum = plannum - qtnummain;
        qitaoMain.setBqtnum(Double.toString(bqtnum));
        if (bqtnum > 0.01) {
            qitaoMain.setStatus(TASK_QTSTATUS_BQT);
        } else {
            qitaoMain.setStatus(TASK_QTSTATUS_QT);
        }
        busiQitaoMainService.updateById(qitaoMain);
    }

    public Double countqtnum(BusiQitaoMain qitaoMain, Map<String, List<BusiStock>> collect) {
        Double qtnum = 0.00;
        Map<String, List<BusiStock>> collecttemp = new HashMap<>();
        collecttemp.putAll(collect);
        //计算需求数量
        Double qtnummain = 0.00;
        int i = 0;
        List<BusiQitaoItem1> busiQitaoItem1List = busiQitaoItem1Service.selectByMainId(qitaoMain.getQtmNo());
        for (BusiQitaoItem1 busiQitaoItem1 : busiQitaoItem1List) {
            //齐套计算
            double omcount = 0.00;//需求数量
            double omcountwq = 0.00;
            double omcountok = 0.00;
            double omcountsave = 0.00;
            String qtStatus = "";
            omcount = Double.parseDouble(busiQitaoItem1.getTotalNum());
            omcountwq = omcount;
            String stockkey = busiQitaoItem1.getMaterialCode();
            List<BusiStock> listrun = collecttemp.get(stockkey);
            if (CollectionUtils.isEmpty(listrun)) {
                return 0.00;
            }
            i++;
            List<BusiStock> listrunzy = new ArrayList<>();
            BusiStock listrunlast = null;
            for (int j = 0; j < listrun.size(); j++) {
                BusiStock busiStock = listrun.get(j);
                boolean isbreak = false;
                //可用库存
                double nowuse = 0.00;
                double stockuseablenum = Double.parseDouble(busiStock.getUseableNum().toString());
                nowuse = omcountwq;
                omcountwq = nowuse - stockuseablenum;
                if (omcountwq > 0.01) {//说明还需要下一个库存信息
                    omcountsave = stockuseablenum;
                    listrunzy.add(busiStock);
                } else {
                    isbreak = true;
                    omcountsave = nowuse;
                    listrunlast = busiStock;
                    listrunzy.add(busiStock);
                    BeanUtils.copyProperties(busiStock, listrunlast);
                    Double useablenum = stockuseablenum - nowuse;
                    listrunlast.setUseableNum(new BigDecimal(useablenum));
                }
                omcountok = omcountok + omcountsave;
                //保存计算好的需求
                //更新库存
                if (!CollectionUtils.isEmpty(listrunzy)) {
                    for (BusiStock stock : listrunzy) {
                        listrun.remove(stock);
                    }
                }
                if (listrunlast != null) {
                    listrun.add(listrunlast);
                }
                collecttemp.remove(stockkey);
                if (!CollectionUtils.isEmpty(listrun)) {
                    collecttemp.put(stockkey, listrun);
                }
                if (isbreak) {
                    break;
                }
                //更新库存
            }
            //更新需求表 begin
            qtnum = omcountok / Double.parseDouble(busiQitaoItem1.getUnitNum());
            if (i == 1) {
                qtnummain = qtnum;
            } else {
                if (qtnummain > qtnum) {
                    qtnummain = qtnum;
                }
            }
            //更新需求表结束
        }
        return qtnummain;
    }

    public void savebusiqitaoitem2(BusiQitaoItem1 busiQitaoItem1, BusiStock busiStock, String qtStatus, Double omcountsave) {
        BusiQitaoItem2 busiQitaoItem2 = new BusiQitaoItem2();
        busiQitaoItem2.setQtmNo(busiQitaoItem1.getQtmNo());
        busiQitaoItem2.setQtStatus(qtStatus);
        busiQitaoItem2.setMaterialCode(busiQitaoItem1.getMaterialCode());
        busiQitaoItem2.setMaterialName(busiQitaoItem1.getMaterialName());
        busiQitaoItem2.setStorTypeNo(busiStock.getStorTypeNo());
        busiQitaoItem2.setStorTypeName(busiStock.getStorTypeName());
        busiQitaoItem2.setStorageType(busiStock.getStorageType());
        busiQitaoItem2.setStorageCode(busiStock.getStorageCode());
        busiQitaoItem2.setStackNo(busiStock.getStackNo());
        busiQitaoItem2.setSupplierCode(busiQitaoItem1.getSupplierCode());
        busiQitaoItem2.setSupplierName(busiQitaoItem1.getSupplierName());
        busiQitaoItem2.setWarehouseCode(busiStock.getWarehouseCode());
        busiQitaoItem2.setStockNum(busiStock.getStockNum().toString());
        busiQitaoItem2.setUseableNum(busiStock.getUseableNum().toString());
        busiQitaoItem2.setUnitNum(busiQitaoItem1.getUnitNum());
        busiQitaoItem2.setTotalNum(busiQitaoItem1.getTotalNum());
        busiQitaoItem2.setQtNum(Double.toString(omcountsave));
        busiQitaoItem2.setUnit(busiQitaoItem1.getUnit());
        busiQitaoItem2.setXuqiuId(busiQitaoItem1.getXuqiuId());
        busiQitaoItem2Service.save(busiQitaoItem2);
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
                List<BusiQitaoMainPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiQitaoMainPage.class, params);
                for (BusiQitaoMainPage page : list) {
                    BusiQitaoMain po = new BusiQitaoMain();
                    BeanUtils.copyProperties(page, po);
                    busiQitaoMainService.saveMain(po, page.getBusiQitaoItem1List(), page.getBusiQitaoItem2List());
                }
                return Result.OK("文件导入成功！数据行数:" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C052(05):文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.OK("C052(06):文件导入失败！");
    }

}
