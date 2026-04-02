package com.base.modules.wms.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.Query;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.lwwms.data.entity.LwCusWlData;
import com.base.modules.lwwms.data.service.ILwCusWlDataService;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.lwwms.pdaapi.LWWmsCheckUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseContainer;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiImBoxMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.subject.SubjectContext;
import org.apache.shiro.util.ThreadContext;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
@Slf4j
public class WmsBusiboxUtil {
    ExecutorService executor = Executors.newFixedThreadPool(100);
    @Autowired
    private ILwCusWlDataService cusWlDataService;
    @Autowired
    private ISysDictService dictService;
    @Autowired
    private IBusiStockService busiStockService;
    @Autowired
    private IBusiWorkService busiWorkService;
    @Autowired
    private IBusiImService busiImService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private BusiImBoxMapper busiImBoxMapper;

    @Autowired
    private IBaseBinService binService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private IBusiTaskImHisService taskImHisService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private WmsContainerUtil wmsContainerUtil;


    @Autowired
    private IBaseSupplyService supplyService;

    @Autowired
    private IConfWhPickService confWhPickService;

    @Autowired
    public IBaseBinService baseBinService;
    @Autowired
    private LWWmsCheckUtil lwWmsCheckUtil;
    @Autowired
    private IBusiTaskYikuService busiTaskYikuService;

