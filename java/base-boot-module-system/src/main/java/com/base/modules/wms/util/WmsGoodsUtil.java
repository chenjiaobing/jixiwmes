package com.base.modules.wms.util;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.CommonUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.entity.Equipment;
import com.base.modules.Hl.entity.VHlBinGoodsStock;
import com.base.modules.Hl.service.EquipmentService;
import com.base.modules.Hl.service.IHlBinGoodsStockService;
import com.base.modules.Hl.service.impl.EquipmentServiceImpl;
import com.base.modules.quartz.entity.QuartzJob;
import com.base.modules.quartz.service.IQuartzJobService;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.mapper.BaseBinMapper;
import com.base.modules.wms.base.mapper.BaseGoodsTransportStorMapper;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.controller.BusiStockController;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiStockMapper;
import com.base.modules.wms.busi.service.IBusiResourseUseService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.service.impl.BusiTaskImServiceImpl;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.entity.ConfStrategyGrOrderBy;
import com.base.modules.wms.config.service.IConfStrategyGrOrderByService;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstantHL.*;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component

public class WmsGoodsUtil {
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    @Autowired
    private IBusiResourseUseService resourseUseServicese;
    @Autowired
    private BusiStockMapper stockMapper;
    @Autowired
    private BaseBinMapper binMapper;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBaseSupBinItemService supBinItemService;
    @Autowired
    private IBaseSupplyService supplyService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBaseGoodsService baseGoodsService;
    @Autowired
    private IBaseGoodsSupplyService baseGoodsSupplyService;
    @Autowired
    private IBaseSupplyService baseSupplyService;
    @Autowired
    private IBaseGoodsTransportStorService baseGoodsTransportStorService;
    @Autowired
    private IBaseBomService bomService;
    @Autowired
    private IBaseBomChildrenService bomChildrenService;
    @Autowired
    private BaseGoodsTransportStorMapper baseGoodsTransportStorMapper;
    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private ISysDictItemService sysDictItemService;

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBaseSupBinItemService baseSupBinItemService;


    @Autowired
    private IBusiStockWvService stockWvService;


    @Autowired
    private IQuartzJobService quartzJobService;

    @Autowired
    private IHlBinGoodsStockService binGoodsStockService;

    @Autowired
    private IBusiTaskImService busiTaskImService;


