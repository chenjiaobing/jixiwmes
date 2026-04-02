package com.base.modules.wms.busi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.base.common.api.dto.message.BusMessageDTO;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;

import com.base.common.constant.CommonConstant2022;
import com.base.common.util.BarcodeUtil;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.config.mybatis.TenantContext;
import com.base.modules.system.entity.SysRolePermission;
import com.base.modules.system.entity.SysUser;
import com.base.modules.system.mapper.SysRoleMapper;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysRolePermissionService;
import com.base.modules.system.service.ISysRoleService;
import com.base.modules.system.service.ISysUserService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.base.vo.BaseGoodsPage;
import com.base.modules.wms.base.vo.BaseUserPage;
import com.base.modules.wms.bms.entity.BmsCostSource;
import com.base.modules.wms.bms.service.IBmsCostSourceService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.OmsOrderdownloadConfigDetailMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.vo.BusiImPage;
import com.base.modules.wms.busi.vo.BusiOmPage;
import com.base.modules.wms.busi.webapi.entity.ApiZZPDPostPage;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.busi.webapi.webApiPostControler;
import com.base.modules.wms.config.entity.ConfChkUnit;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.config.service.IConfChkUnitService;
import com.base.modules.wms.config.service.IConfStorTypeService;
import com.base.modules.wms.config.service.IConfWhService;
import com.base.modules.wms.print.entity.PrintTemp;
import com.base.modules.wms.print.service.IPrintTempService;
import com.base.modules.wms.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.base.entity.SysRole;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
//import sun.security.provider.certpath.BuildStep;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static cn.hutool.core.date.DateTime.now;
import static com.base.common.constant.CommonConstant.BUSI_OM_TYPE_WAVE_CK;
import static com.base.common.constant.CommonConstant.TABLE_NAME_BUSI_DAY_PLAN;
import static com.base.common.constant.CommonConstant2022.DEFAULT_UNIT;
import static com.base.common.constant.CommonConstantBDT.*;

/**
 * @Description: bdt调用接口
 * @Author: base-boot
 * @Date: 2022-10-13
 * @Version: V1.0
 */
@Api(tags = "bdt调用接口")
@RestController
@RequestMapping("/busi/callinginterface")
@Slf4j
public class CallingInterfaceControler {


    @Autowired
    private IOmsOrderdownloadConfigService omsOrderdownloadConfigService;

    @Autowired
    private IOmsOrderdownloadConfigDetailService omsOrderdownloadConfigDetailService;

    @Autowired
    private IBaseUserService baseUserService;
    @Autowired
    private ISysRoleService sysRoleService;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    public RedisUtil redisUtil;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private IBaseSupplyService baseSupplyService;

    @Autowired
    private IBusiDayPlanService busiDayPlanService;

    @Autowired
    private OmsOrderdownloadConfigDetailMapper omsOrderdownloadConfigDetailMapper;

    @Autowired
    private IBusiStockWvService stockService;

    @Autowired
    private IBusiImService busiImService;

    @Autowired
    private ISysRolePermissionService sysRolePermissionService;

    @Autowired
    private IBusiLadingOrderService busiLadingOrderService;

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IConfStorTypeService confStorTypeService;

    @Autowired
    private IBusiTaskYikuService busiTaskYikuService;

    @Autowired
    private webApiPostControler webApiPostControlers;

    @Autowired
    private GenerateCodeUtil generateCodeUtil;

    @Autowired
    private WmsCheckUtil wmsCheckUtil;

    @Autowired
    private IConfWhService confWhService;

    @Autowired
    private IBaseGoodsSupplyService baseGoodsSupplyService;

    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;


    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private WmsRedisUtil wmsRedisUtil;


    @Autowired
    private ISysDictService sysDictService;


    @Autowired
    private BusiOmController busiOmController;

    @Autowired
    private IBmsCostSourceService bmsCostSourceService;

    @Autowired
    private BusiDayPlanController busiDayPlanController;

    @Autowired
    private IConfChkUnitService confChkUnitService;
    @Autowired
    private com.base.modules.wms.busi.webapi.webApiPostControler webApiPostControler;
    @Autowired
    private IBusiStockWvService busiStockWvService;
    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;

    @Autowired
    private IPrintTempService printTempService;

    @Autowired
    private IBusiImInfoService busiImInfoService;

    @Autowired
    private ISysBaseAPI sysBaseAPI;

    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    @Autowired
    SysRoleMapper sysRoleMapper;

