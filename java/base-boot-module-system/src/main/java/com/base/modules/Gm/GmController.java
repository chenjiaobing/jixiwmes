package com.base.modules.Gm;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstant2022;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.controller.BaseSupplyController;
import com.base.modules.wms.base.entity.BaseAuthMana;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.base.vo.BaseGoodsPage;
import com.base.modules.wms.busi.controller.BusiOmController;
import com.base.modules.wms.busi.entity.BusiDayPlan;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiOmInfo;
import com.base.modules.wms.busi.entity.OmsOrderdownloadConfig;
import com.base.modules.wms.busi.entity.OmsOrderdownloadConfigDetail;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.vo.BusiOmPage;
import com.base.modules.wms.busi.webapi.entity.ApiPostPage;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;

import static com.base.common.constant.CommonConstant.BUSI_DEFAULT_STATUS_0;
import static com.base.common.constant.CommonConstant.BUSI_DEFAULT_STATUS_1;
import static com.base.common.constant.CommonConstant.TASK_DAYPLAN_STATUS_WWC;
import static com.base.common.constant.CommonConstant2022.DEFAULT_UNIT;


@Api(tags = "GM调用接口")
@RestController
@RequestMapping("/Gm/Gmcallinginterface")
@Slf4j
public class GmController {

    @Autowired
    private IOmsOrderdownloadConfigService omsOrderdownloadConfigService;
    @Autowired
    private IOmsOrderdownloadConfigDetailService omsOrderdownloadConfigDetailService;
    @Autowired
    public RedisUtil redisUtil;
    @Autowired
    private IBaseGoodsService baseGoodsService;
    @Autowired
    private IBaseSupplyService baseSupplyService;
    @Autowired
    private IBusiTaskYikuService busiTaskYikuService;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    @Autowired
    private IBaseGoodsSupplyService baseGoodsSupplyService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;

    @Autowired
    private IBusiStockWvService stockWvService;

    @Autowired
    private GenerateCodeUtil generateCodeUtil;

    @Autowired
    private IBaseAuthManaService authManaService;

    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    private IBusiOmInfoService busiOmInfoService;

    @Autowired
    private BusiOmController busiOmController;

    @Autowired
    private BaseSupplyController baseSupplyController;

    /**
     * 客户分页列表查询
     *
     * @param baseSupply
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "供应商主表-分页列表查询")
    @ApiOperation(value = "供应商主表-分页列表查询", notes = "供应商主表-分页列表查询")
    @GetMapping(value = "/queryPageList")
    public Result<?> queryPageList(BaseSupply baseSupply,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<BaseSupply> queryWrapper = QueryGenerator.initQueryWrapper(baseSupply, req.getParameterMap());
        Page<BaseSupply> page = new Page<BaseSupply>(pageNo, pageSize);
        IPage<BaseSupply> pageList = baseSupplyService.page(page, queryWrapper);
        return Result.OK(pageList);
    }


    /**
     * 货转添加  平台
     *
     * @param busiOmPage
     * @return
     */
    @AutoLog(value = "出库主表-货转添加  平台")
    @ApiOperation(value = "出库主表-货转添加  平台", notes = "出库主表-货转添加  平台")
    @PostMapping(value = "/busiOmadd")
    public Result<?> add(@RequestBody BusiOmPage busiOmPage) throws Exception {
        BusiDayPlan busiPlan = new BusiDayPlan();
        busiOmPage.setStatus(TASK_DAYPLAN_STATUS_WWC);
        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, busiOmPage.getOmType());
        busiOmPage.setOmNo(code);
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
        busiPlan.setTqzbDate(BUSI_DEFAULT_STATUS_1);//oms订单号
        busiPlan.setIsGenerate(BUSI_DEFAULT_STATUS_1);// 置为已生成

