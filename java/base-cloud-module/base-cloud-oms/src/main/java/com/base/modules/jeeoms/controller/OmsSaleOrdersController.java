package com.base.modules.jeeoms.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.entity.*;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.*;
import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage;
import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage2;
import com.base.modules.jeeoms.upsEntity.vo.OmsSaleOrdersPage;
import com.base.modules.jeeoms.upsEntity.vo.OmsSaleOrdersimportPage;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BaseSupplyVo;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BusiImInfoVo;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BusiImPageVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.BUSI_DEFAULT_warehouseCode_100;
import static com.base.common.constant.CommonConstant.TASK_DAYPLAN_STATUS_YWC;
import static java.util.stream.Collectors.toList;

/**
 * @Description: oms_sale_orders
 * @Author: base-boot
 * @Date: 2022-06-29
 * @Version: V1.0
 */
@Api(tags = "销售订单数据")
@RestController
@RequestMapping("/jeeoms/omsSaleOrders")
@Slf4j
public class OmsSaleOrdersController {
    @Autowired
    private WmsFeign wmsFeign;

    @Autowired
    private IOmsSaleOrdersService omsSaleOrdersService;
    @Autowired
    private IOmsSaleOrdersDetailService omsSaleOrdersDetailService;
    @Autowired
    private IOmsOrderDealService omsOrderDealService;
    @Autowired
    private IOmsGoodsService omsGoodsService;
    @Autowired
    private IOmsGoodsConfigService omsGoodsConfigService;

    @Autowired
    private IBaseUserConfService baseUserConfService;

    /**
     * 分页列表查询
     *
     * @param omsSaleOrders
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "oms_sale_orders-分页列表查询")
    @ApiOperation(value = "oms_sale_orders-分页列表查询", notes = "oms_sale_orders-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(OmsSaleOrders omsSaleOrders,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<OmsSaleOrders> queryWrapper = QueryGenerator.initQueryWrapper(omsSaleOrders, req.getParameterMap());
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String workNo = login.getWorkNo();
		Result<?> result = wmsFeign.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
		BaseUserConf dataisolation = new BaseUserConf();
		if (result.getCode() == 200){
			BaseUserConf baseUserConf = JSON.parseObject(result.getResult().toString(), BaseUserConf.class);
			if (baseUserConf != null) {
				dataisolation = baseUserConf;
			}
		}
        if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())) {
            queryWrapper.in("oms_suply_code", dataisolation.getSupplyNos());
        }
        Page<OmsSaleOrders> page = new Page<OmsSaleOrders>(pageNo, pageSize);
        IPage<OmsSaleOrders> pageList = omsSaleOrdersService.page(page, queryWrapper);
        return Result.OK(pageList);
    }


    /**
     * 修改是否有误默认为E 确认为Y
     *
     * @param omsSaleOrders
     * @return
     */
    @AutoLog(value = "oms_sale_orders-修改是否有误")
    @ApiOperation(value = "oms_sale_orders-修改是否有误", notes = "oms_sale_orders-修改是否有误")
    @PostMapping(value = "/updaterightstatus")
    public Result<?> updaterightstatus(@RequestBody OmsSaleOrders omsSaleOrders) {
        OmsSaleOrders omsSaleOrders1 = omsSaleOrdersService.getById(omsSaleOrders.getId());
        List<OmsSaleOrdersDetail> omsSaleOrdersDetailList = omsSaleOrdersDetailService.selectByMainId(omsSaleOrders1.getOmsOrderCode());
        if (StringUtil.isNotEmpty(omsSaleOrders1.getOmsDocumentType())) {
            if (omsSaleOrders1.getOmsDocumentType().equals("退货")) {
                omsSaleOrdersService.createOmsBusiIm(omsSaleOrders1, omsSaleOrdersDetailList);
                return Result.OK("已生成入库预约单据");
            } else if (omsSaleOrders1.getOmsDocumentType().equals("补货")) {
                //生成出库预约
                omsSaleOrdersService.createOutReservation(omsSaleOrders1, omsSaleOrdersDetailList);
                return Result.OK("已生成出库预约单据");
            } else if (omsSaleOrders1.getOmsDocumentType().equals("换货")) {
                //生成入库预约/出库预约
                omsSaleOrdersService.createOmsBusiIm(omsSaleOrders1, omsSaleOrdersDetailList);
                omsSaleOrdersService.createOutReservation(omsSaleOrders1, omsSaleOrdersDetailList);
                return Result.OK("已生成入库预约/出库预约单据");
            }
        } else {
            omsSaleOrders.setOmsOrderStatus("操作中");
            omsSaleOrdersService.updateById(omsSaleOrders);
        }
        return Result.OK("操作成功");
    }