    /**
     * 八大通调用接口
     *
     * @param result
     * @return
     */
    @RequestMapping("/callingdata")
    @ResponseBody
    @AutoLog(value = "bdt接口调用")
    @ApiOperation(value = "bdt接口调用", notes = "bdt接口调用")
    @Transactional(rollbackFor = {RuntimeException.class, Exception.class})
    public Result<?> callingdata(@RequestBody JSONObject result) throws Exception {
        try {
            wmsBuisUtil.savelog("BDTIN", "callingdata", result.toString(), "");
        } catch (Exception e) {
            e.printStackTrace();
        }


        Map map = new LinkedHashMap();
        JSONObject data = result.getJSONObject("data");
        log.info("bdt接口" + data);
        String type = data.getString("type");
        //员工资料同步
        if ("YGZLTB".equals(type)) {
            BaseUser baseUser = new BaseUser();
            BaseUserPage baseUserPage = (BaseUserPage) this.dataTreating(result, type);
            //校验字段
            wmsCheckUtil.dataInterFaceCheck(type, baseUserPage);
            int dataType = data.getInt("dataType");
            if (baseUserPage != null) {

                LambdaQueryWrapper<BaseUser> qw = new LambdaQueryWrapper<>();
                qw.eq(BaseUser::getId, baseUserPage.getId());
                //查询不为空
                BaseUser baseUser1 = baseUserService.getOne(qw);
                BeanUtils.copyProperties(baseUserPage, baseUser);
                // 0新增 1修改 2删除
                if (dataType == CommonConstant2022.DATATYPE_ZERO) {
                    if (baseUser1 != null) {
                        baseUserService.updateMain(baseUser, baseUserPage.getBaseUserConfList());
                    } else {
                        if (StringUtil.isEmpty(baseUser.getPassword())) {
                            baseUser.setPassword("123456");
                        }
                        baseUserService.saveMain(baseUser, baseUserPage.getBaseUserConfList());
                    }
                } else if (dataType == CommonConstant2022.DATATYPE_ONE) {
                    if (baseUser1 != null) {
                        baseUserService.updateMain(baseUser, baseUserPage.getBaseUserConfList());
                    } else {
                        if (StringUtil.isEmpty(baseUser.getPassword())) {
                            baseUser.setPassword("123456");
                        }
                        baseUserService.saveMain(baseUser, baseUserPage.getBaseUserConfList());
                    }
                } else if (dataType == CommonConstant2022.DATATYPE_TWO) {
                    BeanUtils.copyProperties(baseUserPage, baseUser);
                    baseUserService.delMain(baseUser.getId());
                }
            }
            //角色同步
        } else if ("JSZLTB".equals(type)) {
            SysRole sysRole = (SysRole) this.dataTreating(result, type);
            //校验字段
            wmsCheckUtil.dataInterFaceCheck(type, sysRole);
            int dataType = data.getInt("dataType");
            if (sysRole != null) {
                LambdaQueryWrapper<SysRole> qw = new LambdaQueryWrapper<>();
                qw.eq(SysRole::getId, sysRole.getId());
                SysRole sysRole1 = sysRoleService.getOne(qw);
                // 0新增 1修改 2删除
                if (dataType == CommonConstant2022.DATATYPE_ZERO) {
                    if (sysRole1 != null) {
                        sysRoleService.updateById(sysRole);
                    } else {
                        sysRole.setCreateTime(now());
                        sysRoleService.save(sysRole);
                    }
                } else if (dataType == CommonConstant2022.DATATYPE_ONE) {
                    if (sysRole1 == null) {
                        sysRoleService.save(sysRole);
                    } else {
                        sysRoleService.updateById(sysRole);
                    }
                } else if (dataType == CommonConstant2022.DATATYPE_TWO) {
                    sysRoleService.deleteRole(sysRole.getId());
                }
            }
            //物料同步
        } else if ("SPTB".equals(type)) {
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
                        //查询物料供应商子数据
                        LambdaQueryWrapper<BaseGoodsSupply> qw2 = new LambdaQueryWrapper<>();
                        qw2.eq(BaseGoodsSupply::getWarehouseCode, baseGoodsPage.getWarehouseCode());
                        qw2.eq(BaseGoodsSupply::getMaterialCode, baseGoodsPage.getMaterialCode());
                        BaseGoodsSupply baseGoodsSupplycx = baseGoodsSupplyService.getOne(qw2, false);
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
            //客户同步
        } else if ("KHTB".equals(type)) {
            BaseSupply baseSupply = (BaseSupply) this.dataTreating(result, type);
            LambdaQueryWrapper<BaseSupply> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseSupply::getSupplyNo, baseSupply.getSupplyNo());
            BaseSupply baseSupply1 = baseSupplyService.getOne(qw);
            int dataType = data.getInt("dataType");
            if (baseSupply != null) {
                // 0新增 1修改 2删除
                if (dataType == CommonConstant2022.DATATYPE_ZERO) {
                    if (baseSupply1 != null) {
                        baseSupply.setSupplyAttr("cus");
                        baseSupplyService.updateById(baseSupply);
                    } else {
                        baseSupply.setSupplyAttr("cus");
                        baseSupplyService.save(baseSupply);
                    }
                } else if (dataType == CommonConstant2022.DATATYPE_ONE) {
                    if (baseSupply1 != null) {
                        baseSupplyService.updateById(baseSupply);
                    } else {
                        baseSupply.setSupplyAttr("cus");
                        baseSupplyService.save(baseSupply);
                    }
                } else if (dataType == CommonConstant2022.DATATYPE_TWO) {
                    baseSupplyService.removeById(baseSupply);
                }
            }
            //订单tc接口同步
        } else if ("TCDJTB".equals(type)) {
            if (data.getString("blPre").equals(String.valueOf(CommonConstant2022.DATATYPE_ZERO))) {
                List<String> listString = new ArrayList<>();
                List<BusiDayPlan> BusiDayPlanlists = (List<BusiDayPlan>) this.dataTreating(result, type);
                List<BusiDayPlan> BusiDayPlanlist = new ArrayList<>();
                //查询仓库
                LambdaQueryWrapper<ConfWh> confWhqw = new LambdaQueryWrapper<>();
                confWhqw.eq(ConfWh::getWarehouseCode, BusiDayPlanlists.get(0).getWarehouseCode());
                ConfWh confWh = confWhService.getOne(confWhqw);
                for (BusiDayPlan busiDayPlan : BusiDayPlanlists) {
                    //校验字段
                    wmsCheckUtil.dataInterFaceCheck(type, busiDayPlan);
                    busiDayPlan.setNum(Integer.parseInt(busiDayPlan.getNums()));
                    busiDayPlan.setSysOrgCode(CommonConstant2022.DEFAULT_SYSORGCODE);
                    LambdaQueryWrapper<BaseGoods> basegoodsqw = new LambdaQueryWrapper<>();
                    basegoodsqw.eq(BaseGoods::getMaterialCode, busiDayPlan.getPartCode());
                    //查询物料
                    BaseGoods baseGoods = baseGoodsService.getOne(basegoodsqw);
                    //订单类别(0-TO_C订单，1-TO_B订单)
                    busiDayPlan.setTypeoforder("0");
                    busiDayPlan.setTqzbDate("1");
                    busiDayPlan.setIsEndPlan("0");
                    busiDayPlan.setIsInvalid("0");
                    busiDayPlan.setIsRefuse("0");
                    busiDayPlan.setStatus("未生成");
                    busiDayPlan.setArriDate(new Date());
                    busiDayPlan.setMeaUnit(baseGoods.getBasicUnit());
                    //busiDayPlan.setMeaUnit(baseGoods.getBasicUnit());
                    busiDayPlan.setXkGoodsNo(busiDayPlan.getPartCode());
                    busiDayPlan.setIsGenerate("0");
                    busiDayPlan.setSysOrgCode("A01");
                    busiDayPlan.setPlanType("1");
                    busiDayPlan.setFaliaoDate(new Date());
                    busiDayPlan.setJsonBdt(data.toString());
                    if (confWh.getWhName().contains(CommonConstant2022.warehouseCode_BAOSHUI)) {
                        busiDayPlan.setCustomsStatus(CommonConstant2022.CUSTOMS_WQR);
                    }
                    BusiDayPlanlist.add(busiDayPlan);
                }
                int dataType = data.getInt("dataType");
                LambdaQueryWrapper<BusiDayPlan> wq = new LambdaQueryWrapper<>();
                wq.eq(BusiDayPlan::getOmsOrderid, BusiDayPlanlist.get(0).getOmsOrderid());
                BusiDayPlan busiDayPlanxy = busiDayPlanService.getOne(wq, false);
//                    for (BusiDayPlan busiDayPlan : BusiDayPlanlist) {
//                        Boolean stockbdt = this.getStockbdt(busiDayPlan.getWarehouseCode(), busiDayPlan.getNum(), null, busiDayPlan.getPartCode(), busiDayPlan.getSupCusCode(), busiDayPlan.getImGoodsType(), busiDayPlan.getImGoodsTypes(),busiDayPlan.getNoo());
//                        if (stockbdt) {
//                        } else {
//                            listString.add(busiDayPlan.getPartCode() + ",");
//                        }
//                    }
                // 0新增 1修改 2删除
                if (dataType == CommonConstant2022.DATATYPE_ZERO) {
                    if (busiDayPlanxy == null) {
//                            if (listString.size() > 0) {
//                                String a = "";
//                                for (String s : listString) {
//                                    a = a + s;
//                                }
//                                throw new JeecgBootException("库存不足生成失败" + BusiDayPlanlist.get(0).getOmsOrderid() + "物料编码:" + a);
//                            } else {
                        busiDayPlanService.saveBatch(BusiDayPlanlist);
//                            }
                    } else {
                        map.put("orderCode", BusiDayPlanlist.get(0).getOmsOrderid());
                        map.put("warehouseCodeOut", "");
                        return Result.OK("订单已存在");
                    }
                } else if (dataType == CommonConstant2022.DATATYPE_ONE) {
                    if (busiDayPlanxy == null) {
                        throw new JeecgBootException("数据不存在无法修改");
                    }
                    busiDayPlanService.updateBatchById(BusiDayPlanlist);
                } else if (dataType == CommonConstant2022.DATATYPE_TWO) {
                    if (busiDayPlanxy == null) {
                        throw new JeecgBootException("数据不存在无法删除");
                    }
                    busiDayPlanService.removeByIds(BusiDayPlanlist);
                }
                map.put("orderCode", BusiDayPlanlist.get(0).getOmsOrderid());
                map.put("warehouseCodeOut", "");
                return Result.OK(map);
            } else if (data.getString("blPre").equals(String.valueOf(CommonConstant2022.DATATYPE_ONE))) {
                List<String> listString = new ArrayList<>();
                List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
                BusiOmPage busiOmPage = (BusiOmPage) this.dataTreating(result, "TBYBCK");
                busiOmPage.setSysOrgCode("A01");
                busiOmPage.setStatus("未完成");
                busiOmPage.setPriority("0");
                busiOmPage.setIsGenerate("0");
                busiOmPage.setOmType("ybck");
                busiOmPage.setNeedDept("总装");
                busiOmPage.setWorkClass("dayTime");
                busiOmPage.setLinkType("ybck");
                busiOmPage.setPlanTime(new Date());
                busiOmPage.setEndTime(new Date());
                if (CollectionUtils.isNotEmpty(busiOmPage.getBusiOmInfoList())) {
                    for (BusiOmInfo busiOmInfo : busiOmPage.getBusiOmInfoList()) {
                        //查询物料
                        LambdaQueryWrapper<BaseGoods> basegoodsqw = new LambdaQueryWrapper<>();
                        basegoodsqw.eq(BaseGoods::getMaterialCode, busiOmInfo.getMaterialCode());
                        //查询物料
                        BaseGoods baseGoods = baseGoodsService.getOne(basegoodsqw, false);
                        busiOmInfo.setUnit(baseGoods.getBasicUnit());
                        // busiOmInfo.setImGoodsType(IMGOODSTYPE_YB);
                        busiOmInfo.setPlanNum(new BigDecimal(busiOmInfo.getPlanNum2()));
                        busiOmInfo.setKclx("yb");
                        busiOmInfoList.add(busiOmInfo);
//                            Boolean stockbdt = this.getStockbdt(busiOmPage.getWarehouseCode(), Integer.parseInt(busiOmInfo.getPlanNum().toString()), null, busiOmInfo.getMaterialCode(), busiOmPage.getSupplierCode(), "yb", busiOmInfo.getImGoodsType(),null);
//                            if (stockbdt) {
//                            } else {
//                                listString.add(busiOmInfo.getMaterialCode() + ",");
//                            }
                    }
                }
                busiOmPage.setBusiOmInfoList(busiOmInfoList);
//                    if(listString.size() >0){
//                        String a = "";
//                        for (String s : listString) {
//                            a = a + s;
//                        }
//                        throw  new JeecgBootException("预包出库失败库存不足"+"物料编码:"+a);
//                    }else {
                busiOmController.add(busiOmPage);
                String bcNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_DAY_PLAN, BUSI_OM_TYPE_WAVE_CK);
//                    }
                // TODO: 2023/3/17 因为马上要去客户现场，不敢修改已经测试通过的代码，无奈只能考出来，后续要优化
                List<BusiDayPlan> BusiDayPlanlists = (List<BusiDayPlan>) this.dataTreating(result, type);
                List<BusiDayPlan> BusiDayPlanlist = new ArrayList<>();
                //查询仓库
                LambdaQueryWrapper<ConfWh> confWhqw = new LambdaQueryWrapper<>();
                confWhqw.eq(ConfWh::getWarehouseCode, BusiDayPlanlists.get(0).getWarehouseCode());
                ConfWh confWh = confWhService.getOne(confWhqw);
                for (BusiDayPlan busiDayPlan : BusiDayPlanlists) {
                    //校验字段
                    wmsCheckUtil.dataInterFaceCheck(type, busiDayPlan);
                    busiDayPlan.setNum(Integer.parseInt(busiDayPlan.getNums()));
                    busiDayPlan.setSysOrgCode(CommonConstant2022.DEFAULT_SYSORGCODE);
                    LambdaQueryWrapper<BaseGoods> basegoodsqw = new LambdaQueryWrapper<>();
                    basegoodsqw.eq(BaseGoods::getMaterialCode, busiDayPlan.getPartCode());
                    //查询物料
                    BaseGoods baseGoods = baseGoodsService.getOne(basegoodsqw);
                    //订单类别(0-TO_C订单，1-TO_B订单)
                    busiDayPlan.setTypeoforder("0");
                    busiDayPlan.setTqzbDate("1");
                    busiDayPlan.setIsEndPlan("0");
                    busiDayPlan.setIsInvalid("0");
                    busiDayPlan.setIsRefuse("0");
                    busiDayPlan.setStatus("已完成");
                    busiDayPlan.setArriDate(new Date());
                    busiDayPlan.setMeaUnit(baseGoods.getBasicUnit());
                    //busiDayPlan.setMeaUnit(baseGoods.getBasicUnit());
                    busiDayPlan.setXkGoodsNo(busiDayPlan.getPartCode());
                    busiDayPlan.setIsGenerate("0");
                    busiDayPlan.setSysOrgCode("A01");
                    busiDayPlan.setPlanType("1");
                    busiDayPlan.setFaliaoDate(new Date());
                    busiDayPlan.setJsonBdt(data.toString());
                    if (confWh.getWhName().contains(CommonConstant2022.warehouseCode_BAOSHUI)) {
                        busiDayPlan.setCustomsStatus(CommonConstant2022.CUSTOMS_WQR);
                    }
                    BusiDayPlanlist.add(busiDayPlan);
                }
                busiDayPlanService.saveBatch(BusiDayPlanlist);
            }
            //同步状态
        } else if ("ZTTB".equals(type)) {
            BdtState bdtState = (BdtState) this.dataTreating(result, type);
            //查询仓库配置参数表
            ConfWhControl confWhControl = (ConfWhControl) wmsRedisUtil.queryConfTableType("conf_wh_control", bdtState.getOpSiteCode(), null, null, null, null, null, null, null, null, null);
            if (confWhControl != null) {
                if (StringUtils.isNotEmpty(confWhControl.getTallyType()) && "1".equals(confWhControl.getTallyType())) {
                    if (bdtState.getOrderStatusCn().equals(CommonConstant2022.LIHUO_ZT)) {
                        LambdaQueryWrapper<BusiIm> qw = new LambdaQueryWrapper<>();
                        qw.eq(BusiIm::getOmsOrderid, bdtState.getOrderCode());
                        BusiIm busiIm = busiImService.getOne(qw, false);
                        busiIm.setState(CommonConstant2022.LIHUO_ZT);
                        busiImService.updateById(busiIm);
                        BusiIm busiIm1 = new BusiIm();
                        List<String> userName = busiImService.getUserName(busiIm1.getWarehouseCode());
                        StringBuilder str = new StringBuilder("admin");

                        for (String s : userName) {
                            str.append(',').append(s);
                        }
                        BusMessageDTO messageDTO = new BusMessageDTO("admin",
                                str.toString(),
                                "理货申请",
                                "您的理货请求已确认【" + bdtState.getOrderCode() + "】",
                                "2",
                                "bpm",
                                bdtState.getOrderCode());
                        sysBaseAPI.sendBusAnnouncement(messageDTO);

                        LambdaQueryWrapper<BusiImInfo> qw2 = new LambdaQueryWrapper<>();
                        qw2.eq(BusiImInfo::getImNo, busiIm.getImNo());
                        List<BusiImInfo> list = busiImInfoService.list(qw2);
                        for (BusiImInfo busiImInfo : list) {
                            baseGoodsService.updateGoodsDel(busiImInfo.getMaterialCode(),"0");
                        }
                    } else if (bdtState.getOrderStatusCn().equals(CommonConstant2022.LIHUO_BH)) {
                        LambdaQueryWrapper<BusiIm> qw = new LambdaQueryWrapper<>();
                        qw.eq(BusiIm::getOmsOrderid, bdtState.getOrderCode());
                        BusiIm busiIm = busiImService.getOne(qw, false);
                        busiIm.setState(CommonConstant2022.LIHUO_BH);
                        busiIm.setAttr2(bdtState.getRemark());
                        busiImService.updateById(busiIm);
                        List<BusiTaskIm> busiTaskImlist = busiTaskImService.lambdaQuery()
                                .eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC).eq(BusiTaskIm::getTaskType, "shangjia").
                                        eq(BusiTaskIm::getLinkNo, busiIm.getImNo()).list();
                        List<BusiTaskIm> busiTaskImlist2 = new ArrayList<>();
                        for (BusiTaskIm busiTaskIm : busiTaskImlist) {
                            busiTaskIm.setExamineStatus(CommonConstant2022.LIHUO_BH);
                            busiTaskIm.setPriority("100");
                            busiTaskImlist2.add(busiTaskIm);
                        }
                        busiTaskImService.updateBatchById(busiTaskImlist2);
                        BusiIm busiIm1 = new BusiIm();
                        List<String> userName = busiImService.getUserName(busiIm1.getWarehouseCode());
                        StringBuilder str = new StringBuilder("admin");
                        for (String s : userName) {
                            str.append(',').append(s);
                        }
                        BusMessageDTO messageDTO = new BusMessageDTO("admin",
                                str.toString(),
                                "理货申请",
                                "您的理货请求已驳回【" + bdtState.getOrderCode() + "】",
                                "2",
                                "bpm",
                                bdtState.getOrderCode());
                        sysBaseAPI.sendBusAnnouncement(messageDTO);
                        //订单取消
                    } else if (bdtState.getOrderStatusCn().equals(CommonConstant2022.DINGDAN_QX)) {
                        LambdaQueryWrapper<BusiDayPlan> qw = new LambdaQueryWrapper<>();
                        qw.eq(BusiDayPlan::getOmsOrderid, bdtState.getOrderCode());
                        List<BusiDayPlan> list = busiDayPlanService.list(qw);
                        for (BusiDayPlan busiDayPlan : list) {
                            busiDayPlan.setOrderStatus(CommonConstant2022.DINGDAN_QX);
                            //调用取消源计划方法
                            busiDayPlanController.cancelPlan(busiDayPlan.getId(), -busiDayPlan.getNum(), null);
                        }
                        busiDayPlanService.updateBatchById(list);
                        //平台退款
                    } else if (bdtState.getOrderStatusCn().equals(CommonConstant2022.DINGDAN_TK)) {
                        LambdaQueryWrapper<BusiDayPlan> qw = new LambdaQueryWrapper<>();
                        qw.eq(BusiDayPlan::getOmsOrderid, bdtState.getOrderCode());
                        List<BusiDayPlan> list = busiDayPlanService.list(qw);
                        for (BusiDayPlan busiDayPlan : list) {
                            busiDayPlan.setOrderStatus(CommonConstant2022.DINGDAN_QX);
                            //调用取消源计划方法
                            busiDayPlanController.cancelPlan(busiDayPlan.getId(), -busiDayPlan.getNum(), null);
                        }
                        busiDayPlanService.updateBatchById(list);
                        //清关失败
                    } else if (bdtState.getOrderStatusCn().equals(CommonConstant2022.QINGGUAN_SB)) {
                        LambdaQueryWrapper<BusiDayPlan> qw = new LambdaQueryWrapper<>();
                        qw.eq(BusiDayPlan::getOmsOrderid, bdtState.getOrderCode());
                        List<BusiDayPlan> list = busiDayPlanService.list(qw);
                        for (BusiDayPlan busiDayPlan : list) {
                            busiDayPlan.setOrderStatus(CommonConstant2022.QINGGUAN_SB);
                            //调用取消源计划方法
                            busiDayPlanController.cancelPlan(busiDayPlan.getId(), -busiDayPlan.getNum(), null);
                        }
                        busiDayPlanService.updateBatchById(list);
                        //清关完成
                    } else if (bdtState.getOrderStatusCn().equals(CommonConstant2022.QINGGUAN_WC)) {
                        LambdaQueryWrapper<BusiDayPlan> qw = new LambdaQueryWrapper<>();
                        qw.eq(BusiDayPlan::getOmsOrderid, bdtState.getOrderCode());
                        List<BusiDayPlan> list = busiDayPlanService.list(qw);
                        for (BusiDayPlan busiDayPlan : list) {
                            busiDayPlan.setOrderStatus(CommonConstant2022.QINGGUAN_WC);
                        }
                        busiDayPlanService.updateBatchById(list);
                    } else if (bdtState.getOrderStatusCn().equals(CommonConstant2022.DINGDAN_SC)) {
                        LambdaQueryWrapper<BusiDayPlan> qw = new LambdaQueryWrapper<>();
                        qw.eq(BusiDayPlan::getOmsOrderid, bdtState.getOrderCode());
                        List<BusiDayPlan> list = busiDayPlanService.list(qw);
                        for (BusiDayPlan busiDayPlan : list) {
                            //调用取消源计划方法
                            busiDayPlanController.cancelPlan(busiDayPlan.getId(), -busiDayPlan.getNum(), null);
                        }
                        busiDayPlanService.removeByIds(list);
                    } else if (bdtState.getOrderStatusCn().equals(CommonConstant2022.DINGDAN_LJ) || bdtState.getOrderStatusCn().equals(CommonConstant2022.DINGDAN_LJQX)) {
                        String zt = "";
                        if (bdtState.getOrderStatusCn().equals(CommonConstant2022.DINGDAN_LJ)) {
                            zt = CommonConstant2022.DINGDAN_LJ;
                        } else {
                            zt = CommonConstant2022.DINGDAN_LJQX;
                        }
                        //修改源计划订单类型
                        LambdaQueryWrapper<BusiDayPlan> qw = new LambdaQueryWrapper<>();
                        qw.eq(BusiDayPlan::getOmsOrderid, bdtState.getOrderCode());
                        List<BusiDayPlan> list = busiDayPlanService.list(qw);
                        if (CollectionUtils.isNotEmpty(list)) {
                            for (BusiDayPlan busiDayPlan : list) {
                                busiDayPlan.setOrderIntercept(zt);
                            }
                        }
                        busiDayPlanService.updateBatchById(list);
                        //修改任务
                        LambdaQueryWrapper<BusiTaskIm> qwtask = new LambdaQueryWrapper<>();
                        qwtask.eq(BusiTaskIm::getOmsOrderid, bdtState.getOrderCode());
                        List<BusiTaskIm> list1 = busiTaskImService.list(qwtask);
                        if (CollectionUtils.isNotEmpty(list1)) {
                            for (BusiTaskIm busiTaskIm : list1) {
                                busiTaskIm.setOrderIntercept(zt);
                            }
                        }
                        busiTaskImService.updateBatchById(list1);
                    } else if (bdtState.getOrderStatusCn().equals(CommonConstant2022.BAOGUAN_RGFX) ||
                            bdtState.getOrderStatusCn().equals(CommonConstant2022.BAOGUAN_CY) ||
                            bdtState.getOrderStatusCn().equals(CommonConstant2022.BAOGUAN_RGSH)) {
                        LambdaQueryWrapper<BusiDayPlan> qw = new LambdaQueryWrapper<>();
                        qw.eq(BusiDayPlan::getOmsOrderid, bdtState.getOrderCode());
                        List<BusiDayPlan> list = busiDayPlanService.list(qw);
                        if (CollectionUtils.isNotEmpty(list)) {
                            for (BusiDayPlan busiDayPlan : list) {
                                busiDayPlan.setCustomsClearance(bdtState.getOrderStatusCn());
                            }
                        }
                        busiDayPlanService.updateBatchById(list);
                        //修改任务
                        LambdaQueryWrapper<BusiTaskIm> qwtask = new LambdaQueryWrapper<>();
                        qwtask.eq(BusiTaskIm::getOmsOrderid, bdtState.getOrderCode());
                        List<BusiTaskIm> list1 = busiTaskImService.list(qwtask);
                        if (CollectionUtils.isNotEmpty(list1)) {
                            for (BusiTaskIm busiTaskIm : list1) {
                                busiTaskIm.setCustomsClearance(bdtState.getOrderStatusCn());
                            }
                        }
                        busiTaskImService.updateBatchById(list1);
                    }
                }
            }
            System.out.println(bdtState);
            //同步提货单
        } else if ("TBTHD".equals(type)) {
            BusiLadingOrder busiLadingOrder = (BusiLadingOrder) this.dataTreating(result, type);
            LambdaQueryWrapper<BusiLadingOrder> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiLadingOrder::getDispatchCode, busiLadingOrder.getDispatchCode());
            int dataType = data.getInt("dataType");
            BusiLadingOrder busiLadingOrder1 = busiLadingOrderService.getOne(qw);
            if (busiLadingOrder != null) {
                // 0新增 1修改 2删除
                if (dataType == CommonConstant2022.DATATYPE_ZERO) {
                    busiLadingOrderService.save(busiLadingOrder);
                } else if (dataType == CommonConstant2022.DATATYPE_ONE) {
                    if (busiLadingOrder1 == null) {
                        throw new JeecgBootException("数据不存在无法修改");
                    }
                    busiLadingOrderService.updateById(busiLadingOrder);
                } else if (dataType == CommonConstant2022.DATATYPE_TWO) {

                    if (busiLadingOrder1 == null) {
                        throw new JeecgBootException("数据不存在无法删除");
                    }
                    busiLadingOrderService.updateById(busiLadingOrder);
                }
            }
            //仓库同步
        } else if ("WDZLTB".equals(type)) {
            ConfWh confWh = (ConfWh) this.dataTreating(result, type);
            LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
            qw.eq(ConfWh::getWarehouseCode, confWh.getWarehouseCode());
            int dataType = data.getInt("dataType");
            ConfWh confWh1 = confWhService.getOne(qw);
            if (confWh != null) {
                // 0新增 1修改 2删除
                if (dataType == CommonConstant2022.DATATYPE_TWO) {
                    confWhService.removeById(confWh1);
                } else {
                    if (confWh1 != null) {
                        try{
                            MyBeanUtils.copyBeanNotNull2Bean(confWh,confWh1);
                            confWhService.updateById(confWh1);
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    } else {
                        confWhService.save(confWh);
                    }
                }
            }
            //面单单号
        } else if ("WCMD".equals(type)) {
            //面单单号
            String transferCode = data.getString("transferCode");
            //oms订单单号
            String orderCode = data.getString("orderCode");
            //json字符串
            String pdfInfo = data.getString("pdfInfo");
            //快递编码
            String dispServiceCode = data.getString("dispServiceCode");
            LambdaQueryWrapper<BusiDayPlan> wq = new LambdaQueryWrapper<>();
            wq.eq(BusiDayPlan::getOmsOrderid, orderCode);
            List<BusiDayPlan> list = busiDayPlanService.list(wq);
            for (BusiDayPlan busiDayPlan : list) {
                busiDayPlan.setExpressNo(transferCode);
                busiDayPlan.setExpressageJson(pdfInfo);
                busiDayPlan.setDispServiceCode(dispServiceCode);
                busiDayPlanService.updateById(busiDayPlan);
            }
            LambdaQueryWrapper<BusiTaskIm> wq2 = new LambdaQueryWrapper<>();
            wq2.eq(BusiTaskIm::getOmsOrderid, orderCode);
            List<BusiTaskIm> list2 = busiTaskImService.list(wq2);
            for (BusiTaskIm busiTaskIm : list2) {
                busiTaskIm.setExpressNo(transferCode);
                busiTaskImService.updateById(busiTaskIm);
            }

        }
        return Result.OK();
    }


    /**
     * bdttwoB接口
     *
     * @param result
     * @return
     */
    @RequestMapping("/callingdataTwoB")
    @ResponseBody
    @ApiOperation(value = "bdttwoB接口", notes = "bdttwoB接口")
    @Transactional(rollbackFor = {RuntimeException.class, Exception.class})
    public Result<?> callingdataTwoB(@RequestBody JSONObject result) {
        try {
            wmsBuisUtil.savelog("BDTIN", "callingdataTwoB", result.toString(), "");
        } catch (Exception e) {
            e.printStackTrace();
        }
        Map map = new LinkedHashMap();
        StringWriter sw = null;
        //错误信息
        PrintWriter pw = null;
        JSONObject data = result.getJSONObject("data");
        log.info("bdttwoB接口:" + data);
        //订单大类(1=备货履行单，2=调拨履行单，3=发货履行单)
        String orderType = data.getString("orderType");
        //TO_B订单同步出库
        String tbdjtbck = "TBDJTBCK";
        //TO_B订单同步入库
        String tbdjtbrk = "TBDJTBRK";
        if ("1".equals(orderType)) {
            BusiImPage busiImPage = (BusiImPage) this.dataTreating(result, tbdjtbrk);
            TenantContext.setTenant(busiImPage.getTenantId());
            BusiIm busiIm = new BusiIm();
            BeanUtils.copyProperties(busiImPage, busiIm);
            //订单类别(0-TO_C订单，1-TO_B订单)
            busiIm.setTypeoforder("1");
            busiIm.setStatus("在途");
            if ("lp".equals(busiImPage.getStockType())) {
                busiIm.setOrderType("naru");
            } else if ("blp".equals(busiImPage.getStockType())) {
                busiIm.setOrderType("blprk");
            }
            busiIm.setShPlace("gys");
            busiIm.setExpectTime(new Date());
            busiIm.setPriority("0");
            busiIm.setSysOrgCode(CommonConstant2022.DEFAULT_SYSORGCODE);
            //busiIm.setState("在途");
            busiIm.setPlatformCode("200");
            if ("0".equals(busiImPage.getTallyType())) {
                BigDecimal sum = BigDecimal.ZERO;
                for (BusiImInfo busiImInfo : busiImPage.getBusiImInfoList()) {
                    sum = sum.add(new BigDecimal(busiImInfo.getBdtNum()));
                }
                busiIm.setTallyNumber(String.valueOf(sum));
                busiIm.setTallyType(CommonConstant2022.TALLYTYPE_PIECE);
            } else if ("1".equals(busiImPage.getTallyType())) {
                busiIm.setTallyType(CommonConstant2022.TALLYTYPE_BOX);
            } else if ("2".equals(busiImPage.getTallyType())) {
                busiIm.setTallyType(CommonConstant2022.TALLYTYPE_TORR);
            }
            busiIm.setShPlace("gys");
            if (CollectionUtils.isEmpty(busiImPage.getBusiImInfoList())) {
                return Result.error("C138(01):物料信息不能为空！");
            }
            List<BusiImInfo> BusiImInfoLists = new ArrayList<>();
            List<BusiImInfo> BusiImInfoList = busiImPage.getBusiImInfoList();
            for (BusiImInfo busiImInfo : BusiImInfoList) {
                BigDecimal num = new BigDecimal(busiImInfo.getBdtNum());
                busiImInfo.setPlanNum(num);
                busiImInfo.setMianjianType("mianjian");
                // TODO 生产日期和批次被写死了 需要查看OMS字段是什么
                busiImInfo.setProductionTime(busiImInfo.getProductionTime());
                if (StringUtil.isEmpty(busiImInfo.getProductionTime())) {
                    busiImInfo.setProductionTime(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
                }
                busiImInfo.setImGoodsType(busiImPage.getImGoodsType());
                busiImInfo.setTenantId(busiIm.getTenantId());
                BusiImInfoLists.add(busiImInfo);
            }
            busiIm.setImNos(busiImPage.getBusiImInfoList().get(0).getImNo());
            busiIm.setJsonBdt(data.toString());
            try {
                //查询入库单号
                LambdaQueryWrapper<BusiIm> qw = new LambdaQueryWrapper<>();
                qw.eq(BusiIm::getOmsOrderid, busiImPage.getOmsOrderid());
                BusiIm busiIm1 = busiImService.getOne(qw, false);
                if (busiIm1 != null) {
                    throw new JeecgBootException("单据已存在" + busiImPage.getOmsOrderid());
                } else {
                    busiImService.saveMain(busiIm, BusiImInfoLists);
                }
            } catch (Exception e) {
                sw = new StringWriter();
                pw = new PrintWriter(sw);
                e.printStackTrace(pw);
                String a = sw.toString();
                throw new JeecgBootException("入库生成失败" + busiImPage.getOmsOrderid() + ",错误:" + a);
            }
            //查询入库单号
            LambdaQueryWrapper<BusiIm> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiIm::getOmsOrderid, busiImPage.getOmsOrderid());
            BusiIm busiIm1 = busiImService.getOne(qw, false);
            map.put("orderCode", busiImPage.getOmsOrderid());
            map.put("warehouseCodeIn", busiIm1.getImNo());
            return Result.ok(map.toString());
        } else if ("2".equals(orderType)) {
            //入库
            BusiImPage busiImPage = (BusiImPage) this.dataTreating(result, tbdjtbrk);
            BusiIm busiIm = new BusiIm();
            BeanUtils.copyProperties(busiImPage, busiIm);
            //订单类别(0-TO_C订单，1-TO_B订单)
            busiIm.setTypeoforder("1");
            busiIm.setStatus("在途");
            busiIm.setShPlace("gys");
            busiIm.setExpectTime(new Date());
            busiIm.setPriority("0");
            if ("lp".equals(busiImPage.getStockType())) {
                busiIm.setOrderType("naru");
            } else if ("blp".equals(busiImPage.getStockType())) {
                busiIm.setOrderType("blprk");
            }
            busiIm.setShPlace("gys");
            busiIm.setSysOrgCode(CommonConstant2022.DEFAULT_SYSORGCODE);
            if ("0".equals(busiImPage.getTallyType())) {
                busiIm.setTallyType(CommonConstant2022.TALLYTYPE_PIECE);
            } else if ("1".equals(busiImPage.getTallyType())) {
                busiIm.setTallyType(CommonConstant2022.TALLYTYPE_BOX);
            } else if ("2".equals(busiImPage.getTallyType())) {
                busiIm.setTallyType(CommonConstant2022.TALLYTYPE_TORR);
            }
            if ("blp".equals(busiImPage.getImGoodsType())) {
                busiIm.setOrderType("blprk");
            }
            if (CollectionUtils.isEmpty(busiImPage.getBusiImInfoList())) {
                return Result.error("C138(02):物料信息不能为空！");
            }
            List<BusiImInfo> BusiImInfoLists = new ArrayList<>();
            List<BusiImInfo> BusiImInfoList = busiImPage.getBusiImInfoList();
            for (BusiImInfo busiImInfo : BusiImInfoList) {
                BigDecimal num = new BigDecimal(busiImInfo.getBdtNum());
                busiImInfo.setPlanNum(num);
                busiImInfo.setMianjianType("mianjian");
                busiImInfo.setProductionTime(busiImInfo.getProductionTime());
                if (StringUtil.isEmpty(busiImInfo.getProductionTime())) {
                    busiImInfo.setProductionTime(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
                }
                //busiImInfo.setImGoodsType(busiImPage.getImGoodsType());
                busiImInfo.setImGoodsType(busiImPage.getImGoodsType());
                BusiImInfoLists.add(busiImInfo);
            }
            busiIm.setImNos(busiImPage.getBusiImInfoList().get(0).getImNo());
            busiIm.setJsonBdt(data.toString());
            try {
                //查询入库单号
                LambdaQueryWrapper<BusiIm> qw = new LambdaQueryWrapper<>();
                qw.eq(BusiIm::getOmsOrderid, busiImPage.getOmsOrderid());
                BusiIm busiIm1 = busiImService.getOne(qw, false);
                if (busiIm1 != null) {
                    //throw  new  JeecgBootException("单据已存在"+busiImPage.getOmsOrderid());
                    map.put("orderCode", busiImPage.getOmsOrderid());
                    map.put("warehouseCodeIn", busiIm1.getImNo());
                    return Result.OK(map);
                } else {
                    busiImService.saveMain(busiIm, BusiImInfoLists);
                }
            } catch (Exception e) {
                throw new JeecgBootException("入库生成失败" + busiImPage.getOmsOrderid());
            }

            //出库
            List<BusiDayPlan> BusiDayPlanlists = (List<BusiDayPlan>) this.dataTreating(result, tbdjtbck);
            List<BusiDayPlan> BusiDayPlanlist = new ArrayList<>();
            //查询仓库
            LambdaQueryWrapper<ConfWh> confWhqw = new LambdaQueryWrapper<>();
            confWhqw.eq(ConfWh::getWarehouseCode, BusiDayPlanlists.get(0).getWarehouseCode());
            ConfWh confWh = confWhService.getOne(confWhqw);
            for (BusiDayPlan busiDayPlan : BusiDayPlanlists) {
                busiDayPlan.setNum(Integer.parseInt(busiDayPlan.getNums()));
                busiDayPlan.setSysOrgCode(CommonConstant2022.DEFAULT_SYSORGCODE);
                LambdaQueryWrapper<BaseGoods> basegoodsqw = new LambdaQueryWrapper<>();
                basegoodsqw.eq(BaseGoods::getMaterialCode, busiDayPlan.getPartCode());
                //查询物料
                BaseGoods baseGoods = baseGoodsService.getOne(basegoodsqw);

                //订单类别(0-TO_C订单，1-TO_B订单)
                busiDayPlan.setTypeoforder("1");
                busiDayPlan.setTqzbDate("1");
                busiDayPlan.setIsEndPlan("0");
                busiDayPlan.setIsInvalid("0");
                busiDayPlan.setIsRefuse("0");
                busiDayPlan.setStatus("未生成");
                busiDayPlan.setArriDate(new Date());
                busiDayPlan.setJsonBdt(data.toString());
                busiDayPlan.setMeaUnit(baseGoods.getBasicUnit());
                busiDayPlan.setXkGoodsNo(busiDayPlan.getPartCode());
                busiDayPlan.setIsGenerate("0");
                busiDayPlan.setSysOrgCode("A01");
                busiDayPlan.setPlanType("1");
                busiDayPlan.setFaliaoDate(new Date());
                if (confWh.getWhName().contains(CommonConstant2022.warehouseCode_BAOSHUI)) {
                    busiDayPlan.setCustomsStatus(CommonConstant2022.CUSTOMS_WQR);
                }
                BusiDayPlanlist.add(busiDayPlan);
            }
            int dataType = data.getInt("dataType");
            LambdaQueryWrapper<BusiDayPlan> wq = new LambdaQueryWrapper<>();
            wq.eq(BusiDayPlan::getOmsOrderid, BusiDayPlanlist.get(0).getOmsOrderid());
            BusiDayPlan busiDayPlanxy = busiDayPlanService.getOne(wq, false);
//            for (BusiDayPlan busiDayPlan : BusiDayPlanlist) {
//                Boolean stockbdt = this.getStockbdt(busiDayPlan.getWarehouseCode(), busiDayPlan.getNum(), null, busiDayPlan.getPartCode(), busiDayPlan.getSupCusCode(),busiDayPlan.getImGoodsType(),busiDayPlan.getImGoodsTypes(),busiDayPlan.getNoo());
//                if(stockbdt){
//                }else {
//                    listString.add(busiDayPlan.getPartCode()+",");
//                }
//            }
            // 0新增 1修改 2删除
            if (dataType == CommonConstant2022.DATATYPE_ZERO) {
                if (busiDayPlanxy == null) {
//                    if(listString.size() >0){
//                        String a = "";
//                        for (String s : listString) {
//                            a = a + s;
//                        }
//                        throw  new JeecgBootException("库存不足生成失败"+BusiDayPlanlist.get(0).getOmsOrderid()+"物料编码:"+a);
//                    }else {
                    for (BusiDayPlan busiDayPlan : BusiDayPlanlist) {
                        String uuid = "";
                        synchronized (uuid) {
                            uuid = (UUID.randomUUID().toString()).replace("-", "");
                        }
                        busiDayPlan.setId(uuid);
                        busiDayPlanService.save(busiDayPlan);
                    }

//                    }
                } else {
                    map.put("orderCode", BusiDayPlanlist.get(0).getOmsOrderid());
                    map.put("warehouseCodeOut", "");
                    return Result.OK("订单已存在");
                }
            } else if (dataType == CommonConstant2022.DATATYPE_ONE) {
                if (busiDayPlanxy == null) {
                    throw new JeecgBootException("数据不存在无法修改");
                }
                busiDayPlanService.updateBatchById(BusiDayPlanlist);
            } else if (dataType == CommonConstant2022.DATATYPE_TWO) {
                if (busiDayPlanxy == null) {
                    throw new JeecgBootException("数据不存在无法删除");
                }
                busiDayPlanService.removeByIds(BusiDayPlanlist);
            }
            //查询入库单号
            LambdaQueryWrapper<BusiIm> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiIm::getOmsOrderid, busiImPage.getOmsOrderid());
            BusiIm busiIm1 = busiImService.getOne(qw);
            map.put("orderCode", busiImPage.getOmsOrderid());
            map.put("warehouseCodeIn", busiIm1.getImNo());
            map.put("warehouseCodeOut", "");
            return Result.OK(map);
        } else if ("3".equals(orderType)) {
            //出库
            List<BusiDayPlan> BusiDayPlanlists = (List<BusiDayPlan>) this.dataTreating(result, tbdjtbck);
            List<BusiDayPlan> BusiDayPlanlist = new ArrayList<>();
            //查询仓库
            LambdaQueryWrapper<ConfWh> confWhqw = new LambdaQueryWrapper<>();
            confWhqw.eq(ConfWh::getWarehouseCode, BusiDayPlanlists.get(0).getWarehouseCode());
            ConfWh confWh = confWhService.getOne(confWhqw);
            for (BusiDayPlan busiDayPlan : BusiDayPlanlists) {
                busiDayPlan.setNum(Integer.parseInt(busiDayPlan.getNums()));
                busiDayPlan.setSysOrgCode(CommonConstant2022.DEFAULT_SYSORGCODE);
                LambdaQueryWrapper<BaseGoods> basegoodsqw = new LambdaQueryWrapper<>();
                basegoodsqw.eq(BaseGoods::getMaterialCode, busiDayPlan.getPartCode());
                //查询物料
                BaseGoods baseGoods = baseGoodsService.getOne(basegoodsqw);
                LambdaQueryWrapper<BusiDayPlan> qw = new LambdaQueryWrapper<>();
                qw.eq(BusiDayPlan::getId, busiDayPlan.getId());
                BusiDayPlan busiDayPlan1 = busiDayPlanService.getOne(qw);
                //订单类别(0-TO_C订单，1-TO_B订单)
                busiDayPlan.setTypeoforder("1");
                busiDayPlan.setTqzbDate("1");
                busiDayPlan.setIsEndPlan("0");
                busiDayPlan.setIsInvalid("0");
                busiDayPlan.setIsRefuse("0");
                busiDayPlan.setStatus("未生成");
                busiDayPlan.setArriDate(new Date());
                busiDayPlan.setMeaUnit(baseGoods.getBasicUnit());
                //busiDayPlan.setMeaUnit(baseGoods.getBasicUnit());
                busiDayPlan.setXkGoodsNo(busiDayPlan.getPartCode());
                busiDayPlan.setJsonBdt(data.toString());
                busiDayPlan.setIsGenerate("0");
                busiDayPlan.setSysOrgCode("A01");
                busiDayPlan.setPlanType("1");
                busiDayPlan.setFaliaoDate(new Date());
                if (confWh.getWhName().contains(CommonConstant2022.warehouseCode_BAOSHUI)) {
                    busiDayPlan.setCustomsStatus(CommonConstant2022.CUSTOMS_WQR);
                }
                BusiDayPlanlist.add(busiDayPlan);
            }
            int dataType = data.getInt("dataType");
            LambdaQueryWrapper<BusiDayPlan> wq = new LambdaQueryWrapper<>();
            wq.eq(BusiDayPlan::getOmsOrderid, BusiDayPlanlist.get(0).getOmsOrderid());
            BusiDayPlan busiDayPlanxy = busiDayPlanService.getOne(wq, false);
//            for (BusiDayPlan busiDayPlan : BusiDayPlanlist) {
//                Boolean stockbdt = this.getStockbdt(busiDayPlan.getWarehouseCode(), busiDayPlan.getNum(), null, busiDayPlan.getPartCode(), busiDayPlan.getSupCusCode(),busiDayPlan.getImGoodsType(),busiDayPlan.getImGoodsTypes(),busiDayPlan.getNoo());
//                if(stockbdt){
//                }else {
//                    listString.add(busiDayPlan.getPartCode()+",");
//                }
//            }
            // 0新增 1修改 2删除
            if (dataType == CommonConstant2022.DATATYPE_ZERO) {
                if (busiDayPlanxy == null) {
//                    if(listString.size() >0){
//                        String a = "";
//                        for (String s : listString) {
//                            a = a + s;
//                        }
//                        throw  new JeecgBootException("库存不足生成失败"+BusiDayPlanlist.get(0).getOmsOrderid()+"物料编码:"+a);
//                    }else {
                    for (BusiDayPlan busiDayPlan : BusiDayPlanlist) {
                        String uuid = "";
                        synchronized (uuid) {
                            uuid = (UUID.randomUUID().toString()).replace("-", "");
                        }
                        busiDayPlan.setId(uuid);
                        busiDayPlanService.save(busiDayPlan);
                    }

//                    }
                } else {
                    map.put("orderCode", BusiDayPlanlist.get(0).getOmsOrderid());
                    map.put("warehouseCodeOut", "");
                    return Result.OK("订单已存在");
                }
            } else if (dataType == CommonConstant2022.DATATYPE_ONE) {
                if (busiDayPlanxy == null) {
                    throw new JeecgBootException("数据不存在无法修改");
                }
                busiDayPlanService.updateBatchById(BusiDayPlanlist);
            } else if (dataType == CommonConstant2022.DATATYPE_TWO) {
                if (busiDayPlanxy == null) {
                    throw new JeecgBootException("数据不存在无法删除");
                }
                busiDayPlanService.removeByIds(BusiDayPlanlist);
            }
            map.put("orderCode", BusiDayPlanlist.get(0).getOmsOrderid());
            map.put("warehouseCodeOut", "");
            return Result.OK(map);
        }
        return Result.ok();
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
        if ("YGZLTB".equals(type)) {
            BaseUserPage baseUserPage = new BaseUserPage();
            for (OmsOrderdownloadConfigDetail o : list) {
                if ("1".equals(o.getOmsOrderType())) {
                    try {
                        String value = data.getString(o.getOmsPlatform());
                        if (StringUtils.isNotEmpty(value)) {
                            //调用反射set接口
                            this.assignment(o.getOmsSystem(), value, baseUserPage, BaseUserPage.class.getPackage().getName() + ".BaseUserPage");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }

          /*  if (result.getString(split[i]).startsWith("[")) {
            } else if (result.getString(split[i]).startsWith("{")) {*/
            object = baseUserPage;
            //角色同步单表类型
        } else if ("JSZLTB".equals(type)) {
            SysRole sysRole = new SysRole();
            for (OmsOrderdownloadConfigDetail o : list) {
                if ("1".equals(o.getOmsOrderType())) {
                    try {
                        String value = data.getString(o.getOmsPlatform());
                        if (StringUtils.isNotEmpty(value)) {
                            //调用反射set接口
                            this.assignment(o.getOmsSystem(), value, sysRole, SysRole.class.getPackage().getName() + ".SysRole");
                        } else {

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }
          /*  if (result.getString(split[i]).startsWith("[")) {
            } else if (result.getString(split[i]).startsWith("{")) {*/
            object = sysRole;
            //物料同步单表类型
        } else if ("SPTB".equals(type)) {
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
            //客户同步
        } else if ("KHTB".equals(type)) {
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
        } else if ("TCDJTB".equals(type)) {
            BusiDayPlan busiDayPlan = new BusiDayPlan();
            JSONArray jsonarraylist = new JSONArray();
            List<BusiDayPlan> listBusiDayPlan = new ArrayList<>();
            for (OmsOrderdownloadConfigDetail o : list) {
                if ("1".equals(o.getOmsOrderType())) {
                    try {
                        String value = data.getString(o.getOmsPlatform());
                        if (StringUtils.isNotEmpty(value)) {
                            //调用反射set接口
                            this.assignment(o.getOmsSystem(), value, busiDayPlan, BusiDayPlan.class.getPackage().getName() + ".BusiDayPlan");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }/*else if(o.getOmsOrderType().equals("3")){
                    BeanUtils.copyProperties(o,omszlistkey);
                }*/

            }

            //分组查询出list表名
            List<OmsOrderdownloadConfigDetail> gatherGroupBy = omsOrderdownloadConfigDetailMapper.getGatherGroupBy(omsz.getId());
            for (OmsOrderdownloadConfigDetail omsOrderdownloadConfigDetail : gatherGroupBy) {
                if ("orderGoodsTocs".equals(omsOrderdownloadConfigDetail.getGather())) {
                    jsonarraylist = data.getJSONArray(omsOrderdownloadConfigDetail.getGather());
                    LambdaQueryWrapper<OmsOrderdownloadConfigDetail> queryWrapper2 = new LambdaQueryWrapper<>();
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getOmsOrderType, "2");
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getGather, omsOrderdownloadConfigDetail.getGather());
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getOmsConfigId, omsOrderdownloadConfigDetail.getOmsConfigId());
                    List<OmsOrderdownloadConfigDetail> list3 = omsOrderdownloadConfigDetailService.list(queryWrapper2);
                    if (CollectionUtils.isNotEmpty(jsonarraylist)) {
                        for (int i = 0; i < jsonarraylist.size(); i++) {
                            BusiDayPlan busiDayPlan1 = new BusiDayPlan();
                            BeanUtils.copyProperties(busiDayPlan, busiDayPlan1);
                            for (OmsOrderdownloadConfigDetail o : list3) {
                                JSONObject jsonObject = data.getJSONArray(omsOrderdownloadConfigDetail.getGather()).getJSONObject(i);
                                if ("2".equals(o.getOmsOrderType())) {
                                    try {
                                        String value = jsonObject.getString(o.getOmsPlatform());
                                        if (StringUtils.isNotEmpty(value)) {
                                            this.assignment(o.getOmsSystem(), jsonObject.getString(o.getOmsPlatform()), busiDayPlan1, BusiDayPlan.class.getPackage().getName() + ".BusiDayPlan");
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            }
                            listBusiDayPlan.add(busiDayPlan1);
                        }
                    }
                }
            }
            object = listBusiDayPlan;
            //状态同步单表类型
        } else if ("ZTTB".equals(type)) {
            BdtState bdtState = new BdtState();
            for (OmsOrderdownloadConfigDetail o : list) {
                if ("1".equals(o.getOmsOrderType())) {
                    try {
                        String value = data.getString(o.getOmsPlatform());
                        if (StringUtils.isNotEmpty(value)) {
                            //调用反射set接口
                            this.assignment(o.getOmsSystem(), value, bdtState, BdtState.class.getPackage().getName() + ".BdtState");
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }
          /*  if (result.getString(split[i]).startsWith("[")) {
            } else if (result.getString(split[i]).startsWith("{")) {*/
            object = bdtState;
        } else if ("TBDJTBRK".equals(type)) {
            BusiImPage busiImPage = new BusiImPage();
            JSONArray jsonarraylist = new JSONArray();
            List<BusiImInfo> BusiImInfoList = new ArrayList<>();
            for (OmsOrderdownloadConfigDetail o : list) {
                if ("1".equals(o.getOmsOrderType())) {
                    try {
                        String value = data.getString(o.getOmsPlatform());
                        if (StringUtils.isNotEmpty(value)) {
                            //调用反射set接口
                            this.assignment(o.getOmsSystem(), value, busiImPage, BusiImPage.class.getPackage().getName() + ".BusiImPage");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }
            //分组查询出list表名
            List<OmsOrderdownloadConfigDetail> gatherGroupBy = omsOrderdownloadConfigDetailMapper.getGatherGroupBy(omsz.getId());
            for (OmsOrderdownloadConfigDetail omsOrderdownloadConfigDetail : gatherGroupBy) {
                if ("orderTobCustoms".equals(omsOrderdownloadConfigDetail.getGather())) {
                    jsonarraylist = data.getJSONArray(omsOrderdownloadConfigDetail.getGather());
                    LambdaQueryWrapper<OmsOrderdownloadConfigDetail> queryWrapper2 = new LambdaQueryWrapper<>();
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getOmsOrderType, "2");
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getGather, omsOrderdownloadConfigDetail.getGather());
                    List<OmsOrderdownloadConfigDetail> list3 = omsOrderdownloadConfigDetailService.list(queryWrapper2);
                    if (CollectionUtils.isNotEmpty(jsonarraylist)) {
                        for (int i = 0; i < jsonarraylist.size(); i++) {
                            BusiImInfo busiImInfo = new BusiImInfo();
                            for (OmsOrderdownloadConfigDetail o : list3) {
                                if ("2".equals(o.getOmsOrderType())) {
                                    JSONObject jsonObject = data.getJSONArray(omsOrderdownloadConfigDetail.getGather()).getJSONObject(i);
                                    try {
                                        String value = jsonObject.getString(o.getOmsPlatform());
                                        if (StringUtils.isNotEmpty(value)) {
                                            this.assignment(o.getOmsSystem(), jsonObject.getString(o.getOmsPlatform()), busiImInfo, BusiImInfo.class.getPackage().getName() + ".BusiImInfo");
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }

                                }
                            }
                            BusiImInfoList.add(busiImInfo);
                        }
                    }
                }
                if ("orderTobBoxes".equals(omsOrderdownloadConfigDetail.getGather())) {
                    jsonarraylist = data.getJSONArray(omsOrderdownloadConfigDetail.getGather());
                    LambdaQueryWrapper<OmsOrderdownloadConfigDetail> queryWrapper2 = new LambdaQueryWrapper<>();
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getOmsOrderType, "2");
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getGather, omsOrderdownloadConfigDetail.getGather());
                    List<OmsOrderdownloadConfigDetail> list3 = omsOrderdownloadConfigDetailService.list(queryWrapper2);
                    if (CollectionUtils.isNotEmpty(jsonarraylist)) {
                        for (OmsOrderdownloadConfigDetail o : list3) {
                            if ("2".equals(o.getOmsOrderType())) {
                                this.assignment(o.getOmsSystem(), String.valueOf(jsonarraylist.size()), busiImPage, BusiImPage.class.getPackage().getName() + ".BusiImPage");
                            }
                        }
                    }

                }
            }
            busiImPage.setBusiImInfoList(BusiImInfoList);
            object = busiImPage;
            //状态同步单表类型
        } else if ("TBDJTBCK".equals(type)) {
            BusiDayPlan busiDayPlan = new BusiDayPlan();
            JSONArray jsonarraylist = new JSONArray();
            // TODO: 2023/6/22 CEZ622
            List<BusiDayPlan> listBusiDayPlan = new ArrayList<>();
            for (OmsOrderdownloadConfigDetail o : list) {
                if ("1".equals(o.getOmsOrderType())) {
                    try {
                        String value = data.getString(o.getOmsPlatform());
                        if (StringUtils.isNotEmpty(value)) {
                            //调用反射set接口
                            this.assignment(o.getOmsSystem(), value, busiDayPlan, BusiDayPlan.class.getPackage().getName() + ".BusiDayPlan");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }/*else if(o.getOmsOrderType().equals("3")){
                    BeanUtils.copyProperties(o,omszlistkey);
                }*/

            }

            //分组查询出list表名
            List<OmsOrderdownloadConfigDetail> gatherGroupBy = omsOrderdownloadConfigDetailMapper.getGatherGroupBy(omsz.getId());
            for (OmsOrderdownloadConfigDetail omsOrderdownloadConfigDetail : gatherGroupBy) {
                if ("orderTobCustoms".equals(omsOrderdownloadConfigDetail.getGather())) {
                    jsonarraylist = data.getJSONArray(omsOrderdownloadConfigDetail.getGather());
                    LambdaQueryWrapper<OmsOrderdownloadConfigDetail> queryWrapper2 = new LambdaQueryWrapper<>();
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getOmsOrderType, "2");
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getGather, omsOrderdownloadConfigDetail.getGather());
                    List<OmsOrderdownloadConfigDetail> list3 = omsOrderdownloadConfigDetailService.list(queryWrapper2);
                    if (CollectionUtils.isNotEmpty(jsonarraylist)) {
                        for (int i = 0; i < jsonarraylist.size(); i++) {
                            BusiDayPlan busiDayPlan1 = new BusiDayPlan();
                            BeanUtils.copyProperties(busiDayPlan, busiDayPlan1);
                            for (OmsOrderdownloadConfigDetail o : list3) {
                                JSONObject jsonObject = data.getJSONArray(omsOrderdownloadConfigDetail.getGather()).getJSONObject(i);
                                if ("2".equals(o.getOmsOrderType())) {
                                    try {
                                        this.assignment(o.getOmsSystem(), jsonObject.getString(o.getOmsPlatform()), busiDayPlan1, BusiDayPlan.class.getPackage().getName() + ".BusiDayPlan");
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            }
                            listBusiDayPlan.add(busiDayPlan1);
                        }
                    }
                }
            }
            object = listBusiDayPlan;
            //同步提货单
        } else if ("TBTHD".equals(type)) {
            BusiLadingOrder busiLadingOrder = new BusiLadingOrder();
            JSONArray jsonarraylist = new JSONArray();
            StringBuilder bagno2 = new StringBuilder();
            for (OmsOrderdownloadConfigDetail o : list) {
                if ("1".equals(o.getOmsOrderType())) {
                    try {
                        String value = data.getString(o.getOmsPlatform());
                        if (StringUtils.isNotEmpty(value)) {
                            //调用反射set接口
                            this.assignment(o.getOmsSystem(), value, busiLadingOrder, BusiLadingOrder.class.getPackage().getName() + ".BusiLadingOrder");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }/*else if(o.getOmsOrderType().equals("3")){
                    BeanUtils.copyProperties(o,omszlistkey);
                }*/

            }

            //分组查询出list表名
            List<OmsOrderdownloadConfigDetail> gatherGroupBy = omsOrderdownloadConfigDetailMapper.getGatherGroupBy(omsz.getId());
            for (OmsOrderdownloadConfigDetail omsOrderdownloadConfigDetail : gatherGroupBy) {
                if ("orderTobCustoms".equals(omsOrderdownloadConfigDetail.getGather())) {
                    jsonarraylist = data.getJSONArray(omsOrderdownloadConfigDetail.getGather());
                    LambdaQueryWrapper<OmsOrderdownloadConfigDetail> queryWrapper2 = new LambdaQueryWrapper<>();
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getOmsOrderType, "2");
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getGather, omsOrderdownloadConfigDetail.getGather());
                    List<OmsOrderdownloadConfigDetail> list3 = omsOrderdownloadConfigDetailService.list(queryWrapper2);
                    if (CollectionUtils.isNotEmpty(jsonarraylist)) {
                        for (int i = 0; i < jsonarraylist.size(); i++) {
                            for (OmsOrderdownloadConfigDetail o : list3) {
                                if ("2".equals(o.getOmsOrderType())) {
                                    JSONObject jsonObject = data.getJSONArray(omsOrderdownloadConfigDetail.getGather()).getJSONObject(i);
                                    String bagno = jsonObject.getString(o.getOmsPlatform());
                                    bagno2.append(bagno).append(",");
                                }
                            }
                        }
                    }
                }
            }
            object = busiLadingOrder;
            busiLadingOrder.setBagNo(bagno2.toString());
            //仓库同步
        } else if ("WDZLTB".equals(type)) {
            ConfWh confWh = new ConfWh();
            for (OmsOrderdownloadConfigDetail o : list) {
                if ("1".equals(o.getOmsOrderType())) {
                    try {
                        String value = data.getString(o.getOmsPlatform());
                        if (StringUtils.isNotEmpty(value)) {
                            //调用反射set接口
                            this.assignment(o.getOmsSystem(), value, confWh, ConfWh.class.getPackage().getName() + ".ConfWh");
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }
          /*  if (result.getString(split[i]).startsWith("[")) {
            } else if (result.getString(split[i]).startsWith("{")) {*/
            object = confWh;
        } else if ("TBYBCK".equals(type)) {
            BusiOmPage busiOmPage = new BusiOmPage();
            JSONArray jsonarraylist = new JSONArray();
            List<BusiOmInfo> BusiOmInfoList = new ArrayList<>();
            for (OmsOrderdownloadConfigDetail o : list) {
                if ("1".equals(o.getOmsOrderType())) {
                    try {
                        String value = data.getString(o.getOmsPlatform());
                        if (StringUtils.isNotEmpty(value)) {
                            //调用反射set接口
                            this.assignment(o.getOmsSystem(), value, busiOmPage, BusiOmPage.class.getPackage().getName() + ".BusiOmPage");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }
            //分组查询出list表名
            List<OmsOrderdownloadConfigDetail> gatherGroupBy = omsOrderdownloadConfigDetailMapper.getGatherGroupBy(omsz.getId());
            for (OmsOrderdownloadConfigDetail omsOrderdownloadConfigDetail : gatherGroupBy) {
                if ("orderGoodsTocs".equals(omsOrderdownloadConfigDetail.getGather())) {
                    jsonarraylist = data.getJSONArray(omsOrderdownloadConfigDetail.getGather());
                    LambdaQueryWrapper<OmsOrderdownloadConfigDetail> queryWrapper2 = new LambdaQueryWrapper<>();
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getOmsOrderType, "2");
                    queryWrapper2.eq(OmsOrderdownloadConfigDetail::getGather, omsOrderdownloadConfigDetail.getGather());
                    List<OmsOrderdownloadConfigDetail> list3 = omsOrderdownloadConfigDetailService.list(queryWrapper2);
                    if (CollectionUtils.isNotEmpty(jsonarraylist)) {
                        for (int i = 0; i < jsonarraylist.size(); i++) {
                            BusiOmInfo busiOmInfo = new BusiOmInfo();
                            for (OmsOrderdownloadConfigDetail o : list3) {
                                if ("2".equals(o.getOmsOrderType())) {
                                    JSONObject jsonObject = data.getJSONArray(omsOrderdownloadConfigDetail.getGather()).getJSONObject(i);
                                    try {
                                        String value = jsonObject.getString(o.getOmsPlatform());
                                        if (StringUtils.isNotEmpty(value)) {
                                            this.assignment(o.getOmsSystem(), jsonObject.getString(o.getOmsPlatform()), busiOmInfo, BusiOmInfo.class.getPackage().getName() + ".BusiOmInfo");
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }

                                }
                            }
                            BusiOmInfoList.add(busiOmInfo);
                        }
                    }
                }
            }
            busiOmPage.setBusiOmInfoList(BusiOmInfoList);
            object = busiOmPage;
            //状态同步单表类型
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


    /**
     * 根据token获取用户
     *
     * @param
     * @return
     */
    @AutoLog(value = "根据token获取用户")
    @ApiOperation(value = "根据token获取用户", notes = "根据token获取用户")
    @GetMapping(value = "/tokenUsers")
    @Transactional
    public Result tokenUsers(@RequestParam(name = "token") String token) {
        String username = JwtUtil.getUsername(token);
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        qw.eq(SysUser::getUsername, username);
        SysUser sysUser = sysUserService.getOne(qw);
        return Result.ok(String.valueOf(sysUser));
    }


    /* *
     *bdt跳转wms接口
     * @param
     * @return
     */
    @RequestMapping("/bdtlogin")
    @ResponseBody
    @Transactional
    public Result<?> bdtlogin(@RequestBody JSONObject jsonObject) {
        try {
            wmsBuisUtil.savelog("BDTIN", "bdtlogin", jsonObject.toString(), "");


        } catch (Exception e) {
            e.printStackTrace();
        }
        JSONObject data = jsonObject.getJSONObject("data");
        String employeeCode = data.getString("employeeCode");
        String languageType = data.getString("languageType");
        String path = data.getString("path");
        //RedisUtil bean = SpringContextUtils.getBean(RedisUtil.class);
        //
        String s = String.valueOf(System.currentTimeMillis());
        //6位随机数
        String s2 = RandomStringUtils.randomNumeric(6);
        //code
        String code = s + s2;
        //存入缓存中
        redisUtil.set(code, employeeCode);
        String url = sysDictService.getTextByCode(BDT_API_IP, URLCALLBACK);

//        String pathurl = "http://110.41.168.57:8080" + path + "?code=" + code +"&languageType=" + languageType;
        String pathurl = url + path + "?code=" + code + "&languageType=" + languageType;
        Map map = new HashMap();
        map.put("reqId", code);
        map.put("successUrl", pathurl);
        return Result.ok(String.valueOf(map));
    }


    /* *
     * 前端通过code获取用户信息
     * @param
     * @return
     */
    @AutoLog(value = "前端通过code获取用户信息")
    @ApiOperation(value = "前端通过code获取用户信息", notes = "前端通过code获取用户信息")
    @GetMapping(value = "/getCodeUser")
    @Transactional
    public Result getCodeUser(@RequestParam(name = "code") String code) {
        //RedisUtil bean = SpringContextUtils.getBean(RedisUtil.class);
        Map map = new HashMap();
        String employeeCode = (String) redisUtil.get(code);
        LambdaQueryWrapper<BaseUser> qw = new LambdaQueryWrapper<>();
        qw.eq(BaseUser::getUserNo, employeeCode);
        BaseUser baseUser = baseUserService.getOne(qw);
        if (baseUser != null) {
            map.put("employeeCode", employeeCode);
        } else {
            throw new JeecgBootException("用户不存在");
        }
        boolean b = redisUtil.hasKey(code);
        if (!b) {
            throw new JeecgBootException("code码不存在或已过期");
        }
        redisUtil.del(code);
        map.put("employeeCode", employeeCode);
        return Result.ok(String.valueOf(map));
    }


    /**
     * 判断是否有库存
     */
    public Boolean getStockbdt(String whon,
                               Integer num,
                               String outmType,
                               String goodNo,
                               String supplierCode,
                               String kctype,
                               String useType,
                               String goodsBatch) {
        Boolean fla = false;
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getWarehouseCode, whon);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.gt(BusiStockWv::getUseableNum, 0);
        if (StringUtils.isNotEmpty(outmType)) {
            qwStockWv.eq(BusiStockWv::getUseType, outmType);
        }
        qwStockWv.eq(BusiStockWv::getStorageType, kctype);

        qwStockWv.eq(BusiStockWv::getMaterialCode, goodNo);
        qwStockWv.eq(BusiStockWv::getSupplierCode, supplierCode);
        if (StringUtils.isNotEmpty(goodsBatch)) {
            qwStockWv.eq(BusiStockWv::getImBatchNo, goodsBatch);
        }
        if ("lp".equals(kctype)) {
            qwStockWv.eq(BusiStockWv::getStorTypeNo, "500");
        } else if ("blp".equals(kctype)) {
            qwStockWv.eq(BusiStockWv::getStorTypeNo, "1700");
        } else if ("yb".equals(kctype)) {
            qwStockWv.eq(BusiStockWv::getStorTypeNo, "800");
        }
        List<BusiStockWv> list = stockService.list(qwStockWv);
        BigDecimal sum = BigDecimal.ZERO;
        for (BusiStockWv busiStockWv : list) {
            sum = sum.add(busiStockWv.getUseableNum());
        }
        Integer sumcount = Integer.parseInt(sum.toString().replaceAll("[.](.*)", ""));
        if (num <= sumcount && num > 0) {
            fla = true;
        }
        return fla;
    }


    /**
     * bdt调用该接口查询剩余库存
     *
     * @return
     */
    @AutoLog(value = "bdt调用该接口查询剩余库存")
    @ApiOperation(value = "bdt调用该接口查询剩余库存", notes = "bdt调用该接口查询剩余库存")
    @PostMapping(value = "/addbdtpushpermission")
    public Result<?> addbdtpushpermission(@RequestBody JSONObject result) {
        try {
            wmsBuisUtil.savelog("BDTIN", "addbdtpushpermission", result.toString(), "");

        } catch (Exception e) {
            e.printStackTrace();
        }
        JSONObject data = result.getJSONObject("data");
        String qryType = data.getString("qryType");
        LambdaQueryWrapper<BusiStockWv> qw = new LambdaQueryWrapper();
        List<BusiStockWv> list = new LinkedList<>();
        //客户编码
        String customerCode = data.getString("customerCode");
        //物料编码
        String goodsId = data.getString("goodsId");
        //仓库编码
        String siteCode = data.getString("siteCode");
        qw.gt(BusiStockWv::getStockNum, 0);
        qw.gt(BusiStockWv::getUseableNum, 0);
        qw.eq(BusiStockWv::getStorageType, "lp").or().eq(BusiStockWv::getStorageType, "blp");
        if ("0".equals(qryType)) {
            if (StringUtils.isNotEmpty(customerCode)) {
                qw.in(BusiStockWv::getSupplierCode, customerCode);
            }
            if (StringUtils.isNotEmpty(goodsId)) {
                qw.in(BusiStockWv::getMaterialCode, goodsId);
            }
            if (StringUtils.isNotEmpty(siteCode)) {
                qw.in(BusiStockWv::getWarehouseCode, siteCode);
            }
            list = stockService.list(qw);
        } else if ("1".equals(qryType)) {
            if (StringUtils.isNotEmpty(siteCode)) {
                qw.in(BusiStockWv::getWarehouseCode, siteCode);
            }
            list = stockService.list(qw);
        } else if ("2".equals(qryType)) {
            if (StringUtils.isNotEmpty(customerCode)) {
                qw.in(BusiStockWv::getSupplierCode, customerCode);
            }
            list = stockService.list(qw);
        }
        return Result.ok(String.valueOf(list));
    }

    /**
     * bdt角色绑定的菜单接口同步
     *
     * @return
     */
    @AutoLog(value = "bdt角色绑定的菜单接口同步")
    @ApiOperation(value = "bdt角色绑定的菜单接口同步", notes = "bdt角色绑定的菜单接口同步")
    @PostMapping(value = "/tbSyncRoleMenu")
    public Result<?> tbSyncRoleMenu(@RequestBody JSONObject result) {
        try {
            wmsBuisUtil.savelog("BDTIN", "tbSyncRoleMenu", result.toString(), "");

        } catch (Exception e) {
            e.printStackTrace();
        }
        JSONObject data = result.getJSONObject("data");
        if (!data.isEmpty()) {
            //角色id
            String roleid = data.getString("id");
            //根据角色id查询角色id
            LambdaQueryWrapper<SysRole> qw = new LambdaQueryWrapper<>();
            qw.eq(SysRole::getId, roleid);
            SysRole sysRole = sysRoleService.getOne(qw);
            if (sysRole == null) {
                throw new JeecgBootException("角色不存在");
            }
            sysRoleMapper.deleteRolePermissionRelation(roleid);
            //菜单集合
            JSONArray menus = data.getJSONArray("menus");
            for (int i = 0; i < menus.size(); i++) {
                System.out.println("----" + menus.getJSONObject(i));
                JSONObject jsonObject = menus.getJSONObject(i);
                //添加
                sysRolePermissionService.save(new SysRolePermission(roleid, jsonObject.getString("menuCode")));
                //按钮集合
                JSONArray buttons = jsonObject.getJSONArray("buttons");
                if (buttons != null) {
                    for (int c = 0; c < buttons.size(); c++) {
                        JSONObject jsonObjectButton = null;
                        try {
                            //得到button集合
                            jsonObjectButton = buttons.getJSONObject(i);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (jsonObjectButton != null) {
                            //添加
                            sysRolePermissionService.save(new SysRolePermission(roleid, jsonObjectButton.getString("buttonCode")));
                        }
                    }
                }

            }

        } else {
            throw new JeecgBootException("对象为空");
        }
        return Result.ok();
    }


    /**
     * 增值服务接口同步
     *
     * @return
     */
    @AutoLog(value = "增值服务接口同步")
    @ApiOperation(value = "增值服务接口同步", notes = "增值服务接口同步")
    @PostMapping(value = "/tbsendAddedCommand")
    public Result<?> tbsendAddedCommand(@RequestBody JSONObject result) throws Exception {
        try {
            wmsBuisUtil.savelog("BDTIN", "tbsendAddedCommand", result.toString(), "");
        } catch (Exception e) {
            e.printStackTrace();
        }
        JSONObject data = result.getJSONObject("data");
        if (!data.isEmpty()) {
            //仓库编码
            String siteCode = data.getString("siteCode");
            //按照类型判断
            if ("盘点".equals(data.getString("serviceType"))) {
                if ("按库位".equals(data.getString("opType"))) {
                    LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                    //qwStockWv.eq(BusiStockWv::getWarehouseCode,siteCode);
                    qwStockWv.gt(BusiStockWv::getStockNum, 0);
                    qwStockWv.gt(BusiStockWv::getUseableNum, 0);
                    qwStockWv.eq(BusiStockWv::getStorageType, "lp").or().eq(BusiStockWv::getStorageType, "blp");
                    qwStockWv.eq(BusiStockWv::getSupplierCode, data.getString("customerCode"));
                    qwStockWv.eq(BusiStockWv::getStorageCode, data.getString("currentLocationCode"));
                    List<BusiStockWv> busiStockWvlist = stockService.list(qwStockWv);
                    if (CollectionUtils.isEmpty(busiStockWvlist)) {
                        throw new JeecgBootException("无需盘点");
                    }
                    ApiZZPDPostPage apiPDPostPage = new ApiZZPDPostPage();
                    apiPDPostPage.setList01(busiStockWvlist);
                    apiPDPostPage.setPdType(CommonConstant.TASK_TYPE_MINGPAN);
                    apiPDPostPage.setQuery01(data.getString("serviceCode"));
                    try {
                        webApiPostControlers.ZzPdFinish(apiPDPostPage, null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else if ("按物料编码".equals(data.getString("opType"))) {
                    LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                    //qwStockWv.eq(BusiStockWv::getWarehouseCode,siteCode);
                    qwStockWv.gt(BusiStockWv::getStockNum, 0);
                    qwStockWv.gt(BusiStockWv::getUseableNum, 0);
                    qwStockWv.eq(BusiStockWv::getStorageType, "lp").or().eq(BusiStockWv::getStorageType, "blp");
                    qwStockWv.eq(BusiStockWv::getMaterialCode, data.getString("goodsSku"));
                    qwStockWv.eq(BusiStockWv::getSupplierCode, data.getString("customerCode"));
                    List<BusiStockWv> busiStockWvlist = stockService.list(qwStockWv);
                    if (CollectionUtils.isEmpty(busiStockWvlist)) {
                        throw new JeecgBootException("无需盘点");
                    }
                    ApiZZPDPostPage apiPDPostPage = new ApiZZPDPostPage();
                    apiPDPostPage.setList01(busiStockWvlist);
                    apiPDPostPage.setPdType(CommonConstant.TASK_TYPE_MINGPAN);
                    apiPDPostPage.setQuery01(data.getString("serviceCode"));
                    try {
                        webApiPostControlers.ZzPdFinish(apiPDPostPage, null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                } else if ("静盘".equals(data.getString("opType"))) {
                    LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                    //qwStockWv.eq(BusiStockWv::getWarehouseCode,siteCode);
                    qwStockWv.gt(BusiStockWv::getStockNum, 0);
                    qwStockWv.gt(BusiStockWv::getUseableNum, 0);
                    qwStockWv.eq(BusiStockWv::getStorageType, "lp").or().eq(BusiStockWv::getStorageType, "blp");
                    qwStockWv.eq(BusiStockWv::getSupplierCode, data.getString("customerCode"));
                    List<BusiStockWv> busiStockWvlist = stockService.list(qwStockWv);
                    if (CollectionUtils.isEmpty(busiStockWvlist)) {
                        throw new JeecgBootException("无需盘点");
                    }
                    ApiZZPDPostPage apiPDPostPage = new ApiZZPDPostPage();
                    apiPDPostPage.setList01(busiStockWvlist);
                    apiPDPostPage.setPdType(CommonConstant.TASK_TYPE_MINGPAN);
                    apiPDPostPage.setQuery01(data.getString("serviceCode"));
                    try {
                        webApiPostControlers.ZzPdFinish(apiPDPostPage, null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } else if ("动盘".equals(data.getString("opType"))) {
                QueryWrapper<ConfChkUnit> qws = new QueryWrapper();
                qws.lt("next_exec_time", DateUtils.getDate("yyyy-MM-dd HH:mm:ss")).or().isNull("next_exec_time");
                qws.orderByAsc("create_time");
                List<ConfChkUnit> list2 = confChkUnitService.list(qws);
                System.out.println(DateUtils.getDate("yyyy-MM-dd HH:mm:ss"));
                for (int i = 0; i < list2.size(); i++) {
                    ConfChkUnit confChkUnit = list2.get(i);
                    try {
                        //根据配置生成对应的盘点任务
                        createChkTask(confChkUnit);
                        confChkUnit.setCurExecResult("成功");
                        String isMovePlate = confChkUnit.getIsMovePlate();
                        if ("Y".equals(isMovePlate)) {//生成动碰盘点
                            List<BusiTaskImHis> list = busiTaskImHisService.getTaskImHisByDPP(confChkUnit.getWarehouseCode(),confChkUnit.getStorTypeNo());
                            List<BusiStockWv> listall = new ArrayList<>();
                            ApiZZPDPostPage apiPDPostPage = new ApiZZPDPostPage();
                            apiPDPostPage.setPdType(CommonConstant.TASK_TYPE_MINGPAN);
                            for (BusiTaskImHis busiTaskImHis : list) {
                                String binnoFrom = "";
                                String binnoTo = "";
                                String materialCode = "";
                                binnoFrom = busiTaskImHis.getSourceStorage();
                                binnoTo = busiTaskImHis.getTarStorage();
                                materialCode = busiTaskImHis.getMaterialCode();
                                busiTaskImHis.setDealStatus("已生成盘点任务");
                                busiTaskImHisService.updateById(busiTaskImHis);
                                QueryWrapper<BusiStockWv> stockWvQueryWrapper = new QueryWrapper<BusiStockWv>();
                                stockWvQueryWrapper.eq("STOR_TYPE_NO", confChkUnit.getStorTypeNo());
                                stockWvQueryWrapper.eq("storage_Code", binnoFrom).or().eq("storage_Code", binnoTo);
                                stockWvQueryWrapper.eq("goods_No", materialCode);
                                List<BusiStockWv> list1 = busiStockWvService.list(stockWvQueryWrapper);
                                listall.addAll(list1);
                            }
                            apiPDPostPage.setList01(listall);
                            apiPDPostPage.setQuery01(data.getString("serviceCode"));
                            if (!org.springframework.util.CollectionUtils.isEmpty(listall)) {
                                webApiPostControler.ZzPdFinish(apiPDPostPage, null);
                            }
                        }

                    } catch (Exception e) {
                        String errMessage = e.getMessage();
                        log.info("配置id【" + confChkUnit.getId() + "】，时间=" + DateUtils.getDate("yyyy-MM-dd HH:mm:ss") + "，异常信息=" + errMessage);
                        if (errMessage.length() > 950) {
                            errMessage = errMessage.substring(0, 950);
                        }
                        confChkUnit.setCurExecResult("失败，异常信息=" + errMessage);
                        continue;
                    } finally {
                        //更新时间
                        updateNextTaskTime(confChkUnit);
                    }
                }
            } else if ("移库".equals(data.getString("serviceType"))) {
                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                qwStockWv.eq(BusiStockWv::getWarehouseCode, siteCode);
                qwStockWv.gt(BusiStockWv::getStockNum, 0);
                qwStockWv.gt(BusiStockWv::getUseableNum, 0);
                qwStockWv.eq(BusiStockWv::getStorageCode, data.getString("currentLocationCode"));
                qwStockWv.eq(BusiStockWv::getMaterialCode, data.getString("goodsSku"));
                qwStockWv.eq(BusiStockWv::getSupplierCode, data.getString("customerCode"));
                qwStockWv.eq(BusiStockWv::getStorageCode, data.getString("currentLocationCode"));
                List<BusiStockWv> busiStockWvlist = stockService.list(qwStockWv);
                //本次
                if(CollectionUtils.isNotEmpty(busiStockWvlist)){

                BigDecimal bcnum = new BigDecimal(data.getString("quantity"));
                for (BusiStockWv busiStockWv : busiStockWvlist) {
                    //整数
                    if (busiStockWv.getUseableNum().compareTo(bcnum) == 0) {
                        BusiStock busiStock = new BusiStock();
                        BeanUtils.copyProperties(busiStockWv, busiStock);
                        busiStock.setServiceCode(data.getString("serviceCode"));
                        busiStock.setServiceType(data.getString("serviceType"));
                        busiStock.setCompleteNum(bcnum);
                        //busiStock.setTarStackNo("AA321334");
                        busiStock.setTarStorage(data.getString("destLocationCode"));
                        busiTaskYikuService.generateTaskYikuByStock(busiStock);
                        break;
                        //大于库存可用数量
                    } else if (bcnum.compareTo(busiStockWv.getUseableNum()) == 1) {
                        BusiStock busiStock = new BusiStock();
                        BeanUtils.copyProperties(busiStockWv, busiStock);
                        busiStock.setServiceCode(data.getString("serviceCode"));
                        busiStock.setServiceType(data.getString("serviceType"));
                        busiStock.setCompleteNum(busiStockWv.getUseableNum());
                        //busiStock.setTarStackNo("AA321334");
                        //busiStock.setTarStorage(data.getString("destLocationCode"));
                        busiTaskYikuService.generateTaskYikuByStock(busiStock);
                        bcnum = bcnum.subtract(busiStockWv.getUseableNum());
                        //小于库存可用数量
                    } else if (bcnum.compareTo(busiStockWv.getUseableNum()) == -1 && bcnum.compareTo(BigDecimal.ZERO) != 0) {
                        BusiStock busiStock = new BusiStock();
                        BeanUtils.copyProperties(busiStockWv, busiStock);
                        busiStock.setServiceCode(data.getString("serviceCode"));
                        busiStock.setServiceType(data.getString("serviceType"));
                        busiStock.setCompleteNum(bcnum);
                          busiTaskYikuService.generateTaskYikuByStock(busiStock);
                        break;
                    } else {
                        break;
                    }
                }

                } else {
                    throw new JeecgBootException("库存不足无法产生增值服务");
                }

            } else if ("下预包装".equals(data.getString("serviceType"))) {
                BusiOmPage busiOmPage = new BusiOmPage();
                List<String> listString = new ArrayList<>();
                List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
                BusiOm busiOm = new BusiOm();
                busiOmPage.setSysOrgCode("A01");
                busiOmPage.setStatus("未完成");
                busiOmPage.setPriority("0");
                busiOmPage.setWarehouseCode(siteCode);
                busiOmPage.setIsGenerate("0");
                busiOmPage.setOmType("ybjh");
                busiOmPage.setNeedDept("总装");
                busiOmPage.setWorkClass("dayTime");
                busiOmPage.setLinkType("ybjh");
                busiOmPage.setPlanTime(new Date());
                busiOmPage.setEndTime(new Date());
                busiOmPage.setNumberOfPrepackages(data.getString("quantity"));
                busiOmPage.setSupplierCode(data.getString("customerCode"));
                busiOmPage.setSupplierName(data.getString("customerName"));
                busiOmPage.setRemark(data.getString("serviceCode"));
                //物料明细
                JSONArray details = data.getJSONArray("details");
                for (int i = 0; i < details.size(); i++) {
                    JSONObject jsonObject = details.getJSONObject(i);
                    //物料数量
                    BigDecimal goodsquantity = new BigDecimal(jsonObject.getString("quantity"));
                    //预包装数量
                    BigDecimal quantitys = new BigDecimal(data.getString("quantity"));
                    //物料总数量
                    BigDecimal sum = goodsquantity.multiply(quantitys);
                    BusiOmInfo busiOmInfo = new BusiOmInfo();
                    busiOmInfo.setMaterialCode(jsonObject.getString("goodsSku"));
                    busiOmInfo.setMaterialName(jsonObject.getString("materialName"));
                    busiOmInfo.setPlanNum(sum);
                    //查询物料主数据
                    LambdaQueryWrapper<BaseGoods> basegoodsqw = new LambdaQueryWrapper<>();
                    basegoodsqw.eq(BaseGoods::getMaterialCode, jsonObject.getString("goodsSku"));
                    //查询物料
                    BaseGoods baseGoods = baseGoodsService.getOne(basegoodsqw);
                    busiOmInfo.setUnit(baseGoods.getBasicUnit());
                    busiOmInfo.setImGoodsType(data.getString("groupCode"));
                    busiOmInfo.setSupplierCode(data.getString("customerCode"));
                    busiOmInfo.setSupplierName(data.getString("customerName"));
                    busiOmInfoList.add(busiOmInfo);

                    busiOmPage.setBusiOmInfoList(busiOmInfoList);
                    BeanUtils.copyProperties(busiOmPage, busiOm);
                }
                busiOmController.add(busiOmPage);
                BmsCostSource bmsCostSource = new BmsCostSource();
                bmsCostSource.setCostObjName(data.getString("customerName"));
                bmsCostSource.setCostObjNo(data.getString("customerCode"));
                bmsCostSource.setCostObjType("sup");
                bmsCostSource.setCostSDesc(data.getString("serviceType"));
                bmsCostSource.setCostSName("预包费");
                bmsCostSource.setCostSNo("76");
                bmsCostSource.setCostSoDate(new Date());
                bmsCostSource.setCostSoName(data.getString("serviceType"));
                String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_SOURCE, "JFLY");
                bmsCostSource.setCostSoNo(code);
                bmsCostSource.setCostSoSum(new BigDecimal(data.getString("quantity")));
                bmsCostSource.setServiceCode(data.getString("serviceCode"));
                try {
                    bmsCostSource.setCostSoUnit(data.getString("unit"));
                } catch (Exception e) {
                    log.info(e.getMessage());
                }
                bmsCostSource.setStatus("未完成");
                bmsCostSourceService.save(bmsCostSource);
                //其他类型
            } else if ("理货".equals(data.getString("serviceType"))) {
                if ("理货到件".equals(data.getString("opType"))) {
                    BmsCostSource bmsCostSource = new BmsCostSource();
                    bmsCostSource.setCostObjName(data.getString("customerName"));
                    bmsCostSource.setCostObjNo(data.getString("customerCode"));
                    bmsCostSource.setCostObjType("sup");
                    bmsCostSource.setCostSDesc(data.getString("serviceType"));
                    bmsCostSource.setCostSName("理货上架费-件");
                    bmsCostSource.setCostSNo("3");
                    bmsCostSource.setCostSoDate(new Date());
                    bmsCostSource.setCostSoName(data.getString("goodsSku"));
                    String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_SOURCE, "JFLY");
                    bmsCostSource.setCostSoNo(code);
                    bmsCostSource.setCostSoSum(null);
                    bmsCostSource.setServiceCode(data.getString("serviceCode"));
                    bmsCostSource.setWarehouseCode(data.getString("siteCode"));
                    bmsCostSource.setCostSoUnit(data.getString("unit"));
                    bmsCostSource.setStatus("未完成");
                    bmsCostSourceService.save(bmsCostSource);
                } else if ("理货到托".equals(data.getString("opType"))) {
                    BmsCostSource bmsCostSource = new BmsCostSource();
                    bmsCostSource.setCostObjName(data.getString("customerName"));
                    bmsCostSource.setCostObjNo(data.getString("customerCode"));
                    bmsCostSource.setCostObjType("sup");
                    bmsCostSource.setCostSDesc(data.getString("serviceType"));
                    bmsCostSource.setCostSName("理货上架费-托");
                    bmsCostSource.setCostSNo("5");
                    bmsCostSource.setCostSoDate(new Date());
                    bmsCostSource.setCostSoName(data.getString("goodsSku"));
                    String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_SOURCE, "JFLY");
                    bmsCostSource.setCostSoNo(code);
                    bmsCostSource.setServiceCode(data.getString("serviceCode"));
                    bmsCostSource.setWarehouseCode(data.getString("siteCode"));
                    bmsCostSource.setCostSoSum(null);
                    bmsCostSource.setCostSoUnit(data.getString("unit"));
                    bmsCostSource.setStatus("未完成");
                    bmsCostSourceService.save(bmsCostSource);
                } else if ("理货到箱".equals(data.getString("opType"))) {
                    BmsCostSource bmsCostSource = new BmsCostSource();
                    bmsCostSource.setCostObjName(data.getString("customerName"));
                    bmsCostSource.setCostObjNo(data.getString("customerCode"));
                    bmsCostSource.setCostObjType("sup");
                    bmsCostSource.setCostSDesc(data.getString("serviceType"));
                    bmsCostSource.setCostSName("理货上架费-箱");
                    bmsCostSource.setCostSNo("4");
                    bmsCostSource.setCostSoDate(new Date());
                    bmsCostSource.setCostSoName(data.getString("goodsSku"));
                    String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_SOURCE, "JFLY");
                    bmsCostSource.setCostSoNo(code);
                    bmsCostSource.setServiceCode(data.getString("serviceCode"));
                    bmsCostSource.setWarehouseCode(data.getString("siteCode"));
                    bmsCostSource.setCostSoSum(null);
                    bmsCostSource.setCostSoUnit(data.getString("unit"));
                    bmsCostSource.setStatus("未完成");
                    bmsCostSourceService.save(bmsCostSource);
                }
            } else if ("拍照".equals(data.getString("serviceType"))) {
                BmsCostSource bmsCostSource = new BmsCostSource();
                bmsCostSource.setCostObjName(data.getString("customerName"));
                bmsCostSource.setCostObjNo(data.getString("customerCode"));
                bmsCostSource.setCostObjType("sup");
                bmsCostSource.setCostSDesc(data.getString("serviceType"));
                bmsCostSource.setCostSName("拍照");
                bmsCostSource.setCostSNo("");
                bmsCostSource.setCostSoDate(new Date());
                bmsCostSource.setCostSoName(data.getString("goodsSku"));
                String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_SOURCE, "JFLY");
                bmsCostSource.setCostSoNo(code);
                bmsCostSource.setServiceCode(data.getString("serviceCode"));
                bmsCostSource.setWarehouseCode(data.getString("siteCode"));
                bmsCostSource.setCostSoSum(null);
                bmsCostSource.setCostSoUnit(data.getString("unit"));
                bmsCostSource.setStatus("未完成");
                bmsCostSourceService.save(bmsCostSource);
            } else if ("清点".equals(data.getString("serviceType"))) {
                BmsCostSource bmsCostSource = new BmsCostSource();
                bmsCostSource.setCostObjName(data.getString("customerName"));
                bmsCostSource.setCostObjNo(data.getString("customerCode"));
                bmsCostSource.setCostObjType("sup");
                bmsCostSource.setCostSDesc(data.getString("serviceType"));
                bmsCostSource.setCostSName("清点");
                bmsCostSource.setCostSNo("");
                bmsCostSource.setCostSoDate(new Date());
                bmsCostSource.setCostSoName(data.getString("goodsSku"));
                String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_SOURCE, "JFLY");
                bmsCostSource.setCostSoNo(code);
                bmsCostSource.setServiceCode(data.getString("serviceCode"));
                bmsCostSource.setWarehouseCode(data.getString("siteCode"));
                bmsCostSource.setCostSoSum(null);
                bmsCostSource.setCostSoUnit(data.getString("unit"));
                bmsCostSource.setStatus("未完成");
                bmsCostSourceService.save(bmsCostSource);
            }

        }

        return Result.ok();
    }


    private void updateNextTaskTime(ConfChkUnit confChkUnit) {
        Integer chkCycle = 1;
        if (StringUtils.isNotEmpty(confChkUnit.getChkCycle())) {
            chkCycle = Integer.parseInt(confChkUnit.getChkCycle());
        }
        GregorianCalendar calendar = new GregorianCalendar();
        calendar.add(GregorianCalendar.DATE, chkCycle);
        calendar.set(Calendar.HOUR_OF_DAY, 6);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        log.info(confChkUnit.getId() + "下一次执行时间点为：" + calendar.getTime());
        confChkUnit.setNextExecTime(DateUtils.getDate(DateUtils.getMillis(calendar)));
        confChkUnitService.updateById(confChkUnit);
    }

    private void createChkTask(ConfChkUnit confChkUnit) throws Exception {
        // TODO: 2022/11/11 CEZ 物料组未启用  不紧急
        ApiZZPDPostPage apiPDPostPage = new ApiZZPDPostPage();
        apiPDPostPage.setPdType(confChkUnit.getChkType());
        QueryWrapper<BusiStockWv> qw = new QueryWrapper<BusiStockWv>();
        qw.eq("STOR_TYPE_NO", confChkUnit.getStorTypeNo());
        List<BusiStockWv> list01 = busiStockWvService.list(qw);
        apiPDPostPage.setList01(list01);
        webApiPostControler.ZzPdFinish(apiPDPostPage, null);
    }


    @AutoLog(value = "面单打印")
    @ApiOperation(value = "面单打印", notes = "面单打印")
    @GetMapping(value = "/faceSinglePrint")
    public Result<?> faceSinglePrint(
            @RequestParam(name = "bcNo", required = false) String bcNo
    ) {
        List<String> listhtml = new ArrayList<>();
        LambdaQueryWrapper<BusiDayPlan> qw = new LambdaQueryWrapper<>();
        qw.eq(BusiDayPlan::getBcNo, bcNo);
        List<BusiDayPlan> list = busiDayPlanService.list(qw);
        List<BusiDayPlan> list2 = list.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(() -> new TreeSet<>(
                                Comparator.comparing(o -> o.getOmsOrderid()))), ArrayList::new));
        for (BusiDayPlan busiDayPlan : list2) {
            HashMap<String, String> map = new HashMap();
            String tempData = "";
            if (StringUtil.isEmpty(busiDayPlan.getDispServiceCode())) {
                continue;
            }
            //查询打印模板
            LambdaQueryWrapper<PrintTemp> qws = new LambdaQueryWrapper<>();
            qws.eq(PrintTemp::getTempNo, busiDayPlan.getDispServiceCode());
            PrintTemp printTemp = printTempService.getOne(qws, false);
            String tempData1 = printTemp.getTempData();
            //获得截取出来的字符
            List<String> childMsgByParent = wmsCheckUtil.getChildMsgByParent(printTemp.getTempData(), "\\{", "}");
            List<String> childMsgByParent2 = childMsgByParent.stream()
                    .distinct()
                    .collect(Collectors.toList());
            String expressageJson = busiDayPlan.getExpressageJson();
            JSONObject jsonObject = JSONObject.fromObject(expressageJson);
            try {
                JSONObject data = jsonObject.getJSONObject("data");
                for (String s : childMsgByParent2) {
                    String value = data.getString(s);
                    if (StringUtils.isNotEmpty(value)) {
                        map.put(s, value);
                    }
                }
            } catch (Exception e) {
                log.info(e.getMessage());
            }

            for (Map.Entry entry : map.entrySet()) {
                System.out.println(entry.getKey().toString() + ":" + entry.getValue().toString());
                tempData1 = StringUtils.replace(tempData1, "${" + entry.getKey().toString() + "}", entry.getValue().toString());
            }
            listhtml.add(tempData1);
        }
        return Result.OK(listhtml);
    }

    /**
     * 获取图片流/获取文件用于下载
     *
     * @param response
     * @param request
     * @throws Exception http://localhost:8080/zzjee/wmOmNoticeHController/showOrDownqrcodeByurl.do?&qrvalue=1111223333  调用
     */
    @GetMapping(value = "/showOrDownbarcodeByurl")
    public void getbarcodeImgByurl(HttpServletResponse response, HttpServletRequest request) throws Exception {
        request.setCharacterEncoding("UTF-8");
        String flag = request.getParameter("down");//是否下载否则展示图片
        String qrvalue = request.getParameter("qrvalue");
        String dbpath = qrvalue + ".jpg";
        String localPath = "D://upFiles";
        try {
            String imgurl = localPath + File.separator + dbpath;
            BarcodeUtil.generateFile(qrvalue, imgurl);
        } catch (Exception e) {

        }
        if ("1".equals(flag)) {
            response.setContentType("application/x-msdownload;charset=utf-8");
            String fileName = dbpath.substring(dbpath.lastIndexOf(File.separator) + 1);

            String userAgent = request.getHeader("user-agent").toLowerCase();
            if (userAgent.contains("msie") || userAgent.contains("like gecko")) {
                fileName = URLEncoder.encode(fileName, "UTF-8");
            } else {
                fileName = new String(fileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);
            }
            response.setHeader("Content-disposition", "attachment; filename=" + fileName);

        } else {
            response.setContentType("image/jpeg;charset=utf-8");
        }

        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            String imgurl = localPath + File.separator + dbpath;
            inputStream = new BufferedInputStream(new FileInputStream(imgurl));
            outputStream = response.getOutputStream();
            byte[] buf = new byte[1024];
            int len;
            while ((len = inputStream.read(buf)) > 0) {
                outputStream.write(buf, 0, len);
            }
            response.flushBuffer();
        } catch (Exception e) {
            log.error(e.getMessage());
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
            if (outputStream != null) {
                outputStream.close();
            }
        }
    }


}