        String idCard = busiOmPage.getIdCard();
        if (StringUtils.isNotBlank(idCard)) {
            BaseAuthMana authMana = authManaService.getByIdCard(idCard);
            if (authMana == null) {
                return Result.error("C009(01):授权人不存在！");
            }
            long time = authMana.getAuthExpi().getTime();
            if (System.currentTimeMillis() > time) {
                return Result.error("C009(02):授权人已到期！");
            }
        }
        if (CollectionUtils.isEmpty(busiOmPage.getBusiOmInfoList())) {
            return Result.error("C009(03):出库详细表不能为空！");
        }
        BusiOm busiOm = new BusiOm();
        BeanUtils.copyProperties(busiOmPage, busiOm);
        Integer lineItemNo = 0;
        List<BusiOmInfo> busiOmInfoList = busiOmPage.getBusiOmInfoList();
        for (BusiOmInfo info : busiOmInfoList) {
            if (StringUtil.isEmpty(info.getMaterialCode())) {
                return Result.error("C009(04):物料件号不能为空");
            }
//            if (info.getPlanNum() == null) {
//                return Result.error("计划数量不能为空");
//            }
//            if (info.getPlanNum().compareTo(BigDecimal.ZERO) <= 0) {
//                return Result.error("计划数量必须大于0");
//            }
            lineItemNo += 10;
            info.setLineItemNo(lineItemNo + "");
        }
        busiOmService.saveMain(busiOm, busiOmInfoList);
        //货权转移-生成发料任务
        if(StringUtils.isNotEmpty(busiOm.getOmType()) && "HQZY".equals(busiOm.getOmType())){
            LambdaUpdateWrapper<BusiOm> busiOmLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            busiOmLambdaUpdateWrapper.eq(BusiOm::getId,busiOm.getId()).set(BusiOm::getStatus,"已签署");
            boolean update = busiOmService.update(busiOmLambdaUpdateWrapper);
            if (update){
                LambdaUpdateWrapper<BusiOmInfo> busiOmInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                busiOmInfoLambdaUpdateWrapper.eq(BusiOmInfo::getOmNo,busiOm.getOmNo()).set(BusiOmInfo::getStatus,"已签署");
                boolean b = busiOmInfoService.update(busiOmInfoLambdaUpdateWrapper);
                if (b){
                    List<ApiEntity> list01 = new ArrayList<>();
                    ApiEntity apiEntity = new ApiEntity();
                    ApiPostPage api = new ApiPostPage();
                    String sourceType = "faliao";
                    String omNo = busiOm.getOmNo();
                    api.setSourceType(sourceType);
                    apiEntity.setId(omNo);
                    list01.add(apiEntity);
                    api.setList01(list01);
                    Result<?> result = busiOmController.postdata(api);
                    if (result.getCode() == 200){
                        return Result.OK("成功",omNo);
                    }else {
                        return Result.error("C009(05):生成出库任务失败");
                    }
                }else {
                    return Result.error("C009(06):修改单据主表合同签署状态失败");
                }
            }else {
                return Result.error("C009(07):修改单据子表合同签署状态失败");
            }
        }
        return Result.OK("添加成功！");
    }

    @AutoLog(value = "库存表视图-分页列表查询")
    @ApiOperation(value="库存表视图-分页列表查询", notes="库存表视图-分页列表查询")
    @GetMapping(value = "/getStockWvListPage")
    public Result<?> getStockWvListPage(BusiStockWv busiStockWv,
                                        @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                        @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                        @RequestParam(name="isNoZt", defaultValue="0") String isNoZt,
                                        HttpServletRequest req) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Page<BusiStockWv> page = new Page<BusiStockWv>(pageNo, pageSize);
        QueryWrapper<BusiStockWv> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, req.getParameterMap());
        qwStockWv.gt("STOCK_NUM",0);
        if (wmsCheckUtil.getProdLw()){
            qwStockWv.in("storage_type","lp","zy");
            qwStockWv.ne("storage_code","");
            qwStockWv.ne("stor_type_no","");
            qwStockWv.isNotNull("stor_type_no");
            qwStockWv.isNotNull("storage_code");
        }else{
            qwStockWv.ne("storage_type","th");
            if("1".equals(isNoZt)){
                qwStockWv.ne("storage_type","zt");
            }
        }

        Page<BusiStockWv> pageList = stockWvService.page(page,qwStockWv);
        return Result.OK(pageList);
    }


    /**
     * 八大通调用接口
     *
     * @param result
     * @return
     */
    @RequestMapping("/GMcallingdata")
    @ResponseBody
    @AutoLog(value = "GM接口调用")
    @ApiOperation(value = "GM接口调用", notes = "GM接口调用")
    @Transactional(rollbackFor = {RuntimeException.class, Exception.class})
    public Result<?> GMcallingdata(@RequestBody JSONObject result) {
        try {
            wmsBuisUtil.savelog("GM", "GMcallingdata", result.toString(), "");
        } catch (Exception e) {
            e.printStackTrace();
        }
        Map map = new LinkedHashMap();

        JSONObject data = result.getJSONObject("data");
        log.info("GM接口" + data);
        String type = data.getString("type");
            if ("SPTB".equals(type)) {
            BaseGoodsPage baseGoodsPage = (BaseGoodsPage) this.dataTreating(result, type);
            //校验字段
            wmsCheckUtil.dataInterFaceCheck(type, baseGoodsPage);
            if (StringUtil.isEmpty(baseGoodsPage.getBasicUnit())) {
                baseGoodsPage.setBasicUnit(DEFAULT_UNIT);
            }
            BaseGoods baseGoods = new BaseGoods();
            int dataType = data.getInt("dataType");
            if (baseGoodsPage != null) {
                LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
                qw.eq(BaseGoods::getMaterialCode, baseGoodsPage.getMaterialCode());
                BaseGoods baseGoods1 = baseGoodsService.getOne(qw);
                //查询物料供应商子数据
                LambdaQueryWrapper<BaseGoodsSupply> qw2 = new LambdaQueryWrapper<>();
                qw2.eq(BaseGoodsSupply::getWarehouseCode, baseGoodsPage.getWarehouseCode());
                qw2.eq(BaseGoodsSupply::getMaterialCode, baseGoodsPage.getMaterialCode());
                BaseGoodsSupply baseGoodsSupplycx = baseGoodsSupplyService.getOne(qw2, false);
                BeanUtils.copyProperties(baseGoodsPage, baseGoods);
                baseGoods.setIsDel(0);
                //是否启用效期管理
                baseGoods.setIsActDay(0);
                //是否启用批次
                baseGoods.setIsBatch(0);
                //是否启用原厂批次
                baseGoods.setIsSourceBatch(0);
                //是否启用序列号管理
                baseGoods.setIsActSeq("0");
                //是否动碰盘
                baseGoods.setIsDpp(0);
                //是否需要复核数量
                baseGoods.setIsConfirm(0);
                //是否需要稽核
                baseGoods.setIsRecheck(0);
                //是否启用入库批
                baseGoods.setIsBatch(0);
                //物料编码外部
                baseGoods.setMaterialCodeOut(baseGoods.getMaterialCode());
                //库存上限
                baseGoods.setMaxStock("100");
                //库存下限
                baseGoods.setMinStock("1000");
                //长
                baseGoods.setLongs(new BigDecimal(baseGoodsPage.getKhlongs()));
                //宽
                baseGoods.setWidths(new BigDecimal(baseGoodsPage.getKhwidths()));
                //高
                baseGoods.setHeighs(new BigDecimal(baseGoodsPage.getKhheighs()));
                //客户长
                baseGoods.setKhlongs(new BigDecimal(baseGoodsPage.getKhlongs()));
                //客户宽
                baseGoods.setKhwidths(new BigDecimal(baseGoodsPage.getKhwidths()));
                //客户高
                baseGoods.setKhheighs(new BigDecimal(baseGoodsPage.getKhheighs()));
                // 0新增 1修改 2删除
                if (dataType == CommonConstant2022.DATATYPE_ZERO) {
                    List<BaseGoodsSupply> baseGoodsSupplyList = new ArrayList<>();
                    BaseGoodsSupply baseGoodsSupply = new BaseGoodsSupply();
                    baseGoodsSupply.setSupplierName(baseGoodsPage.getSupplierName());
                    baseGoodsSupply.setSupplyNo(baseGoodsPage.getSupplyNo());
                    baseGoodsSupply.setMaterialCode(baseGoodsPage.getMaterialCode());
                    baseGoodsSupply.setMaterialName(baseGoodsPage.getMaterialName());
                    baseGoodsSupply.setDmBoxNum("4");
                    baseGoodsSupply.setDmNum("5");
                    baseGoodsSupply.setEachDBoxNum("20");
                    baseGoodsSupply.setMianjianType("mianjian");
                    baseGoodsSupply.setIsSongjian(0);
                    baseGoodsSupply.setIsStack("0");
                    baseGoodsSupply.setWarehouseCode(baseGoodsPage.getWarehouseCode());
                    baseGoodsSupply.setSupplyGoodsNo(baseGoodsPage.getMaterialCode());
                    baseGoodsSupplyList.add(baseGoodsSupply);
                    baseGoodsPage.setBaseGoodsSupplyList(baseGoodsSupplyList);
                    if (baseGoods1 != null) {
                        if (baseGoodsSupplycx != null) {
                            //仓库 TODO 单表修改
                            //baseGoodsService.update();
                        } else {
                            List<BaseGoodsSupply> baseGoodsSupplieslist1 = new ArrayList<>();
                            //物料供应商子数据
                            BaseGoodsSupply baseGoodsSupply1 = new BaseGoodsSupply();
                            baseGoodsSupply1.setSupplierName(baseGoodsPage.getSupplierName());
                            baseGoodsSupply1.setSupplyNo(baseGoodsPage.getSupplyNo());
                            baseGoodsSupply1.setMaterialCode(baseGoodsPage.getMaterialCode());
                            baseGoodsSupply1.setMaterialName(baseGoodsPage.getMaterialName());
                            baseGoodsSupply1.setDmBoxNum("4");
                            baseGoodsSupply1.setDmNum("5");
                            baseGoodsSupply1.setEachDBoxNum("20");
                            baseGoodsSupply1.setMianjianType("mianjian");
                            baseGoodsSupply1.setIsSongjian(0);
                            baseGoodsSupply1.setIsStack("0");
                            baseGoodsSupply1.setSupplyGoodsNo(baseGoodsPage.getMaterialCode());
                            baseGoodsSupply1.setWarehouseCode(baseGoodsPage.getWarehouseCode());
                            baseGoodsSupplieslist1.add(baseGoodsSupply1);
                            baseGoodsSupplyService.save(baseGoodsSupply1);
                            //物料运输子仓位
                            wmsGoodsUtil.allInstall(baseGoods, baseGoodsSupplieslist1);
                        }
                    } else {
                        baseGoodsService.saveMain(baseGoods, null, baseGoodsPage.getBaseGoodsSupplyList(), null, baseGoodsPage.getBaseGoodsTransportStorList());
                    }
                } else if (dataType == CommonConstant2022.DATATYPE_ONE) {
                    if (baseGoods1 != null) {
                        baseGoodsService.updateMain(baseGoods, null, baseGoodsPage.getBaseGoodsSupplyList(), null, baseGoodsPage.getBaseGoodsTransportStorList());
                    } else {
                        baseGoodsService.saveMain(baseGoods, null, baseGoodsPage.getBaseGoodsSupplyList(), null, baseGoodsPage.getBaseGoodsTransportStorList());
                    }
                } else if (dataType == CommonConstant2022.DATATYPE_TWO) {
                    baseGoodsService.delMain(baseGoodsPage.getId());
                }
            }
        }else if ("KHTB".equals(type)) {
                BaseSupply baseSupply = (BaseSupply) this.dataTreating(result, type);
                LambdaQueryWrapper<BaseSupply> qw = new LambdaQueryWrapper<>();
                qw.eq(BaseSupply::getSupplyNo, baseSupply.getSupplyNo());
                BaseSupply baseSupply1 = baseSupplyService.getOne(qw);
                int dataType = data.getInt("dataType");
                if (baseSupply != null) {
                    // 0新增 1修改 2删除
                    if (dataType == CommonConstant2022.DATATYPE_ZERO) {
                        if (baseSupply1 != null) {
//                            baseSupply.setSupplyAttr("cus");
                            baseSupplyService.updateById(baseSupply);
                        } else {
//                            baseSupply.setSupplyAttr("cus");
                            baseSupplyService.saveSupandCreateUser(baseSupply);
                        }
                    } else if (dataType == CommonConstant2022.DATATYPE_ONE) {
                        if (baseSupply1 != null) {
                            baseSupplyService.updateById(baseSupply);
                        } else {
//                            baseSupply.setSupplyAttr("cus");
                            baseSupplyService.saveSupandCreateUser(baseSupply);
                        }
                    } else if (dataType == CommonConstant2022.DATATYPE_TWO) {
                        baseSupplyService.removeById(baseSupply);
                    }
                }
                //订单tc接口同步
            }
        return Result.OK();
    }
    public Object dataTreating(JSONObject result, String type) {
        Object object = new Object();
        JSONObject data = result.getJSONObject("data");
        //查询主表数据
        LambdaQueryWrapper<OmsOrderdownloadConfig> qw = new LambdaQueryWrapper<>();
        qw.eq(OmsOrderdownloadConfig::getOmsOrderplatformCode, type);
        OmsOrderdownloadConfig omsz = omsOrderdownloadConfigService.getOne(qw);
        //查询子表数据
        LambdaQueryWrapper<OmsOrderdownloadConfigDetail> qw2 = new LambdaQueryWrapper<>();
        qw2.eq(OmsOrderdownloadConfigDetail::getOmsConfigId, omsz.getId());
        List<OmsOrderdownloadConfigDetail> list = omsOrderdownloadConfigDetailService.list(qw2);
        //员工主子表类型
            //物料同步单表类型
            if ("SPTB".equals(type)) {
            BaseGoodsPage baseGoodsPage = new BaseGoodsPage();
            for (OmsOrderdownloadConfigDetail o : list) {
                if ("1".equals(o.getOmsOrderType())) {
                    try {
                        String value = data.getString(o.getOmsPlatform());
                        if (StringUtils.isNotEmpty(value)) {
                            //调用反射set接口
                            this.assignment(o.getOmsSystem(), value, baseGoodsPage, BaseGoodsPage.class.getPackage().getName() + ".BaseGoodsPage");
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }
            object = baseGoodsPage;
        }
            else if ("KHTB".equals(type)) {
                BaseSupply baseSupply = new BaseSupply();
                for (OmsOrderdownloadConfigDetail o : list) {
                    if ("1".equals(o.getOmsOrderType())) {
                        try {
                            String value = data.getString(o.getOmsPlatform());
                            if (StringUtils.isNotEmpty(value)) {
                                //调用反射set接口
                                this.assignment(o.getOmsSystem(), value, baseSupply, BaseSupply.class.getPackage().getName() + ".BaseSupply");
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                }
          /*  if (result.getString(split[i]).startsWith("[")) {
            } else if (result.getString(split[i]).startsWith("{")) {*/
                object = baseSupply;
            }
        return object;
    }
    public void assignment(String dataName, Object content, Object stu, String forName) {
        Class<?> cls = null;
        try {
            cls = Class.forName(forName);
            dataName = dataName.substring(0, 1).toUpperCase() + dataName.substring(1);
            String methodName = "set" + dataName;
            Method method = cls.getDeclaredMethod(methodName, String.class);
            method.invoke(stu, content);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