    /**
     * 添加
     *
     * @param omsSaleOrdersPage
     * @return
     */
    @AutoLog(value = "oms_sale_orders-添加")
    @ApiOperation(value = "oms_sale_orders-添加", notes = "oms_sale_orders-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody OmsSaleOrdersPage omsSaleOrdersPage) {
        OmsSaleOrders omsSaleOrders = new OmsSaleOrders();
        BeanUtils.copyProperties(omsSaleOrdersPage, omsSaleOrders);
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String workNo = login.getWorkNo();
		Result<?> result = wmsFeign.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
		BaseUserConf dataisolation = new BaseUserConf();
		if (result.getCode() == 200){
			BaseUserConf baseUserConf = JSON.parseObject(result.getResult().toString(), BaseUserConf.class);
			if (baseUserConf != null) {
				dataisolation = baseUserConf;
			}
		}
        if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())) {
            omsSaleOrders.setOmsSuplyCode(dataisolation.getSupplyNo());
        }
        omsSaleOrders.setConfirmStatus("N");
        omsSaleOrdersService.saveMain(omsSaleOrders, omsSaleOrdersPage.getOmsSaleOrdersDetailList());
        return Result.OK("添加成功！");
    }


    /**
     * 编辑
     *
     * @param omsSaleOrdersPage
     * @return
     */
    @AutoLog(value = "oms_sale_orders-编辑")
    @ApiOperation(value = "oms_sale_orders-编辑", notes = "oms_sale_orders-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody OmsSaleOrdersPage omsSaleOrdersPage) {
        OmsSaleOrders omsSaleOrders = new OmsSaleOrders();
        BeanUtils.copyProperties(omsSaleOrdersPage, omsSaleOrders);
        OmsSaleOrders omsSaleOrdersEntity = omsSaleOrdersService.getById(omsSaleOrders.getId());
        if (omsSaleOrdersEntity == null) {
            return Result.error("未找到对应数据");
        }
        omsSaleOrdersService.updateMain(omsSaleOrders, omsSaleOrdersPage.getOmsSaleOrdersDetailList());
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "oms_sale_orders-通过id删除")
    @ApiOperation(value = "oms_sale_orders-通过id删除", notes = "oms_sale_orders-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        omsSaleOrdersService.delMain(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "oms_sale_orders-批量删除")
    @ApiOperation(value = "oms_sale_orders-批量删除", notes = "oms_sale_orders-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.omsSaleOrdersService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }


    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "oms_sale_orders-通过id查询")
    @ApiOperation(value = "oms_sale_orders-通过id查询", notes = "oms_sale_orders-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        OmsSaleOrders omsSaleOrders = omsSaleOrdersService.getById(id);
        if (omsSaleOrders == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(omsSaleOrders);

    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "oms_sale_orders_detail通过主表ID查询")
    @ApiOperation(value = "oms_sale_orders_detail主表ID查询", notes = "oms_sale_orders_detail-通主表ID查询")
    @GetMapping(value = "/queryOmsSaleOrdersDetailByMainId")
    public Result<?> queryOmsSaleOrdersDetailListByMainId(@RequestParam(name = "id", required = true) String id) {
        OmsSaleOrders byId = omsSaleOrdersService.getById(id);
        List<OmsSaleOrdersDetail> omsSaleOrdersDetailList = omsSaleOrdersDetailService.selectByMainId(byId.getOmsOrderCode());
        return Result.OK(omsSaleOrdersDetailList);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param omsSaleOrders
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsSaleOrders omsSaleOrders) {
        // Step.1 组装查询条件查询数据
        QueryWrapper<OmsSaleOrders> queryWrapper = QueryGenerator.initQueryWrapper(omsSaleOrders, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        //Step.2 获取导出数据
        List<OmsSaleOrders> queryList = omsSaleOrdersService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<OmsSaleOrders> omsSaleOrdersList = new ArrayList<OmsSaleOrders>();
        if (oConvertUtils.isEmpty(selections)) {
            omsSaleOrdersList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            omsSaleOrdersList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(toList());
        }

        // Step.3 组装pageList
        List<OmsSaleOrdersPage> pageList = new ArrayList<OmsSaleOrdersPage>();
        for (OmsSaleOrders main : omsSaleOrdersList) {
            OmsSaleOrdersPage vo = new OmsSaleOrdersPage();
            BeanUtils.copyProperties(main, vo);
            List<OmsSaleOrdersDetail> omsSaleOrdersDetailList = omsSaleOrdersDetailService.selectByMainId(main.getOmsOrderCode());
            vo.setOmsSaleOrdersDetailList(omsSaleOrdersDetailList);
            pageList.add(vo);
        }

        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "oms_sale_orders列表");
        mv.addObject(NormalExcelConstants.CLASS, OmsSaleOrdersPage.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("销售订单数据", "导出人:" + sysUser.getRealname(), "销售订单数据"));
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
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            MultipartFile file = entity.getValue();// 获取上传文件对象
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            try {
                //List<OmsSaleOrdersPage> list = ExcelImportUtil.importExcel(file.getInputStream(), OmsSaleOrdersPage.class, params);
//                for (OmsSaleOrdersPage page : list) {
//                    OmsSaleOrders po = new OmsSaleOrders();
//                    BeanUtils.copyProperties(page, po);
//                    omsSaleOrdersService.saveMain(po, page.getOmsSaleOrdersDetailList());
//                }

                //			    根据EXCEL整导入的两个VO
//              0，判断数据合法性（0，检查必输字段是否为空，1，数据在系统是否存在，仓库，电商平台，物料；2，三方订单号是否已经导入）
//			    1，去重，根据订单号               用类似的方法  dayPlans = pageList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
//              2，循环去重的list，组装为OmsSaleOrdersPage
//				3，omsSaleOrdersService.saveMain
// TODO: 2023/2/6 lyd
                List<OmsSaleOrdersimportPage> list = ExcelImportUtil.importExcel(file.getInputStream(), OmsSaleOrdersimportPage.class, params);
                List<String> FieldJudgment = new ArrayList<>();
                Collections.addAll(FieldJudgment, "warehouseCode", "omsCommercePlatform", "omsThirdpartyorderCode",
                                  "omsOrderTime","omsReceiverName","omsReceiverPhone","omsReceiverCountry","omsReceiverProvince",
                                  "omsReceiverCity","omsReceiverArea","omsReceiverAddr","omsGoodsCode","omsBuyorderNumber");
                list = list.stream().filter(item -> item.getOmsThirdpartyorderCode()!=null).collect(Collectors.toList());
                List<OmsSaleOrdersimportPage> list2 = list.stream()
                        .collect(Collectors.collectingAndThen(
                                Collectors.toCollection(() -> new TreeSet<>(
                                        Comparator.comparing(o -> o.getOmsThirdpartyorderCode()))), ArrayList::new));
                for (OmsSaleOrdersimportPage pageqc : list2) {
                    //查询供应商
                    Result<?> result = wmsFeign.listbaseSupply(loginUser.getSupplierCodes());
                    BaseSupplyVo baseSupplyVo = new BaseSupplyVo();
                    if (result.getCode()==200){
                        baseSupplyVo = JSON.parseObject(result.getResult().toString(), BaseSupplyVo.class);
                    }
                    if(baseSupplyVo == null){
                        throw  new JeecgBootException("供应商不存在");
                    }
                    //主表
                    OmsSaleOrders po = new OmsSaleOrders();
                    //子表集合
                    List<OmsSaleOrdersDetail> listDetail = new ArrayList<>();
                    BeanUtils.copyProperties(pageqc, po);
                    po.setOmsSuplyCode(baseSupplyVo.getSupplyNo());
                    po.setOmsOrderType("01");
                    for (OmsSaleOrdersimportPage page : list) {
                        List<String> list1 = omsSaleOrdersService.checkObjFieldIsNull(page, FieldJudgment);
                        if(CollectionUtil.isEmpty(list1)){
                            if(pageqc.getOmsThirdpartyorderCode().equals(page.getOmsThirdpartyorderCode())){
                                ConfWhs confWhs = new ConfWhs();
                                //查询仓库
                                Result<?> result2 = wmsFeign.listConfWh(pageqc.getWarehouseCode());
                                if (result.getCode()==200){
                                    confWhs = JSON.parseObject(result.getResult().toString(), ConfWhs.class);
                                }
                                if(confWhs == null){
                                    throw  new JeecgBootException("仓库不存在");
                                }
                                //查询物料
                                LambdaQueryWrapper<OmsGoods> qw = new LambdaQueryWrapper<>();
                                qw.eq(OmsGoods::getOmsGoodsCode,page.getOmsGoodsCode());
                                qw.eq(OmsGoods::getOmsSuplyCode,baseSupplyVo.getSupplyNo());
                                OmsGoods omsGoods = omsGoodsService.getOne(qw,false);
                                if(omsGoods == null){
                                    throw  new JeecgBootException("物料不存在");
                                }
                                OmsSaleOrdersDetail omsSaleOrdersDetail = new OmsSaleOrdersDetail();
                                BeanUtils.copyProperties(page, omsSaleOrdersDetail);
                                omsSaleOrdersDetail.setOmsGoodsName(omsGoods.getOmsGoodsName());
                                omsSaleOrdersDetail.setOmsGoodsUnit(omsGoods.getOmsGoodsUnit());
                                listDetail.add(omsSaleOrdersDetail);
                            }
                        }else {
                            throw new JeecgBootException("字段不能为空"+list1.toString());
                        }
                    }
                    omsSaleOrdersService.saveMain(po, listDetail);
                }
                return Result.OK("文件导入成功！数据行数:" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("文件导入失败:" + e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.OK("文件导入失败！");
    }

    /**
     * excel模板下载
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/downloadExcel", method = RequestMethod.GET)
    public ModelAndView downloadExcel(HttpServletRequest request, HttpServletResponse response) {
        // Step.4 AutoPoi 导出Excel
        List<OmsSaleOrdersPage> pageList = new ArrayList<OmsSaleOrdersPage>();
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "销售订单列表");
        mv.addObject(NormalExcelConstants.CLASS, OmsSaleOrdersimportPage.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("销售订单数据","销售订单数据"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }

    /**
     * 手动拆单
     *
     * @return
     */
    @AutoLog(value = "手动拆单")
    @ApiOperation(value = "手动拆单", notes = "手动拆单")
    @PostMapping(value = "/splitOrder")
    public Result<?> splitOrder(@RequestBody OmsOrderDealPage2 omsOrderDealPages) {
        System.out.println(omsOrderDealPages);
        List<OmsOrderDealPage> dealPages = new ArrayList<>();

        //判断属性是否为空
        Map<String, OmsOrderDealPage> map = omsSaleOrdersService.orderNotNull(omsOrderDealPages);

        if (map.isEmpty()) {
            throw new JeecgBootException("map为空");
        } else {
            for (Map.Entry<String, OmsOrderDealPage> m : map.entrySet()) {
                dealPages.add(m.getValue());
            }
        }
        for (OmsOrderDealPage omsOrderDealPage : dealPages) {
            List<OmsOrderDealDetail> omsOrderDealDetails = omsOrderDealPage.getOmsOrderDealDetailList();
            OmsOrderDealDetail omsOrderDealDetail = new OmsOrderDealDetail();
            if (CollectionUtil.isNotEmpty(omsOrderDealDetails)) {
                omsOrderDealDetail = omsOrderDealDetails.get(0);
            }
            OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
            BeanUtil.copyProperties(omsOrderDealPage, omsOrderDeal);
            omsOrderDeal.setId("");
            omsOrderDeal.setOmsShipmentsStatus("待发货");
            OmsSaleOrders omsSaleOrders = omsSaleOrdersService.lambdaQuery().eq(OmsSaleOrders::getOmsOrderCode, omsOrderDealDetail.getOmsOrderCode()).one();
            omsOrderDeal.setOmsOriginalorderNumber(omsSaleOrders.getOmsOrderCode());
            omsOrderDeal.setOmsOrderType("02");
            omsOrderDealService.saveMain(omsOrderDeal, omsOrderDealDetails);
            omsSaleOrders.setOmsRightStatus("I");
            omsSaleOrders.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
            omsSaleOrdersService.updateById(omsSaleOrders);
        }
        return Result.OK("添加成功");
    }

    /**
     * 不拆单生成出库预约
     *
     * @param id
     * @return
     */
    @AutoLog(value = "不拆单生成出库预约")
    @ApiOperation(value = "不拆单生成出库预约", notes = "不拆单生成出库预约")
    @GetMapping(value = "/generateOutbound")
    public Result<?> generateOutbound(@RequestParam(name = "id", required = true) String id) {
        OmsSaleOrders omsSaleOrders = omsSaleOrdersService.getById(id);
        List<OmsSaleOrdersDetail> omsSaleOrdersDetailList = omsSaleOrdersDetailService.selectByMainId(omsSaleOrders.getOmsOrderCode());
        omsSaleOrdersService.createOutReservation(omsSaleOrders, omsSaleOrdersDetailList);
        return Result.OK("操作成功");
    }

    /**
     * 自动拆单合单接口配置成定时任务，该接口舍弃
     *
     * @return
     */
    @AutoLog(value = "自动拆单合单接口配置成定时任务")
    @ApiOperation(value = "自动拆单合单接口配置成定时任务", notes = "自动拆单合单接口配置成定时任务")
    @GetMapping(value = "/autosplitOrder")
    public Result<?> autosplitOrders() {
        List<OmsSaleOrders> omsSaleOrders = omsSaleOrdersService.lambdaQuery().eq(OmsSaleOrders::getOmsRightStatus, "Y").list();
        Assert.notEmpty(omsSaleOrders, "不存在可拆的单据");
        for (OmsSaleOrders omsSaleOrder : omsSaleOrders) {
            List<OmsSaleOrdersDetail> ordersDetails = omsSaleOrdersDetailService.selectByMainId(omsSaleOrder.getOmsOrderCode());
            Assert.notEmpty(ordersDetails, "不存在可拆的行项目");
            //一单全部的

            List<String> ordersDetails1 = new ArrayList<>();
            List<OmsSaleOrdersDetail> ordersDetails3 = new ArrayList<>();
            for (OmsSaleOrdersDetail ordersDetail : ordersDetails) {
                //单个包裹的
                List<OmsSaleOrdersDetail> ordersDetails2 = new ArrayList<>();
                List<OmsGoodsConfig> omsGoodsConfigs = omsGoodsConfigService.selectByMainId(ordersDetail.getOmsGoodsCode());
                if (CollectionUtil.isEmpty(omsGoodsConfigs)) {
                    //拆单不管数量
                    ordersDetails3.add(ordersDetail);
                }
                if (CollectionUtil.isNotEmpty(omsGoodsConfigs) && omsGoodsConfigs.size() == 1) {
                    //单个拆单管数量
                    ordersDetail.setBusi(omsGoodsConfigs.get(0).getOmsGoodsNum());
                    ordersDetails2.add(ordersDetail);
                }
                if (CollectionUtil.isNotEmpty(omsGoodsConfigs) && omsGoodsConfigs.size() > 1) {
                    for (OmsSaleOrdersDetail detail : ordersDetails) {
                        for (OmsGoodsConfig omsGoodsConfig : omsGoodsConfigs) {
                            if (detail.getOmsGoodsCode().equals(omsGoodsConfig.getOmsGoodsConfigCode())) {
                                detail.setBusi(omsGoodsConfig.getOmsGoodsNum());
                                ordersDetails2.add(detail);
                            }
                        }
                    }
                }
                if (CollectionUtil.isNotEmpty(ordersDetails2)) {
                    Integer index = -1;
                    for (String s : ordersDetails1) {
                        String s1 = JSON.toJSONString(ordersDetails2);
                        if (s.equals(s1)) {
                            index++;
                        }
                    }
                    if (index == -1) {
                        String s1 = JSON.toJSONString(ordersDetails2);
                        ordersDetails1.add(s1);
                    }
                }
            }
            List<List<OmsSaleOrdersDetail>> omsSaleOrdersDetails = new ArrayList<>();
            for (String s : ordersDetails1) {
                List<OmsSaleOrdersDetail> details = new ArrayList<>();
                List<OmsSaleOrdersDetail> omsSaleOrdersDetails1 = JSONObject.parseArray(s, OmsSaleOrdersDetail.class);
                for (OmsSaleOrdersDetail omsSaleOrdersDetail : omsSaleOrdersDetails1) {
                    details.add(omsSaleOrdersDetail);
                }
                omsSaleOrdersDetails.add(details);
            }
            if (CollectionUtil.isNotEmpty(ordersDetails3)) {
                omsSaleOrdersDetails.add(ordersDetails3);
            }
            for (List<OmsSaleOrdersDetail> omsSaleOrdersDetail : omsSaleOrdersDetails) {
                if (omsSaleOrdersDetail.size() > 1) {
                    //单个按照数量包装
                    Map<String, Integer> map1 = new HashMap<>();
                    List<Integer> list1 = new ArrayList<>();
                    for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                        BigDecimal omsBuyorderNumber1 = new BigDecimal(ordersDetail.getOmsBuyorderNumber());
                        BigDecimal omsGoodsNum1 = new BigDecimal(ordersDetail.getBusi());
                        //向下取整（下单数量/拆合数量）
                        BigDecimal[] res = omsBuyorderNumber1.divideAndRemainder(omsGoodsNum1);
                        //商
                        BigDecimal re1 = res[0];
                        //余数
                        BigDecimal re2 = res[1];
                        map1.put(ordersDetail.getOmsGoodsCode(), Convert.toInt(re2));
                        list1.add(Convert.toInt(re1));
                    }
                    Integer min = Collections.min(list1);
                    for (int i = 0; i < min; i++) {
                        OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
                        BeanUtil.copyProperties(omsSaleOrder, omsOrderDeal);
                        omsOrderDeal.setId("");
                        omsOrderDeal.setOmsOrderCode("");
                        List<OmsOrderDealDetail> dealDetails = new ArrayList<>();
                        for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                            OmsOrderDealDetail omsOrderDealDetail = new OmsOrderDealDetail();
                            BeanUtil.copyProperties(ordersDetail, omsOrderDealDetail);
                            omsOrderDealDetail.setId("");
                            omsOrderDealDetail.setOmsBuyorderNumber(ordersDetail.getBusi());
                            omsOrderDealDetail.setOmsOrderCode("");
                            dealDetails.add(omsOrderDealDetail);
                        }
                        omsOrderDealService.saveMain(omsOrderDeal, dealDetails);

                        omsSaleOrder.setOmsRightStatus("I");
                        omsSaleOrder.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
                        omsSaleOrdersService.updateById(omsSaleOrder);
                    }
                    for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                        Integer integer = map1.get(ordersDetail.getOmsGoodsCode());
                        String omsBuyorderNumber = ordersDetail.getOmsBuyorderNumber();
                        String busi = ordersDetail.getBusi();
                        BigDecimal mul = NumberUtil.mul(min.toString(), busi);
                        BigDecimal sub = NumberUtil.sub(omsBuyorderNumber, Convert.toStr(mul));
                        if (sub.compareTo(new BigDecimal(0)) == 1) {
                            OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
                            BeanUtil.copyProperties(omsSaleOrder, omsOrderDeal);
                            omsOrderDeal.setId("");
                            omsOrderDeal.setOmsOrderCode("");
                            List<OmsOrderDealDetail> dealDetails = new ArrayList<>();
                            OmsOrderDealDetail omsOrderDealDetail = new OmsOrderDealDetail();
                            BeanUtil.copyProperties(ordersDetail, omsOrderDealDetail);
                            omsOrderDealDetail.setId("");
                            omsOrderDealDetail.setOmsBuyorderNumber(sub.toString());
                            omsOrderDealDetail.setOmsOrderCode("");
                            dealDetails.add(omsOrderDealDetail);
                            omsOrderDealService.saveMain(omsOrderDeal, dealDetails);

                            omsSaleOrder.setOmsRightStatus("I");
                            omsSaleOrder.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
                            omsSaleOrdersService.updateById(omsSaleOrder);
                        }
                    }
                }

                if (omsSaleOrdersDetail.size() == 1 && StringUtil.isNotEmpty(omsSaleOrdersDetail.get(0).getBusi())) {
                    //单个按照数量包装
                    Map<String, Integer> map1 = new HashMap<>();
                    List<Integer> list1 = new ArrayList<>();
                    for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                        BigDecimal omsBuyorderNumber1 = new BigDecimal(ordersDetail.getOmsBuyorderNumber());
                        BigDecimal omsGoodsNum1 = new BigDecimal(ordersDetail.getBusi());
                        //向下取整（下单数量/拆合数量）
                        BigDecimal[] res = omsBuyorderNumber1.divideAndRemainder(omsGoodsNum1);
                        //商
                        BigDecimal re1 = res[0];
                        //余数
                        BigDecimal re2 = res[1];
                        map1.put(ordersDetail.getOmsGoodsCode(), Convert.toInt(re2));
                        list1.add(Convert.toInt(re1));
                    }

                    Integer min = Collections.min(list1);
                    for (int i = 0; i < min; i++) {
                        OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
                        BeanUtil.copyProperties(omsSaleOrder, omsOrderDeal);
                        omsOrderDeal.setId("");
                        omsOrderDeal.setOmsOrderCode("");
                        List<OmsOrderDealDetail> dealDetails = new ArrayList<>();
                        for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                            OmsOrderDealDetail omsOrderDealDetail = new OmsOrderDealDetail();
                            BeanUtil.copyProperties(ordersDetail, omsOrderDealDetail);
                            omsOrderDealDetail.setId("");
                            omsOrderDealDetail.setOmsBuyorderNumber(ordersDetail.getBusi());
                            omsOrderDealDetail.setOmsOrderCode("");
                            dealDetails.add(omsOrderDealDetail);
                        }
                        omsOrderDealService.saveMain(omsOrderDeal, dealDetails);

                        omsSaleOrder.setOmsRightStatus("I");
                        omsSaleOrder.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
                        omsSaleOrdersService.updateById(omsSaleOrder);
                    }
                    for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                        Integer integer = map1.get(ordersDetail.getOmsGoodsCode());
                        if (integer > 0) {
                            String omsBuyorderNumber = ordersDetail.getOmsBuyorderNumber();
                            String busi = ordersDetail.getBusi();
                            BigDecimal mul = NumberUtil.mul(min.toString(), busi);
                            BigDecimal sub = NumberUtil.sub(omsBuyorderNumber, Convert.toStr(mul));
                            OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
                            BeanUtil.copyProperties(omsSaleOrder, omsOrderDeal);
                            omsOrderDeal.setId("");
                            omsOrderDeal.setOmsOrderCode("");
                            List<OmsOrderDealDetail> dealDetails = new ArrayList<>();
                            OmsOrderDealDetail omsOrderDealDetail = new OmsOrderDealDetail();
                            BeanUtil.copyProperties(ordersDetail, omsOrderDealDetail);
                            omsOrderDealDetail.setId("");
                            omsOrderDealDetail.setOmsBuyorderNumber(sub.toString());
                            omsOrderDealDetail.setOmsOrderCode("");
                            dealDetails.add(omsOrderDealDetail);
                            omsOrderDealService.saveMain(omsOrderDeal, dealDetails);

                            omsSaleOrder.setOmsRightStatus("I");
                            omsSaleOrder.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
                            omsSaleOrdersService.updateById(omsSaleOrder);
                        }
                    }
                }
                if (omsSaleOrdersDetail.size() == 1 && StringUtil.isEmpty(omsSaleOrdersDetail.get(0).getBusi())) {
                    //单个包装
                    OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
                    BeanUtil.copyProperties(omsSaleOrder, omsOrderDeal);
                    omsOrderDeal.setId("");
                    omsOrderDeal.setOmsOrderCode("");
                    List<OmsOrderDealDetail> dealDetails = new ArrayList<>();
                    for (OmsSaleOrdersDetail omsSaleOrdersDetailss : omsSaleOrdersDetail) {
                        OmsOrderDealDetail omsOrderDealDetail = new OmsOrderDealDetail();
                        BeanUtil.copyProperties(omsSaleOrdersDetailss, omsOrderDealDetail);
                        omsOrderDealDetail.setId("");
                        omsOrderDealDetail.setOmsOrderCode("");
                        dealDetails.add(omsOrderDealDetail);
                    }
                    omsOrderDealService.saveMain(omsOrderDeal, dealDetails);

                    omsSaleOrder.setOmsRightStatus("I");
                    omsSaleOrder.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
                    omsSaleOrdersService.updateById(omsSaleOrder);
                }
            }
        }
        return Result.OK("添加成功！");
    }


    /**
     * 测试形成入库预约
     *
     * @return
     */
    @GetMapping(value = "/addBusilm")
    public Result<?> addBusilm(@RequestParam(name = "id", required = true) String id) {
        OmsSaleOrders omsSaleOrders = omsSaleOrdersService.getById(id);
        List<OmsSaleOrdersDetail> omsSaleOrdersDetailList = omsSaleOrdersDetailService.selectByMainId(omsSaleOrders.getOmsOrderCode());

        BusiImPageVo busiImPageVo = new BusiImPageVo();
        busiImPageVo.setWarehouseCode(BUSI_DEFAULT_warehouseCode_100);
        busiImPageVo.setSupplierCode("E0002");
        busiImPageVo.setOrderType("naru");
        busiImPageVo.setDriver(omsSaleOrders.getOmsOrderCode());
        busiImPageVo.setCarNo(omsSaleOrders.getOmsCommercePlatform());
        List<BusiImInfoVo> busiImInfoVos = new ArrayList<>();

        for (OmsSaleOrdersDetail omsSaleOrdersDetail : omsSaleOrdersDetailList) {
            BusiImInfoVo busiImInfoVo = new BusiImInfoVo();
            busiImInfoVo.setMaterialCode(omsSaleOrdersDetail.getOmsGoodsCode());
            busiImInfoVo.setMaterialName(omsSaleOrdersDetail.getOmsGoodsName());
            busiImInfoVo.setBatchNo("oms批次");
            busiImInfoVo.setPlanNum(NumberUtil.toBigDecimal(omsSaleOrdersDetail.getOmsBuyorderNumber()));
            busiImInfoVos.add(busiImInfoVo);
        }
        busiImPageVo.setBusiImInfoList(busiImInfoVos);
        Result<?> add = wmsFeign.addbusiIm(busiImPageVo);
        return add;
    }


}
