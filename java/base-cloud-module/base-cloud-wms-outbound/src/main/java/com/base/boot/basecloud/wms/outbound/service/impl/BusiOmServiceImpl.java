package com.base.boot.basecloud.wms.outbound.service.impl;

import java.math.BigDecimal;
import java.util.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.DateUtils;
import com.base.common.util.lwutil.constant.ReqTypeConstant;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseUserConfService;
import com.base.boot.basecloud.wms.outbound.entity.*;
import com.base.boot.basecloud.wms.outbound.mapper.BusiOmInfoMapper;
import com.base.boot.basecloud.wms.outbound.mapper.BusiOmMapper;
import com.base.boot.basecloud.wms.outbound.mapper.BusiStockMapper;
import com.base.boot.basecloud.wms.outbound.service.*;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.config.service.IConfStorTypeService;
import com.base.modules.wms.util.*;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;

import static cn.hutool.core.date.DateTime.now;
import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstantLW.BASE_warehouse_code_A001;

/**
 * @Description: 出库主表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiOmServiceImpl extends ServiceImpl<BusiOmMapper, BusiOm> implements IBusiOmService {

    @Autowired
    private BusiOmMapper busiOmMapper;
    @Autowired
    private BusiOmInfoMapper busiOmInfoMapper;
    @Autowired
    private IBaseUserConfService userConfService;
    @Autowired
    private BusiStockMapper busiStockMapper;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IConfStorTypeService confStorTypeService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;

    @Autowired
    private ISysDictService dictService;

    @Override
    public void saveMain(BusiOm busiOm, List<BusiOmInfo> busiOmInfoList) {
        busiOm.setWorkClass(WmsUtil.getBc(busiOm.getPlanTime()));
        busiOmMapper.insert(busiOm);
        String orderTypeDict = dictService.getTextByCode("is_add_bin_no", "Y");
        if (orderTypeDict.equals(BUSI_OM_TYPE_MSCK)) {
            if (busiOmInfoList.size() == 1) {
                LambdaUpdateWrapper<BusiOm> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(BusiOm::getId, busiOm.getId());
                updateWrapper.set(BusiOm::getOutmType, "一单一品");
                this.update(updateWrapper);
            } else {
                LambdaUpdateWrapper<BusiOm> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(BusiOm::getId, busiOm.getId());
                updateWrapper.set(BusiOm::getOutmType, "一单多品");
                this.update(updateWrapper);
            }
            if (StringUtils.isNotEmpty(busiOm.getExpressNo())) {
                LambdaQueryWrapper<BaseBin> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(BaseBin::getBinNo, busiOm.getExpressNo());
                List<BaseBin> list = baseBinService.list(queryWrapper);
                if (CollectionUtils.isEmpty(list)) {
                    //宁波新增储位
                    BaseBin bin = new BaseBin();
                    bin.setWarehouseCode(busiOm.getWarehouseCode());
                    bin.setGoodsStorTypeNo("10014001");
                    bin.setBinNo(busiOm.getExpressNo());
                    bin.setBinBarCode(busiOm.getExpressNo());
                    bin.setMaxVolume("999999");
                    bin.setMaxTray("999999");
                    bin.setMaxWeight("999999");
                    baseBinService.save(bin);
                }
            }
        }
        int i = 10;
        if (busiOmInfoList != null && busiOmInfoList.size() > 0) {
            for (BusiOmInfo entity : busiOmInfoList) {
                //外键设置
                if (StringUtils.isBlank(entity.getLineItemNo())) {
                    entity.setLineItemNo(i + "");
                    i += 10;
                }
                if (StringUtils.isNotEmpty(busiOm.getExpressNo())) {
                    entity.setExpressNo(busiOm.getExpressNo());
                }
                if (StringUtils.isNotEmpty(busiOm.getBcNo())) {
                    entity.setBcNo(busiOm.getBcNo());
                }
                entity.setOmNo(busiOm.getOmNo());
                try {
                    if (entity.getCompleteNum() == null) {
                        entity.setCompleteNum(BigDecimal.ZERO);
                    }
                } catch (Exception e) {
                    log.error("保存报错了！！！！");
                    e.printStackTrace();
                }
                String checkPLD = sysDictService.getTextByCode("busipandianconf", "SXYWC");
                if (!"Y".equals(checkPLD)){
                    entity.setStatus(CommonConstant.TASK_DAYPLAN_STATUS_WWC);
                }
                if (StringUtils.isNotEmpty(entity.getMaterialCode())) {
                    BaseGoods goods = wmsGoodsUtil.getGoods(entity.getMaterialCode());
                    entity.setMaterialName(goods.getMaterialName());
                    entity.setUnit(goods.getBasicUnit());
                }
                busiOmInfoMapper.insert(entity);
            }
        }
        try {
            busiOmInfoMapper.saveState(busiOm.getOmsOrderid(), busiOm.getOmNo());//oms状态返回
        } catch (Exception e) {
        }
    }


    @Override
    public void updateMain(BusiOm busiOm, List<BusiOmInfo> busiOmInfoList) {
        busiOmMapper.updateById(busiOm);

        //1.先删除子表数据
        if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
            busiOmInfoMapper.deleteByMainIdOracle(busiOm.getId());
        } else {
            busiOmInfoMapper.deleteByMainId(busiOm.getId());
        }


        //2.子表数据重新插入
        if (busiOmInfoList != null && busiOmInfoList.size() > 0) {
            for (BusiOmInfo entity : busiOmInfoList) {
                //外键设置
                if (StringUtils.isNotEmpty(entity.getMaterialCode())) {
                    BaseGoods goods = wmsGoodsUtil.getGoods(entity.getMaterialCode());
                    entity.setMaterialName(goods.getMaterialName());
                    entity.setUnit(goods.getBasicUnit());
                }
                entity.setOmNo(busiOm.getOmNo());
                entity.setStatus(CommonConstant.TASK_DAYPLAN_STATUS_WWC);
                busiOmInfoMapper.insert(entity);
            }
        }
    }

    @Override
    public void delMain(String id) {
        if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
            busiOmInfoMapper.deleteByMainIdOracle(id);
        } else {
            busiOmInfoMapper.deleteByMainId(id);
        }
        busiOmMapper.deleteById(id);
    }

    @Override
    public void delBatchMain(Collection<? extends Serializable> idList) {
        for (Serializable id : idList) {
            if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
                busiOmInfoMapper.deleteByMainIdOracle(id.toString());
            } else {
                busiOmInfoMapper.deleteByMainId(id.toString());
            }
            busiOmMapper.deleteById(id);
        }
    }

    @Override
    public BusiOm getByOmNo(String omNo) {
        LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
        qwOm.eq(BusiOm::getOmNo, omNo);
        return this.getOne(qwOm, false);
    }

    @Override
    public Map<String, String> getStatusTotal(List<String> omType, String auth, String sql) {

        return busiOmMapper.getStatusTotal(omType, auth, sql);
    }

    @Override
    public String getExistsSql() {
        List<String> supplyAuth = userConfService.getSupplyAuth();
        String sql = null;
        if (!CollectionUtils.isEmpty(supplyAuth) && !supplyAuth.contains(CommonConstant.USER_DATA_AUTH_ADMIN)) {
            sql = "select 1 from  busi_om_info boi where boi.suply_code in ( ";
            StringBuilder sb = new StringBuilder();
            for (String supplyNo : supplyAuth) {
                if (StringUtils.isBlank(sb.toString())) {
                    String a = "'" + supplyNo + "'";
                    sb.append(a);
                } else {
                    String a = ",'" + supplyNo + "'";
                    sb.append(a);
                }
            }
            sql = sql + sb + ") and busi_om.om_no = boi.om_no";
        }
        return sql;
    }

    @Override
    public List<BusiOmInfo> getOmInfoList(Integer pageSize, String omType, String isSync, String isSync1) {
        return busiOmMapper.getOmInfoList(pageSize, omType, isSync, isSync1);
    }

    @Override
    public void dsfOm(BusiOm om, List<BusiOmInfo> omInfos) {
        String warehouseCode = BASE_warehouse_code_A001;
        for (BusiOmInfo omInfo : omInfos) {
            QueryWrapper<BaseBin> qwBin = new QueryWrapper<>();
            qwBin.select(" TOP 1 * ");
            qwBin.eq("warehouse_code", warehouseCode);
            List<BaseBin> list = baseBinService.list(qwBin);
            String binNo = BASE_BIN_DSFA001;
            if (list != null && list.size() > 0) {
                BaseBin bin = list.get(0);
                binNo = bin.getBinNo();
            }
            QueryWrapper<ConfStorType> qwStorType = new QueryWrapper<>();
            qwStorType.select(" TOP 1 * ");
            qwStorType.eq("warehouse_code", warehouseCode);
            List<ConfStorType> list1 = confStorTypeService.list(qwStorType);
            String storTypeNo = CONF_STORE_TYPE_500;
            String storTypeName = CONF_STORE_TYPE_DSFC;
            if (list1 != null && list1.size() > 0) {
                ConfStorType storType = list1.get(0);
                storTypeNo = storType.getStorTypeNo();
                storTypeName = storType.getStorTypeName();
            }
            BusiStock stock = new BusiStock();
            stock.setMaterialCode(omInfo.getMaterialCode());
            stock.setMaterialName(omInfo.getMaterialName());
            stock.setIsXuni(0);
            stock.setStorageCode(binNo);
            stock.setStockNum(omInfo.getPlanNum().negate());
            // BIN值
            stock.setUseType(omInfo.getImMaterialType());
            stock.setProduceBatchNo("1");
            stock.setImBatchNo("1");
            stock.setSupplierCode(omInfo.getSupplierCode());
            stock.setSupplierName(omInfo.getSupplierName());
            stock.setStorTypeNo(storTypeNo);
            stock.setStorTypeName(storTypeName);
            stock.setImNo(omInfo.getOmNo());
            stock.setWarehouseCode(warehouseCode);
            stock.setImDate(DateUtils.date2Str(now(), DateUtils.date_sdf.get()));
            stock.setUnit(omInfo.getUnit());
            stock.setStorageType(STOCK_STATUS_LP);
            stock.setUseableNum(omInfo.getPlanNum().negate());
            String stockNo = WmsStockUtil.getUniqueNo(stock);
            stock.setUniqueNo(stockNo);
            busiStockMapper.insert(stock);

        }
    }

    @Override
    public void dsfOm(BusiIm im, List<BusiImInfo> imInfos) {
        ConfWhControl control = wmsRedisUtil.queryConfWhControl(im.getShPlace());
        if (control == null || !CommonConstant.BUSI_DEFAULT_STATUS_1.equals(control.getIsDsf())) {
            return;
        }
        BusiOm busiOm = new BusiOm();
        busiOm.setOmNo(im.getImNo());
        busiOm.setEndTime(new Date());
        busiOm.setPlanTime(new Date());
        busiOm.setPlanUser("");
        busiOm.setRemark("");
        busiOm.setStatus(CommonConstant.TASK_DAYPLAN_STATUS_YWC);
        busiOm.setOmType(ReqTypeConstant.REQ_TYPE_DSFCK);
        busiOm.setPriority("0");
        busiOm.setWarehouseCode(im.getShPlace());
        busiOm.setLinkNo(im.getImNo());
        busiOm.setLinkType("");
        busiOm.setFileId("");
        busiOm.setPrintNum(0);
        busiOm.setIsGenerate("");
        busiOm.setOutmType("");
        busiOm.setIsGenerate("1");
        busiOm.setSupplierCode(im.getSupplierCode());
        busiOm.setSupplierName(im.getSupplierName());
        this.save(busiOm);
        List<BusiOmInfo> listOmInfo = new ArrayList<>();
        for (BusiImInfo imInfo : imInfos) {
            BusiOmInfo omInfo = new BusiOmInfo();
            omInfo.setOmNo(imInfo.getImNo());
            omInfo.setMaterialCode(imInfo.getMaterialCode());
            omInfo.setMaterialName(imInfo.getMaterialName());
            omInfo.setPlanNum(imInfo.getPlanNum());
            omInfo.setGenNum(new BigDecimal("0"));
            omInfo.setUnit(imInfo.getUnit());
            omInfo.setCompleteNum(imInfo.getPlanNum());
            omInfo.setClearNum(new BigDecimal("0"));
            omInfo.setStatus(CommonConstant.TASK_DAYPLAN_STATUS_YWC);
            omInfo.setRemark("");
            omInfo.setLineItemNo(imInfo.getLineItemNo());
            omInfo.setIsReverse(0);
            omInfo.setSpecs(imInfo.getSpecs());
            omInfo.setBoxNum(imInfo.getBoxNum());
            omInfo.setBoxNo(imInfo.getBoxNo());
            omInfo.setSupplierCode(imInfo.getSupplierCode());
            omInfo.setSupplierName(imInfo.getSupplierName());
            omInfo.setBcNo("");
            omInfo.setBatchNo("");
            omInfo.setUniqueNo("");
            omInfo.setLinkNo(imInfo.getImNo());
            omInfo.setIsXuni("");
            omInfo.setImMaterialType(imInfo.getImMaterialType());
            omInfo.setIsGenerate("1");
            omInfo.setBinv(imInfo.getBinv());
            listOmInfo.add(omInfo);
        }
        omInfoService.saveBatch(listOmInfo);
        this.dsfOm(busiOm, listOmInfo);
    }


}