    public static String getGoodsScanBatchNo(BusiScanGoods busiScanGoodsVo) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.isNotBlank(busiScanGoodsVo.getWarehouseCode())) {
            sb.append(busiScanGoodsVo.getWarehouseCode());
        }
        if (StringUtils.isNotBlank(busiScanGoodsVo.getLinkNo())) {
            sb.append(busiScanGoodsVo.getLinkNo());
        }
        if (StringUtils.isNotBlank(busiScanGoodsVo.getLineLinkItemNo())) {
            sb.append(busiScanGoodsVo.getLineLinkItemNo());
        }
        if (StringUtils.isNotBlank(busiScanGoodsVo.getProduceBatchNo())) {
            sb.append(busiScanGoodsVo.getProduceBatchNo());
        }
        if (StringUtils.isNotBlank(busiScanGoodsVo.getStackNo())) {
            sb.append(busiScanGoodsVo.getStackNo());
        }
        if (StringUtils.isNotBlank(busiScanGoodsVo.getMaterialCode())) {
            sb.append(busiScanGoodsVo.getMaterialCode());
        }
        if (StringUtils.isNotBlank(busiScanGoodsVo.getSupplierCode())) {
            sb.append(busiScanGoodsVo.getSupplierCode());
        }
        return sb.toString();
    }

    /**
     * 获取运输储位
     *
     * @param warehouseCode
     * @param materialCode
     * @param supplierCode
     * @param storageType
     * @return
     */
    public BaseGoodsTransportStor getGoodsTrans(String warehouseCode, String materialCode, String supplierCode, String storageType) {
        LambdaQueryWrapper<BaseGoodsTransportStor> qwTra = new LambdaQueryWrapper<>();
        if (StringUtil.isNotEmpty(warehouseCode)) {
            qwTra.eq(BaseGoodsTransportStor::getWarehouseCode, warehouseCode);
        }
        if (StringUtil.isNotEmpty(materialCode)) {
            qwTra.eq(BaseGoodsTransportStor::getMaterialCode, materialCode);
        }
        if (StringUtil.isNotEmpty(supplierCode)) {
            qwTra.eq(BaseGoodsTransportStor::getSupplyNo, supplierCode);
        }
        if (StringUtil.isNotEmpty(storageType)) {
            qwTra.eq(BaseGoodsTransportStor::getStorTypeNo, storageType);
        }
        BaseGoodsTransportStor transportStor = baseGoodsTransportStorService.getOne(qwTra, false);
        if (transportStor == null) {
            transportStor = generateTransportStor(warehouseCode, storageType, supplierCode, materialCode);
        }
        return transportStor;

    }

    private BaseGoodsTransportStor generateTransportStor(String warehouseCode, String storageType, String supplierCode, String materialCode) {
        BaseGoods goods = baseGoodsService.getByGoodsNo(materialCode);
        BaseGoodsTransportStor transportStor = new BaseGoodsTransportStor();
        if (goods != null) {
            transportStor.setMaterialName(goods.getMaterialName());
        }
        transportStor.setMaterialCode(materialCode);

        ConfStorType sourceConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType(TABLE_NAME_CONF_STORE_TYPE, warehouseCode, storageType, null, null, null, null, null, null, null, null);
        if (sourceConfStockTye != null) {
            transportStor.setStorTypeName(sourceConfStockTye.getStorTypeName());
        }
        transportStor.setStorTypeNo(storageType);
        transportStor.setTransportNum1("1");
        transportStor.setTransportUnit1(CommonConstant.DEFAULT_GOODS_UNIT);
        transportStor.setTransportName1(CommonConstant.BUSI_COMT_TYPE_CODE);

        BaseSupply supply = baseSupplyService.getBySuplyCode(supplierCode);
        String zjcNo = "";
        if (supply != null) {
            transportStor.setSupplierName(supply.getSupplyZhName());
            zjcNo = supply.getZjcNo();
        }

        List<BaseSupBinItem> supBinItems = new ArrayList<>();

        if (CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER) ||
                CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
        ) {
            supBinItems = baseSupBinItemService.selectBinBySuplyCode(warehouseCode, supplierCode, storageType);
        } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
            supBinItems = baseSupBinItemService.selectBinBySuplyCode2(warehouseCode, supplierCode, storageType);
        }

        //List<BaseSupBinItem> supBinItems = baseSupBinItemService.selectBinBySuplyCode(warehouseCode,supplierCode,storageType);
        if (CollectionUtils.isEmpty(supBinItems)) {
            if (CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER) ||
                    CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
            ) {
                supBinItems = baseSupBinItemService.selectBinBySuplyCode(warehouseCode, zjcNo, storageType);
            } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
                supBinItems = baseSupBinItemService.selectBinBySuplyCode2(warehouseCode, zjcNo, storageType);
            }
            //supBinItems = baseSupBinItemService.selectBinBySuplyCode(warehouseCode,zjcNo,storageType);
        }
        if (!CollectionUtils.isEmpty(supBinItems)) {
            BaseSupBinItem binItem = supBinItems.get(0);
            transportStor.setFixedBin(binItem.getBinNo());
        } else {
            Page<BaseSupBinItem> page = new Page<>(1, 1);
            LambdaQueryWrapper<BaseSupBinItem> qwBin = new LambdaQueryWrapper<>();
            qwBin.eq(BaseSupBinItem::getSupplyNo, supplierCode);
            qwBin.eq(BaseSupBinItem::getStoreTypeNo, storageType);
            qwBin.eq(BaseSupBinItem::getWarehouseCode, warehouseCode);
            List<BaseSupBinItem> bins = baseSupBinItemService.page(page, qwBin).getRecords();
            if (!CollectionUtils.isEmpty(bins)) {
                BaseSupBinItem bin = bins.get(0);
                transportStor.setFixedBin(bin.getBinNo());
            }
        }

        transportStor.setMaxBin("0");
        transportStor.setMinBin("0");
        BaseGoodsSupply goodsSupply = baseGoodsSupplyService.getUniqueGoodsSupply(warehouseCode, supplierCode, materialCode);
        if (goodsSupply != null) {
            transportStor.setControlNum(goodsSupply.getEachDBoxNum());
            transportStor.setSupplyGoodsNo(goodsSupply.getSupplyGoodsNo());
            if (StringUtils.isNotBlank(goodsSupply.getEachDBoxNum())) {
                transportStor.setTransportNum1(goodsSupply.getEachDBoxNum());
            }else{
                transportStor.setTransportNum1("1");
            }
        }
        transportStor.setLongs(new BigDecimal("0"));
        transportStor.setWidths(new BigDecimal("0"));
        transportStor.setHeighs(new BigDecimal("0"));

        transportStor.setSupplyNo(supplierCode);
        transportStor.setMaxStackNum(0);
        transportStor.setIsConfirm("0");
        transportStor.setWarehouseCode(warehouseCode);

        baseGoodsTransportStorService.save(transportStor);
        return transportStor;
    }


    /**
     * 根据存储类型仓位查询
     *
     * @param warehouseCode
     * @param materialCode
     * @param supplierCode
     * @param storageType
     * @param storageCode
     * @return
     */
    public BaseGoodsTransportStor getGoodsTrans(String warehouseCode, String materialCode, String supplierCode, String storageType, String storageCode) {
        LambdaQueryWrapper<BaseGoodsTransportStor> qwTra = new LambdaQueryWrapper<>();
        if (StringUtil.isNotEmpty(warehouseCode)) {
            qwTra.eq(BaseGoodsTransportStor::getWarehouseCode, warehouseCode);
        }
        if (StringUtil.isNotEmpty(materialCode)) {
            qwTra.eq(BaseGoodsTransportStor::getMaterialCode, materialCode);
        }
        if (StringUtil.isNotEmpty(supplierCode)) {
            qwTra.eq(BaseGoodsTransportStor::getSupplyNo, supplierCode);
        }

        if (StringUtil.isNotEmpty(storageType)) {
            qwTra.eq(BaseGoodsTransportStor::getStorTypeNo, storageType);
        }
        if (StringUtil.isNotEmpty(storageCode)) {
            qwTra.like(BaseGoodsTransportStor::getFixedBin, storageCode);
        }
        return baseGoodsTransportStorService.getOne(qwTra, false);

    }

    /**
     * 获取最大运输储位
     *
     * @param warehouseCode
     * @param materialCode
     * @param supplierCode
     * @return
     */
    public BaseGoodsTransportStor getGoodsTransLast(String warehouseCode, String materialCode, String supplierCode) {

        LambdaQueryWrapper<BaseGoodsTransportStor> qwTra = new LambdaQueryWrapper<>();
        if (StringUtil.isNotEmpty(warehouseCode)) {
            qwTra.eq(BaseGoodsTransportStor::getWarehouseCode, warehouseCode);
        }
        if (StringUtil.isNotEmpty(materialCode)) {
            qwTra.eq(BaseGoodsTransportStor::getMaterialCode, materialCode);
        }
        if (StringUtil.isNotEmpty(supplierCode)) {
            qwTra.eq(BaseGoodsTransportStor::getSupplyNo, supplierCode);
        }

        qwTra.last("ORDER BY cast(stor_type_no as  DECIMAL (10, 0)) DESC");
        return baseGoodsTransportStorService.getOne(qwTra, false);

    }

    public BaseGoods getGoods(String materialCode) {
        // 查询当前物料最大存储类型的仓位上限
        LambdaQueryWrapper<BaseGoods> qwTra = new LambdaQueryWrapper<>();
        qwTra.eq(BaseGoods::getMaterialCode, materialCode);
        return baseGoodsService.getOne(qwTra, false);

    }

    public void execGetGoodsJob() {
        List<QuartzJob> byJobClassName = quartzJobService.findByJobClassName("com.base.modules.quartz.job.LwGoodsTaskJob");
        if (!CollectionUtils.isEmpty(byJobClassName)) {
            for (QuartzJob quartzJob : byJobClassName) {
                try {
                    quartzJobService.execute(quartzJob);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }


    public int getUnitScale(String unit) {
        // 查询当前物料最大存储类型的仓位上限
        int bigSclae = 3;
        try {
            if (StringUtil.isNotEmpty(unit)) {
                String scale = sysDictService.getTextByCode("busiunitscale", unit);
                if (StringUtil.isNotEmpty(scale)) {
                    bigSclae = Integer.parseInt(scale);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bigSclae;

    }

    public BaseGoodsSupply getGoodsSup(String warehouseCode, String materialCode, String supplierCode) {
        LambdaQueryWrapper<BaseGoodsSupply> qwTra = new LambdaQueryWrapper<>();
        if (StringUtil.isNotEmpty(materialCode)) {

            qwTra.eq(BaseGoodsSupply::getMaterialCode, materialCode);
        }
        if (StringUtil.isNotEmpty(warehouseCode)) {

            qwTra.eq(BaseGoodsSupply::getWarehouseCode, warehouseCode);
        }
        if (StringUtil.isNotEmpty(supplierCode)) {
            qwTra.eq(BaseGoodsSupply::getSupplyNo, supplierCode);
        }
        return baseGoodsSupplyService.getOne(qwTra, false);

    }

    public List<BaseGoodsTransportStor> getGoodsTrans(String storTypeNos) {
        String[] storTypeArray = storTypeNos.split(",");
        LambdaQueryWrapper<BaseGoodsTransportStor> qwTra = new LambdaQueryWrapper<>();
        qwTra.in(BaseGoodsTransportStor::getStorTypeNo, storTypeArray);
        qwTra.orderByAsc(BaseGoodsTransportStor::getStorTypeNo);
        return baseGoodsTransportStorService.list(qwTra);
    }


    public BaseBom getBOM(String mesNo, String materialCode) {
        LambdaQueryWrapper<BaseBom> qwBom = new LambdaQueryWrapper<>();
        if (StringUtil.isNotEmpty(mesNo)) {
            qwBom.eq(BaseBom::getAufnr, mesNo); // 订单组件生产订单号
        }
        if (StringUtil.isNotEmpty(materialCode)) {
            qwBom.eq(BaseBom::getMotherNo1, materialCode);
        }
        return bomService.getOne(qwBom, false);

    }

    public List<BaseBomChildren> getBOMChildren(String seq) {
        LambdaQueryWrapper<BaseBomChildren> qwBomChil = new LambdaQueryWrapper<>();
        qwBomChil.eq(BaseBomChildren::getSeq, seq);
        qwBomChil.and(q -> {
            q.eq(BaseBomChildren::getAttr1, "0").or().isNull(BaseBomChildren::getAttr1);
        });
        return bomChildrenService.list(qwBomChil);
    }


    public void allInstall(BaseGoods baseGoods, List<BaseGoodsSupply> baseGoodsSupplyList) {

        try {
            //查询数据字典物料运输存储类型
            List<SysDictItem> goodsTransportStor = this.chaxunsjzd("GoodsTransportStor");
            //查询数据字典存储默认耗材
            List<SysDictItem> cunchuDefaultAc = this.chaxunsjzd("cunchu_default_ac");
            //查询数据字典存储默认托盘
            List<SysDictItem> cunchuDefaultTp = this.chaxunsjzd("cunchu_default_tp");
            for (SysDictItem sysDictItem : goodsTransportStor) {
                //根据盛具类型查找存放区域
                LambdaQueryWrapper<BaseBin> qw = new LambdaQueryWrapper<>();
                qw.eq(BaseBin::getGoodsStorTypeNo, sysDictItem.getItemValue());
                qw.eq(BaseBin::getWarehouseCode, baseGoods.getWarehouseCode());
                List<BaseBin> list1 = baseBinService.list(qw);
                //itemText: "线边"
                //itemValue: "1000"
                if (list1 != null && list1.size() > 0) {
                    BaseGoodsTransportStor baseGoodsTransportStor = new BaseGoodsTransportStor();
                    //存储类型
                    baseGoodsTransportStor.setStorTypeNo(sysDictItem.getItemValue());
                    //存储类型名
                    baseGoodsTransportStor.setStorTypeName(sysDictItem.getItemText());
                    //换装snp  不能写死
                    baseGoodsTransportStor.setTransportNum1("1000");
                    //供应商    不能写死
                    baseGoodsTransportStor.setSupplyNo(baseGoodsSupplyList.get(0).getSupplyNo());
                    //测试供应商  不能写死
                    // TODO: 2022/10/16
                    baseGoodsTransportStor.setSupplierName(baseGoodsSupplyList.get(0).getSupplierName());
                    //供应商物料编码
                    baseGoodsTransportStor.setSupplyGoodsNo(baseGoods.getMaterialCode());
                    //单位
                    baseGoodsTransportStor.setTransportUnit1(baseGoods.getBasicUnit());
                    //存放区域
                    baseGoodsTransportStor.setFixedBin(list1.get(0).getBinNo());
                    //物料编码
                    baseGoodsTransportStor.setMaterialCode(baseGoods.getMaterialCode());
                    //物料名称
                    baseGoodsTransportStor.setMaterialName(baseGoods.getMaterialName());
                    //仓库编码
                    baseGoodsTransportStor.setWarehouseCode(baseGoods.getWarehouseCode());

                    SysDictItem sysDictItem1 = cunchuDefaultTp.get(0);
                    //盛具类型
                    baseGoodsTransportStor.setTransportName1(sysDictItem1.getItemValue());
                    //是否选择类型为耗材
                    if (StringUtils.isNotEmpty(baseGoods.getAttr1())) {
                        for (SysDictItem dictItem : cunchuDefaultAc) {
                            if (dictItem.getItemValue().equals(sysDictItem.getItemValue())) {
                                baseGoodsTransportStor.setTransportName1(baseGoods.getAttr1());
                            }
                        }

                    }
                    // TODO 外面加一个集合批量添加到集合里 批量新增
                    baseGoodsTransportStorMapper.insert(baseGoodsTransportStor);
                }
            }
        } catch (Exception e) {
            throw new JeecgBootException("T004(01):仓库未配置");
        }
    }

    public List<SysDictItem> chaxunsjzd(String zdcode) {
        List<SysDictItem> list = new ArrayList<>();
        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        query.eq(SysDict::getDictCode, zdcode);
        SysDict sysDict = sysDictService.getOne(query, false);
        if (sysDict != null) {
            LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
            query2.eq(SysDictItem::getDictId, sysDict.getId());
            list = sysDictItemService.list(query2);
        }
        return list;
    }


    public BaseBomChildren getBOMChildrenOne(String seq, String son) {
        LambdaQueryWrapper<BaseBomChildren> qwCh = new LambdaQueryWrapper<>();
        qwCh.eq(BaseBomChildren::getSeq, seq);
        qwCh.eq(BaseBomChildren::getSonNo1, son);
        return bomChildrenService.getOne(qwCh, false);
    }

    /**
     * 慧联推荐库位
     *
     * @param busiIm
     * @return
     */
    public Map<String, String> findBinNoSup(BusiIm busiIm) {
        Map<String, String> map = new HashMap<>();
        BusiStockWv busiStockWv = new BusiStockWv();

        QueryWrapper<BusiStockWv> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, null);
        qwStockWv.gt("STOCK_NUM", 0);
        qwStockWv.in("storage_type", "lp", "zy");
        qwStockWv.isNotNull("stor_type_no");
        qwStockWv.isNull("stor_type_no");
        qwStockWv.isNotNull("storage_code");
        List<BusiStockWv> stockWvList = stockWvService.list(qwStockWv);
        List<String> storageCodeList = stockWvList.stream().map(BusiStockWv::getStorageCode).collect(Collectors.toList());
        System.out.println("排除库位List：" + JSON.toJSONString(storageCodeList));

        LambdaQueryWrapper<BaseBin> binLambdaQueryWrapper = new LambdaQueryWrapper<>();
        //空托盘入库只入高架库（H）|| 请求任务号等于2
        if (busiIm.getOrderType().equals("KTPRK") || busiIm.getAttr3().equals("2")) {
            //TODO 先不推荐二巷道的第三排（库位深值2） 待做
            /**
             * 库位表：BaseBin
             *      巷道：AXIS_X0
             *      库位行：AXIS_X
             *      库位列：AXIS_Y
             *      库位层：AXIS_Z
             *      库位深：AXIS_Z0
             *
             *  总共三个巷道
             *     第一个巷道（AXIS_X0:1)管理两条道AXIS_X:1,2，两条道各管一个库位深（AXIS_Z0：AXIS_X值一对应库位深都是一，AXIS_X值二也是一样）
             *     第二个巷道（AXIS_X0:2)管理两条道AXIS_X:3,4，两条道，第一条道管一个库位深（AXIS_Z0：AXIS_X值3对应库位深都是一，第二条到AXIS_X值4对应库位深是1,2,值4管理了两个，分配库位时要考虑如果是4时分配的是2库位深要判断他外面的那个是否已存在货物）
             *     第三个巷道（AXIS_X0:3)管理两条道AXIS_X:5,6，两条道各管一个库位深（AXIS_Z0：AXIS_X值一对应库位深都是一，AXIS_X值二也是一样）
             */
            //TODO 过滤掉一个巷道一边管理两个库位深的(立库）
            binLambdaQueryWrapper.eq(BaseBin::getAxisZ0, 1);
            //只查询高架库的仓位
            binLambdaQueryWrapper.eq(BaseBin::getBinType, "H");
        }
        binLambdaQueryWrapper.eq(BaseBin::getWarehouseCode, busiIm.getWarehouseCode());
        List<BaseBin> binList = binService.list(binLambdaQueryWrapper);
        BaseBin baseBin = new BaseBin();
        if (CollectionUtils.isEmpty(binList)) {
            return map;
        } else {
            //过滤掉实时库存使用的仓位
            binList = binList.stream().filter(item -> !storageCodeList.contains(item.getBinNo())).collect(Collectors.toList());
            System.out.println("过滤 BinNo后：" + JSON.toJSONString(binList));
            Random random = new Random();
            int randomIndex = random.nextInt(binList.size()); // 生成一个随机索引
            BaseBin bin = binList.get(randomIndex); // 获取随机索引处的元素
            BeanUtils.copyProperties(bin, baseBin);
        }
        map.put("binNo", baseBin.getBinNo());
        map.put("binType", baseBin.getBinType());
        return map;
    }

    /**
     * @param warehouseCode        仓库
     * @param storeType   存储类型
     * @param materialCode     物料编码
     * @param supplierCode   供应商编码
     * @param excBinNoStr 排除仓位，逗号分割
     * @param binType     推荐储位类型
     * @param reqCode     分配仓位巷道
     * @return 空仓位
     */
    public String getFixedBinNoSup(String warehouseCode, String storeType, String materialCode, String supplierCode, String excBinNoStr, String binType, String reqCode, String binArea, String special) {
        String binNo = "";
        BaseGoodsTransportStor transportStor = this.getGoodsTrans(warehouseCode, materialCode, supplierCode, storeType);
        if (transportStor == null) {
            throw new JeecgBootException(storeType + ":" + materialCode + ":" + supplierCode + ":物料运输类型未找到");
        }
        List<String> excBinNos = new ArrayList<>();
        if (StringUtils.isNotBlank(excBinNoStr)) {
            excBinNos = Arrays.asList(excBinNoStr.split(","));
        }
        //固定仓位
        String fixedBin = transportStor.getFixedBin();
        String sbinNo = "";
        if (StringUtils.isNotBlank(fixedBin)) {
            for (String excBinNo : excBinNos) {
                fixedBin = fixedBin.replace(excBinNo, "");
            }
            String[] bins = fixedBin.split(",");
            TreeMap<Integer, Integer> orderMap = WmsUtil.getBinStrategy(warehouseCode, storeType);
            TreeMap<Integer, String> binTreeMap = ListUtils.binOrderBy(bins, orderMap);
            for (Map.Entry<Integer, String> entry : binTreeMap.entrySet()) {
                if (getIsFull(warehouseCode, storeType, entry.getValue())) {
                    binNo = entry.getValue();
                    break;
                } else {
                    sbinNo = entry.getValue();
                }
            }
        }

        if (StringUtils.isBlank(binNo)) {
            // 获取仓位方法
            if (wmsCheckUtil.getProdHL()){
                binNo = getFixedBinNoHl(warehouseCode, storeType, supplierCode, sbinNo, excBinNos, binType, reqCode, binArea, materialCode, special);
            }else {
                binNo = getFixedBinNo(warehouseCode, storeType, supplierCode, sbinNo, excBinNos, binType, reqCode, binArea, materialCode, special);
            }
            if (StringUtils.isBlank(binNo)) {
                binNo = "";
            }
        }

        return binNo;
    }

    public String getFixedBinNoHl(String warehouseCode, String storeType, String supplierCode, String sbinNo, List<String> excBinNos, String binType, String reqCode, String binArea, String materialCode, String special) {
        String binNo = "";
        String status = "zxz,wwc,dzx";
        String[] statusSplit = status.split(",");
        List<Map<String, String>> roadWays = new ArrayList<>();
        List<String> collect = new ArrayList<>();
        if (wmsCheckUtil.getProdHL()){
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
            List<String> collect6 = busiTaskIms1.stream().map(BusiTaskIm::getSourceStorage).collect(Collectors.toList());
            collect.addAll(collect6);
            List<BusiTaskIm> filteredList4 = busiTaskIms1.stream()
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


            //过滤掉停用库位
            List<BaseBin> list = baseBinService.lambdaQuery().eq(BaseBin::getStopUsing, TASK_TY_1).list();
            List<String> collect4 = list.stream().map(BaseBin::getBinNo).collect(Collectors.toList());
            collect.addAll(collect4);

            //查询出立库第四排深度一有库存的所有深度2的并过滤
            LambdaQueryWrapper<VHlBinGoodsStock> lamBin = new LambdaQueryWrapper<>();
            lamBin.eq(VHlBinGoodsStock::getAxisX,"4");
            lamBin.eq(VHlBinGoodsStock::getAxisZ0,"1");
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
            Set<String> hashSet = new HashSet<>(collect);
            collect.clear();
            collect.addAll(hashSet);
        }
        if (StringUtils.isBlank(binNo)) {
            List<BaseBin> bins1 = new ArrayList<>();
            if (CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER) ||
                    CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
            ) {
                bins1 = binMapper.selectBlankBinList(warehouseCode, storeType, excBinNos);
            } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
                bins1 = binMapper.selectBlankBinListmysql(warehouseCode, storeType);

            } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
                if (wmsCheckUtil.getProdHL()) {
                    // roadWay  AND a.AXIS_X0 = #{roadWay}  推荐那个巷道的仓位 高架库才计算
                    String roadWay = "";
//                    List<Map<String, String>> roadWays = new ArrayList<>();
                    if (StringUtils.isNotEmpty(binType)) {
                        //小品规库
                        if (binType.equals("L")) {
                            storeType = "500";
                        } else
                            //高架库
                            if (binType.equals("H")) {
                                if (StringUtil.isNotEmpty(special)) {
                                    if (!special.equals("T") && special.matches("\\d+")) {
                                        //请求任务号为2只推荐2巷道
                                        if ("2".equals(reqCode)) {
                                            roadWay = "2";
                                        } else {
                                            // 取库存占用仓位最少的巷道 materialCode
                                            roadWays = binMapper.getRecommendRow(materialCode);
                                        }
                                    } else if (special.equals("T")) {
                                        roadWay = reqCode;
                                    }
                                } else {
                                    //请求任务号为2只推荐2巷道
                                    if ("2".equals(reqCode)) {
                                        roadWay = "2";
                                    } else {
                                        // 取库存占用仓位最少的巷道 materialCode
                                        roadWays = binMapper.getRecommendRow(materialCode);
                                    }
                                }
                                storeType = "300";
                            } else
                                //倍速链
                                if (binType.equals("M")) {
                                    storeType = "400";
                                } else
                                    //皱烟库
                                    if (binType.equals("Z")) {
                                        storeType = "700";
                                    } else
                                        //盘点区
                                        if (binType.equals("P")) {
                                            storeType = "320";
                                        }
                    }
                    if (StringUtils.isNotBlank(special) && special.equals("T")) {
                        bins1 = binMapper.selectBlankBinListOracle(warehouseCode, storeType, collect, binType, Arrays.asList(reqCode.split(",")));
                    } else if (StringUtils.isNotBlank(roadWay)) {
                        System.out.println("二巷道入库计划数：" + special);
                        //托数
                        int stackNum = StringUtil.isNotEmpty(special) ? Integer.valueOf(special) : 0;
                        List<Map<String, String>> rowOrder = binMapper.getRecommendRows(roadWay, materialCode);
                        for (Map<String, String> map : rowOrder) {
                            String row = map.get("AXISX");
                            List<BaseGoods> list = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, materialCode).list();
                            //物料满拖数
                            int intValue = 0;
                            if (CollectionUtil.isNotEmpty(list) && !materialCode.equals("KTP001")) {
                                BigDecimal multiply =
                                        new BigDecimal(StringUtil.isNotEmpty(list.get(0).getMtrrateqty()) ? list.get(0).getMtrrateqty() : "0").multiply(
                                                new BigDecimal(StringUtil.isNotEmpty(list.get(0).getTrayProp()) ? list.get(0).getTrayProp() : "0"));
                                intValue = multiply.setScale(0, RoundingMode.HALF_UP).intValue();
                            } else if (materialCode.equals("KTP001")) {
                                intValue = 10;
                            }
                            System.out.println("二巷道入库计划数对比满托数：" + (stackNum < intValue));
                            //满托优先，不做强制
                            if (stackNum < intValue) {
                                row = "3";
                            }
                            List<String> stringsList = new ArrayList<>();
                            if (StringUtil.isNotEmpty(binArea)) {
                                String[] split = binArea.split(",");
                                stringsList.addAll(Arrays.asList(split));
                            }
                            bins1 = binService.getBlankBinListXYZOrderBy(warehouseCode, storeType, collect, roadWay, stringsList, materialCode, row);
                            if (bins1 != null && !bins1.isEmpty()) {
                                break;
                            } else {
                                if (row.equals("3")) {
                                    row = "4";
                                } else {
                                    row = "3";
                                }
                                String abc = "A,B,C,D,E";
                                String[] split = abc.split(",");
                                bins1 = binService.getBlankBinListXYZOrderBy(warehouseCode, storeType, collect, roadWay, Arrays.asList(split), materialCode, row);
                                if (bins1 != null && !bins1.isEmpty()) {
                                    break;
                                }
                            }
                        }
                    } else {
                        outer:
                        for (Map<String, String> way : roadWays) {
                            String axisX0 = way.get("AXISX0");
                            List<Map<String, String>> rowOrder = binMapper.getRecommendRows(axisX0, materialCode);
                            for (Map<String, String> map : rowOrder) {
                                String row = map.get("AXISX");
                                List<String> stringList = new ArrayList<>();
                                if (StringUtils.isNotBlank(binArea)) {
                                    String[] split = binArea.split(",");
                                    stringList.addAll(Arrays.asList(split));
                                }
                                bins1 = binService.getBlankBinListXYZOrderBy(warehouseCode, storeType, collect, roadWay, stringList, materialCode, row);
                                if (bins1 != null && !bins1.isEmpty()) {
                                    break outer;
                                }
                            }
                        }
                        if (wmsCheckUtil.getProdHL()) {
                            if (CollectionUtil.isEmpty(bins1)) {
                                String abc = "A,B,C,D,E";
                                String[] split = abc.split(",");
                                bins1 = binService.getBlankBinListXYZOrderBy(warehouseCode, storeType, collect, roadWay, Arrays.asList(split), materialCode, null);
                            }
                        }
                    }
                } else {
                    bins1 = binMapper.selectBlankBinListOracle(warehouseCode, storeType, excBinNos, binType, null);
                }
            }
            if (bins1 != null && bins1.size() == 1) {
                binNo = bins1.get(0).getBinNo();
            } else if (bins1 != null && bins1.size() > 1) {
                TreeMap<Integer, Integer> orderMap = WmsUtil.getBinStrategy(warehouseCode, storeType);
                String[] bins = bins1.stream().map(BaseBin::getBinNo).collect(Collectors.toList()).toArray(new String[bins1.size()]);
                binNo = ListUtils.getAboutBinNo(sbinNo, bins, orderMap);
            }
            if (wmsCheckUtil.getProdHL()) {
                List<String> axisx0List = roadWays.stream()
                        .map(map -> map.get("AXISX0"))
                        .collect(Collectors.toList());
                //以上如果还没找到储位，混放
                if (StringUtil.isEmpty(binNo)) {
                    //入库堵塞
                    if (StringUtil.isNotEmpty(special) && special.equals("T")) {
                        bins1 = binMapper.selectBlankBinListOracle(warehouseCode, storeType, collect, binType, Arrays.asList(reqCode.split(",")));
                    } else {
                        //入库只入2
                        if (StringUtil.isNotEmpty(reqCode) && reqCode.equals("2")){
                            bins1 = binMapper.selectBlankBinListOracle(warehouseCode, storeType, collect, binType, Arrays.asList(reqCode.split(",")));
                        }else {
                            bins1 = binMapper.selectBlankBinListOracle(warehouseCode, storeType, collect, binType, axisx0List);
                        }
                    }
                    if (CollectionUtil.isNotEmpty(bins1)) {
                        binNo = bins1.get(0).getBinNo();
                    }
                }

                if (StringUtils.isNotEmpty(binNo)){
                    if (binNo.startsWith("004")) {
                        String newBinNo = null;
                        LambdaQueryWrapper<VHlBinGoodsStock> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                        lambdaQueryWrapper.eq(VHlBinGoodsStock::getMaterialCode, materialCode);
                        lambdaQueryWrapper.apply("SUBSTR(BIN_NO, -1) = '2'");
                        List<VHlBinGoodsStock> binGoodsStockList = binGoodsStockService.list(lambdaQueryWrapper);
                        if (CollectionUtil.isNotEmpty(binGoodsStockList)) {
                            binGoodsStockList = binGoodsStockList.stream()
                                    .map(item -> {
                                        String originalBinNo = item.getBinNo();
                                        if (originalBinNo.length() > 0) {
                                            // 修改 binNo 的最后一位为 '1'
                                            String modifiedBinNo = originalBinNo.substring(0, originalBinNo.length() - 1) + "1";
                                            item.setBinNo(modifiedBinNo);
                                        }
                                        return item;
                                    })
                                    .collect(Collectors.toList());
                            for (VHlBinGoodsStock stock : binGoodsStockList) {
                                LambdaQueryWrapper<BaseBin> binLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                binLambdaQueryWrapper.eq(BaseBin::getBinNo, stock.getBinNo());
                                binLambdaQueryWrapper.eq(BaseBin::getStopUsing, "0");
                                List<BaseBin> baseBinList = baseBinService.list(binLambdaQueryWrapper);
                                if (CollectionUtil.isNotEmpty(baseBinList)) {
                                    //查询双深位是否库存已占用库位
                                    LambdaQueryWrapper<VHlBinGoodsStock> stockLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                    stockLambdaQueryWrapper.eq(VHlBinGoodsStock::getBinNo, stock.getBinNo());
                                    stockLambdaQueryWrapper.isNull(VHlBinGoodsStock::getMaterialCode);
                                    List<VHlBinGoodsStock> goodsStockList = binGoodsStockService.list(stockLambdaQueryWrapper);
                                    if (CollectionUtil.isNotEmpty(goodsStockList)) {
                                        //查询双深位是否库存待入
                                        LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                        busiTaskImLambdaQueryWrapper.in(BusiTaskIm::getTaskStatus, statusSplit);
                                        busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTarStorage, stock.getBinNo());
                                        List<BusiTaskIm> imList = busiTaskImService.list(busiTaskImLambdaQueryWrapper);
                                        if (CollectionUtil.isEmpty(imList)) {
                                            binNo = stock.getBinNo();
                                            break;
                                        }
                                    }
                                }
                            }
                            //最后结果如果还是入深度2的深度一是否有货
                            if (binNo.endsWith("2")) {
                                String result = binNo.substring(0, binNo.length() - 1) + "1";
                                LambdaQueryWrapper<BaseBin> binLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                binLambdaQueryWrapper.eq(BaseBin::getBinNo, result);
                                List<BaseBin> baseBinList = baseBinService.list(binLambdaQueryWrapper);
                                if (CollectionUtil.isNotEmpty(baseBinList)) {
                                    //查询双深位是否库存已占用库位
                                    LambdaQueryWrapper<VHlBinGoodsStock> stockLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                    stockLambdaQueryWrapper.eq(VHlBinGoodsStock::getBinNo, result);
                                    stockLambdaQueryWrapper.isNull(VHlBinGoodsStock::getMaterialCode);
                                    List<VHlBinGoodsStock> goodsStockList = binGoodsStockService.list(stockLambdaQueryWrapper);

                                    //查询双深位是否库存待入
                                    LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                    busiTaskImLambdaQueryWrapper.in(BusiTaskIm::getTaskStatus, statusSplit);
                                    busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTarStorage, result);
                                    List<BusiTaskIm> imList = busiTaskImService.list(busiTaskImLambdaQueryWrapper);

                                    if (CollectionUtil.isEmpty(goodsStockList) || CollectionUtil.isNotEmpty(imList)){
                                        //如果货位上有货待入库，重新分配储位
                                        LambdaUpdateWrapper<BaseBin> baseBinLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                                        baseBinLambdaUpdateWrapper.eq(BaseBin::getBinNo, result);
                                        baseBinLambdaUpdateWrapper.set(BaseBin::getStopUsing, TASK_TY_1);
                                        boolean update = baseBinService.update(baseBinLambdaUpdateWrapper);
                                        System.out.println("入库上架分配储位，禁用储位：" + result + ":禁用结果：" + update);
                                        if (update) {
                                            bins1 = binMapper.selectBlankBinListOracle(warehouseCode, storeType, excBinNos, binType, axisx0List);
                                            if (bins1 != null && bins1.size() > 0) {
                                                binNo = bins1.get(0).getBinNo();
                                                LambdaUpdateWrapper<BaseBin> baseBinLambdaUpdateWrapper1 = new LambdaUpdateWrapper<>();
                                                baseBinLambdaUpdateWrapper1.eq(BaseBin::getBinNo, result);
                                                baseBinLambdaUpdateWrapper1.set(BaseBin::getStopUsing, TASK_TY_0);
                                                boolean b = baseBinService.update(baseBinLambdaUpdateWrapper1);
                                                System.out.println("入库上架分配储位，释放储位：" + result + ":禁用结果：" + b);
                                            }
                                        }
                                    }
                                }
                            }

                            //如果入一查询二是否为空
                            if (binNo.endsWith("1")) {
                                String result = binNo.substring(0, binNo.length() - 1) + "2";
                                LambdaQueryWrapper<BaseBin> binLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                binLambdaQueryWrapper.eq(BaseBin::getBinNo, result);
                                List<BaseBin> baseBinList = baseBinService.list(binLambdaQueryWrapper);
                                if (CollectionUtil.isNotEmpty(baseBinList)) {
                                    //查询双深位是否库存已占用库位
                                    LambdaQueryWrapper<VHlBinGoodsStock> stockLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                    stockLambdaQueryWrapper.eq(VHlBinGoodsStock::getBinNo, result);
                                    stockLambdaQueryWrapper.isNull(VHlBinGoodsStock::getMaterialCode);
                                    List<VHlBinGoodsStock> goodsStockList = binGoodsStockService.list(stockLambdaQueryWrapper);

                                    //查询双深位是否库存待入
                                    LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                    busiTaskImLambdaQueryWrapper.in(BusiTaskIm::getTaskStatus, statusSplit);
                                    busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTarStorage, result);
                                    List<BusiTaskIm> imList = busiTaskImService.list(busiTaskImLambdaQueryWrapper);

                                    if (CollectionUtil.isNotEmpty(goodsStockList) && CollectionUtil.isEmpty(imList)){
                                        binNo = result;
                                    }
                                }
                            }

                        } else {
                            //如果该物料在双深位第一次入，先入深度2的
                            if (binNo.endsWith("1")) {
                                LambdaQueryWrapper<VHlBinGoodsStock> stockLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                stockLambdaQueryWrapper.isNull(VHlBinGoodsStock::getMaterialCode);
                                stockLambdaQueryWrapper.eq(VHlBinGoodsStock::getStopUsing, "0");
                                stockLambdaQueryWrapper.apply("SUBSTR(BIN_NO, -1) = '2'");
                                List<VHlBinGoodsStock> hlBinGoodsStockList = binGoodsStockService.list(stockLambdaQueryWrapper);
                                if (CollectionUtil.isNotEmpty(hlBinGoodsStockList)) {
                                    for (VHlBinGoodsStock item : hlBinGoodsStockList) {
                                        //查询双深位是否库存待入
                                        LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                        busiTaskImLambdaQueryWrapper.in(BusiTaskIm::getTaskStatus, statusSplit);
                                        busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTarStorage, item.getBinNo());
                                        List<BusiTaskIm> imList = busiTaskImService.list(busiTaskImLambdaQueryWrapper);
                                        if (CollectionUtil.isEmpty(imList)) {
                                            binNo = item.getBinNo();
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return binNo;
    }

    public String getFixedBinNo(String warehouseCode, String storeType, String supplierCode, String sbinNo, List<String> excBinNos, String binType, String reqCode, String binArea, String materialCode, String special) {
        String binNo = "";
        if (Integer.parseInt(storeType) >= BASE_STORETYPE_500 && Integer.parseInt(storeType) < BASE_STORETYPE_600 && !wmsCheckUtil.getProdLw() && !wmsCheckUtil.getProdHL()) {
            // 查询为空的仓位
            List<BaseSupBinItem> supBinItems = new ArrayList<>();
            if (CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER) ||
                    CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
            ) {
                supBinItems = supBinItemService.selectBinBySuplyCode(warehouseCode, supplierCode, storeType);
            } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
                supBinItems = supBinItemService.selectBinBySuplyCode2(warehouseCode, supplierCode, storeType);
            } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
                supBinItems = supBinItemService.selectBinBySuplyCode2(warehouseCode, supplierCode, storeType);
            }
            TreeMap<Integer, Integer> orderMap = WmsUtil.getBinStrategy(warehouseCode, storeType);
            String[] bins = supBinItems.stream().map(BaseSupBinItem::getBinNo).collect(Collectors.toList()).toArray(new String[supBinItems.size()]);
            binNo = ListUtils.getAboutBinNo(sbinNo, bins, orderMap);
            if (StringUtils.isBlank(binNo)) {
                List<BaseSupBinItem> zjcBinItems = new ArrayList<>();
                BaseSupply supply = supplyService.getBySuplyCode(supplierCode);
                if (CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER) ||
                        CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
                ) {
                    zjcBinItems = supBinItemService.selectBinBySuplyCode(warehouseCode, supply.getZjcNo(), storeType);
                } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
                    zjcBinItems = supBinItemService.selectBinBySuplyCode2(warehouseCode, supply.getZjcNo(), storeType);
                } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
                    zjcBinItems = supBinItemService.selectBinBySuplyCode2(warehouseCode, supply.getZjcNo(), storeType);
                }
                bins = zjcBinItems.stream().map(BaseSupBinItem::getBinNo).collect(Collectors.toList()).toArray(new String[supBinItems.size()]);
                binNo = ListUtils.getAboutBinNo(sbinNo, bins, orderMap);
            }
        }
        if (StringUtils.isBlank(binNo)) {
            List<BaseBin> bins1 = new ArrayList<>();
            if (CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER) ||
                    CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
            ) {
                bins1 = binMapper.selectBlankBinList(warehouseCode, storeType, excBinNos);
            } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
                bins1 = binMapper.selectBlankBinListmysql(warehouseCode, storeType);

            } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
                if (wmsCheckUtil.getProdHL()) {
                    // roadWay  AND a.AXIS_X0 = #{roadWay}  推荐那个巷道的仓位 高架库才计算
                    String roadWay = "";
                    List<Map<String, String>> roadWays = new ArrayList<>();
                    if (StringUtils.isNotEmpty(binType)) {
                        //小品规库
                        if (binType.equals("L")) {
                            storeType = "500";
                        } else
                            //高架库
                            if (binType.equals("H")) {
                                if (StringUtil.isNotEmpty(special)) {
                                    if (!special.equals("T") && special.matches("\\d+")) {
                                        //请求任务号为2只推荐2巷道
                                        if ("2".equals(reqCode)) {
                                            roadWay = "2";
                                        } else {
                                            // 取库存占用仓位最少的巷道 materialCode
                                            roadWays = binMapper.getRecommendRow(materialCode);
                                        }
                                    } else if (special.equals("T")) {
                                        roadWay = reqCode;
                                    }
                                } else {
                                    //请求任务号为2只推荐2巷道
                                    if ("2".equals(reqCode)) {
                                        roadWay = "2";
                                    } else {
                                        // 取库存占用仓位最少的巷道 materialCode
                                        roadWays = binMapper.getRecommendRow(materialCode);
                                    }
                                }
                                storeType = "300";
                            } else
                                //倍速链
                                if (binType.equals("M")) {
                                    storeType = "400";
                                } else
                                    //皱烟库
                                    if (binType.equals("Z")) {
                                        storeType = "700";
                                    } else
                                        //盘点区
                                        if (binType.equals("P")) {
                                            storeType = "320";
                                        }
                    }
                    if (StringUtils.isNotBlank(special) && special.equals("T")) {
                        bins1 = binMapper.selectBlankBinListOracle(warehouseCode, storeType, excBinNos, binType, Arrays.asList(reqCode.split(",")));
                    } else if (StringUtils.isNotBlank(roadWay)) {
                        System.out.println("二巷道入库计划数：" + special);
                        //托数
                        int stackNum = StringUtil.isNotEmpty(special) ? Integer.valueOf(special) : 0;
                        List<Map<String, String>> rowOrder = binMapper.getRecommendRows(roadWay, materialCode);
                        for (Map<String, String> map : rowOrder) {
                            String row = map.get("AXISX");
                            List<BaseGoods> list = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, materialCode).list();
                            //物料满拖数
                            int intValue = 0;
                            if (CollectionUtil.isNotEmpty(list) && !materialCode.equals("KTP001")) {
                                BigDecimal multiply =
                                        new BigDecimal(StringUtil.isNotEmpty(list.get(0).getMtrrateqty()) ? list.get(0).getMtrrateqty() : "0").multiply(
                                                new BigDecimal(StringUtil.isNotEmpty(list.get(0).getTrayProp()) ? list.get(0).getTrayProp() : "0"));
                                intValue = multiply.setScale(0, RoundingMode.HALF_UP).intValue();
                            } else if (materialCode.equals("KTP001")) {
                                intValue = 10;
                            }
                            System.out.println("二巷道入库计划数对比满托数：" + (stackNum < intValue));
                            //满托优先，不做强制
                            if (stackNum < intValue) {
                                row = "3";
                            }
                            List<String> stringsList = new ArrayList<>();
                            if (StringUtil.isNotEmpty(binArea)) {
                                String[] split = binArea.split(",");
                                stringsList.addAll(Arrays.asList(split));
                            }
                            bins1 = binService.getBlankBinListXYZOrderBy(warehouseCode, storeType, excBinNos, roadWay, stringsList, materialCode, row);
                            if (bins1 != null && !bins1.isEmpty()) {
                                break;
                            } else {
                                if (row.equals("3")) {
                                    row = "4";
                                } else {
                                    row = "3";
                                }
                                String abc = "A,B,C,D,E";
                                String[] split = abc.split(",");
                                bins1 = binService.getBlankBinListXYZOrderBy(warehouseCode, storeType, excBinNos, roadWay, Arrays.asList(split), materialCode, row);
                                if (bins1 != null && !bins1.isEmpty()) {
                                    break;
                                }
                            }
                        }
                    } else {
                        outer:
                        for (Map<String, String> way : roadWays) {
                            String axisX0 = way.get("AXISX0");
                            List<Map<String, String>> rowOrder = binMapper.getRecommendRows(axisX0, materialCode);
                            for (Map<String, String> map : rowOrder) {
                                String row = map.get("AXISX");
                                List<String> stringList = new ArrayList<>();
                                if (StringUtils.isNotBlank(binArea)) {
                                    String[] split = binArea.split(",");
                                    stringList.addAll(Arrays.asList(split));
                                }
                                bins1 = binService.getBlankBinListXYZOrderBy(warehouseCode, storeType, excBinNos, roadWay, stringList, materialCode, row);
                                if (bins1 != null && !bins1.isEmpty()) {
                                    break outer;
                                }
                            }
                        }
                    }
                } else {
                    bins1 = binMapper.selectBlankBinListOracle(warehouseCode, storeType, excBinNos, binType, null);
                }
            }
            if (bins1 != null && bins1.size() == 1) {
                binNo = bins1.get(0).getBinNo();
            } else if (bins1 != null && bins1.size() > 1) {
                TreeMap<Integer, Integer> orderMap = WmsUtil.getBinStrategy(warehouseCode, storeType);
                String[] bins = bins1.stream().map(BaseBin::getBinNo).collect(Collectors.toList()).toArray(new String[bins1.size()]);
                binNo = ListUtils.getAboutBinNo(sbinNo, bins, orderMap);
            }
        }
        return binNo;
    }


    public String getFixedBinNogiSup(String warehouseCode, String storeType, String materialCode, String supplierCode, String binType, String reqCode, String special) {
        String binNo = "";
        BaseGoodsTransportStor transportStor = this.getGoodsTrans(warehouseCode, materialCode, supplierCode, storeType);
        if (transportStor == null) {
            throw new JeecgBootException(storeType + ":" + materialCode + ":" + supplierCode + ":" + "未找到物料运输盛具信息");
        }
        String fixedBin = transportStor.getFixedBin();

        if (StringUtils.isBlank(fixedBin)) {
            LambdaQueryWrapper<BaseBin> qwBin1 = new LambdaQueryWrapper<>();
            qwBin1.eq(BaseBin::getGoodsStorTypeNo, storeType);
            List<BaseBin> list = binService.list(qwBin1);
            if (list != null && list.size() > 0) {
                fixedBin = list.get(0).getBinNo();
            }
        }

        if (StringUtils.isNotBlank(fixedBin)) {
            String[] strings = fixedBin.split(",");

            TreeMap<Integer, Integer> orderMap = WmsUtil.getOmBinStrategy(warehouseCode, storeType);
            TreeMap<Integer, String> binTreeMap = ListUtils.binOrderBy(strings, orderMap);

            for (Map.Entry<Integer, String> entry : binTreeMap.entrySet()) {
                if (getIsFull(warehouseCode, storeType, entry.getValue())) {
                    binNo = entry.getValue();
                    break;
                }
            }

            if (StringUtils.isBlank(binNo)) {
                // 获取仓位方法
                if (wmsCheckUtil.getProdHL()){
                    binNo = getFixedBinNoHl(warehouseCode, storeType, supplierCode, strings[0], null, binType, reqCode, null, materialCode, special);
                }else {
                    binNo = getFixedBinNo(warehouseCode, storeType, supplierCode, strings[0], null, binType, reqCode, null, materialCode, special);
                }
                if (StringUtils.isBlank(binNo)) {
                    binNo = "";
                }
            }
        }

        return binNo;
    }


    public List<BusiStock> getBinNoGi(String warehouseCode, String storeType, List<BusiStock> sotcks) {
        String binNo = "";

        TreeMap<Integer, Integer> orderMap = WmsUtil.getOmBinStrategy(warehouseCode, storeType);
        TreeMap<String, BusiStock> binTreeMap = stockBinOrderBy(sotcks, orderMap);
        List<BusiStock> list = new ArrayList<>();
        for (Map.Entry<String, BusiStock> entry : binTreeMap.entrySet()) {
            BusiStock value = entry.getValue();
            list.add(value);
        }
        return list;
    }

    /**
     * 根据配置的第几位进行排序
     *
     * @param bins     待排序
     * @param orderMap key 代表取binNo第几位，value 代表 排第几位
     */
    public TreeMap<String, BusiStock> stockBinOrderBy(List<BusiStock> bins, TreeMap<Integer, Integer> orderMap) {

        TreeMap<String, BusiStock> binTreeMap = new TreeMap<>();
        int i = 0;
        for (BusiStock bin : bins) {
            String binNo = bin.getStorageCode();
            if (StringUtils.isBlank(binNo)) {
                continue;
            }
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<Integer, Integer> next : orderMap.entrySet()) {
                int j = next.getValue() - 1;
                sb.append(binNo.charAt(j > binNo.length() ? binNo.length() - 1 : j));
            }
            if (binTreeMap.containsKey(sb.toString())) {
                // 防止重复
                sb.append(i++);
                binTreeMap.put(sb.toString(), bin);
            } else {
                binTreeMap.put(sb.toString(), bin);
            }
        }
        return binTreeMap;
    }

    // 判断当前仓位是否装满
    public boolean getIsFull(String warehouseCode, String storType, String binNo) {

        // 获取仓位详细信息
        QueryWrapper<BaseBin> qw = new QueryWrapper<>();
        qw.eq("warehouse_code", warehouseCode);
        if (StringUtils.isNotBlank(storType)) {
            qw.eq("goods_stor_type_no", storType);
        }
        qw.eq("bin_no", binNo);
        BaseBin bin = binService.getOne(qw, false);

        if (bin == null) {
            return false;
        }
        // 根据仓位编号查询库存表已经装了几个托盘于最大托盘数量做比较
        String maxTray = bin.getMaxTray();

        if (StringUtils.isBlank(maxTray)) {
            maxTray = "1";
        }

        Integer count = stockMapper.getCountByBinNo(binNo);

        LambdaQueryWrapper<BusiResourseUse> qwRes = new LambdaQueryWrapper<>();
        qwRes.eq(BusiResourseUse::getResourseNo, binNo);
        qwRes.eq(BusiResourseUse::getStatus, CommonConstant.RESOURCE_STATUS_OCCUPY);
        int resCount = resourseUseServicese.count(qwRes);

        return Integer.parseInt(maxTray) > (count + resCount);
    }

    public void savebin(String warehouseCode, String binNo, String goodsStorTypeNo, int status) {
        try {
            LambdaQueryWrapper<BaseBin> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(BaseBin::getBinNo, binNo);
            queryWrapper.eq(BaseBin::getWarehouseCode, warehouseCode);
            BaseBin one = baseBinService.getOne(queryWrapper, false);
            if (one == null) {
                BaseBin save = new BaseBin();
                save.setWarehouseCode(warehouseCode);
                save.setGoodsStorTypeNo(goodsStorTypeNo);
                save.setBinNo(binNo);
                save.setBinBarCode(binNo);
                save.setStopUsing(status);//0 启用  1停用
                baseBinService.save(save);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
