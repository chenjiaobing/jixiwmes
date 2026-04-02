package com.base.modules.Hl.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.entity.*;
import com.base.modules.Hl.service.EquipmentService;
import com.base.modules.Hl.service.IHlBinGoodsStockService;
import com.base.modules.Hl.service.IPdsSortorderService;
import com.base.modules.Hl.service.IwcsEquipmentService;
import com.base.modules.Hl.service.impl.WmsProductServiceImpl;
import com.base.modules.feign.CqwzFeign;
import com.base.modules.feign.LwDocumentExt;
import com.base.modules.feign.LwDocumentItemExt;
import com.base.modules.lwwms.document.entity.LwDocument;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.lwwms.pdaapi.LwApiGetControler;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.lwwms.pdaapi.service.ILWWmsPdaService;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseCustomerService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.base.vo.BaseGoodsPage;
import com.base.modules.wms.busi.controller.BusiImController;
import com.base.modules.wms.busi.controller.BusiOmController;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.impl.BusiImInfoServiceImpl;
import com.base.modules.wms.busi.service.impl.BusiImServiceImpl;
import com.base.modules.wms.busi.service.impl.BusiOmServiceImpl;
import com.base.modules.wms.busi.service.impl.BusiTaskImServiceImpl;
import com.base.modules.wms.busi.vo.BusiImPage;
import com.base.modules.wms.busi.vo.BusiOmPage;
import com.base.modules.wms.busi.webapi.entity.ApiPostPage;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.service.IConfStorTypeService;
import com.base.modules.wms.config.service.IConfWhService;
import com.base.modules.wms.util.*;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.beans.BeanInfo;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstant2022.TALLYTYPE_PCS;
import static com.base.common.constant.CommonConstant2022.TASK_TALLYTYPE_WWC;
import static com.base.common.constant.CommonConstantHL.*;
import static com.base.common.util.lwutil.constant.ReqTypeConstant.REQ_TYPE_DJD;
import static com.base.common.util.lwutil.constant.ReqTypeConstant.REQ_TYPE_JDD;

@Api(tags = "CQWZ调用方法")
@RestController
@RequestMapping("/busi/util")
@Slf4j
public class EntityConverterUtil {
    @Autowired
    private IBaseSupplyService baseSupplyService;
    @Autowired
    private IConfWhService confWhService;
    @Autowired
    private IBaseCustomerService baseCustomerService;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private BusiImController busiImController;

    @Autowired
    private BusiOmController busiOmController;

    @Autowired
    private IConfStorTypeService confStorTypeService;

    @Autowired
    private com.base.modules.feign.lwFeign lwFeign;

    @Autowired
    private IwcsEquipmentService wcsEquipmentService;

    @Autowired
    private IBusiStockWvService stockWvService;

    @Autowired
    private IPdsSortorderService pdsSortorderService;

    @Autowired
    private ISysDictItemService sysDictItemService;

    @Autowired
    private CqwzFeign cqwzFeign;

    @Autowired
    private BusiImServiceImpl busiImService;

    @Autowired
    private BusiImInfoServiceImpl busiImInfoService;

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private WmsProductServiceImpl wmsProductService;

    @Autowired
    private LwApiGetControler lwApiGetControler;

    @Autowired
    private BusiTaskImServiceImpl busiTaskImService;

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private com.base.modules.wms.busi.webapi.webApiPostControler webApiPostControler;

    @Autowired
    private BusiOmServiceImpl busiOmService;

    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;

    @Autowired
    private GenerateCodeUtil generateCodeUtil;

    @Autowired
    private ILWWmsPdaService ilwWmsPdaService;

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IHlBinGoodsStockService binGoodsStockService;