    public com.base.common.api.vo.Result<?> importBox(List<BusiImBox> list, String boxnos,String isCheckStackNo) {
        String[] boxnoarray = null;
        String shengjuruku = "";
        if (StringUtil.isNotEmpty(boxnos)) {
            shengjuruku = "1";
        }
        try {
            boxnoarray = boxnos.split(",");
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            String type = "";
            int dataIndexBegin = 4;
            int index = dataIndexBegin;
            Map<String, String> repeatMap = new HashMap<>();
            Map<String, String> repeatMapdrbs = new HashMap<>();
            Map<String, String> custWlMap = new HashMap<>();
            String checkCustWl = dictService.getTextByCode("BusiImBoxConfig", "CheckCustWl");
            String checkProduceCode = dictService.getTextByCode("BusiImBoxConfig", "CheckProduceCode");
            String checkProduceBatch = dictService.getTextByCode("BusiImBoxConfig", "CheckProduceBatch");
            String checkProduceStatus = dictService.getTextByCode("BusiImBoxConfig", "CheckProduceStatus");
            String checkProduceDate = dictService.getTextByCode("BusiImBoxConfig", "checkProduceDate");
            if (StringUtils.isBlank(isCheckStackNo)) {
                isCheckStackNo = dictService.getTextByCode("BusiImBoxConfig", "isCheckStackNo");
            }
            for (BusiImBox busiImImport : list) {
                if (StringUtil.isEmpty(busiImImport.getProcode())
                        && StringUtil.isEmpty(busiImImport.getLinkNo())) {
                    return com.base.common.api.vo.Result.error(String.format("T007(01):%s;关联单号和生产单号都为空",index));

                }
                if (index == dataIndexBegin) {
                    type = busiImImport.getType();
                } else if (!StringUtil.equals(type, busiImImport.getType())) {

                    return com.base.common.api.vo.Result.error(String.format("T007(02):%s;此行类型不一致",index));
                }
                if (StringUtil.isEmpty(busiImImport.getFactory())) {
                    return com.base.common.api.vo.Result.error(String.format("T007(03):%s;此行工厂为空",index));
                }
                if (StringUtil.isEmpty(busiImImport.getLgort())) {


                    return com.base.common.api.vo.Result.error(String.format("T007(04):%s;此行库存地点为空",index));
                }

                ConfWhPick one1 = confWhPickService.lambdaQuery().eq(ConfWhPick::getFactory, busiImImport.getFactory()).eq(ConfWhPick::getAddrNo, busiImImport.getLgort()).one();
                if (one1 == null) {
                    return com.base.common.api.vo.Result.error("T007(05):根据工厂和库存地点找不到仓库");
                }

                if (StringUtil.isEmpty(busiImImport.getMaterialCode())) {
                    return com.base.common.api.vo.Result.error(String.format("T007(06):%s;此行物料编码为空",index));
                }
                if (StringUtil.isEmpty(busiImImport.getUnit())) {
                    return com.base.common.api.vo.Result.error(String.format("T007(07):%s;此行物料单位为空",index));
                }
                BaseGoods goods = wmsGoodsUtil.getGoods(busiImImport.getMaterialCode());
                if (goods == null) {
                    return com.base.common.api.vo.Result.error(String.format("T007(08):%s:%s;此行物料在WMS中不存在",index,busiImImport.getMaterialCode()));
                } else {
                    if (!busiImImport.getUnit().equals(goods.getBasicUnit())) {
                        return com.base.common.api.vo.Result.error(String.format("T007(09):%s此行物料单位为%s物料主数据单位为：%s",index,busiImImport.getMaterialCode(),busiImImport.getUnit()));
                    }
                }
                if (StringUtil.isEmpty(busiImImport.getBoxNo())) {
                    return com.base.common.api.vo.Result.error(String.format("T007(10):%s;此行箱码为空",index));
                }
                if (StringUtil.isEmpty(busiImImport.getDrbs())) {
                    return com.base.common.api.vo.Result.error(String.format("T007(11):%s;此行导入标识为空",index));
                }
                if (repeatMapdrbs.get(busiImImport.getDrbs()) != null) {
                    return com.base.common.api.vo.Result.error(String.format("T007(12):%s;此行导入标识重复",index));
                }
                repeatMapdrbs.put(busiImImport.getDrbs(), busiImImport.getDrbs());
                if (!type.contains("tuiliao")) {
                    if (!type.contains("touliao")) {
                        if (!type.contains("tuiku")) {
                            if (!type.contains("gdzt")) {
                                if (StringUtil.isEmpty(boxnos)) {
                                    if (repeatMap.get(busiImImport.getBoxNo()) != null) {
                                        return com.base.common.api.vo.Result.error(String.format("T007(13):%s;此行箱码重复",index));
                                    }
                                }
                            }
                        }
                    }
                }
                if (StringUtil.isEmpty(boxnos)) {
                    repeatMap.put(busiImImport.getBoxNo(), "1");
                }
                if (busiImImport.getBoxNum() == null) {
                    return com.base.common.api.vo.Result.error(String.format("T007(14):%s;此行每箱数量为空",index));
                }
                if (busiImImport.getBoxNum().compareTo(new BigDecimal("0")) <= 0) {
                    return com.base.common.api.vo.Result.error(String.format("T007(15):%s;此行每箱数量要大于等于0",index));
                }
                if (busiImImport.getPdNum() == null) {
                    return com.base.common.api.vo.Result.error(String.format("T007(16):%s;此行盘点数量为空",index));
                }
                if (busiImImport.getPdNum().compareTo(new BigDecimal("0")) <= 0) {
                    return com.base.common.api.vo.Result.error(String.format("T007(17):%s;此行盘点数量要大于等于0",index));
                }
                if (busiImImport.getPdNum().compareTo(busiImImport.getBoxNum()) < 0) {
                    return com.base.common.api.vo.Result.error(String.format("T007(18):%s;此行盘点数量要大于等于箱数量",index));
                }
                if (type.contains("touliao") || type.contains("tuiku")) {
                    String warehouseCode = "test";
                    if (one1 != null) {
                        warehouseCode = one1.getWarehouseCode();
                    }
                    LambdaQueryWrapper<BusiStockWv> qwStore = new LambdaQueryWrapper<>();
                    qwStore.eq(BusiStockWv::getMaterialCode, busiImImport.getMaterialCode());
                    qwStore.eq(BusiStockWv::getWarehouseCode, warehouseCode);
                    qwStore.eq(BusiStockWv::getStackNo, busiImImport.getBoxNo());
                    qwStore.eq(BusiStockWv::getStorageType, "lp");
                    qwStore.gt(BusiStockWv::getStockNum, 0);
                    List<BusiStockWv> liststock = stockWvService.list(qwStore);
                    if (CollectionUtils.isEmpty(liststock)) {
                        return com.base.common.api.vo.Result.error(String.format("T007(19):%s;箱码%s:物料查询不到库存",busiImImport.getBoxNo(),busiImImport.getMaterialCode()));
                    } else {
                        BigDecimal stockNum = liststock.get(0).getStockNum();
                        if (busiImImport.getPdNum().compareTo(stockNum) > 0) {
                            return com.base.common.api.vo.Result.error(String.format("T007(20):%s;此行盘点数量要大于库存数量",index));
                        }
                        if (StringUtil.isEmpty(busiImImport.getBinNo())) {
                            busiImImport.setBinNo(liststock.get(0).getStorageCode());
                        }
                    }
                }
                if (StringUtil.isNotEmpty(type) && type.toLowerCase().contains("ruku")) {
                    // 入库
                    if (type.equalsIgnoreCase("ruku")) {
                        if (custWlMap.get(busiImImport.getMaterialCode()) == null) {
                            List<LwCusWlData> cusWls = cusWlDataService.lambdaQuery().eq(LwCusWlData::getMatnr, busiImImport.getMaterialCode()).list();
                            if (cusWls != null && cusWls.size() > 0) {
                                String kdmat = null;
                                for (LwCusWlData cusWl : cusWls) {
                                    if (StringUtil.isEmpty(cusWl.getKdmat())) {
                                        continue;
                                    }
                                    kdmat = cusWl.getKdmat();
                                }
                                if (StringUtil.isEmpty(kdmat)) {
                                    kdmat = "";
                                }
                                custWlMap.put(busiImImport.getMaterialCode(), kdmat);
                                busiImImport.setAttr5(kdmat);
                            }
                        } else {
                            busiImImport.setAttr5(custWlMap.get(busiImImport.getMaterialCode()));
                        }
                        if ("1".equals(checkCustWl)) {
                            // 校验客户物料
                            if (StringUtil.isEmpty(busiImImport.getAttr5())) {
                                return com.base.common.api.vo.Result.error(String.format("T007(21):%s:此行类型为'ruku',对应客户物料为不存在",index));
                            }
                        }
                    }

                    if ("1".equals(checkProduceCode) && type.equalsIgnoreCase("ruku")) {
                        // 校验生产订单
                        if (StringUtil.isEmpty(busiImImport.getProcode())) {
                            return com.base.common.api.vo.Result.error(String.format("T007(22):%s:此行类型为'ruku',生产订单为空",index));
                        }
                    }
                    if ("1".equals(checkProduceBatch)) {
                        // 校验生产批次
                        if (StringUtil.isEmpty(busiImImport.getCharg())) {
                            return com.base.common.api.vo.Result.error(String.format("T007(23):%s:此行类型为'ruku',生产日期为空",index));
                        }
                        if (busiImImport.getCharg().length() != 13) {
                            return com.base.common.api.vo.Result.error(String.format("T007(24):%s:此行类型为'ruku',生产日期格式有误(YYYYMMDD-LGORT)",index));
                        }
                        String preProcharg = busiImImport.getCharg().substring(0, 8);
                        boolean isDate = StringUtil.isDate(preProcharg);
                        if (!isDate) {
                            return com.base.common.api.vo.Result.error(String.format("T007(25):%s:此行类型为'ruku',生产日期格式有误(YYYYMMDD-LGORT)",index));
                        }
                        String procharg = preProcharg + "-" + busiImImport.getFactory();
                        if (!StringUtil.equals(procharg, busiImImport.getCharg())) {
                            return com.base.common.api.vo.Result.error(String.format("T007(26):%s:此行类型为'ruku',生产日期格式有误(YYYYMMDD-LGORT)",index));
                        }
                    }
                }
                index++;
            }
            index = dataIndexBegin;
            Map<String, BusiWork> workMap = new HashMap<>();
            Map<String, BigDecimal> pdNumMap = new HashMap<>();
            for (BusiImBox busiImImport : list) {

                BusiImBox retdrbs = this.queryBydrbs(busiImImport.getDrbs());
                if (retdrbs != null) {
                    return com.base.common.api.vo.Result.error(String.format("T007(27):%s:此行导入标识已存在:%s",index,busiImImport.getDrbs()));
                }

                if (!"1".equals(isCheckStackNo) ){
                    if ("ruku".equalsIgnoreCase(type) ||  type.equalsIgnoreCase("tuiliao")  || "gdzt".equalsIgnoreCase(type)) {
                        if (StringUtil.isEmpty(boxnos)) {
                            BusiImBox ret = this.queryByBoxNoLinkNoType(busiImImport.getBoxNo(), "", busiImImport.getType());
                            if (ret != null) {
                                return com.base.common.api.vo.Result.error(String.format("T007(28):%s:此行箱码已存在:%s",index,busiImImport.getBoxNo()));
                            }
                            BusiImBox ret2 = this.queryByBoxNoLinkNoType(busiImImport.getBoxNo() + "-1", "", busiImImport.getType());
                            if (ret2 != null) {
                                return com.base.common.api.vo.Result.error(String.format("T007(29):%s:此行箱码已存在:%s",index,busiImImport.getBoxNo()));
                            }
                        }

                    }else if (type.equalsIgnoreCase("jhwtuiliao")){
                        List<BusiStockWv> list1 = stockWvService.getByStackNo(busiImImport.getBoxNo(), null);
                        if (list1 != null && !list1.isEmpty()){
                            BusiStockWv stockWv = list1.get(0);
                            if (!StringUtil.equals(busiImImport.getMaterialCode(),stockWv.getMaterialCode())){
                                return com.base.common.api.vo.Result.error(String.format("T007(30):%s:此行箱码已存在物料不一致:%s",index,busiImImport.getBoxNo(),stockWv.getMaterialCode()));
                            }
                            if (!StringUtil.equals(busiImImport.getSupplierCode(),stockWv.getSupplierCode())){
                                return com.base.common.api.vo.Result.error(String.format("T007(31):%s:此行箱码已存在供应商不一致:%s",index,busiImImport.getBoxNo(),stockWv.getSupplierCode()));
                            }
                            if (!StringUtil.equals(busiImImport.getCharg(),stockWv.getImBatchNo())){
                                return com.base.common.api.vo.Result.error(String.format("T007(32):%s:此行箱码已存在批次号不一致:%s",index,busiImImport.getBoxNo(),stockWv.getImBatchNo()));
                            }
                            if (!StringUtil.equals(busiImImport.getProcharg(),stockWv.getProduceBatchNo())){
                                return com.base.common.api.vo.Result.error(String.format("T007(33):%s:此行箱码已存在生产批次号不一致:%s",index,busiImImport.getBoxNo(),stockWv.getProduceBatchNo()));
                            }
                            if (!StringUtil.equals(busiImImport.getWarehouseCode(),stockWv.getWarehouseCode())){
                                return com.base.common.api.vo.Result.error(String.format("T007(34):%s:此行箱码已存在仓库不一致:%s",index,busiImImport.getBoxNo(),stockWv.getWarehouseCode()));
                            }
                            if (!StringUtil.equals(busiImImport.getAttr3(),stockWv.getUseType())){
                                return com.base.common.api.vo.Result.error(String.format("T007(35):%s:此行箱码已存在库存标识不一致:%s",index,busiImImport.getBoxNo(),stockWv.getUseType()));
                            }
                        }else{
                            BusiImBox ret = this.queryByBoxNoLinkNoType(busiImImport.getBoxNo(), "", busiImImport.getType());
                            if (ret != null) {
                                if (!StringUtil.equals(busiImImport.getMaterialCode(),ret.getMaterialCode())){
                                    return com.base.common.api.vo.Result.error(String.format("T007(36):%s:此行箱码已存在物料不一致:%s",index,busiImImport.getBoxNo(),ret.getMaterialCode()));
                                }
                                if (!StringUtil.equals(busiImImport.getSupplierCode(),ret.getSupplierCode())){
                                    return com.base.common.api.vo.Result.error(String.format("T007(37):%s:此行箱码已存在供应商不一致:%s",index,busiImImport.getBoxNo(),ret.getSupplierCode()));
                                }
                                if (!StringUtil.equals(busiImImport.getCharg(),ret.getCharg())){
                                    return com.base.common.api.vo.Result.error(String.format("T007(38):%s:此行箱码已存在批次号不一致:%s",index,busiImImport.getBoxNo(),ret.getCharg()));
                                }
                                if (!StringUtil.equals(busiImImport.getProcharg(),ret.getProcharg())){
                                    return com.base.common.api.vo.Result.error(String.format("T007(39):%s:此行箱码已存在生产批次号不一致:%s",index,busiImImport.getBoxNo(),ret.getProcharg()));
                                }
                            }
                        }
                    }
                }
                if ("1".equals(checkProduceCode)) {
                    // 校验生产订单
                    if (StringUtil.isNotEmpty(type) && "ruku".equalsIgnoreCase(type)) {
                        // 类型为ruku时,校验工单号与物料是否存在
                        List<BusiWork> busiWorks = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, busiImImport.getProcode())
                                .eq(BusiWork::getWorkGoodsNo, busiImImport.getMaterialCode())
                                .list();
                        if (CollectionUtils.isEmpty(busiWorks)) {
                            return com.base.common.api.vo.Result.error(String.format("T007(40):%s:此行类型为'ruku',生产订单与物料件号在加工表中不存在",index));
                        }

                        try {
                            workMap.put(busiImImport.getProcode(), busiWorks.get(0));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        BigDecimal pdNum = pdNumMap.get(busiImImport.getProcode());
                        if (pdNum == null) {
                            pdNum = BigDecimal.ZERO;
                        }
                        pdNumMap.put(busiImImport.getProcode(), pdNum.add(busiImImport.getPdNum()));
                    }
                }

                if (type.contains("ruku")) {
                    if (StringUtil.isEmpty(boxnos)) {
                        try {
                            BigDecimal stackNum = busiStockService.getSumStockNumByStackNo(null, null, busiImImport.getBoxNo());
                            if (stackNum.compareTo(BigDecimal.ZERO) > 0) {
                                return com.base.common.api.vo.Result.error(String.format("T007(41):%s:箱码数量存在库存",busiImImport.getBoxNo()));
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                }
                index++;
            }
            if ("1".equals(checkProduceCode)) {
                for (String procode : pdNumMap.keySet()) {
                    BigDecimal pdNum = pdNumMap.get(procode);
                    BusiWork busiWork = workMap.get(procode);
                    if (pdNum.compareTo(busiWork.getPlanNum()) > 0) {
                        return com.base.common.api.vo.Result.error(String.format("T007(42):箱码数量大于加工数量:%s",procode));
                    }
                    QueryWrapper<BusiImBox> qw = new QueryWrapper<BusiImBox>();
                    qw.select("sum(pd_num) as pd_num");
                    qw.lambda().eq(BusiImBox::getType, "ruku");
                    qw.lambda().eq(BusiImBox::getProcode, procode);
                    BusiImBox box = busiImBoxMapper.selectOne(qw);
                    if (box != null) {

                        QueryWrapper<BusiImBox> qwtuiku = new QueryWrapper<BusiImBox>();
                        qwtuiku.select("sum(pd_num) as pd_num");
                        qwtuiku.lambda().eq(BusiImBox::getType, "tuiku");
                        qwtuiku.lambda().eq(BusiImBox::getProcode, procode);
                        BusiImBox boxtuiku = busiImBoxMapper.selectOne(qwtuiku);

                        BigDecimal tuikunum = BigDecimal.ZERO;
                        if (boxtuiku != null) {
                            tuikunum = boxtuiku.getPdNum();
                        }

                        if (pdNum.add(box.getPdNum().subtract(tuikunum)).compareTo(busiWork.getPlanNum()) > 0) {
                            return com.base.common.api.vo.Result.error(String.format("T007(43):生产订单对应的箱码数量大于加工数量:%s",procode));
                        }
                    }
                }
            }
            if ("1".equals(checkProduceStatus)) {
                for (BusiImBox busiImImport : list) {
                    BusiWork busiWorks = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, busiImImport.getProcode()).one();
                    if (busiWorks != null) {
                        if (!"未完成".equals(busiWorks.getStatus())) {
                            return com.base.common.api.vo.Result.error(String.format("T007(44):生产订单状态不是未完成:%s",busiImImport.getProcode()));
                        }
                        if ("1".equals(checkProduceDate)) {
                            String nowYYYYMM = DateUtils.getDate("yyyy-MM");
                            String orderYYYYMM = "";
                            try {
                                if (StringUtil.isNotEmpty(busiWorks.getPlanTime())) {
                                    orderYYYYMM = DateUtils.date2Str(busiWorks.getPlanTime(), DateUtils.yyyyMM.get());
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            if (!nowYYYYMM.equals(orderYYYYMM)) {
                                return com.base.common.api.vo.Result.error(String.format("T007(45):%s生产订单开始日期和当前日期不等,或订单未同步:%s,%s",busiImImport.getProcode(),nowYYYYMM,orderYYYYMM));
                            }

                        }
                    }
                }
            }
            String successNum = "";
            for (BusiImBox busiImImport : list) {
                List<BusiImBox> listsave = new ArrayList<>();
                if (StringUtil.isNotEmpty(busiImImport.getLinkNo())) {
                    try {
                        BusiIm byImNo = busiImService.getByImNo(busiImImport.getLinkNo());
                        if (byImNo != null) {
                            busiImImport.setImInfoId(byImNo.getId());
                        }
                    } catch (Exception e) {
                    }
                }
                BusiWork busiwork = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, busiImImport.getProcode()).one();
                try {
                    if ("ruku".equals(busiImImport.getType())) {
                    } else if ("touliao".equals(busiImImport.getType())) {
                        if (StringUtil.isNotEmpty(busiImImport.getRsnum())) {
                            busiImImport.setLineLinkItemNo(busiImImport.getRsnum() + busiImImport.getRspos());
                        }
                    } else if ("tuiliao".equals(busiImImport.getType())) {
                        if (StringUtil.isNotEmpty(busiImImport.getRsnum())) {
                            if (StringUtil.isEmpty(busiImImport.getRspos())) {
                                busiImImport.setRspos(busiwork.getAttr4());
                            }
                            busiImImport.setLineLinkItemNo(busiImImport.getRsnum() + busiImImport.getRspos());
                        }
                    } else if ("gdzt".equals(busiImImport.getType())) {
                        if (StringUtil.isNotEmpty(busiImImport.getRsnum())) {
                            if (StringUtil.isEmpty(busiImImport.getRspos())) {
                                busiImImport.setRspos(busiwork.getAttr4());
                            }
                            busiImImport.setLineLinkItemNo(busiImImport.getRsnum() + busiImImport.getRspos());
                        }
                    }
                    if (StringUtil.isEmpty(busiImImport.getLinkNo())) {
                        busiImImport.setLineLinkItemNo(busiImImport.getRsnum() + busiImImport.getRspos());
                    }
                } catch (Exception e) {
                }
                if (busiImImport.getPdNum() != null) {
                    // 计划数量
                    // 取装箱余数
                    // 总数减去余数，将余数放到最后一箱
                    // 总数除以每箱数量得出总箱数开始循环
                    // 整箱数
                    int zxtotalBox = busiImImport.getPdNum().divide(busiImImport.getBoxNum(), 6, RoundingMode.DOWN).intValue();
                    // 整箱总数
                    BigDecimal zongshu = busiImImport.getBoxNum().multiply(new BigDecimal(zxtotalBox));
                    // 非整箱余数
                    BigDecimal ysbig = new BigDecimal("0");
                    if (busiImImport.getPdNum().compareTo(zongshu) > 0) {
                        ysbig = busiImImport.getPdNum().remainder(zongshu);
                    }
                    // 总箱数
                    int totalBox = zxtotalBox;
                    if (ysbig.compareTo(new BigDecimal("0")) > 0) {
                        totalBox = totalBox + 1;
                    }
                    for (int k = 1; k <= zxtotalBox; k++) {
                        // 开始生成箱标实体
                        BusiImBox box = new BusiImBox();
                        BeanUtils.copyProperties(busiImImport, box);
                        if (!(zxtotalBox == 1 && totalBox == 1)) {
                            box.setBoxNum(busiImImport.getBoxNum());
                            box.setPdNum(busiImImport.getBoxNum());
                            box.setBoxNo(busiImImport.getBoxNo() + "-" + k);
                            if (StringUtil.isNotEmpty(boxnos)) {
                                box.setBoxNo(boxnoarray[k - 1]);
                                box.setBinNo(getBinNo(box.getBoxNo(), box.getWarehouseCode()));
                            }
                            box.setDrbs(box.getDrbs() + "-" + k);
                            box.setAssboxno(busiImImport.getAssboxno());
                            String xiangma = k + "/" + totalBox;
                            box.setAttr1(xiangma);
                        }
                        if (zxtotalBox == 1 && totalBox == 1) {
                            if (StringUtil.isNotEmpty(boxnos)) {
                                box.setBoxNo(boxnoarray[0]);
                                box.setBinNo(getBinNo(box.getBoxNo(), box.getWarehouseCode()));
                            }
                            box.setAssboxno(busiImImport.getAssboxno());
                            box.setAttr1(busiImImport.getAttr1());
                        }
                        box.setAttr2(CommonConstantLW.TASK_STATUS_YWC_EN);
                        if (StringUtil.isEmpty(box.getLinkNo())) {
                            box.setLinkNo(busiImImport.getLinkNo());
                            box.setProcode(busiImImport.getProcode());
                        }
                        busiImBoxMapper.insert(box);
                        listsave.add(box);
                    }
                    if (ysbig.compareTo(new BigDecimal("0")) > 0) {
                        // 开始生成箱标实体
                        BusiImBox box = new BusiImBox();
                        BeanUtils.copyProperties(busiImImport, box);
                        ysbig = ysbig.setScale(2, RoundingMode.UP);
                        box.setBoxNum(ysbig);
                        box.setPdNum(ysbig);
                        String xiangma = totalBox + "/" + totalBox;
                        box.setAttr1(xiangma);
                        box.setAttr2(CommonConstantLW.TASK_STATUS_YWC_EN);
                        if (StringUtil.isEmpty(box.getLinkNo())) {
                            box.setLinkNo(busiImImport.getLinkNo());
                            box.setProcode(busiImImport.getProcode());
                        }
                        if (StringUtil.isNotEmpty(boxnos)) {
                            box.setBoxNo(boxnoarray[totalBox - 1]);
                            box.setBinNo(getBinNo(box.getBoxNo(), box.getWarehouseCode()));
                        }
                        busiImBoxMapper.insert(box);
                        listsave.add(box);
                    }

                    if (type.contains("ruku")) {//入库 工位退料生产上架任务
                        this.generateStockByBox(listsave, BUSI_STATUS_ONE, type, shengjuruku);
                    } else if (type.contains("touliao") || type.contains("tuiku")) {
                        this.generateStockfkByBox(listsave, BUSI_STATUS_ONE);
                    } else if (type.contains("tuiliao")) {//直接上架
                        this.generateStockByBox(listsave, BUSI_STATUS_ZERO, type, shengjuruku);
                    } else if (type.contains("gdzt")) {//直接上架
                        this.generateStockByBox(listsave, BUSI_STATUS_ZERO, type, shengjuruku);
                    }
                    for (BusiImBox busiImBox : listsave) {
                        if (StringUtil.isNotEmpty(successNum)) {
                            successNum = successNum + "," + busiImBox.getBoxNo();
                        } else {
                            successNum = busiImBox.getBoxNo();
                        }
                    }
                }
            }

            return com.base.common.api.vo.Result.OK(successNum);
        } catch (Exception e) {
            e.printStackTrace();
            return com.base.common.api.vo.Result.error(String.format("T007(46):文件导入失败:%s",e.getMessage()));
        }
    }

    private String getBinNo(String containerNo, String whNO) {
        String rets = "";
        BaseContainer baseContainerByStackNo = wmsContainerUtil.getBaseContainerByStackNo(containerNo);
        if (baseContainerByStackNo != null) {
            String bins = baseContainerByStackNo.getStorageArea();
            if (StringUtil.isNotEmpty(bins)) {
                String[] split = bins.split(",");
                for (String s : split) {
                    BaseBin bin = binService.getByBinNoOrRfid(s);
                    if (bin.getWarehouseCode().equals(whNO)) {
                        rets = bin.getBinNo();
                        break;
                    }
                }
            }
        }
        return rets;
    }

    public BusiImBox queryByBoxNoLinkNoType(String boxNo, String linkNo, String Type) {
        QueryWrapper<BusiImBox> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("box_no", boxNo);
        if (StringUtil.isNotEmpty(linkNo)) {
            queryWrapper.eq("link_no", linkNo);
        }
        if (StringUtil.isNotEmpty(Type)) {
            queryWrapper.eq("type", Type);
        }
        queryWrapper.orderByDesc("create_time");
        List<BusiImBox> list = busiImBoxMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        } else {
            return list.get(0);
        }
    }

    public BusiImBox queryBydrbs(String drbs) {
        QueryWrapper<BusiImBox> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("drbs", drbs);
        List<BusiImBox> list = busiImBoxMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        } else {
            return list.get(0);
        }
    }

    public void generateStockByBox(List<BusiImBox> list, String isShangjia, String type, String shengjuruku) {
        String autotouliao = dictService.getTextByCode("BusiImBoxConfig", "autotouliao");
        String autoyiku9999 = dictService.getTextByCode("BusiImBoxConfig", "autoyiku9999");

        List<BusiStock> busiStockList = new ArrayList<>();
        List<BusiTaskIm> busiTaskImList = new ArrayList<>();
        int i = 10;
        long start = System.currentTimeMillis();
        log.info("箱码生成库存开始时间:" + start + "执行操作" + type + "执行数量:" + list.size());
        for (BusiImBox box : list) {
            //删除的箱码不执行下面的操作
            if (StringUtil.isNotEmpty(box.getLoekz())) {
                continue;
            }
            ConfWhPick confWhPick = confWhPickService.getByFactoryNoAndAddrNo(box.getFactory(), box.getLgort());
            String supplierCode = box.getAttr4();
            if (StringUtils.isBlank(supplierCode)) {
                supplierCode = box.getSupplierCode();
            }
            box.setLinkType(type);
            BaseSupply supply = null;
            if (StringUtil.isNotEmpty(supplierCode)) {
                supply = supplyService.getBySuplyCode(supplierCode);
            }
            BusiStock stock = new BusiStock();
            stock.setAttr2(box.getAssboxno());
            stock.setMaterialCode(box.getMaterialCode());
            stock.setMaterialName(box.getMaterialName());
            stock.setIsXuni(0);
            stock.setStockNum(box.getBoxNum());
            stock.setUseableNum(box.getBoxNum());
            stock.setOccupyNum(new BigDecimal("0"));
            stock.setBinv(box.getBinv());
            if (StringUtil.isEmpty(box.getCharg())) {
                stock.setImBatchNo(DateUtils.getDate("yyyy-MM-dd"));
            } else {
                stock.setImBatchNo(box.getCharg());
            }
            stock.setProduceBatchNo(box.getProcharg());
            stock.setUnit(box.getUnit());
            stock.setStorageType(STOCK_STATUS_LP);
            String useType = "";
            if (StringUtil.isNotEmpty(box.getAttr3())) {
                useType = box.getAttr3();
            }
            stock.setUseType(useType);
            stock.setStackNo(box.getBoxNo());
            if (supply != null) {
                stock.setSupplierCode(supply.getSupplyNo());
                stock.setSupplierName(supply.getSupplyZhName());
            } else {
                stock.setSupplierCode(supplierCode);
            }
//            stock.setStorTypeNo("");
//            stock.setStorTypeName("");
            stock.setImNo(box.getLinkNo());
            if (confWhPick != null) {
                stock.setWarehouseCode(confWhPick.getWarehouseCode());
            }
            stock.setFxFlag("");
            if(StringUtil.isNotEmpty(box.getRkrq())){
                stock.setImDate(box.getRkrq());
            }else{
                stock.setImDate(DateUtils.date2Str(new Date(), DateUtils.date_sdf.get()));
            }
            stock.setServiceCode("");
            stock.setServiceType("");
            stock.setCompleteNum(new BigDecimal("0"));
            stock.setTarStackNo("");
            stock.setTarStorage("");
            stock.setDjqx("");
            stock.setBarCode("");
            stock.setOmsOrderid("");
            String binNo = "";
            if (StringUtil.isNotEmpty(box.getBinNo())) {
                BaseBin byBinNoOrRfid = baseBinService.getByBinNoOrRfid(box.getBinNo());
                if (byBinNoOrRfid != null) {
                    binNo = byBinNoOrRfid.getBinNo();
                    stock.setStorageCode(binNo);
                    stock.setStorTypeNo(byBinNoOrRfid.getGoodsStorTypeNo());
                    ConfStorType storType = wmsRedisUtil.queryStorType(byBinNoOrRfid.getGoodsStorTypeNo(), byBinNoOrRfid.getWarehouseCode());
                    if (storType != null) {
                        stock.setStorTypeName(storType.getStorTypeName());
                    }
                }
            }
            if ((type.contains("tuiliao") || type.contains("gdzt")) && confWhPick != null && StringUtil.isEmpty(binNo)) {
                QueryWrapper<BaseBin> qwBin = new QueryWrapper<>();
                qwBin.select(" TOP 1 * ");
                qwBin.eq("warehouse_code", confWhPick.getWarehouseCode());
                List<BaseBin> listbin = binService.list(qwBin);
                if (listbin != null && listbin.size() > 0) {
                    BaseBin bin = listbin.get(0);
                    binNo = bin.getBinNo();
                    stock.setStorageCode(binNo);
                    stock.setStorTypeNo(bin.getGoodsStorTypeNo());
                    ConfStorType storType = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
                    if (storType != null) {
                        stock.setStorTypeName(storType.getStorTypeName());
                    }
                }
            }

            String stockNo = WmsStockUtil.getUniqueNo(stock);
            if (StringUtils.isNotBlank(box.getTempField1())) {
                stock.setImDate(box.getRkrq());
                stock.setUniqueNo(box.getTempField1());
                stock.setSupplierCode(box.getSupplierCode());
                stock.setSupplierName(box.getSupplierName());
            }else {
                stock.setUniqueNo(stockNo);
            }
            busiStockList.add(stock);
//            if (BUSI_STATUS_ONE.equals(isShangjia)) {
            long start4 = System.currentTimeMillis();
            log.info("生成一条任务时间:" + start4 + " 箱码生成库存开始时间:" + start + "执行操作" + type);
            BusiTaskIm taskIm = taskImService.generateShangjiaByBox(stock, box.getLineLinkItemNo());
            long end4 = System.currentTimeMillis();
            log.info("生成一条任务耗时:" + (end4 - start4) + " 开始时间:" + start4 + "执行操作" + type);
            taskIm.setAttr4(stock.getUniqueNo());
            taskIm.setApproUser(type);
            taskIm.setLinkType(type);
            busiTaskImList.add(taskIm);
            i += 10;
//            }
        }
        long end = System.currentTimeMillis();
        log.info("箱码生成库存耗时:" + (end - start) + " 开始时间:" + start + "执行操作" + type + "执行数量:" + list.size());
        // 保存单据类型
//        busiBoxService.updateBatchById(list);
        busiStockService.saveBatch(busiStockList);
        if (BUSI_STATUS_ONE.equals(isShangjia)) {
            taskImService.saveBatch(busiTaskImList);
        } else {
            long start6 = System.currentTimeMillis();
            log.info("直接扣掉库存开始时间:" + start6 + " 箱码生成库存时间:" + start + "执行操作" + type);
            //直接扣掉库存
            List<BusiTaskImHis> saveTaskHis = new ArrayList<>();
            for (BusiTaskIm busiTaskIm : busiTaskImList) {
                busiTaskIm.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                busiTaskIm.setApproUser(type);
                busiTaskIm.setTaskType(type);

                BusiTaskImHis taskImHis = new BusiTaskImHis();
                BeanUtils.copyProperties(busiTaskIm, taskImHis);
                taskImHis.setId(null);
                taskImHis.setCreateBy(null);
                taskImHis.setCreateTime(null);
                taskImHis.setUpdateBy(null);
                taskImHis.setUpdateTime(null);
                taskImHis.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                saveTaskHis.add(taskImHis);
            }
            taskImService.saveBatch(busiTaskImList);
            taskImHisService.saveBatch(saveTaskHis);
            long end6 = System.currentTimeMillis();
            log.info("直接扣掉库存耗时:" + (end6 - start6) + " 开始时间:" + start6 + "执行操作" + type);
        }
        if ("1".equals(autoyiku9999) && "ruku".equals(type) && "1".equals(shengjuruku)) {
            this.yiku9999(list, type);
        }
        long start1 = System.currentTimeMillis();
        log.info("箱码完成上架任务开始时间:" + start1 + "执行操作" + type);
        this.shangjia(list, isShangjia, type);
        long end1 = System.currentTimeMillis();
        log.info("箱码完成上架任务耗时:" + (end1 - start1) + " 开始时间:" + start1 + "执行操作" + type);
        if ("1".equals(autotouliao)) {
            Subject subject = SecurityUtils.getSubject();
            LoginUser login = (LoginUser) subject.getPrincipal();
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        ThreadContext.bind(subject);
                        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
                        String username = loginUser.getUsername();
                        if (list != null && !list.isEmpty()) {
                            BusiImBox busiImBox = list.get(0);
                            log.info("touliao757执行关联单号:"+busiImBox.getLinkNo()+"_"+busiImBox.getBoxNo()+" 主线程获取登录人:"+login.getUsername()+" 子线程获取登录人:"+username);
                        }
                        touliao(list, type);
                    } catch (Exception e) {
                        log.info("touliao方法错误",e);
                    }
                }
            });
        }
    }

    private void shangjia(List<BusiImBox> list, String isShangjia, String type) {
        if (list == null || list.size() == 0) {
            return;
        }
        if (!BUSI_STATUS_ONE.equals(isShangjia)) {
            return;
        }
        if (!"ruku".equals(type)) {
            return;
        }
        String binNo = list.get(0).getBinNo();
        if (StringUtil.isEmpty(binNo)) {
            return;
        }
        BaseBin baseBin = baseBinService.getByBinNoOrRfid(binNo);
        if (baseBin == null) {
            // 目标仓位不存在
            return;
        }
        StringBuffer stackNos = new StringBuffer();
        for (BusiImBox box : list) {
            stackNos.append(box.getBoxNo() + ",");
        }
        stackNos.setLength(stackNos.length() - 1);
        ApiEntity apiEntity = new ApiEntity();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        apiEntity.setUserNO(loginUser.getWorkNo());
        apiEntity.setQuery03(binNo); // 目标仓位
        apiEntity.setQuery27(stackNos.toString()); // 箱号
        apiEntity.setQuery30(CommonConstantLW.TASK_JIANYAN_QR); // 确认
        apiEntity.setListType(CommonConstantLW.TASK_TYPE_SHANGJIA); // 上架
        try {
            lwWmsCheckUtil.shangjia(apiEntity);
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }


    private void touliao(List<BusiImBox> list, String type) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        if (!"ruku".equals(type)) {
            return;
        }
        List<BusiImBox> listnew = new ArrayList<>();
        for (BusiImBox busiImBox : list) {
            if (StringUtil.isNotEmpty(busiImBox.getLoekz()) || StringUtil.isEmpty(busiImBox.getProcode())) {
                continue;
            }
            listnew.add(busiImBox);
        }
        if (!CollectionUtils.isEmpty(listnew)) {
            Map<String, List<BusiImBox>> collect = listnew.stream().collect(Collectors.groupingBy(item -> item.getProcode()));
            for (Map.Entry<String, List<BusiImBox>> mentry : collect.entrySet()) {
                List<BusiImBox> value1 = mentry.getValue();
                List<String> stackNos = new ArrayList<>();
                for (BusiImBox busiImBox : value1) {
                    String newstack = busiImBox.getBoxNo();
                    stackNos.add(newstack);
                }
                String boxNoS = String.join(",", stackNos);
                BusiImBox info = value1.get(0);
                String proCode = info.getProcode();
                BigDecimal menge = value1.stream().map(item -> item.getBoxNum()).reduce(BigDecimal.ZERO, BigDecimal::add);
                busiWorkService.copyMain(proCode, menge, boxNoS, "扣料工单", boxNoS);

            }
        }
    }

    private void yiku9999(List<BusiImBox> list, String type) {
        if (list == null || list.size() == 0) {
            return;
        }
        if (!"ruku".equals(type)) {
            return;
        }
        for (BusiImBox busiImBox : list) {
            String oldstackNo = busiImBox.getBoxNo();
            busiTaskYikuService.addZTyiku(oldstackNo, "", "chaibaozt", "");
        }
    }

    public void generateStockfkByBox(List<BusiImBox> list, String isXiajia) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
        }
        if (login == null) {
            login = new LoginUser();
            login.setWorkNo(USER_DATA_AUTH_ADMIN);
            login.setUsername(USER_DATA_AUTH_ADMIN);
        }
        for (BusiImBox box : list) {
            //扣掉库存  根据箱号，储位，或者工厂库存地点。
            String binNo = box.getBinNo();
            String warehouseCode = "test";
            String boxNo = box.getBoxNo();
            String materialCode = box.getMaterialCode();
            String factory = box.getFactory();
            String lgort = box.getLgort();
            LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getFactory, factory);
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getAddrNo, lgort);
            ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
            if (one != null) {
                warehouseCode = one.getWarehouseCode();
            }
            if (StringUtil.isEmpty(binNo)) {
                QueryWrapper<BaseBin> qwBin = new QueryWrapper<>();
                qwBin.select(" TOP 1 * ");
                qwBin.eq("warehouse_code", warehouseCode);
                List<BaseBin> listbin = binService.list(qwBin);
                if (!CollectionUtils.isEmpty(listbin)) {
                    BaseBin bin = listbin.get(0);
                    binNo = bin.getBinNo();
                }
            }
            LambdaQueryWrapper<BusiStockWv> qwStore = new LambdaQueryWrapper<>();
            qwStore.eq(BusiStockWv::getMaterialCode, materialCode);
            qwStore.eq(BusiStockWv::getWarehouseCode, warehouseCode);
            qwStore.eq(BusiStockWv::getStackNo, boxNo);
            qwStore.eq(BusiStockWv::getStorageType, "lp");
            qwStore.gt(BusiStockWv::getStockNum, 0);
            List<BusiStockWv> liststock = stockWvService.list(qwStore);
            if (!CollectionUtils.isEmpty(liststock)) {
                // 扣减库存
                BigDecimal stocknum = liststock.get(0).getStockNum();
                BigDecimal tasknum = box.getBoxNum();
                if (stocknum.compareTo(tasknum) <= 0) {
                    tasknum = stocknum;
                }
                busiStockService.saveFkc(liststock.get(0), tasknum, null);
                BusiTaskImHis busiTaskImHis = new BusiTaskImHis();
                busiTaskImHis.setTaskNo(box.getId());
                busiTaskImHis.setOperTime(new Date());
                busiTaskImHis.setOperUser(login.getWorkNo());
                busiTaskImHis.setLinkNo(box.getLinkNo());
                busiTaskImHis.setLinkLineItemNo(box.getLineLinkItemNo());
                busiTaskImHis.setApproUser(box.getType());
                busiTaskImHis.setTaskType(box.getType());
                busiTaskImHis.setLinkType(box.getType());
                busiTaskImHis.setTaskNum(tasknum);
                busiTaskImHis.setCompleteNum(tasknum);
                busiTaskImHis.setMaterialCode(box.getMaterialCode());
                busiTaskImHis.setMaterialName(box.getMaterialName());
                busiTaskImHis.setStackNo(box.getBoxNo());
                busiTaskImHis.setTaskUnit(box.getUnit());
                busiTaskImHis.setSourceStorage(binNo);
                busiTaskImHis.setWarehouseCode(warehouseCode);
                busiTaskImHis.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                busiTaskImHis.setImBatchNo(box.getCharg());
                busiTaskImHis.setProduceBatchNo(box.getProcharg());
                busiTaskImHis.setSourceType(box.getType());
                busiTaskImHis.setSupplierCode(box.getSupplierCode());
                busiTaskImHis.setSupplierName(box.getSupplierName());
                if (StringUtil.isNotEmpty(box.getAttr3())) {
                    busiTaskImHis.setUseType(box.getAttr3());
                    busiTaskImHis.setImGoodsType(box.getAttr3());
                } else {
                    busiTaskImHis.setUseType(liststock.get(0).getUseType());
                    busiTaskImHis.setImGoodsType(liststock.get(0).getUseType());
                }
                taskImHisService.save(busiTaskImHis);
            } else {
                throw new JeecgBootException(String.format("T007(47):%s:箱码%s:物料查询不到库存",boxNo,materialCode));
            }
        }
    }

    public BusiStockWv queryStockByBoxNo(String boxNo) {
        List<BusiStockWv> list = stockWvService.getListByStackNo(boxNo);
        BusiStockWv stockWv = null;
        if (list != null && !list.isEmpty()) {
            stockWv = list.get(0);
        }
        return stockWv;
    }
}