    public <T, U> U convertEntity(JSONObject source, Class<U> targetClass, List<OmsOrderdownloadConfigDetail> fieldMappings) {
        try {
            U target = targetClass.newInstance();
            JSONObject convertedJsonObject = new JSONObject();
            for (String key : source.keySet()) {
                String upperCaseKey = key.toUpperCase();
                convertedJsonObject.put(upperCaseKey, source.get(key));
            }
            for (OmsOrderdownloadConfigDetail o : fieldMappings) {
                try {
                    String value = (String) convertedJsonObject.get(o.getOmsPlatform());
                    if (StringUtils.isNotEmpty(value)) {
                        //反射set
                        try {
                            String fieldName = o.getOmsSystem();
                            Field field = targetClass.getDeclaredField(fieldName);
                            Class<?> fieldType = field.getType();
                            String dataName = o.getOmsSystem().substring(0, 1).toUpperCase() + o.getOmsSystem().substring(1);
                            String methodName = "set" + dataName;
                            Method method = targetClass.getDeclaredMethod(methodName, fieldType);
                            Object value1 = convertValue(value, fieldType);
                            method.invoke(target, value1);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return target;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Map<String, PropertyDescriptor> getPropertiesMap(BeanInfo beanInfo) {
        PropertyDescriptor[] properties = beanInfo.getPropertyDescriptors();
        Map<String, PropertyDescriptor> propertyMap = new HashMap<>();
        for (PropertyDescriptor property : properties) {
            propertyMap.put(property.getName(), property);
        }
        return propertyMap;
    }


    public Class<?> FindEntityClass(String entityClassName) {
        String[] entityPackages = {"com.base.modules.wms.base.entity", "com.base.modules.wms.base.vo", "com.base.modules.wms.busi.entity", "com.base.modules.wms.busi.vo", "com.base.modules.wms.config.entity", "com.base.modules.lwwms.document.entity", "com.base.modules.Hl.entity"};
        Class<?> targetClass = null;
        for (String packageName : entityPackages) {
            String entityClassPath = packageName + "." + entityClassName;
            try {
                ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
                targetClass = classLoader.loadClass(entityClassPath);
                break; // 找到实体类后停止查找
            } catch (ClassNotFoundException e) {
                // 当前包下未找到实体类，继续查找下一个包
            }
        }
        return targetClass;
    }

    /**
     * 保存数据到数据库
     *
     * @param ent     主数据
     * @param entInfo 子表数据
     * @param type    类型
     * @return
     */
    public Map<String, String> EntityAdd(Object ent, List<Object> entInfo, String type) throws Exception {
        DateTimeFormatter yyyyMMddHHmmss = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter yyyyMMdd = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        log.info("请求时间：" + LocalDateTime.now().format(yyyyMMddHHmmss));
        log.info("报文 主数据 - Object ent ：" + JSON.toJSONString(ent));
        log.info("报文 子表数据 - List<Object> entInfo ：" + JSON.toJSONString(entInfo));
        log.info("报文 类型 - String type ：" + type);

        Map<String, String> map = new HashMap<>();
        //TODO 拉取的物料只做新增，如果物料件号不存在系统新增，存在系统不做操作
        if ("SPXX".equals(type)) { // 物料信息
            BaseGoodsPage Item = (BaseGoodsPage) ent;
            // 检验必传字段是否存在
            wmsCheckUtil.dataInterFaceCheck(type, Item);
            // 判断是否存在单位 不存在给默认
            BaseGoods baseGoods = new BaseGoods();
            if (Item != null) {
                BeanUtils.copyProperties(Item, baseGoods);
                // 件支比率/条支比率 = 自然件条数(保留两位小数)
                try {
                    BigDecimal jSBigDecimal = new BigDecimal(0);
                    //件支比率
                    String jSize = baseGoods.getJSize();
                    jSBigDecimal = new BigDecimal(jSize);
                    //条支比率
                    BigDecimal tSBigDecimal = new BigDecimal(0);
                    String tSize = baseGoods.getTSize();
                    tSBigDecimal = new BigDecimal(tSize);

                    //自然件条数(四舍五入)
                    BigDecimal mtrrateQty = jSBigDecimal.divide(tSBigDecimal, 2, RoundingMode.HALF_UP);
                    baseGoods.setMtrrateqty(String.valueOf(mtrrateQty.intValue()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                // 基础单位 条
                baseGoods.setBasicUnit(TALLYTYPE_PCS);
                // 逻辑删除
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
                //物料分类
                baseGoods.setGoodsType("1001");
                //仓库
                baseGoods.setWarehouseCode("A0000001");
                try {
                    baseGoods.setKhheighs(new BigDecimal(Item.getKhheighs()));
                } catch (Exception e) {
                    baseGoods.setKhheighs(new BigDecimal(0));
                }
                try {
                    baseGoods.setKhwidths(new BigDecimal(Item.getKhwidths()));
                } catch (Exception e) {
                    baseGoods.setKhwidths(new BigDecimal(0));
                }
                try {
                    baseGoods.setKhlongs(new BigDecimal(Item.getKhlongs()));
                } catch (Exception e) {
                    baseGoods.setKhlongs(new BigDecimal(0));
                }

                baseGoods.setAttr2("BS");

                // 设置物料关联供应商
                List<BaseGoodsSupply> baseGoodsSupplyList = new ArrayList<>();

                BaseGoodsSupply baseGoodsSupply1 = new BaseGoodsSupply();
                baseGoodsSupply1.setSupplierName("重庆市烟草专卖局(公司)");
                baseGoodsSupply1.setSupplyNo("O00000000001487");
                baseGoodsSupply1.setWarehouseCode("A0000001");
                baseGoodsSupply1.setMaterialCode(Item.getMaterialCode());
                baseGoodsSupply1.setMaterialName(Item.getMaterialName());
                baseGoodsSupply1.setDmBoxNum("4");
                baseGoodsSupply1.setDmNum("5");
                baseGoodsSupply1.setEachDBoxNum(Item.getTrayProp());
                baseGoodsSupply1.setMianjianType("mianjian");
                baseGoodsSupply1.setIsSongjian(0);
                baseGoodsSupply1.setIsStack("0");
                baseGoodsSupply1.setWarehouseCode(Item.getWarehouseCode());
                baseGoodsSupply1.setSupplyGoodsNo(Item.getMaterialCode());
                baseGoodsSupplyList.add(baseGoodsSupply1);
                Item.setBaseGoodsSupplyList(baseGoodsSupplyList);

                Item.setBaseGoodsSupplyList(baseGoodsSupplyList);
                // 查询是否存在
                LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
                qw.eq(BaseGoods::getMaterialCode, Item.getMaterialCode());
                List<BaseGoods> list = baseGoodsService.list(qw);
                if (CollectionUtils.isEmpty(list)) {
                    baseGoodsService.saveMain(baseGoods, null, Item.getBaseGoodsSupplyList(), null, Item.getBaseGoodsTransportStorList());
                    //物料表
                    WmsProduct wmsProduct = new WmsProduct();
                    LambdaQueryWrapper<WmsProduct> wmsProductLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    List<WmsProduct> list1 = wmsProductService.list(wmsProductLambdaQueryWrapper.eq(WmsProduct::getProductcode, baseGoods.getMaterialCode()));
                    if (CollectionUtils.isNotEmpty(list1)) {
                        wmsProduct.setProductid(baseGoods.getId());
                        LambdaUpdateWrapper<WmsProduct> wmsProductLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                        wmsProductLambdaUpdateWrapper.eq(WmsProduct::getProductcode, baseGoods.getMaterialCode()).set(WmsProduct::getProductid, baseGoods.getId());
                        wmsProductService.update(wmsProductLambdaUpdateWrapper);
                    } else {
                        wmsProduct.setProductid(baseGoods.getId());
                        wmsProduct.setProductcode(baseGoods.getMaterialCode());
                        wmsProduct.setFullname(baseGoods.getMaterialName());
                        wmsProduct.setQuickcode(baseGoods.getMaterialName());
                        wmsProduct.setAbnormityflag(baseGoods.getIsAbnormal());
                        wmsProduct.setCigarflag("0");
                        wmsProduct.setStackmode("0");
                        wmsProduct.setStackqty("0");
                        wmsProduct.setMtrrateqty(baseGoods.getMtrrateqty());
                        wmsProduct.setCreatetime(LocalDateTime.now().format(yyyyMMddHHmmss));
                        wmsProduct.setGrabtype("0");
                        wmsProduct.setEnablemark("1");
                        wmsProduct.setColumns(baseGoods.getColumns());
                        wmsProduct.setNumofcolumns(baseGoods.getNumofcolumns());
                        wmsProduct.setProducttype("1");

                        //KH -- 件
                        try {
                            wmsProduct.setPlength(baseGoods.getKhlongs().toString());
                        } catch (Exception e) {
                            wmsProduct.setPlength("0");
                        }
                        try {
                            wmsProduct.setPheigth(baseGoods.getKhheighs().toString());
                        } catch (Exception e) {
                            wmsProduct.setPheigth("0");
                        }
                        try {
                            wmsProduct.setPwidth(baseGoods.getKhwidths().toString());
                        } catch (Exception e) {
                            wmsProduct.setPwidth("0");
                        }

                        //条
                        try {
                            wmsProduct.setTheight(baseGoods.getHeighs().toString());
                        } catch (Exception e) {
                            wmsProduct.setTheight("0");
                        }
                        try {
                            wmsProduct.setTwidth(baseGoods.getWidths().toString());
                        } catch (Exception e) {
                            wmsProduct.setTwidth("0");
                        }
                        try {
                            wmsProduct.setTlength(baseGoods.getLongs().toString());
                        } catch (Exception e) {
                            wmsProduct.setTlength("0");
                        }
                        wmsProductService.save(wmsProduct);
                    }
                }

                map.put("code", "200");
            } else {
                map.put("code", "500");
            }
        } else if ("LSHXX".equals(type)) { //零售户信息
            BaseCustomer Item = (BaseCustomer) ent;
            LambdaQueryWrapper<BaseCustomer> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseCustomer::getCusNo, Item.getCusNo());
            List<BaseCustomer> list = baseCustomerService.list(qw);
            if (CollectionUtils.isNotEmpty(list)) {
                Item.setId(list.get(0).getId());
                baseCustomerService.updateById(Item);
            } else {
                baseCustomerService.save(Item);
            }
            map.put("code", "200");
            map.put("msg", "执行成功");
            //TODO 仓库信息 只有一个仓库
        } else if ("CKXX".equals(type)) {
            ConfWh Item = (ConfWh) ent;
            LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
            qw.eq(ConfWh::getWarehouseCode, Item.getWarehouseCode());
            List<ConfWh> list = confWhService.list(qw);
            if (CollectionUtils.isNotEmpty(list)) {
                Item.setId(list.get(0).getId());
                confWhService.updateById(Item);
            } else {
                confWhService.save(Item);
            }
            map.put("code", "200");
        } else if ("HZXX".equals(type)) { // 货主信息
            BaseSupply Item = (BaseSupply) ent;
            LambdaQueryWrapper<BaseSupply> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseSupply::getSupplyNo, Item.getSupplyNo());
            List<BaseSupply> list = baseSupplyService.list(qw);
            if (CollectionUtils.isNotEmpty(list)) {
                Item.setId(list.get(0).getId());
                baseSupplyService.updateById(Item);
            } else {
                baseSupplyService.save(Item);
            }
            map.put("code", "200");
        } else if ("KQXX".equals(type)) { // 库区信息
            ConfStorType Item = (ConfStorType) ent;
            LambdaQueryWrapper<ConfStorType> qw = new LambdaQueryWrapper<>();
            qw.eq(ConfStorType::getWarehouseCode, Item.getWarehouseCode());
            qw.eq(ConfStorType::getStorTypeNo, Item.getStorTypeNo());
            List<ConfStorType> list = confStorTypeService.list(qw);
            if (CollectionUtils.isNotEmpty(list)) {
                Item.setId(list.get(0).getId());
                confStorTypeService.updateById(Item);
            } else {
                confStorTypeService.save(Item);
            }
            map.put("code", "200");
        } else if ("FJX".equals(type)) { // 分拣线
            WcsEquipment Item = (WcsEquipment) ent;
            LambdaQueryWrapper<WcsEquipment> qw = new LambdaQueryWrapper<>();
            qw.eq(WcsEquipment::getEquipmentcode, Item.getEquipmentcode());
            List<WcsEquipment> list = wcsEquipmentService.list(qw);
            Item.setEquipmenttype("sortLine");
            if (CollectionUtils.isNotEmpty(list)) {
                Item.setId(list.get(0).getId());
                wcsEquipmentService.updateById(Item);
            } else {
                wcsEquipmentService.save(Item);
            }
            map.put("code", "200");
        } else if ("SBXX".equals(type)) { // 设备信息
            WcsEquipment Item = (WcsEquipment) ent;
            LambdaQueryWrapper<WcsEquipment> qw = new LambdaQueryWrapper<>();
            qw.eq(WcsEquipment::getEquipmentcode, Item.getEquipmentcode());
            qw.eq(WcsEquipment::getHostequipmentid, Item.getHostequipmentid());
            List<WcsEquipment> list = wcsEquipmentService.list(qw);
            if (CollectionUtils.isNotEmpty(list)) {
                Item.setId(list.get(0).getId());
                wcsEquipmentService.updateById(Item);
            } else {
                wcsEquipmentService.save(Item);
            }
            map.put("code", "200");
        } else if ("CKDJJS".equals(type)) { // 出库单据接收接口
            BusiOm busiOm = (BusiOm) ent;
            List<BusiOm> list = busiOmService.lambdaQuery().eq(BusiOm::getOmNo, busiOm.getOmNo()).list();
            if (CollectionUtils.isNotEmpty(list)) {
                map.put("code", "500");
                map.put("msg", "出单据已存在");
                return map;
            }
            if (CollectionUtil.isNotEmpty(entInfo)) {
                List<BusiOmInfo> busiOmInfoList = entInfo.stream().filter(BusiOmInfo.class::isInstance).map(BusiOmInfo.class::cast).collect(Collectors.toList());
                System.out.println("主表" + JSON.toJSONString(busiOm));
                System.out.println("从表" + JSON.toJSONString(busiOmInfoList));

                BusiOmPage busiOmPage = new BusiOmPage();
                BeanUtil.copyProperties(busiOm, busiOmPage);

                busiOmPage.setEndTime(new Date());
                busiOmPage.setPlanTime(new Date());
                busiOmPage.setPriority("0");
                //出库单据类型
                //出库单类型 20:配送出库,22:采购退货出库, 23:调拨出库，24:订单出库, 25:折价订单, 26:报损出库，28:移库出库

                switch (busiOmPage.getOmType()) {
                    case "20":
                        busiOmPage.setOmType("PSCK");
                        break;
                    case "22":
                        busiOmPage.setOmType("CGTH");
                        break;
                    case "23":
                        busiOmPage.setOmType("DBCKDD");
                        break;
                    case "24":
                        busiOmPage.setOmType("DDCK");
                        break;
                    case "25":
                        busiOmPage.setOmType("ZJDD");
                        break;
                    case "26":
                        busiOmPage.setOmType("BSCK");
                        break;
                    case "28":
                        busiOmPage.setOmType("YKCK");
                        break;
                    default:
                        break;
                }

                LambdaQueryWrapper<SysDictItem> itemLambdaQueryWrapper = new LambdaQueryWrapper<>();
                SysDictItem one = sysDictItemService.getOne(itemLambdaQueryWrapper.eq(SysDictItem::getDictId, "1506164674655408129").eq(SysDictItem::getItemValue, busiOmPage.getOmType()));
                if (Objects.isNull(one)) {
                    map.put("code", "500");
                    map.put("msg", busiOmPage.getOmType() + "在order_types订单类型不存在");
                    return map;
                }

                busiOmPage.setBusiOmInfoList(busiOmInfoList);
                if (CollectionUtil.isEmpty(busiOmPage.getBusiOmInfoList())) {
                    map.put("code", "500");
                    map.put("msg", "无物料详情");
                    return map;
                }
                List<BusiOmInfo> busiOmInfoList1 = new ArrayList<>();
                BigDecimal b = new BigDecimal("0");
                for (int i = 0; i < busiOmPage.getBusiOmInfoList().size(); i++) {
                    BusiOmInfo busiOmInfo = busiOmPage.getBusiOmInfoList().get(i);
                    busiOmInfo.setSupplierCode("O00000000001487");
                    //物料名称
                    LambdaQueryWrapper<BaseGoods> goodsLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    BaseGoods baseGoods = baseGoodsService.getOne(goodsLambdaQueryWrapper.eq(BaseGoods::getMaterialCode, busiOmInfo.getMaterialCode()));
                    if (Objects.isNull(baseGoods)) {
                        //TODO 如果物料不存在 根据仓库和物料编码去拉去物料信息
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("WHSE_ID", "A0000001");
                        jsonObject.put("ITEM_ID", busiOmInfo.getMaterialCode());
                        Result<?> result = cqwzFeign.pushStoreIn(jsonObject);
                        log.info("入库单" + busiOmInfo.getMaterialCode() + "物料不存在：" + JSON.toJSONString(result));
                    }
                    BaseGoods one1 = baseGoodsService.getOne(goodsLambdaQueryWrapper.eq(BaseGoods::getMaterialCode, busiOmInfo.getMaterialCode()));
                    busiOmInfo.setMaterialName(one1.getMaterialName());
                    busiOmInfoList1.add(busiOmInfo);
                }
                busiOmPage.setBusiOmInfoList(busiOmInfoList1);
                System.out.println("最终结果" + JSON.toJSONString(busiOmPage));

                try {
                    Result<?> add = busiOmController.add(busiOmPage);
                    log.info(busiOmPage.getOmNo() + "：添加响应结果：" + JSON.toJSONString(add));
                    if (add.getCode() != 200) {
                        map.put("code", "500");
                        map.put("msg", busiOmPage.getOmNo() + "：单据添加失败");
                        return map;
                    }
                } catch (Exception e) {
                    map.put("code", "500");
                    map.put("msg", busiOmPage.getOmNo() + "：单据添加失败TryCatch");
                    return map;
                }
            } else {
                map.put("code", "500");
                map.put("msg", busiOm.getOmNo() + "：单据品规详情不能为空");
                return map;
            }
        } else if ("RKDJJS".equals(type)) { // 入库单据接收接口
            BusiIm busiIm = (BusiIm) ent;
            List<BusiIm> list = busiImService.lambdaQuery().eq(BusiIm::getImNo, busiIm.getImNo()).list();
            if (CollectionUtils.isNotEmpty(list)) {
                map.put("code", "500");
                map.put("msg", "入库单据已存在");
                return map;
            }
            if (CollectionUtil.isNotEmpty(entInfo)) {
                List<BusiImInfo> busiImInfoList = entInfo.stream().filter(BusiImInfo.class::isInstance).map(BusiImInfo.class::cast).collect(Collectors.toList());
                System.out.println("主表" + JSON.toJSONString(busiIm));
                System.out.println("从表" + JSON.toJSONString(busiImInfoList));

                BusiImPage busiImPage = new BusiImPage();
                BeanUtil.copyProperties(busiIm, busiImPage);

                //供应商
                if (StringUtils.isNotEmpty(busiIm.getSupplierCode())) {
                    LambdaQueryWrapper<BaseSupply> wrapper = new LambdaQueryWrapper<>();
                    String supplyZhName = baseSupplyService.getOne(wrapper.eq(BaseSupply::getSupplyNo, busiIm.getSupplierCode())).getSupplyZhName();
                    if (StringUtils.isEmpty(supplyZhName)) {
                        map.put("code", "500");
                        map.put("msg", supplyZhName + "不存在");
                        return map;
                    } else {
                        busiImPage.setSupplierName(supplyZhName);
                    }
                }
                //TODO  订单类型
                //入库单类型 10:采购入库, 12:退货入库, 13:调拨入库,15:损溢入库
                switch (busiImPage.getOrderType()) {
                    case "10":
                        busiImPage.setOrderType("CGRK");
                        break;
                    case "12":
                        busiImPage.setOrderType("THRK");
                        break;
                    case "13":
                        busiImPage.setOrderType("DBRK");
                        break;
                    case "15":
                        busiImPage.setOrderType("SYRK");
                        break;
                    case "16":
                        busiImPage.setOrderType("PSDH");
                        break;
                    case "18":
                        busiImPage.setOrderType("YKRK");
                        break;
                    case "19":
                        busiImPage.setOrderType("FJHK");
                        break;
                    default:
                        break;
                }
                LambdaQueryWrapper<SysDictItem> itemLambdaQueryWrapper = new LambdaQueryWrapper<>();
                SysDictItem sysDictItem = sysDictItemService.getOne(itemLambdaQueryWrapper.eq(SysDictItem::getDictId, "1506161426217291777").eq(SysDictItem::getItemValue, busiImPage.getOrderType()));
                if (Objects.isNull(sysDictItem)) {
                    map.put("code", "500");
                    map.put("msg", busiImPage.getOrderType() + "在order_type订单类型不存在");
                    return map;
                }

                busiImPage.setExpectTime(new Date());
                busiImPage.setRcTime(new Date());

                busiImPage.setBusiImInfoList(busiImInfoList);

                for (int i = 0; i < busiImInfoList.size(); i++) {
                    BusiImInfo busiImInfo = busiImInfoList.get(i);
                    //物料名称
                    LambdaQueryWrapper<BaseGoods> goodsLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    BaseGoods one = baseGoodsService.getOne(goodsLambdaQueryWrapper.eq(BaseGoods::getMaterialCode, busiImInfo.getMaterialCode()));
                    if (Objects.isNull(one)) {
                        //TODO 如果物料不存在 根据仓库和物料编码去拉去物料信息
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("WHSE_ID", TASK_warehouse_code);
                        jsonObject.put("ITEM_ID", busiImInfo.getMaterialCode());
                        Result<?> result = cqwzFeign.pushStoreIn2(jsonObject);
                        log.info("入库单" + busiImInfo.getMaterialCode() + "物料不存在：" + JSON.toJSONString(result));
                    }
                    BaseGoods one1 = baseGoodsService.getOne(goodsLambdaQueryWrapper.eq(BaseGoods::getMaterialCode, busiImInfo.getMaterialCode()));
                    BigDecimal bigDecimal = new BigDecimal(0);
                    busiImInfo.setMaterialName(one1.getMaterialName());
                    //生产批次 默认当天日期
                    busiImInfo.setBatchNo(LocalDate.now().format(yyyyMMdd));
                    //来料类型
                    busiImInfo.setImGoodsType("K");
                    //物料单位
                    busiImInfo.setUnit(one1.getBasicUnit());
                    //生产日期
                    busiImInfo.setProductionTime(LocalDateTime.now().format(yyyyMMddHHmmss));
                    //12,15入皱烟库
                    if (busiImPage.getOrderType().equals("THRK") || busiImPage.getOrderType().equals("SYRK")) {
                        //码垛口 自动口，人工口
                        busiImInfo.setImCrenel("人工口");
                        //库位类型
                        busiImInfo.setImBinType("Z");
                    } else {
                        String attr1 = StringUtils.isNotBlank(one1.getAttr1()) ? one1.getAttr1() : "99";
                        if (StringUtils.isNotEmpty(attr1)) {
                            switch (attr1) {
                                case "1":
                                case "2":
                                case "3":
                                    busiImInfo.setImCrenel("自动口");
                                    busiImInfo.setImBinType("H");
                                    break;
                                default:
                                    busiImInfo.setImCrenel("人工口");
                                    busiImInfo.setImBinType(TASK_BIN_H);
                                    break;
                            }
                        }
                    }
                }

                try {
                    Result<?> add = busiImController.add(busiImPage);
                    Integer code = add.getCode();
                    map.put("code", code.toString());
                    map.put("msg", add.getMessage());
                    return map;
                } catch (InvocationTargetException e) {
                    throw new RuntimeException(e);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            } else {
                map.put("code", "500");
            }
        } else if ("ZYTH".equals(type)) { // 皱烟调换接口
            BusiOm busiOm = (BusiOm) ent;
            if (CollectionUtil.isNotEmpty(entInfo)) {
                List<BusiOmInfo> busiOmInfoList = entInfo.stream().filter(BusiOmInfo.class::isInstance).map(BusiOmInfo.class::cast).collect(Collectors.toList());

                BusiOmPage busiOmPage = new BusiOmPage();
                BeanUtil.copyProperties(busiOm, busiOmPage);

                busiOmPage.setEndTime(new Date());
                busiOmPage.setPlanTime(new Date());
                busiOmPage.setPriority("0");
                //出库单据类型
                //调换原因 01:存储残损,02:运输残损,03:分拣残损,04:送货残损
                busiOmPage.setOmType("DBCK2B");

                busiOmPage.setBusiOmInfoList(busiOmInfoList);
                //库存
                List<BusiStockWv> wvList = new ArrayList<>();
                BusiStockWv busiStockWv = new BusiStockWv();
                for (int i = 0; i < busiOmPage.getBusiOmInfoList().size(); i++) {
                    BusiStockWv wv = new BusiStockWv();
                    BusiOmInfo busiOmInfo = busiOmPage.getBusiOmInfoList().get(i);
                    wv.setMaterialCode(busiOmInfo.getMaterialCode());
                    wvList.add(wv);
                }
                QueryWrapper<BusiStockWv> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, null);
                qwStockWv.gt("STOCK_NUM", 0);
                List<String> collect = wvList.stream().map(BusiStockWv::getMaterialCode).collect(Collectors.toList());
                qwStockWv.in("material_code", collect);
                qwStockWv.in("storage_type", "lp");
                qwStockWv.isNotNull("stor_type_no");
                qwStockWv.isNotNull("storage_code");
                List<BusiStockWv> stockWvList = stockWvService.list(qwStockWv);

                List<BusiOmInfo> busiOmInfoList1 = new ArrayList<>();
                BigDecimal b = new BigDecimal("0");
                for (int i = 0; i < busiOmPage.getBusiOmInfoList().size(); i++) {
                    BusiOmInfo busiOmInfo = busiOmPage.getBusiOmInfoList().get(i);
                    if (CollectionUtil.isNotEmpty(stockWvList)) {
                        List<BusiStockWv> collect1 = stockWvList.stream().filter(item -> item.getMaterialCode().equals(busiOmInfo.getMaterialCode())).collect(Collectors.toList());
                        BigDecimal bigDecimal = collect1.stream().map(BusiStockWv::getUseableNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                        b = busiOmInfo.getPlanNum();
                        //计划数等于库存数
                        if (busiOmInfo.getPlanNum().compareTo(bigDecimal) == 0) {
                            // 数量相等  直接把库存查出来的循环进出库子表
                            Map<String, List<BusiStockWv>> groupedData = collect1.stream().collect(Collectors.groupingBy(BusiStockWv::getSupplierCode));
                            //同供应商
                            if (groupedData.size() == 1) {
                                System.out.println("一个供应商");
                                BusiOmInfo busiOmInfo2 = new BusiOmInfo();
                                Set<String> groupField1Keys = groupedData.keySet();
                                for (String groupField1Key : groupField1Keys) {
                                    System.out.println(groupField1Key);
                                    List<BusiStockWv> stockWvList1 = groupedData.get(groupField1Key);
                                    busiOmInfo2.setPlanNum(busiOmInfo.getPlanNum());
                                    busiOmInfo2.setImGoodsType(stockWvList1.get(0).getUseType());
                                    busiOmInfo2.setMaterialName(stockWvList1.get(0).getMaterialName());
                                    busiOmInfo2.setMaterialCode(stockWvList1.get(0).getMaterialCode());
                                    busiOmInfo2.setUnit(stockWvList1.get(0).getUnit());
                                    busiOmInfo2.setSupplierCode(stockWvList1.get(0).getSupplierCode());
                                    busiOmInfoList1.add(busiOmInfo2);
                                }
                            } else {
                                //多供应商
                                Set<String> groupField1Keys = groupedData.keySet();
                                for (String groupField1Key : groupField1Keys) {
                                    System.out.println(groupField1Key);
                                    BusiOmInfo busiOmInfo2 = new BusiOmInfo();
                                    //将第一个供应商对应库存记录取出来
                                    List<BusiStockWv> stockWvList1 = groupedData.get(groupField1Key);
                                    //该供应商库存数
                                    BigDecimal iw = new BigDecimal("0");
                                    for (BusiStockWv stockWv : stockWvList1) {
                                        iw = iw.add(stockWv.getUseableNum());
                                    }
                                    busiOmInfo2.setImGoodsType(stockWvList1.get(0).getUseType());
                                    busiOmInfo2.setMaterialName(stockWvList1.get(0).getMaterialName());
                                    busiOmInfo2.setMaterialCode(stockWvList1.get(0).getMaterialCode());
                                    busiOmInfo2.setUnit(stockWvList1.get(0).getUnit());
                                    busiOmInfo2.setSupplierCode(stockWvList1.get(0).getSupplierCode());
                                    //如果计划数大于库存数
                                    if (b.compareTo(iw) > 0) {
                                        busiOmInfo2.setPlanNum(iw);
                                        b = b.subtract(iw);
                                        busiOmInfoList1.add(busiOmInfo2);
                                        //如果计划数小于库存数
                                    } else if (b.compareTo(iw) < 0) {
                                        busiOmInfo2.setPlanNum(b);
                                        busiOmInfoList1.add(busiOmInfo2);
                                        break;
                                    } else {
                                        busiOmInfo2.setPlanNum(iw);
                                        busiOmInfoList1.add(busiOmInfo2);
                                        break;
                                    }
                                }
                            }
                            //计划数小于库存数
                        } else if (busiOmInfo.getPlanNum().compareTo(bigDecimal) < 0) {
                            //根据供应商编码对库存进行分组
                            Map<String, List<BusiStockWv>> groupedData = collect1.stream().collect(Collectors.groupingBy(BusiStockWv::getSupplierCode));
                            Set<String> groupField1Keys = groupedData.keySet();
                            for (String groupField1Key : groupField1Keys) {
                                System.out.println(groupField1Key);
                                BusiOmInfo busiOmInfo2 = new BusiOmInfo();
                                //将第一个供应商对应库存记录取出来
                                List<BusiStockWv> stockWvList1 = groupedData.get(groupField1Key);
                                //该供应商库存数
                                BigDecimal iw = new BigDecimal("0");
                                for (BusiStockWv stockWv : stockWvList1) {
                                    iw = iw.add(stockWv.getUseableNum());
                                }
                                busiOmInfo2.setImGoodsType(stockWvList1.get(0).getUseType());
                                busiOmInfo2.setMaterialName(stockWvList1.get(0).getMaterialName());
                                busiOmInfo2.setMaterialCode(stockWvList1.get(0).getMaterialCode());
                                busiOmInfo2.setUnit(stockWvList1.get(0).getUnit());
                                busiOmInfo2.setSupplierCode(stockWvList1.get(0).getSupplierCode());
                                //如果计划数大于库存数
                                if (b.compareTo(iw) > 0) {
                                    busiOmInfo2.setPlanNum(iw);
                                    b = b.subtract(iw);
                                    busiOmInfoList1.add(busiOmInfo2);
                                    //如果计划数小于库存数
                                } else if (b.compareTo(iw) < 0) {
                                    busiOmInfo2.setPlanNum(b);
                                    busiOmInfoList1.add(busiOmInfo2);
                                    break;
                                } else {
                                    busiOmInfo2.setPlanNum(iw);
                                    busiOmInfoList1.add(busiOmInfo2);
                                    break;
                                }
                            }
                        } else {
                            System.out.println(busiOmInfo.getMaterialCode() + "库存不足：" + busiOmInfo.getPlanNum() + " ---- " + bigDecimal);
                            map.put("code", "500");
                            map.put("msg", busiOmInfo.getMaterialCode() + "库存不足：" + busiOmInfo.getPlanNum() + " ---- " + bigDecimal);
                            return map;
                        }
                    }
                }
                busiOmPage.setBusiOmInfoList(busiOmInfoList1);
                System.out.println("最终结果" + JSON.toJSONString(busiOmPage));

                try {
                    Result<?> add = busiOmController.add(busiOmPage);
                    Integer code = add.getCode();
                    map.put("code", code.toString());
                    map.put("msg", add.getMessage());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else {
                map.put("code", "500");
            }
        } else if ("KCDJ".equals(type)) { // 库存冻结
            LwDocument lwDocument = (LwDocument) ent;
            if (CollectionUtil.isNotEmpty(entInfo)) {
                List<LwDocumentItem> lwDocumentItemList = entInfo.stream().filter(LwDocumentItem.class::isInstance).map(LwDocumentItem.class::cast).collect(Collectors.toList());
                System.out.println("主表" + JSON.toJSONString(lwDocument));
                System.out.println("从表" + JSON.toJSONString(lwDocumentItemList));

                LwDocumentExt lwDocumentExt = new LwDocumentExt();
                BeanUtil.copyProperties(lwDocument, lwDocumentExt);
                //冻结单
                lwDocumentExt.setType(REQ_TYPE_DJD);
                //工厂
                lwDocumentExt.setFactory("1010");

                //货主,供应商
                LambdaQueryWrapper<BaseSupply> supplyLambdaQueryWrapper = new LambdaQueryWrapper<>();
                BaseSupply baseSupply = baseSupplyService.list(supplyLambdaQueryWrapper.eq(BaseSupply::getSupplyNo, lwDocument.getLifnr())).get(0);
                if (Objects.isNull(baseSupply)) {
                    map.put("code", "500");
                    map.put("msg", baseSupply.getSupplyNo() + "供应商信息不存在");
                    return map;
                }

                List<LwDocumentItemExt> extList = new ArrayList<>();
                List<com.base.modules.feign.LwDocumentItem> extList1 = new ArrayList<>();
                for (int i = 0; i < lwDocumentItemList.size(); i++) {
                    LwDocumentItem lwDocumentItem = lwDocumentItemList.get(i);
                    LwDocumentItemExt lwDocumentItemExt = new LwDocumentItemExt();
                    BeanUtil.copyProperties(lwDocumentItem, lwDocumentItemExt);

                    LambdaQueryWrapper<BaseGoods> goodsLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    BaseGoods baseGoods = baseGoodsService.list(goodsLambdaQueryWrapper.eq(BaseGoods::getMaterialCode, lwDocumentItemExt.getMatnr())).get(0);
                    if (Objects.isNull(baseGoods)) {
                        map.put("code", "500");
                        map.put("msg", baseGoods.getMaterialCode() + "物料信息不存在");
                        return map;
                    }

                    //物料名称
                    lwDocumentItemExt.setMaktx(baseGoods.getMaterialName());
                    //供应商编码
                    lwDocumentItemExt.setLifnr(lwDocument.getLifnr());
                    //供应商名称
                    lwDocumentItemExt.setLifnrname(baseSupply.getSupplyZhName());
                    //单位
                    lwDocumentItemExt.setLmein(baseGoods.getBasicUnit());

                    BeanUtil.copyProperties(lwDocumentItemExt, lwDocumentItem);
                    extList.add(lwDocumentItemExt);
                    com.base.modules.feign.LwDocumentItem pushStoreIn = JSONObject.parseObject(JSON.toJSONString(lwDocumentItem)).toJavaObject(com.base.modules.feign.LwDocumentItem.class);
                    extList1.add(pushStoreIn);
                }
                lwDocumentExt.setListExt(extList);
                lwDocumentExt.setList(extList1);
                System.out.println("最终结果--  " + JSON.toJSONString(lwDocumentExt));

                Result<?> result = lwFeign.doucumentApi2(lwDocumentExt);


                map.put("code", result.getCode().toString());
                map.put("mes", result.getMessage());
            } else {
                map.put("code", "500");
            }

        } else if ("KCJD".equals(type)) { // 库存解冻
            LwDocument lwDocument = (LwDocument) ent;
            if (CollectionUtil.isNotEmpty(entInfo)) {
                List<LwDocumentItem> lwDocumentItemList = entInfo.stream().filter(LwDocumentItem.class::isInstance).map(LwDocumentItem.class::cast).collect(Collectors.toList());
                System.out.println("主表" + JSON.toJSONString(lwDocument));
                System.out.println("从表" + JSON.toJSONString(lwDocumentItemList));

                LwDocumentExt lwDocumentExt = new LwDocumentExt();
                BeanUtil.copyProperties(lwDocument, lwDocumentExt);
                //解冻单
                lwDocumentExt.setType(REQ_TYPE_JDD);
                //工厂
                lwDocumentExt.setFactory("1010");


                //货主,供应商
                LambdaQueryWrapper<BaseSupply> supplyLambdaQueryWrapper = new LambdaQueryWrapper<>();
                BaseSupply baseSupply = baseSupplyService.list(supplyLambdaQueryWrapper.eq(BaseSupply::getSupplyNo, lwDocument.getLifnr())).get(0);
                if (Objects.isNull(baseSupply)) {
                    map.put("code", "500");
                    map.put("msg", baseSupply.getSupplyNo() + "供应商信息不存在");
                    return map;
                }

                List<com.base.modules.feign.LwDocumentItem> extList1 = new ArrayList<>();

                List<LwDocumentItemExt> extList = new ArrayList<>();
                for (int i = 0; i < lwDocumentItemList.size(); i++) {
                    LwDocumentItem lwDocumentItem1 = lwDocumentItemList.get(i);
                    LwDocumentItem lwDocumentItem = lwDocumentItemList.get(i);
                    LwDocumentItemExt lwDocumentItemExt = new LwDocumentItemExt();

                    LambdaQueryWrapper<BaseGoods> goodsLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    BaseGoods baseGoods = baseGoodsService.list(goodsLambdaQueryWrapper.eq(BaseGoods::getMaterialCode, lwDocumentItem1.getMatnr())).get(0);
                    if (Objects.isNull(baseGoods)) {
                        map.put("code", "500");
                        map.put("msg", baseGoods.getMaterialCode() + "物料信息不存在");
                        return map;
                    }

                    lwDocumentItemExt.setMaktx(baseGoods.getMaterialName());
                    lwDocumentItemExt.setLifnr(lwDocument.getLifnr());
                    lwDocumentItemExt.setLifnrname(baseSupply.getSupplyZhName());
                    lwDocumentItemExt.setLmein(baseGoods.getBasicUnit());
                    lwDocumentItemExt.setMenge(lwDocumentItem1.getMenge());
                    lwDocumentItemExt.setMatnr(lwDocumentItem1.getMatnr());

                    extList.add(lwDocumentItemExt);
                    BeanUtil.copyProperties(lwDocumentItemExt, lwDocumentItem1);
                    com.base.modules.feign.LwDocumentItem pushStoreIn = JSONObject.parseObject(JSON.toJSONString(lwDocumentItem1)).toJavaObject(com.base.modules.feign.LwDocumentItem.class);
                    extList1.add(pushStoreIn);
                }
                lwDocumentExt.setListExt(extList);
                lwDocumentExt.setList(extList1);
                System.out.println("最终结果：" + JSON.toJSONString(lwDocumentExt));

                Result<?> result = lwFeign.doucumentApi2(lwDocumentExt);

                map.put("code", result.getCode().toString());
                map.put("mes", result.getMessage());
            } else {
                map.put("code", "500");
            }

        } else if ("FJDD".equals(type)) { // 分拣订单
            PdsSortorder Item = (PdsSortorder) ent;
            if (CollectionUtil.isNotEmpty(entInfo)) {
                List<PdsSortorderdtl> ItemInfo = entInfo.stream().filter(PdsSortorderdtl.class::isInstance).map(PdsSortorderdtl.class::cast).collect(Collectors.toList());

                System.out.println("主表" + JSON.toJSONString(Item));
                System.out.println("从表" + JSON.toJSONString(ItemInfo));
                int index = 0;
                for (PdsSortorderdtl pdsSortorderdtl : ItemInfo) {
                    LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
                    qw.eq(BaseGoods::getMaterialCode, pdsSortorderdtl.getItemid());
                    BaseGoods one = baseGoodsService.getOne(qw);
                    if (Objects.nonNull(one)) {
                        pdsSortorderdtl.setItemname(one.getMaterialName());
                    } else {
                        //TODO 如果物料不存在 根据仓库和物料编码去拉去物料信息
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("WHSE_ID", "A0000001");
                        jsonObject.put("ITEM_ID", pdsSortorderdtl.getItemid());
                        Result<?> result = cqwzFeign.pushStoreIn(jsonObject);
                        log.info("分拣订单" + pdsSortorderdtl.getItemid() + "物料不存在：" + JSON.toJSONString(result));
                        LambdaQueryWrapper<BaseGoods> qw1 = new LambdaQueryWrapper<>();
                        qw1.eq(BaseGoods::getMaterialCode, pdsSortorderdtl.getItemid());
                        BaseGoods one1 = baseGoodsService.list(qw1).get(0);
                        if (Objects.nonNull(one1)) {
                            pdsSortorderdtl.setItemname(one1.getMaterialName());
                        }
                    }
                    pdsSortorderdtl.setLinecode(Item.getLinecode());
                    pdsSortorderdtl.setNum(String.valueOf(index));
                    index++;
                }
                LambdaQueryWrapper<PdsSortorder> qw = new LambdaQueryWrapper<>();
                qw.eq(PdsSortorder::getOrdercode, Item.getOrdercode());
                List<PdsSortorder> list = pdsSortorderService.list(qw);
                Item.setDeletemark(0);
                if (CollectionUtils.isNotEmpty(list)) {
                    Item.setId(list.get(0).getId());
                    pdsSortorderService.updateMain(Item, ItemInfo);
                } else {
                    pdsSortorderService.saveMain(Item, ItemInfo);
                }
            } else {
                map.put("code", "500");
            }
        } else if ("FJDDTWO".equals(type)) { // 分拣订单 分拣线
            PdsSortorder Item = (PdsSortorder) ent;
            if (CollectionUtil.isNotEmpty(entInfo)) {
                List<PdsSortorderdtl> ItemInfo = entInfo.stream().filter(PdsSortorderdtl.class::isInstance).map(PdsSortorderdtl.class::cast).collect(Collectors.toList());
                Item.setPdsSortorderdtlList(ItemInfo);
                System.out.println("主表" + JSON.toJSONString(Item));
                System.out.println("从表" + JSON.toJSONString(ItemInfo));

            } else {
                map.put("code", "500");
            }
        } else if ("SPRK".equals(type)) { // 物料入库接口
            long startSPRK = System.currentTimeMillis();
            BusiIm busiIm = (BusiIm) ent;
            List<BusiImInfo> busiImInfoList = entInfo.stream().filter(BusiImInfo.class::isInstance).map(BusiImInfo.class::cast).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(busiImInfoList)) {
                for (BusiImInfo info : busiImInfoList) {
                    if (StringUtil.isNotEmpty(info.getMaterialCode())){
                        if (!info.getMaterialCode().equals("KTP001")){
                            LambdaQueryWrapper<BusiImInfo> wrapper = new LambdaQueryWrapper<>();
                            wrapper.eq(BusiImInfo::getImNo, busiIm.getImNo());
                            wrapper.eq(BusiImInfo::getMaterialCode, info.getMaterialCode());
                            List<BusiImInfo> infoList = busiImInfoService.list(wrapper);
                            infoList = mergeSupplyPlans(infoList);
                            if (CollectionUtils.isEmpty(infoList)) {
                                map.put("code", "500");
                                map.put("msg", "SPRK : " + busiIm.getImNo() + "-" + info.getMaterialCode() + "当前申请订单物料详情不存在！");
                                return map;
                            }
                            for (BusiImInfo imInfo : infoList) {
                                if (imInfo.getYsNum().compareTo(imInfo.getPlanNum()) >= 0) {
                                    map.put("code", "500");
                                    map.put("msg", "SPRK 申请入库错误，该物料已收数量：" + imInfo.getYsNum() + ":申请数量为：" + info.getPlanNum() + "！");
                                    return map;
                                }
                            }
                        }
                    }
                }
            } else {
                map.put("code", "500");
                map.put("msg", "SPRK 申请储位详情错误！");
                return map;
            }
            if (busiIm.getAreaTo().equals(TASK_BIN_H)) {
                int count1 = binGoodsStockService.lambdaQuery().isNull(VHlBinGoodsStock::getMaterialCode).count();
                if (count1 < 50) {
                    String status = "zxz,wwc,dzx";
                    String[] statusSplit = status.split(",");
                    List<String> collect = new ArrayList<>();
                    LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.in(BusiTaskIm::getTaskStatus, statusSplit);
                    queryWrapper.isNotNull(BusiTaskIm::getTarStorage);
                    queryWrapper.eq(BusiTaskIm::getTarType, TASK_300);
                    List<BusiTaskIm> busiTaskIms = busiTaskImService.list(queryWrapper);
                    //分配库位过滤掉在线任务中的库位
                    List<String> collect2 = busiTaskIms.stream().map(BusiTaskIm::getTarStorage).collect(Collectors.toList());
                    collect.addAll(collect2);
                    //过滤出在线任务中深度为二的库位
                    List<BusiTaskIm> filteredList = busiTaskIms.stream().filter(im -> im.getTarStorage().endsWith("2")).map(im -> {
                        String tarStorage = im.getTarStorage();
                        int length = tarStorage.length();
                        return im.setTarStorage(tarStorage.substring(0, length - 1) + "1");
                    }).collect(Collectors.toList());
                    //分配库位过滤掉在线任务中的深度为2的外面那个库位
                    List<String> collect1 = filteredList.stream().map(BusiTaskIm::getTarStorage).collect(Collectors.toList());
                    collect.addAll(collect1);
                    List<BusiTaskIm> filteredList2 = filteredList.stream().filter(im -> im.getTarStorage().endsWith("1")).map(im -> {
                        String tarStorage = im.getTarStorage();
                        int length = tarStorage.length();
                        return im.setTarStorage(tarStorage.substring(0, length - 1) + "2");
                    }).collect(Collectors.toList());
                    List<String> collect3 = filteredList2.stream().map(BusiTaskIm::getTarStorage).collect(Collectors.toList());
                    collect.addAll(collect3);

                    //过滤掉发料任务原储位
                    LambdaQueryWrapper<BusiTaskIm> queryWrapper1 = new LambdaQueryWrapper<>();
                    queryWrapper1.in(BusiTaskIm::getTaskStatus, statusSplit);
                    queryWrapper1.isNotNull(BusiTaskIm::getSourceStorage);
                    queryWrapper1.eq(BusiTaskIm::getSourceType, TASK_300);
                    List<BusiTaskIm> busiTaskIms1 = busiTaskImService.list(queryWrapper1);
                    //分配库位过滤掉在线任务中的库位
                    List<String> collect10 = busiTaskIms1.stream().map(BusiTaskIm::getSourceStorage).collect(Collectors.toList());
                    collect.addAll(collect10);
                    List<BusiTaskIm> filteredList4 = busiTaskIms1.stream().filter(im -> im.getSourceStorage().endsWith("2")).map(im -> {
                        String sourceStorage = im.getSourceStorage();
                        int length = sourceStorage.length();
                        return im.setSourceStorage(sourceStorage.substring(0, length - 1) + "1");
                    }).collect(Collectors.toList());
                    List<String> collect7 = filteredList4.stream().map(BusiTaskIm::getSourceStorage).collect(Collectors.toList());
                    collect.addAll(collect7);
                    List<BusiTaskIm> filteredList5 = filteredList4.stream().filter(im -> im.getSourceStorage().endsWith("1")).map(im -> {
                        String sourceStorage = im.getSourceStorage();
                        int length = sourceStorage.length();
                        return im.setSourceStorage(sourceStorage.substring(0, length - 1) + "2");
                    }).collect(Collectors.toList());
                    List<String> collect8 = filteredList5.stream().map(BusiTaskIm::getSourceStorage).collect(Collectors.toList());
                    collect.addAll(collect8);

                    List<BaseBin> binslist = baseBinService.lambdaQuery().eq(BaseBin::getStopUsing, TASK_TY_1).list();
                    List<String> collect4 = binslist.stream().map(BaseBin::getBinNo).collect(Collectors.toList());
                    collect.addAll(collect4);

                    LambdaQueryWrapper<Equipment> equipmentLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    equipmentLambdaQueryWrapper.eq(Equipment::getStatecode, EQUIPMENT_EQ_Error).or().eq(Equipment::getEquipmentstatus, TASK_TY_1);
                    List<Equipment> equipmentList = equipmentService.list(equipmentLambdaQueryWrapper);
                    if (CollectionUtil.isNotEmpty(equipmentList)) {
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
                    List<VHlBinGoodsStock> filteredList3 = lambinList.stream().filter(im -> im.getBinNo().endsWith("1")).map(im -> {
                        String tarStorage = im.getBinNo();
                        int length = tarStorage.length();
                        return im.setBinNo(tarStorage.substring(0, length - 1) + "2");
                    }).collect(Collectors.toList());
                    List<String> collect5 = filteredList3.stream().map(VHlBinGoodsStock::getBinNo).collect(Collectors.toList());
                    collect.addAll(collect5);

                    List<VHlBinGoodsStock> vHlBinGoodsStockList = binGoodsStockService.lambdaQuery().isNotNull(VHlBinGoodsStock::getMaterialCode).list();
                    List<String> collect6 = vHlBinGoodsStockList.stream().map(VHlBinGoodsStock::getBinNo).collect(Collectors.toList());
                    collect.addAll(collect6);

                    Set<String> hashSet = new HashSet<>(collect);
                    //立库总库位数
                    int count = baseBinService.lambdaQuery().eq(BaseBin::getBinType, TASK_BIN_H).count();
                    //不可用库位数
                    int size = hashSet.size();
                    int i1 = count - size;
                    i1 = i1 - 4;
                    log.info("立库总库位数:" + count + ":不可用库位数:" + size + "：剩余可用库位数：" + i1);
                    if (i1 == 0) {
                        log.info("无库位，立库总库位数:" + count + ":不可用库位数:" + size + "：剩余可用库位数：" + i1);
                        map.put("code", "500");
                        map.put("msg", "无库位，立库总库位数:" + count + ":不可用库位数:" + size + "：剩余可用库位数：" + i1);
                        return map;
                    }
                }
            }
            if (CollectionUtil.isNotEmpty(entInfo)) {
                BusiImPage busiImPage = new BusiImPage();
                BeanUtil.copyProperties(busiIm, busiImPage);
                if (busiImPage.getOrderType().equals("Task_PalletInbound")) {
                    if (StringUtils.isNotEmpty(busiIm.getImNo())) {
                        List<BusiIm> list = busiImService.lambdaQuery().eq(BusiIm::getImNo, busiIm.getImNo()).list();
                        if (CollectionUtils.isNotEmpty(list)) {
                            map.put("code", "500");
                            map.put("msg", "单据号已存在");
                            return map;
                        }
                    }
                    //供应商
                    busiImPage.setOrderType("KTPRK");
                    busiImPage.setSupplierCode("O00000000001487");
                    busiImPage.setSupplierName("重庆市烟草专卖局(公司)");
                    busiImPage.setExpectTime(new Date());

                    busiImPage.setBusiImInfoList(busiImInfoList);

                    for (int i = 0; i < busiImInfoList.size(); i++) {
                        BusiImInfo busiImInfo = busiImInfoList.get(i);
                        busiImInfo.setMaterialName(busiImInfo.getMaterialCode());
                        busiImInfo.setMaterialName("空托盘");
                        //生产批次 默认当天日期
                        busiImInfo.setBatchNo(LocalDate.now().format(yyyyMMdd));
                        //来料类型
                        busiImInfo.setImGoodsType("K");
                        //物料单位
                        busiImInfo.setUnit("件");
                        //生产日期
                        busiImInfo.setProductionTime(LocalDateTime.now().format(yyyyMMddHHmmss));
                    }

                    try {
                        Result<?> add = busiImController.add(busiImPage);
                        JSONArray jsonArray = JSONArray.parseArray(JSON.toJSONString(add.getResult()));
                        Integer code = add.getCode();
                        map.put("code", code.toString());
                        map.put("msg", add.getMessage());
                        map.put("data", jsonArray.toString());
                        return map;
                    } catch (InvocationTargetException e) {
                        throw new RuntimeException(e);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                } else if (busiImPage.getOrderType().equals("Task_InBound")) {//到货审核或收货反馈->自动到货审核或收货
                    if (StringUtils.isNotEmpty(busiIm.getImNo())) {
                        List<BusiIm> list = busiImService.lambdaQuery().eq(BusiIm::getImNo, busiIm.getImNo()).list();
                        if (CollectionUtils.isEmpty(list)) {
                            map.put("code", "500");
                            map.put("msg", "单据号不存在:" + busiIm.getImNo());
                            return map;
                        } else {
                            LambdaUpdateWrapper<BusiIm> busiImLambdaQueryWrapper = new LambdaUpdateWrapper<>();
                            busiImLambdaQueryWrapper.eq(BusiIm::getImNo, busiIm.getImNo());
                            busiImLambdaQueryWrapper.set(BusiIm::getPositionFrom, busiIm.getPositionFrom());
                            if (StringUtil.isNotEmpty(busiIm.getAttr3())) {
                                busiImLambdaQueryWrapper.set(BusiIm::getAttr3, busiIm.getAttr3());
                            }
                            busiImService.update(busiImLambdaQueryWrapper);
                        }
                    } else {
                        map.put("code", "500");
                        map.put("msg", "单据号不能为空");
                        return map;
                    }
                    //TODO WCS 入库
                    //查询是否已到货审核
                    LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, busiIm.getImNo());
                    busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode, busiImInfoList.get(0).getMaterialCode());
                    busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTarType, "200");
                    List<BusiTaskIm> taskImList = busiTaskImService.list(busiTaskImLambdaQueryWrapper);
                    //如果下一任务是收货则直接走收货，否则走到货审核-收货
                    if (CollectionUtil.isNotEmpty(taskImList)) {
                        ApiEntity apiEntity = new ApiEntity();
                        //收货数量
                        apiEntity.setQuery07(busiImInfoList.get(0).getPlanNum().toString());
                        apiEntity.setQuery11(busiImInfoList.get(0).getPlanNum().toString());
                        //托盘码
                        apiEntity.setQuery06(generateCodeUtil.generateCode("TP_CODE", "TP"));
                        //单号
                        apiEntity.setQuery01(busiIm.getImNo());
                        //供应商
                        apiEntity.setQuery02(taskImList.get(0).getSupplierCode());
                        apiEntity.setQuery03(taskImList.get(0).getSupplierName());
                        //物料
                        apiEntity.setQuery04(taskImList.get(0).getMaterialCode());
                        apiEntity.setQuery05(taskImList.get(0).getMaterialName());
                        //任务号
                        apiEntity.setQuery09(taskImList.get(0).getTaskNo());
                        //批次
                        apiEntity.setQuery10(taskImList.get(0).getImBatchNo());
                        //行项目号
                        apiEntity.setQuery08(taskImList.get(0).getLinkLineItemNo());

                        apiEntity.setListType(TASK_TYPE_NARU);
                        apiEntity.setQuery30("确认");
                        long start = System.currentTimeMillis();
                        Result<?> updaeTaskType01 = ilwWmsPdaService.updaeTaskType01(apiEntity);
                        long end = System.currentTimeMillis();
                        log.info("updaeTaskType01耗时:" + (end - start) + " 单号:" + busiIm.getImNo());
                        if (updaeTaskType01.getCode() == 200) {
                            LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, busiIm.getImNo());
                            taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTarStorage);
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                            taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
                            //箱号
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getStackNo, apiEntity.getQuery06());
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode, apiEntity.getQuery04());
                            List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
                            JSONArray jsonArray = JSONArray.parseArray(JSON.toJSONString(busiImList));
                            map.put("code", "200");
                            map.put("msg", "OK");
                            map.put("data", jsonArray.toString());
                            long endSPRK = System.currentTimeMillis();
                            log.info("TASK_TYPE_NARU耗时:" + (endSPRK - startSPRK) + " 单号:" + busiIm.getImNo());
                            return map;
                        } else {
                            map.put("code", updaeTaskType01.toString());
                            map.put("msg", updaeTaskType01.getMessage());
                            return map;
                        }
                    } else {
                        //到货审核 -》查询
                        Result<?> actNaruResult = lwApiGetControler.getlist("actNaru", busiIm.getImNo(), "", null, null, null, null, null, null, null, 1, 9999, null);
                        Integer code = actNaruResult.getCode();
                        String message = actNaruResult.getMessage();
                        if (code == 200) {
                            Object result = actNaruResult.getResult();
                            JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
                            JSONArray jsonArray = (JSONArray) parseObject.get("records");
                            if (CollectionUtils.isNotEmpty(jsonArray)) {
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
                                    try {
                                        //到货审核 -》 确认收货
                                        Result<?> postdataResult = ilwWmsPdaService.updaeTaskType01(apiEntity);
                                        Integer code1 = postdataResult.getCode();
                                        String message1 = postdataResult.getMessage();
                                        //收货 -》 查询
                                        if (code1 == 200) {
                                            LambdaQueryWrapper<BusiTaskIm> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                                            lambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, busiIm.getImNo());
                                            lambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode, busiImInfoList.get(0).getMaterialCode());
                                            lambdaQueryWrapper.eq(BusiTaskIm::getTarType, "200");
                                            List<BusiTaskIm> imList = busiTaskImService.list(lambdaQueryWrapper);
                                            if (CollectionUtil.isNotEmpty(imList)) {
                                                ApiEntity apiEntity1 = new ApiEntity();
                                                //收货数量
                                                apiEntity1.setQuery07(busiImInfoList.get(0).getPlanNum().toString());
                                                apiEntity1.setQuery11(busiImInfoList.get(0).getPlanNum().toString());
                                                //托盘码
                                                apiEntity1.setQuery06(generateCodeUtil.generateCode("TP_CODE", "TP"));
                                                //单号
                                                apiEntity1.setQuery01(busiIm.getImNo());
                                                //供应商
                                                apiEntity1.setQuery02(imList.get(0).getSupplierCode());
                                                apiEntity1.setQuery03(imList.get(0).getSupplierName());
                                                //物料
                                                apiEntity1.setQuery04(imList.get(0).getMaterialCode());
                                                apiEntity1.setQuery05(imList.get(0).getMaterialName());
                                                //任务号
                                                apiEntity1.setQuery09(imList.get(0).getTaskNo());
                                                //批次
                                                apiEntity1.setQuery10(imList.get(0).getImBatchNo());
                                                //行项目号
                                                apiEntity1.setQuery08(imList.get(0).getLinkLineItemNo());

                                                apiEntity1.setListType(TASK_TYPE_NARU);
                                                apiEntity1.setQuery30("确认");
                                                Result<?> updaeTaskType01 = ilwWmsPdaService.updaeTaskType01(apiEntity1);
                                                if (updaeTaskType01.getCode() == 200) {
                                                    LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                                    taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, busiIm.getImNo());
                                                    taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTarStorage);
                                                    taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
                                                    taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                                                    taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
                                                    //箱号
                                                    taskImLambdaQueryWrapper.eq(BusiTaskIm::getStackNo, apiEntity1.getQuery06());
                                                    taskImLambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode, apiEntity1.getQuery04());
                                                    List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
                                                    JSONArray jsonArray1 = JSONArray.parseArray(JSON.toJSONString(busiImList));
                                                    map.put("code", "200");
                                                    map.put("msg", "OK");
                                                    map.put("data", jsonArray1.toString());
                                                    long endSPRK = System.currentTimeMillis();
                                                    log.info("TASK_TYPE_ACTNARU耗时:" + (endSPRK - startSPRK) + " 单号:" + busiIm.getImNo());
                                                    return map;
                                                } else {
                                                    map.put("code", updaeTaskType01.toString());
                                                    map.put("msg", updaeTaskType01.getMessage());
                                                    return map;
                                                }
                                            } else {
                                                map.put("code", "500");
                                                map.put("msg", "未查询到:" + imList.get(0).getMaterialCode() + "该物料收货任务");
                                                return map;
                                            }
                                        } else {
                                            map.put("code", code1.toString());
                                            map.put("msg", message1);
                                            return map;
                                        }
                                    } catch (Exception e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }
                        } else {
                            map.put("code", code.toString());
                            map.put("msg", message);
                            return map;
                        }
                    }
                } else {
                    map.put("code", "500");
                    map.put("msg", "订单类型不存在");
                    return map;
                }
            } else {
                map.put("code", "500");
            }
        } else if ("RKDS".equals(type)) { // 入库堵塞接口
            BusiTaskIm busiTaskIm = (BusiTaskIm) ent;
            String status = "zxz,wwc,dzx";
            String[] split = status.split(",");

            LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(BusiTaskIm::getTaskNo, busiTaskIm.getStackNo());
            List<BusiTaskIm> list = busiTaskImService.list(queryWrapper);
            if (CollectionUtil.isEmpty(list)) {
                log.info(busiTaskIm.getStackNo() + "：该任务好未查询到任务！");
                map.put("msg", busiTaskIm.getStackNo() + "：该任务好未查询到任务！");
                map.put("code", "500");
                return map;
            }
            List<String> stringList = new ArrayList<>();
            stringList.add(busiTaskIm.getStackNo());
            try {
                LambdaUpdateWrapper<BusiTaskIm> busiTaskImLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                busiTaskImLambdaUpdateWrapper.in(BusiTaskIm::getTaskNo, stringList);
                busiTaskImLambdaUpdateWrapper.set(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                busiTaskImService.update(busiTaskImLambdaUpdateWrapper);
            } catch (Exception e) {
                e.printStackTrace();
            }
            BusiTaskIm taskIm = busiTaskImService.lambdaQuery().eq(BusiTaskIm::getTaskNo, busiTaskIm.getStackNo()).list().get(0);
            if (Objects.isNull(taskIm)) {
                map.put("msg", busiTaskIm.getStackNo() + "：该任务未查询到上架堵塞任务");
                map.put("code", "500");
                return map;
            }
            //将旧储位禁用
            BaseBin bin = new BaseBin();
            if (StringUtils.isEmpty(taskIm.getTarStorage())) {
                map.put("msg", taskIm.getTarStorage() + "：该任务目标储位为空。禁用失败，重新推荐储位失败！");
                map.put("code", "500");
                return map;
            } else {
                BaseBin one = baseBinService.lambdaQuery().eq(BaseBin::getBinNo, taskIm.getTarStorage()).one();
                if (Objects.isNull(one)) {
                    map.put("msg", taskIm.getTarStorage() + "：该任务目标储位在仓位管理中未找到数据，异常！");
                    map.put("code", "500");
                    return map;
                }
                BeanUtils.copyProperties(one, bin);
                LambdaUpdateWrapper<BaseBin> baseBinLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                baseBinLambdaUpdateWrapper.eq(BaseBin::getId, one.getId());
                baseBinLambdaUpdateWrapper.set(BaseBin::getStopUsing, TASK_TY_1);
                boolean update = baseBinService.update(baseBinLambdaUpdateWrapper);
                log.info("入库堵塞，禁用储位：" + taskIm.getTarStorage() + ":禁用结果：" + update);
            }
            LambdaUpdateWrapper<BusiTaskIm> busiTaskImLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            if (list.get(0).getTaskType().equals(TASK_TYPE_SHANGJIA)) {
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getId, taskIm.getId());
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
            } else if (list.get(0).getTaskType().equals(TASK_TYPE_FALIAO)) {
                busiTaskImLambdaUpdateWrapper.in(BusiTaskIm::getTaskNo, stringList);
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
            }
            busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
            //新储位 只能推荐同巷道储位
            String roadWay = null;
            String substring = bin.getBinNo().substring(0, 3);
            if (substring.equals("001") || substring.equals("002")) {
                roadWay = "1";
            }
            if (substring.equals("003") || substring.equals("004")) {
                roadWay = "2";
            }
            if (substring.equals("005") || substring.equals("006")) {
                roadWay = "3";
            }
            //高架库特殊标识，指定巷道
            String special = "T";
            String binNo = wmsGoodsUtil.getFixedBinNogiSup(taskIm.getWarehouseCode(), taskIm.getTarType(), taskIm.getMaterialCode(), taskIm.getSupplierCode(), TASK_BIN_H, roadWay, special);
            if (StringUtils.isEmpty(binNo)) {
                map.put("msg", busiTaskIm.getStackNo() + "：该任务，重新推荐储位失败！");
                map.put("code", "500");
                return map;
            }
            if (binNo.equals("NULL_BIN_NO")) {
                map.put("msg", busiTaskIm.getStackNo() + "：该任务，重新推荐储位失败,同巷道暂无可用库位！！");
                map.put("code", "500");
                return map;
            }
            busiTaskImLambdaUpdateWrapper.set(BusiTaskIm::getTarStorage, binNo);
            boolean update = busiTaskImService.update(busiTaskImLambdaUpdateWrapper);
            log.info("入库堵塞，重新推荐储位任务号：" + busiTaskIm.getStackNo() + ":推荐结果：" + update);
            if (update) {

                taskIm.setTarStorage(binNo);
                List<BusiTaskIm> taskImList = new ArrayList<>();
                taskImList.add(taskIm);
                JSONArray jsonArray = JSONArray.parseArray(JSON.toJSONString(taskImList));
                map.put("code", "200");
                map.put("msg", "OK");
                map.put("data", jsonArray.toString());
                return map;
            } else {
                map.put("msg", busiTaskIm.getStackNo() + "：该任务，入库堵塞，重新推荐储位任务号推荐结果异常:" + update);
                map.put("code", "500");
                return map;
            }
        } else if ("SPRKFK".equals(type)) { // 上架反馈
            BusiTaskIm busiTaskIm = (BusiTaskIm) ent;
            try {
                LambdaUpdateWrapper<BusiTaskIm> busiTaskImLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskNo, busiTaskIm.getStackNo());
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
                busiTaskImLambdaUpdateWrapper.set(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                busiTaskImService.update(busiTaskImLambdaUpdateWrapper);
            } catch (Exception e) {
                e.printStackTrace();
            }
            //根据任务号查到上架托盘码
            LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiTaskIm::getTaskNo, busiTaskIm.getStackNo());
            wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
            wrapper.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
            wrapper.isNotNull(BusiTaskIm::getStackNo);
            wrapper.isNotNull(BusiTaskIm::getTarStorage);
            List<BusiTaskIm> imList = busiTaskImService.list(wrapper);
            if (CollectionUtil.isNotEmpty(imList)) {
                for (BusiTaskIm taskIm : imList) {
                    Result<?> shangjiaResult = lwApiGetControler.getlist(TASK_TYPE_SHANGJIA, taskIm.getStackNo(), "", null, null, null, null, null, null, null, 1, 9999, null);
                    log.info("上架查询 - shangjia:" + JSON.toJSONString(shangjiaResult));
                    Integer code = shangjiaResult.getCode();
                    if (code == 200) {
                        Object result = shangjiaResult.getResult();
                        JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
                        JSONArray jsonArray = (JSONArray) parseObject.get("records");
                        log.info("上架查询 - shangjia - 结果:" + JSON.toJSONString(jsonArray));
                        if (CollectionUtil.isNotEmpty(jsonArray)) {
                            for (int j = 0; j < jsonArray.size(); j++) {
                                Object o1 = jsonArray.get(j);
                                JSONObject jsonObject1 = JSONObject.parseObject(JSON.toJSONString(o1));
                                com.base.modules.lwwms.pdaapi.entity.ApiEntity apiEntity1 = new com.base.modules.lwwms.pdaapi.entity.ApiEntity();
                                apiEntity1.setListType(TASK_TYPE_SHANGJIA);
                                apiEntity1.setQuery30("确认");
                                apiEntity1.setQuery01(jsonObject1.getString("query06"));
                                apiEntity1.setQuery02(jsonObject1.getString("query01"));
                                apiEntity1.setQuery03(jsonObject1.getString("query01"));
                                apiEntity1.setQuery04(jsonObject1.getString("query06"));
                                apiEntity1.setQuery27(jsonObject1.getString("query07"));
                                log.info("上架 - shangjia - 确认上架:" + JSON.toJSONString(apiEntity1));

                                //上架 -》 确认
                                Result<?> postdataShangJiaResult = ilwWmsPdaService.updaeTaskType01(apiEntity1);
                                log.info("上架 - shangjia - 确认上架 - 响应结果:" + JSON.toJSONString(postdataShangJiaResult));
                                Integer code3 = postdataShangJiaResult.getCode();
                                String message3 = postdataShangJiaResult.getMessage();
                                if (code3 != 200) {
                                    map.put("msg", busiTaskIm.getStackNo() + "：该任务号确认上架失败：" + message3);
                                    map.put("code", code3.toString());
                                    return map;
                                } else {
                                    return map;
                                }
                            }
                        } else {
                            log.info(busiTaskIm.getStackNo() + ":该任务号转化records数据失败！");
                            map.put("code", "500");
                            map.put("msg", busiTaskIm.getStackNo() + ":该任务号转化records数据失败！");
                            return map;
                        }
                    } else {
                        log.info(busiTaskIm.getStackNo() + ":该任务号PDA查询不到数据！");
                        map.put("code", "500");
                        map.put("msg", busiTaskIm.getStackNo() + ":该任务号PDA查询不到数据！");
                        return map;
                    }
                }
            } else {
                log.info(busiTaskIm.getStackNo() + ":该任务号暂未查出上架任务！");
                map.put("code", "500");
                map.put("msg", busiTaskIm.getStackNo() + ":该任务号暂未查出上架任务！");
                return map;
            }
        } else if ("SPCK".equals(type)) {
            BusiOm busiOm = (BusiOm) ent;
            if (CollectionUtil.isNotEmpty(entInfo)) {
                List<BusiOmInfo> busiOmInfoList = entInfo.stream().filter(BusiOmInfo.class::isInstance).map(BusiOmInfo.class::cast).collect(Collectors.toList());
                System.out.println("主表" + JSON.toJSONString(busiOm));
                System.out.println("从表" + JSON.toJSONString(busiOmInfoList));

                BusiOmPage busiOmPage = new BusiOmPage();
                BeanUtil.copyProperties(busiOm, busiOmPage);

                busiOmPage.setEndTime(new Date());
                busiOmPage.setPlanTime(new Date());
                busiOmPage.setPriority("0");
                List<BusiStock> listtemp = new ArrayList<>();
                //空托盘出库
                if ("Task_PalletOutbound".equals(busiOm.getOmType())) {
                    busiOmPage.setOmType("KTPCK");
                    for (int i = 0; i < busiOmInfoList.size(); i++) {
                        BusiOmInfo busiOmInfo = busiOmInfoList.get(i);
                        busiOmInfo.setMaterialName("空托盘");
                        busiOmInfo.setSupplierCode(TASK_SUPPLY_NO);
                        if (StringUtils.isNotEmpty(busiOmInfo.getMaterialCode())) {
                            if (busiOmInfo.getMaterialCode().equals("KTP001")) {
                                listtemp = busiStockService.getMergeStock1(busiOm.getWarehouseCode(), busiOmInfo.getMaterialCode(), null, "K", TASK_300, null, TASK_SUPPLY_NO, null);
                                if (CollectionUtils.isNotEmpty(listtemp)) {
//                                    List<BusiStock> collect = listtemp.stream().filter(item -> item.getStorageCode().endsWith("1")).collect(Collectors.toList());
//                                    if (collect.size() < 1) {
//                                        List<String> stringList = listtemp.stream().map(BusiStock::getStorageCode).collect(Collectors.toList());
//                                        List<String> updatedList = stringList.stream().map(str -> str.substring(0, str.length() - 1) + "1").collect(Collectors.toList());
//                                        String joinedString = String.join(",", updatedList);
//                                        List<BusiStock> mergeStockBinNo = busiStockService.getMergeStockBinNo(joinedString);
//                                        if (mergeStockBinNo.size() == listtemp.size()) {
//                                            map.put("code", "500");
//                                            map.put("msg", busiOmInfo.getMaterialCode() + "：库存都在深位2，暂不可出库！");
//                                            return map;
//                                        }
//                                    }
                                } else {
                                    map.put("code", "500");
                                    map.put("msg", busiOmInfo.getMaterialCode() + "：出库库存不够！");
                                    return map;
                                }
                            }
                        }
                    }
                }
                busiOmPage.setBusiOmInfoList(busiOmInfoList);
                System.out.println("结果" + JSON.toJSONString(busiOmPage));
                try {
                    Result<?> add = busiOmController.add(busiOmPage);
                    Integer code = add.getCode();
                    map.put("code", code.toString());
                    map.put("msg", add.getMessage());
                    if (code.toString().equals("200")) {
                        //生成发料任务
                        boolean generateFaliaobyOm = wmsGenerateTaskUtil.generateFaliaobyOm(busiOmPage.getOmNo());
                        if (generateFaliaobyOm) {
                            LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, busiOmPage.getOmNo());
                            taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTarStorage);
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                            taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode, busiOmInfoList.get(0).getMaterialCode());
                            List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
                            JSONArray jsonArray2 = JSONArray.parseArray(JSON.toJSONString(busiImList));

                            //出深位二的深位一是否有货，有货则生成移库任务，立库库内移
                            for (BusiTaskIm taskIm : busiImList) {
                                if (StringUtils.isNotEmpty(taskIm.getSourceStorage()) && StringUtils.isNotEmpty(taskIm.getSourceType())
                                        && taskIm.getSourceStorage().endsWith(TASK_TY_2) && taskIm.getSourceType().equals(TASK_300)) {
                                    String storageCode = taskIm.getSourceStorage();
                                    storageCode = storageCode.substring(0, storageCode.length() - 1) + "1";
                                    if (StringUtils.isEmpty(storageCode)){
                                        continue;
                                    }
                                    LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
                                    qwStock.eq(BusiStockWv::getStorageCode, storageCode);
                                    qwStock.eq(BusiStockWv::getStorageType, STOCK_STATUS_LP);
                                    qwStock.gt(BusiStockWv::getStockNum, 0);
                                    List<BusiStockWv> liststock = stockWvService.list(qwStock);
                                    if (CollectionUtils.isNotEmpty(liststock)){
                                        log.info("SPCK出深位二的深位一是否有货，有货则生成移库任务，立库库内移：{}",storageCode);
                                        BusiStockWv stockWv = liststock.get(0);
                                        List<BusiOmInfo> busiOmInfoList1 = new ArrayList<>();
                                        BusiOmPage busiOmPage1 = new BusiOmPage();
                                        busiOmPage1.setOmType(TASK_OM_DBCK2B);
                                        busiOmPage1.setOutmType("SPCK立库库内移库");
                                        busiOmPage1.setPriority("999");
                                        busiOmPage1.setWarehouseCode(TASK_warehouse_code);
                                        busiOmPage1.setAttr1(TASK_BIN_HH);
                                        busiOmPage1.setOutmType(TASK_BIN_HH);
                                        //巷道
                                        busiOmPage1.setAttr5(TASK_TY_2);
                                        BusiOmInfo info = new BusiOmInfo();
                                        info.setIsGenerate(TASK_TY_0);
                                        info.setSupplierCode(stockWv.getSupplierCode());
                                        info.setSupplierName(stockWv.getSupplierName());
                                        info.setPlanNum(stockWv.getStockNum());
                                        info.setMaterialCode(stockWv.getMaterialCode());
                                        info.setMaterialName(stockWv.getMaterialName());
                                        info.setImGoodsType(stockWv.getUseType());
                                        //发料储位
                                        busiOmPage1.setAttr3(storageCode);
                                        busiOmInfoList1.add(info);
                                        busiOmPage1.setBusiOmInfoList(busiOmInfoList1);
                                        Result<?> addYiKuTask = busiOmController.add(busiOmPage1);
                                        if (addYiKuTask.getCode().equals(CommonConstant.SC_OK_200)) {
                                            boolean bYiKuTask = wmsGenerateTaskUtil.generateFaliaobyOm(busiOmPage1.getOmNo());
                                            log.info(storageCode + "：SPCK生成移库任务，响应：" + bYiKuTask);
                                        }
                                    }
                                }
                            }

                            map.put("code", "200");
                            map.put("msg", "操作成功");
                            map.put("data", jsonArray2.toString());
                            return map;
                        } else {
                            map.put("code", "500");
                            map.put("msg", "生成失败");
                        }

                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        } else if ("SPCKFK".equals(type)) { //下架反馈
            BusiTaskIm busiTaskIm = (BusiTaskIm) ent;
            try {
                LambdaUpdateWrapper<BusiTaskIm> busiTaskImLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskNo, busiTaskIm.getStackNo());
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
                busiTaskImLambdaUpdateWrapper.set(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                busiTaskImService.update(busiTaskImLambdaUpdateWrapper);
            } catch (Exception e) {
                e.printStackTrace();
            }

            LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskNo, busiTaskIm.getStackNo());
            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
            taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getStackNo);
            List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
            log.info("下架结果 ：" + JSON.toJSONString(busiImList));
            if (CollectionUtil.isNotEmpty(busiImList)) {
                for (int i = 0; i < busiImList.size(); i++) {
                    BusiTaskIm taskIm = busiImList.get(i);
                    Result<?> xiajiaResult = lwApiGetControler.getlist(TASK_TYPE_XIAJIA, taskIm.getLinkNo(), "", null, null, null, null, null, null, null, 1, 9999, null);
                    log.info("生成发料任务-扫单号查询 - xiajia:" + JSON.toJSONString(xiajiaResult));
                    Integer xiajiaResultCode = xiajiaResult.getCode();
                    if (xiajiaResultCode == 200) {
                        Object result1 = xiajiaResult.getResult();
                        JSONObject parseObject1 = JSONObject.parseObject(JSON.toJSONString(result1));
                        JSONArray jsonArray1 = (JSONArray) parseObject1.get("records");
                        log.info("生成发料任务 - xiajia - 结果:" + JSON.toJSONString(jsonArray1));
                        if (CollectionUtils.isNotEmpty(jsonArray1)) {
                            JSONArray jsonObject2 = JSONArray.parseArray(JSON.toJSONString(jsonArray1));
                            List<ApiEntity> apiEntity2 = jsonObject2.toJavaList(ApiEntity.class);
                            //物料编码
                            apiEntity2 = apiEntity2.stream().filter(item -> item.getQuery04().equals(taskIm.getMaterialCode())).collect(Collectors.toList());
                            //库位
                            apiEntity2 = apiEntity2.stream().filter(item -> item.getQuery06().equals(taskIm.getSourceStorage())).collect(Collectors.toList());
                            //生产日期
                            apiEntity2 = apiEntity2.stream().filter(item -> item.getQuery10().equals(taskIm.getImBatchNo())).collect(Collectors.toList());
                            for (int j = 0; j < apiEntity2.size(); j++) {
                                ApiEntity o1 = apiEntity2.get(j);
                                ApiEntity apiEntity1 = o1;
                                apiEntity1.setQuery30("确认");
                                apiEntity1.setListType(TASK_TYPE_XIAJIA);
                                apiEntity1.setQuery11(taskIm.getStackNo());
                                System.out.println(apiEntity1);
                                // -》 确认
                                Result<?> postdataXiaJiaResult = ilwWmsPdaService.updaeTaskType01(apiEntity1);
                                log.info("下架 - xiajia - 确认下架 - 响应结果:" + JSON.toJSONString(postdataXiaJiaResult));
                                Integer code3 = postdataXiaJiaResult.getCode();
                                String message3 = postdataXiaJiaResult.getMessage();
                                if (code3 != 200) {
                                    map.put("msg", busiTaskIm.getStackNo() + ":该任务号下架异常：" + message3);
                                    map.put("code", code3.toString());
                                    return map;
                                }
                            }
                        } else {
                            log.info(busiTaskIm.getStackNo() + "：该任务号转化records下架任务失败");
                            map.put("code", "500");
                            map.put("msg", busiTaskIm.getStackNo() + "：该任务号转化records下架任务失败");
                            return map;
                        }
                    } else {
                        log.info(busiTaskIm.getStackNo() + "：该任务号PDA查询不到数据！");
                        map.put("code", "500");
                        map.put("msg", busiTaskIm.getStackNo() + "：该任务号PDA查询不到数据！");
                        return map;
                    }
                }
            } else {
                log.info(busiTaskIm.getStackNo() + "：该任务号暂无下架任务");
                map.put("code", "500");
                map.put("msg", busiTaskIm.getStackNo() + "：该任务号暂无下架任务");
                return map;
            }
        } else if ("YKFK".equals(type)) { //移库反馈
            BusiTaskIm busiTaskIm = (BusiTaskIm) ent;
            List<String> stringList = new ArrayList<>();
            stringList.add(busiTaskIm.getStackNo());
            try {
                LambdaUpdateWrapper<BusiTaskIm> busiTaskImLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                busiTaskImLambdaUpdateWrapper.in(BusiTaskIm::getTaskNo, stringList);
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
                busiTaskImLambdaUpdateWrapper.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
                busiTaskImLambdaUpdateWrapper.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YQX);
                busiTaskImLambdaUpdateWrapper.set(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                busiTaskImService.update(busiTaskImLambdaUpdateWrapper);
            } catch (Exception e) {
                e.printStackTrace();
            }


            LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
            taskImLambdaQueryWrapper.in(BusiTaskIm::getTaskNo, stringList);
            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
            taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
            List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
            log.info("下架结果 ：" + JSON.toJSONString(busiImList));
            if (CollectionUtil.isNotEmpty(busiImList)) {
                for (BusiTaskIm busiTaskIm1 : busiImList) {
                    //执行下架
                    ApiEntity apiEntity = new ApiEntity();
                    apiEntity.setQuery01(busiTaskIm1.getLinkNo());
                    apiEntity.setQuery02(busiTaskIm1.getSupplierCode());
                    apiEntity.setQuery03(busiTaskIm1.getSupplierName());
                    apiEntity.setQuery04(busiTaskIm1.getMaterialCode());
                    apiEntity.setQuery05(busiTaskIm1.getMaterialName());
                    apiEntity.setQuery06(busiTaskIm1.getSourceStorage());
                    apiEntity.setQuery07(String.valueOf(busiTaskIm1.getTaskNum()));
                    apiEntity.setQuery08(busiTaskIm1.getTaskUnit());
                    apiEntity.setQuery10(busiTaskIm1.getImBatchNo());
                    apiEntity.setQuery30("确认");
                    apiEntity.setListType(TASK_TYPE_XIAJIA);
                    apiEntity.setQuery11(busiTaskIm1.getStackNo());
                    Result<?> xiajiaResult = ilwWmsPdaService.updaeTaskType01(apiEntity);
                    log.info("移库下架响应：" + JSON.toJSONString(xiajiaResult));
                    if (xiajiaResult.getCode() == 200) {
                        LambdaQueryWrapper<BusiTaskIm> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                        lambdaQueryWrapper.eq(BusiTaskIm::getTaskNo, busiTaskIm1.getTaskNo());
                        lambdaQueryWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
                        lambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
                        List<BusiTaskIm> busiImListb = busiTaskImService.list(lambdaQueryWrapper);
                        log.info("根据托盘码查询出发料完成后的ID任务查询结果 ：" + JSON.toJSONString(busiImListb));
                        if (CollectionUtil.isNotEmpty(busiImListb)) {
                            for (int i = 0; i < busiImListb.size(); i++) {
                                BusiTaskIm taskIm = busiImListb.get(i);
                                LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkId, taskIm.getId());
                                busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
                                busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
                                List<BusiTaskIm> taskImList = busiTaskImService.list(busiTaskImLambdaQueryWrapper);
                                log.info("根据发料任务的关联ID查询出集配任务查询结果 ：" + JSON.toJSONString(busiImListb));
                                if (CollectionUtils.isNotEmpty(taskImList)) {
                                    for (BusiTaskIm im : taskImList) {
                                        Result<?> jipeiResult = lwApiGetControler.getlist(TASK_TYPE_JIPEI, im.getStackNo(), "", null, null, null, null, null, null, null, 1, 9999, null);
                                        log.info("集配任务-扫箱码PDA查询 - jipei:" + JSON.toJSONString(jipeiResult));
                                        Integer jipeiResultCode = jipeiResult.getCode();
                                        if (jipeiResultCode == 200) {
                                            Object result1 = jipeiResult.getResult();
                                            JSONObject parseObject1 = JSONObject.parseObject(JSON.toJSONString(result1));
                                            JSONArray jsonArray1 = (JSONArray) parseObject1.get("records");
                                            log.info("集配任务-扫箱码查询 - jipei - 结果:" + JSON.toJSONString(jsonArray1));
                                            if (CollectionUtils.isNotEmpty(jsonArray1)) {
                                                for (int j = 0; j < jsonArray1.size(); j++) {
                                                    Object o1 = jsonArray1.get(j);
                                                    JSONObject jsonObject1 = JSONObject.parseObject(JSON.toJSONString(o1));
                                                    ApiEntity apiEntity1 = jsonObject1.toJavaObject(ApiEntity.class);

                                                    ApiEntity api = new ApiEntity();
                                                    api.setQuery01(TASK_TY_1);
                                                    api.setQuery02(apiEntity1.getQuery01());
                                                    api.setQuery03(apiEntity1.getQuery01());
                                                    api.setQuery04(apiEntity1.getQuery06());
                                                    api.setListType(TASK_TYPE_JIPEI);
//                                                    api.setQuery27(busiTaskIm.getStackNo());
                                                    api.setQuery27(apiEntity1.getQuery07());
                                                    api.setQuery30("确认");
                                                    log.info("集配确认 - 参数：" + JSON.toJSONString(api));
                                                    // -》 确认
                                                    Result<?> postdataJiPeiResult = ilwWmsPdaService.updaeTaskType01(api);
                                                    log.info("集配 - jipei - 确认集配 - 响应结果:" + JSON.toJSONString(postdataJiPeiResult));
                                                    Integer code3 = postdataJiPeiResult.getCode();
                                                    String message3 = postdataJiPeiResult.getMessage();
                                                    if (code3 != 200) {
                                                        log.info(busiTaskIm1.getStackNo() + "：确认移库操作失败");
                                                        map.put("msg", message3);
                                                        map.put("code", code3.toString());
                                                        return map;
                                                    } else {

                                                    }

                                                }
                                            } else {
                                                log.info(busiTaskIm1.getStackNo() + "：移库转换records失败");
                                                map.put("code", "500");
                                                map.put("msg", busiTaskIm1.getStackNo() + "：移库转换records失败");
                                                return map;
                                            }
                                        } else {
                                            log.info(busiTaskIm1.getStackNo() + "：PDA移库查询失败");
                                            map.put("code", "500");
                                            map.put("msg", busiTaskIm1.getStackNo() + "：PDA移库查询失败");
                                            return map;
                                        }
                                    }
                                } else {
                                    log.info(busiTaskIm1.getStackNo() + "：根据发料任务的关联ID查询出集配任务异常，未查到数据");
                                    map.put("code", "500");
                                    map.put("msg", busiTaskIm1.getStackNo() + "：根据发料任务的关联ID查询出集配任务异常，未查到数据");
                                    return map;
                                }
                            }
                        } else {
                            map.put("code", "500");
                            map.put("msg", busiTaskIm1.getStackNo() + "：该箱码暂无集配任务");
                            return map;
                        }
                    } else {
                        map.put("code", "500");
                        map.put("msg", busiTaskIm1.getStackNo() + "：该箱码下架失败");
                        return map;
                    }
                }
            } else {
                map.put("code", "500");
                map.put("msg", busiTaskIm.getStackNo() + "：该箱码暂无下架任务");
                return map;
            }
        } else if ("SPYK".equals(type)) {
            BusiOm busiOm = (BusiOm) ent;
            long start = System.currentTimeMillis();
            log.info("SPYK开始==》" + start);
            if (CollectionUtil.isNotEmpty(entInfo)) {
                List<BusiOmInfo> busiOmInfoList = entInfo.stream().filter(BusiOmInfo.class::isInstance).map(BusiOmInfo.class::cast).collect(Collectors.toList());
                System.out.println("主表" + JSON.toJSONString(busiOm));
                System.out.println("从表" + JSON.toJSONString(busiOmInfoList));

                BusiOmPage busiOmPage = new BusiOmPage();
                BeanUtil.copyProperties(busiOm, busiOmPage);

                busiOmPage.setEndTime(new Date());
                busiOmPage.setPlanTime(new Date());
                busiOmPage.setIsGenerate("0");
                List<BusiStock> listtemp = new ArrayList<>();

                Boolean bolPriority = false;

                if ("YK".equals(busiOm.getOmType())) {
                    //立库库内移
                    if (StringUtils.isNotEmpty(busiOm.getRemark()) && busiOm.getRemark().equals(TASK_BIN_HH)) {

                    } else {
                        if (busiOm.getAttr1().equals(TASK_BIN_H)) {
                            busiOmPage.setOmType("DBCKYK");
                            busiOmPage.setOutmType("小品规移库");
                            for (int i = 0; i < busiOmInfoList.size(); i++) {
                                BusiOmInfo busiOmInfo = busiOmInfoList.get(i);
                                BaseGoods one = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, busiOmInfo.getMaterialCode()).one();
                                busiOmInfo.setImGoodsType("K");
                                busiOmInfo.setIsGenerate("0");
                                busiOmInfo.setMaterialName(one.getMaterialName());
                                busiOmInfo.setSupplierCode("O00000000001487");
                                busiOmInfo.setSupplierName("重庆市烟草专卖局(公司)");
                                if (busiOmInfo.getPlanNum().intValue() <= 0) {
                                    log.info(busiOmInfo.getMaterialCode() + "：小品规申请移库计划数量不能为空");
                                    map.put("code", "500");
                                    map.put("msg", busiOmInfo.getMaterialCode() + "：小品规申请移库计划数量不能为空");
                                    return map;
                                }
                                //查询当前物料实时库存
                                listtemp = busiStockService.getMergeStock1(busiOm.getWarehouseCode(), busiOmInfo.getMaterialCode(), null, "K", "500", null, "O00000000001487", null);
                                BigDecimal bigDecimal = listtemp.stream().map(BusiStock::getStockNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                                List<String> list1 = listtemp.stream().map(BusiStock::getStackNo).collect(Collectors.toList());
                                if (list1.size() > 0) {
                                    String stackNo = String.join(",", list1);
                                    log.info("合并箱码：" + JSON.toJSONString(stackNo));
                                    //合托 从小品规移到立库合成一个箱码
                                    BigDecimal reduce = listtemp.stream().map(BusiStock::getStockNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                                    ApiEntity apiEntity = new ApiEntity();
                                    apiEntity.setListType("chaibao");
                                    apiEntity.setQuery01("拆包");
                                    //扫描数量
                                    apiEntity.setQuery02(String.valueOf(list1.size()));
                                    //库存数量
                                    apiEntity.setQuery03(String.valueOf(reduce));
                                    //合并数量
                                    apiEntity.setQuery04(String.valueOf(reduce));
                                    //库位编码
                                    apiEntity.setQuery05(listtemp.get(0).getStorageCode());
                                    apiEntity.setQuery06("");
                                    //箱码
                                    apiEntity.setQuery27(stackNo);
                                    String uniqueNo = WmsStockUtil.getUniqueNo(listtemp.get(0));
                                    //库存唯一标识
                                    apiEntity.setQuery28(uniqueNo);
                                    apiEntity.setQuery30("确认");
                                    Result<?> updaeTaskType01 = ilwWmsPdaService.updaeTaskType01(apiEntity);
                                    log.info("小品规和包结果：" + JSON.toJSONString(updaeTaskType01));
                                    Integer code = updaeTaskType01.getCode();
                                    if (code != 200) {
                                        log.info(busiOmInfo.getMaterialCode() + "：立库申请移库，小品规和包失败");
                                        map.put("code", "500");
                                        map.put("msg", busiOmInfo.getMaterialCode() + "：立库申请移库，小品规和包失败");
                                        return map;
                                    }
                                }
                                //有库存直接移库
                                if (bigDecimal.intValue() >= busiOmInfo.getPlanNum().intValue()) {
//                              busiOmInfo.setPlanNum(new BigDecimal(1));
                                    busiOmInfo.setAttr3("0");
                                    busiOmPage.setContAct("PH0");
                                } else {
                                    //移库库存不足不生成任务
                                    log.info(busiOmInfo.getMaterialCode() + "：小品规申请移库，库存不足");
                                    map.put("code", "500");
                                    map.put("msg", busiOmInfo.getMaterialCode() + "：小品规申请移库，库存不足");
                                    return map;
                                }
                            }
                        } else {
                            busiOmPage.setOmType("DBCK2B");
                            for (int i = 0; i < busiOmInfoList.size(); i++) {
                                BusiOmInfo busiOmInfo = busiOmInfoList.get(i);
                                BaseGoods one = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, busiOmInfo.getMaterialCode()).one();
                                busiOmInfo.setImGoodsType("K");
                                busiOmInfo.setIsGenerate("0");
                                busiOmInfo.setMaterialName(one.getMaterialName());
                                busiOmInfo.setSupplierCode("O00000000001487");
                                busiOmInfo.setSupplierName("重庆市烟草专卖局(公司)");
                                //查询当前物料实时库存
                                listtemp = busiStockService.getMergeStock1(busiOm.getWarehouseCode(), busiOmInfo.getMaterialCode(), null, "K", "300", null, "O00000000001487", null);
                                //有库存直接移库
                                if (CollectionUtil.isNotEmpty(listtemp)) {
                                    busiOmInfo.setPlanNum(new BigDecimal(1));
                                    busiOmInfo.setAttr3("0");
                                    busiOmPage.setContAct("PH0");
                                } else {
                                    //移库库存不足不生成任务
                                    log.info(busiOmInfo.getMaterialCode() + "：立库申请移库，库存不足");
                                    map.put("code", "500");
                                    map.put("msg", busiOmInfo.getMaterialCode() + "：立库申请移库，库存不足");
                                    return map;
                                }
                            }
                        }
                    }
                }
                busiOmPage.setBusiOmInfoList(busiOmInfoList);
                log.info("结果" + JSON.toJSONString(busiOmPage));
                try {
                    Result<?> add = busiOmController.add(busiOmPage);
                    Integer code = add.getCode();
                    map.put("code", code.toString());
                    map.put("msg", add.getMessage());
                    if (code.toString().equals("200")) {
                        //判断生成调拨单库存足够的
                        List<BusiOmInfo> infoList1 = busiOmPage.getBusiOmInfoList().stream().filter(item -> item.getAttr3().equals("0")).collect(Collectors.toList());
                        if (CollectionUtil.isNotEmpty(infoList1)) {
                            boolean b = wmsGenerateTaskUtil.generateFaliaobyOm(busiOmPage.getOmNo());
                            log.info("生成移库任务，响应：" + b);
                            if (b) {
                                log.info(busiOmPage.getOmNo() + "：生成成功");
                                //下架
                                LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, busiOmPage.getOmNo());
                                taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
                                taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
                                taskImLambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode, busiOmPage.getBusiOmInfoList().get(0).getMaterialCode());
                                List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
                                log.info(busiOmPage.getOmNo() + ":申请SPYK查询发料任务结果：" + JSON.toJSONString(busiImList));
                                if (CollectionUtil.isNotEmpty(busiImList)) {
                                    //出深位二的深位一是否有货，有货则生成移库任务，立库库内移
                                    for (BusiTaskIm taskIm : busiImList) {
                                        if (StringUtils.isNotEmpty(taskIm.getSourceStorage()) && StringUtils.isNotEmpty(taskIm.getSourceType())
                                                && taskIm.getSourceStorage().endsWith(TASK_TY_2) && taskIm.getSourceType().equals(TASK_300)) {
                                            String storageCode = taskIm.getSourceStorage();
                                            storageCode = storageCode.substring(0, storageCode.length() - 1) + "1";
                                            if (StringUtils.isEmpty(storageCode)){
                                                continue;
                                            }
                                            LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
                                            qwStock.eq(BusiStockWv::getStorageCode, storageCode);
                                            qwStock.eq(BusiStockWv::getStorageType, STOCK_STATUS_LP);
                                            qwStock.gt(BusiStockWv::getStockNum, 0);
                                            List<BusiStockWv> liststock = stockWvService.list(qwStock);
                                            if (CollectionUtils.isNotEmpty(liststock)){
                                                log.info("出深位二的深位一是否有货，有货则生成移库任务，立库库内移：{}",storageCode);
                                                BusiStockWv stockWv = liststock.get(0);
                                                List<BusiOmInfo> busiOmInfoList1 = new ArrayList<>();
                                                BusiOmPage busiOmPage1 = new BusiOmPage();
                                                busiOmPage1.setOmType(TASK_OM_DBCK2B);
                                                busiOmPage1.setOutmType("立库库内移库");
                                                busiOmPage1.setPriority("999");
                                                busiOmPage1.setWarehouseCode(TASK_warehouse_code);
                                                busiOmPage1.setAttr1(TASK_BIN_HH);
                                                busiOmPage1.setOutmType(TASK_BIN_HH);
                                                //巷道
                                                busiOmPage1.setAttr5(TASK_TY_2);
                                                BusiOmInfo info = new BusiOmInfo();
                                                info.setIsGenerate(TASK_TY_0);
                                                info.setSupplierCode(stockWv.getSupplierCode());
                                                info.setSupplierName(stockWv.getSupplierName());
                                                info.setPlanNum(stockWv.getStockNum());
                                                info.setMaterialCode(stockWv.getMaterialCode());
                                                info.setMaterialName(stockWv.getMaterialName());
                                                info.setImGoodsType(stockWv.getUseType());
                                                //发料储位
                                                busiOmPage1.setAttr3(storageCode);
                                                busiOmInfoList1.add(info);
                                                busiOmPage1.setBusiOmInfoList(busiOmInfoList1);
                                                Result<?> addYiKuTask = busiOmController.add(busiOmPage1);
                                                if (addYiKuTask.getCode().equals(CommonConstant.SC_OK_200)) {
                                                    boolean bYiKuTask = wmsGenerateTaskUtil.generateFaliaobyOm(busiOmPage1.getOmNo());
                                                    log.info(storageCode + "：生成移库任务，响应：" + bYiKuTask);
                                                }
                                            }
                                        }
                                    }
                                    long end = System.currentTimeMillis();
                                    log.info("SPYK结束==》" + end);
                                    log.info("SPYK结束耗时==》" + (start - end));
                                    JSONArray jsonArray2 = JSONArray.parseArray(JSON.toJSONString(busiImList));
                                    map.put("code", "200");
                                    map.put("msg", "操作成功");
                                    map.put("data", jsonArray2.toString());
                                    return map;
                                } else {
                                    log.info(busiOmPage.getOmNo() + "：未找到到发料任务或设备异常");
                                    map.put("code", "500");
                                    map.put("msg", busiOmPage.getOmNo() + "：未找到到发料任务或设备异常");
                                    return map;
                                }
                            } else {
                                log.info("生成移库任务：" + busiOmPage.getOmNo() + "：生成失败");
                                map.put("code", "500");
                                map.put("msg", "生成移库任务：" + busiOmPage.getOmNo() + "：生成失败");
                                return map;
                            }
                        } else {
                            map.put("code", "500");
                            map.put("msg", busiOmPage.getOmNo() + "：生成失败,库存不够！");
                            return map;
                        }
                    } else {
                        log.info("单据添加失败");
                        map.put("code", "500");
                        map.put("msg", "单据添加失败");
                        return map;
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        } else if ("PDFK".equals(type)) { //盘点集配反馈
            BusiTaskIm busiTaskIm = (BusiTaskIm) ent;
            try {
                LambdaUpdateWrapper<BusiTaskIm> busiTaskImLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskNo, busiTaskIm.getStackNo());
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
//                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskStatus, TASK_IM_ZXZ);
                busiTaskImLambdaUpdateWrapper.set(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                busiTaskImService.update(busiTaskImLambdaUpdateWrapper);
            } catch (Exception e) {
                e.printStackTrace();
            }

            LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskNo, busiTaskIm.getStackNo());
            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
            taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
            taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTarStorage);
            List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
            log.info("盘点集配任务查询结果 JIPEI ：" + JSON.toJSONString(busiImList));
            if (CollectionUtil.isNotEmpty(busiImList)) {
                for (BusiTaskIm busiTaskIm1 : busiImList) {
                    //执行下架
                    ApiEntity apiEntity = new ApiEntity();
                    apiEntity.setQuery01("1");
                    //归位储位
                    apiEntity.setQuery02(busiTaskIm1.getTarStorage());
                    apiEntity.setQuery03(busiTaskIm1.getTarStorage());
                    //归位数量
//                    apiEntity.setQuery04(String.valueOf(busiTaskIm.getTaskNum()));
                    apiEntity.setQuery04(String.valueOf(busiTaskIm1.getTaskNum()));
                    //托盘码
                    apiEntity.setQuery27(busiTaskIm1.getStackNo());
                    apiEntity.setListType(TASK_TYPE_JIPEI);
                    apiEntity.setQuery30("确认");
                    Result<?> result = ilwWmsPdaService.updaeTaskType01(apiEntity);
                    log.info(busiTaskIm.getStackNo() + ":该任务号归位执行结果 JIPEI 确认 ：" + JSON.toJSONString(result));
                    if (result.getCode() != 200) {
                        map.put("code", "500");
                        map.put("msg", busiTaskIm.getStackNo() + "：该任务号归位确认异常：" + JSON.toJSONString(result));
                        return map;
                    }
                }
            } else {
                map.put("code", "500");
                map.put("msg", busiTaskIm.getStackNo() + "：该任务号暂无归位任务");
                return map;
            }
        } else {
            map.put("code", "500");
            map.put("msg", type + "：未知的任务类型！");
            return map;
        }
        return map;
    }

    /**
     * 根据箱码上架
     *
     * @param stackNo
     * @return
     */
    public Result<?> shangjiaResult(String stackNo) {
        Result<?> shangjiaResult = lwApiGetControler.getlist(TASK_TYPE_SHANGJIA, stackNo, "", null, null, null, null, null, null, null, 1, 9999, null);
        log.info("上架查询 - shangjia:" + JSON.toJSONString(shangjiaResult));
        Integer code = shangjiaResult.getCode();
        if (code == 200) {
            Object result = shangjiaResult.getResult();
            JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
            JSONArray jsonArray = (JSONArray) parseObject.get("records");
            List<ApiEntity> apiEntity2 = jsonArray.toJavaList(ApiEntity.class);
            log.info("上架查询 - shangjia - 结果:" + JSON.toJSONString(jsonArray));
            if (CollectionUtils.isNotEmpty(apiEntity2)) {
                for (int j = 0; j < apiEntity2.size(); j++) {
                    ApiEntity apiEntity = apiEntity2.get(j);
                    com.base.modules.lwwms.pdaapi.entity.ApiEntity apiEntity1 = new com.base.modules.lwwms.pdaapi.entity.ApiEntity();
                    apiEntity1.setListType(TASK_TYPE_SHANGJIA);
                    apiEntity1.setQuery30("确认");
                    apiEntity1.setQuery01(apiEntity.getQuery06());
                    apiEntity1.setQuery02(apiEntity.getQuery01());
                    apiEntity1.setQuery03(apiEntity.getQuery01());
                    apiEntity1.setQuery04(apiEntity.getQuery06());
                    apiEntity1.setQuery27(apiEntity.getQuery07());
                    log.info("上架 - shangjia - 确认上架 参数:" + JSON.toJSONString(apiEntity1));

                    //上架 -》 确认
                    Result<?> postdataShangJiaResult = null;
                    try {
                        postdataShangJiaResult = ilwWmsPdaService.updaeTaskType01(apiEntity1);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    log.info("上架 - shangjia - 确认上架 - 响应结果:" + JSON.toJSONString(postdataShangJiaResult));
                    Integer code3 = postdataShangJiaResult.getCode();
                    String message3 = postdataShangJiaResult.getMessage();
                    if (code3 != 200) {
                        return Result.error(message3);
                    }
                }
            } else {
                return Result.error(stackNo + ":该箱码转换records失败");
            }
            return Result.OK();
        } else {
            return Result.error("该箱码任务不存在");
        }
    }

    /**
     * 根据单号自动到货审核
     *
     * @param no 单号
     * @return
     */
    public Result<?> actNuRuResult(String no) {
        //到货审核-查询
        Result<?> actNaruResult = lwApiGetControler.getlist("actNaru", no, "", null, null, null, null, null, null, null, 1, 9999, null);
        log.info("到货审核 - actNaru:" + JSON.toJSONString(actNaruResult));
        Integer code = actNaruResult.getCode();
        String message = actNaruResult.getMessage();
        if (code == 200) {
            Object result = actNaruResult.getResult();
            JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
            JSONArray jsonArray = (JSONArray) parseObject.get("records");
            log.info("到货审核 - actNaru - 结果:" + JSON.toJSONString(jsonArray));
            if (CollectionUtil.isNotEmpty(jsonArray)) {
                JSONArray jsonObject2 = JSONArray.parseArray(JSON.toJSONString(jsonArray));
                List<ApiEntity> apiEntity2 = jsonObject2.toJavaList(ApiEntity.class);
                System.out.println(JSON.toJSONString(apiEntity2));
                if (CollectionUtil.isNotEmpty(apiEntity2)) {
                    for (int i = 0; i < apiEntity2.size(); i++) {
                        ApiEntity api = apiEntity2.get(i);
                        api.setListType("actNaru");
                        api.setQuery30("确认到货");
                        log.info("到货审核请求参数-api：" + JSON.toJSONString(api));
                        try {
                            //到货审核-确认
                            Result<?> postdataNaRuResult = ilwWmsPdaService.updaeTaskType01(api);
                            log.info("到货审核确认响应结果-postdataNaRuResult：" + JSON.toJSONString(postdataNaRuResult));
                            Integer postdataNaRuCode = postdataNaRuResult.getCode();
                            String postdataNaRuMessage = postdataNaRuResult.getMessage();
                            if (postdataNaRuCode == 200) {
                                return Result.OK();
                            } else {
                                return Result.error(no + ":" + postdataNaRuMessage);
                            }
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                } else {
                    return Result.error(no + ":该单号到货审核转换records失败");
                }
            } else {
                return Result.error(no + "到货审核暂无数据");
            }
            return Result.OK();
        } else {
            return Result.error(no + "到货审核异常");
        }
    }

    /**
     * 根据单号自动收货
     *
     * @param no 单号
     * @return
     */
    public Result<?> nuRuResult(String no) {
        //收货-查询
        Result<?> actNaruResult = lwApiGetControler.getlist(TASK_TYPE_NARU, no, "", null, null, null, null, null, null, null, 1, 9999, null);
        log.info("收货 - naru:" + JSON.toJSONString(actNaruResult));
        Integer code = actNaruResult.getCode();
        String message = actNaruResult.getMessage();
        if (code == 200) {
            Object result = actNaruResult.getResult();
            JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
            JSONArray jsonArray = (JSONArray) parseObject.get("records");
            log.info("收货 - naru - 结果:" + JSON.toJSONString(jsonArray));
            if (CollectionUtil.isNotEmpty(jsonArray)) {
                JSONArray jsonObject2 = JSONArray.parseArray(JSON.toJSONString(jsonArray));
                List<ApiEntity> apiEntity2 = jsonObject2.toJavaList(ApiEntity.class);
                System.out.println(JSON.toJSONString(apiEntity2));
                if (CollectionUtils.isNotEmpty(apiEntity2)) {
                    for (int i = 0; i < apiEntity2.size(); i++) {
                        ApiEntity apiEntity = apiEntity2.get(i);
                        apiEntity.setListType(TASK_TYPE_NARU);
                        apiEntity.setQuery30("确认");
                        log.info("收货确认参数：" + JSON.toJSONString(apiEntity));
                        Result<?> postdataNaRuResult = null;
                        try {
                            postdataNaRuResult = ilwWmsPdaService.updaeTaskType01(apiEntity);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                        log.info("收货 - naru - 确认收货 - 响应结果:" + JSON.toJSONString(postdataNaRuResult));
                        Integer naRuCode = postdataNaRuResult.getCode();
                        String naRuMessage = postdataNaRuResult.getMessage();
                        if (naRuCode != 200) {
                            return Result.error(apiEntity.getQuery01() + ":" + apiEntity.getQuery04() + "：收货异常。" + naRuMessage);
                        }
                    }
                } else {
                    return Result.error(no + ":该单号收货转换records失败");
                }
            } else {
                return Result.error(no + "：收货暂无数据");
            }
            return Result.OK();
        } else {
            return Result.error(no + "：收货异常");
        }
    }

    /**
     * 根据单号生成发料任务
     *
     * @param no 单号
     * @return
     * @throws Exception
     */
    public Result<?> faliaoResult(String no) throws Exception {
        ApiPostPage apiPostPage1 = new ApiPostPage();
        apiPostPage1.setSourceType("faliao");
        List<com.base.modules.wms.busi.pdaapi.entity.ApiEntity> list011 = new ArrayList<>();
        com.base.modules.wms.busi.pdaapi.entity.ApiEntity apiEntity1 = new com.base.modules.wms.busi.pdaapi.entity.ApiEntity();
        apiEntity1.setId(no);
        list011.add(apiEntity1);
        apiPostPage1.setList01(list011);
        log.info("生成发料任务 - faliao - 参数:" + JSON.toJSONString(apiPostPage1));

        Result<?> postdata1 = webApiPostControler.postdata(apiPostPage1, null);
        log.info("生成发料任务 结果 ： " + JSON.toJSONString(postdata1));
        return postdata1;
    }

    public Result<?> xiajia2(ApiEntity apiEntity) {
        Result<?> postdata = null;
        try {
            postdata = ilwWmsPdaService.updaeTaskType01(apiEntity);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return Result.OK(postdata);
    }


    public List<BusiImInfo> mergeSupplyPlans(List<BusiImInfo> planList) {
        Map<String, BusiImInfo> mergedMap = new HashMap<>();

        for (BusiImInfo supplyPlan : planList) {
            String key = supplyPlan.getMaterialCode();
            mergedMap.merge(key, supplyPlan, (existingPlan, newPlan) -> {
                existingPlan.setPlanNum(existingPlan.getPlanNum() != null ? existingPlan.getPlanNum() : new BigDecimal(0).add(newPlan.getPlanNum() != null ? newPlan.getPlanNum() : new BigDecimal(0)));
                existingPlan.setWsNum(existingPlan.getWsNum() != null ? existingPlan.getWsNum() : new BigDecimal(0).add(newPlan.getWsNum() != null ? newPlan.getWsNum() : new BigDecimal(0)));
                existingPlan.setYsNum(existingPlan.getYsNum() != null ? existingPlan.getYsNum() : new BigDecimal(0).add(newPlan.getYsNum() != null ? newPlan.getYsNum() : new BigDecimal(0)));
                return existingPlan;
            });
        }
        return new ArrayList<>(mergedMap.values());
    }


    /**
     * 根据字段类型更改值为对应的数据类型
     *
     * @param value     值
     * @param fieldType 实体字段类型
     * @return
     */
    private static Object convertValue(String value, Class<?> fieldType) throws ParseException {
        if (fieldType == String.class) {
            return value;
        } else if (fieldType == Integer.class || fieldType == int.class) {
            return Integer.parseInt(value);
        } else if (fieldType == Boolean.class || fieldType == boolean.class) {
            return Boolean.parseBoolean(value);
        } else if (fieldType == Long.class || fieldType == long.class) {
            return Long.parseLong(value);
        } else if (fieldType == Double.class || fieldType == double.class) {
            return Double.parseDouble(value);
        } else if (fieldType == Float.class || fieldType == float.class) {
            return Float.parseFloat(value);
        } else if (fieldType == Short.class || fieldType == short.class) {
            return Short.parseShort(value);
        } else if (fieldType == Byte.class || fieldType == byte.class) {
            return Byte.parseByte(value);
        } else if (fieldType == Character.class || fieldType == char.class) {
            if (value.length() != 1) {
                throw new IllegalArgumentException("Invalid character value: " + value);
            }
            return value.charAt(0);
        } else if (fieldType == BigDecimal.class) {
            return new BigDecimal(value);
        } else if (fieldType == BigInteger.class) {
            return new BigInteger(value);
        } else if (fieldType == Date.class) {
            // 具体的日期转换逻辑需要根据实际情况处理
            // 例如使用SimpleDateFormat进行格式化
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            try {
                return dateFormat.parse(value);
            } catch (ParseException e) {
//                throw new RuntimeException("Invalid date value: " + value);
                // 将整数转换为字符串
                String dateString = String.valueOf(value);

                // 使用DateTimeFormatter定义日期格式
                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
                DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                // 解析字符串为LocalDate对象
                LocalDate date = LocalDate.parse(dateString, inputFormatter);

                // 格式化LocalDate对象为指定格式的字符串
                String formattedDate = date.format(outputFormatter);

                System.out.println(formattedDate);  // 输出：2023-10-25
                return dateFormat.parse(formattedDate);
            }
        } else {
            throw new RuntimeException("Unsupported field type: " + fieldType.getName());
        }
    }
}
