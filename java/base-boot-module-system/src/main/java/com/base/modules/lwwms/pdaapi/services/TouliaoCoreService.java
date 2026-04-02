package com.base.modules.lwwms.pdaapi.services;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.entity.BusiWork;
import com.base.modules.wms.busi.entity.BusiWorkInfo;
import com.base.modules.wms.busi.service.IBusiWorkInfoService;
import com.base.modules.wms.busi.service.IBusiWorkService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.util.WmsBusiboxUtil;
import lombok.extern.slf4j.Slf4j;
import com.base.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 投料核心服务
 *
 * 功能描述：仓库投料业务逻辑
 * - 验证工单和物料匹配
 * - 查询库存信息
 * - 获取工厂和库位配置
 * - 生成投料箱数据并导入
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class TouliaoCoreService {

    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private IBusiWorkInfoService workInfoService;

    @Autowired
    private IBusiWorkService busiWorkService;

    @Autowired
    private IConfWhPickService confWhPickService;

    @Autowired
    private ISysDictService dictService;

    @Autowired
    private WmsBusiboxUtil wmsBusiboxUtil;

    // 常量定义
    private static final String TYPE_TOULIAO = "touliao";
    private static final String TYPE_JHWTOULIAO = "jhwtouliao";
    private static final String CHECK_PRODUCTION_DEFAULT = "true";

    /**
     * 投料方法
     */
    public void touliao(ApiEntity apiEntity) {
        String procode = apiEntity.getQuery01();
        String boxno = apiEntity.getQuery02();
        String num = apiEntity.getQuery06();

        log.info("开始投料：workOrderNo={}, boxNo={}, qty={}", procode, boxno, num);

        try {
            // 1. 查询库存信息
            BusiStockWv stockWv = queryStockByBoxNo(boxno);
            if (stockWv == null) {
                throw new JeecgBootException("T001(119):未找到库存信息");
            }

            // 2. 验证工单和物料匹配，获取预留信息
            TouLiaoContext context = validateWorkOrderAndMaterial(procode, stockWv);

            // 3. 获取工厂和库位配置
            WarehouseConfig whConfig = getWarehouseConfig(stockWv.getWarehouseCode());

            // 4. 构建投料箱对象
            BusiImBox touliaoBox = buildTouliaoBox(apiEntity, stockWv, context, whConfig);

            // 5. 导入投料箱数据
            importTouliaoBox(touliaoBox);

            log.info("投料完成：workOrderNo={}, boxNo={}", procode, boxno);
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("投料失败", e);
            throw new JeecgBootException("T001(120):投料失败！" + e.getMessage());
        }
    }

    // ==================== 核心业务方法 ====================

    /**
     * 根据箱号查询库存
     */
    private BusiStockWv queryStockByBoxNo(String boxno) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, boxno);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);

        List<BusiStockWv> list = busiStockWvService.list(qwStockWv);

        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    /**
     * 验证工单和物料匹配
     */
    private TouLiaoContext validateWorkOrderAndMaterial(String procode, BusiStockWv stockWv) {
        TouLiaoContext context = new TouLiaoContext();
        context.setRspos("");
        context.setRsnum("");
        context.setType(TYPE_TOULIAO);

        try {
            // 1. 查询工单信息
            LambdaQueryWrapper<BusiWorkInfo> qwWorkInfo = new LambdaQueryWrapper<>();
            qwWorkInfo.eq(BusiWorkInfo::getWorkNo, procode);
            qwWorkInfo.eq(BusiWorkInfo::getMaterialCode, stockWv.getMaterialCode());
            BusiWorkInfo workInfo = workInfoService.getOne(qwWorkInfo);

            if (workInfo != null) {
                // 2. 工单匹配成功，获取预留信息
                BusiWork busiWork = busiWorkService.lambdaQuery()
                        .eq(BusiWork::getWorkNo, procode)
                        .one();

                if (busiWork != null) {
                    context.setRsnum(busiWork.getAttr4());
                    context.setRspos(workInfo.getAttr2());
                }
                log.debug("工单物料匹配成功：workOrderNo={}, materialCode={}", procode, stockWv.getMaterialCode());
            } else {
                // 3. 工单物料不匹配，检查配置
                String isCheckGoodsNo = "";
                try {
                    isCheckGoodsNo = dictService.getTextByCode("isWorkGoodsNoCheck", "isCheckGoodsNo");
                } catch (Exception e) {
                    log.warn("获取字典配置失败，使用默认检查模式");
                    isCheckGoodsNo = CHECK_PRODUCTION_DEFAULT;
                }

                if (!CHECK_PRODUCTION_DEFAULT.equals(isCheckGoodsNo)) {
                    context.setType(TYPE_JHWTOULIAO);
                    log.warn("工单物料不匹配，配置为不检查，设置为计划外投料：workOrderNo={}", procode);
                } else {
                    throw new JeecgBootException("T001(117):扫描箱码物料与工单不符！");
                }
            }
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("验证工单和物料失败", e);
            throw new JeecgBootException("T001(118):验证工单物料失败");
        }

        return context;
    }

    /**
     * 获取仓库配置（工厂和库位）
     */
    private WarehouseConfig getWarehouseConfig(String warehouseCode) {
        WarehouseConfig config = new WarehouseConfig();
        config.setFactory("");
        config.setLgort("");

        try {
            ConfWhPick confWhPick = confWhPickService.lambdaQuery()
                    .eq(ConfWhPick::getWarehouseCode, warehouseCode)
                    .one();

            if (confWhPick != null) {
                config.setFactory(confWhPick.getFactory());
                config.setLgort(confWhPick.getAddrNo());
                log.debug("找到仓库配置：warehouseCode={}, factory={}, addrNo={}",
                        warehouseCode, confWhPick.getFactory(), confWhPick.getAddrNo());
            } else {
                log.warn("未找到仓库配置：warehouseCode={}", warehouseCode);
            }
        } catch (Exception e) {
            log.error("获取仓库配置失败", e);
        }

        return config;
    }

    /**
     * 构建投料箱对象
     */
    private BusiImBox buildTouliaoBox(ApiEntity apiEntity, BusiStockWv stockWv,
                                      TouLiaoContext context, WarehouseConfig whConfig) {
        BusiImBox touliaoBox = new BusiImBox();

        touliaoBox.setProcode(apiEntity.getQuery01());
        touliaoBox.setLinkNo(apiEntity.getQuery01() + System.currentTimeMillis());
        touliaoBox.setBoxNum(new BigDecimal(apiEntity.getQuery06()));
        touliaoBox.setMaterialCode(stockWv.getMaterialCode());
        touliaoBox.setMaterialName(stockWv.getMaterialName());

        touliaoBox.setProcharg(stockWv.getProduceBatchNo());
        touliaoBox.setCharg(stockWv.getImBatchNo());

        touliaoBox.setUnit(stockWv.getUnit());
        touliaoBox.setType(context.getType());

        touliaoBox.setFactory(whConfig.getFactory());
        touliaoBox.setLgort(whConfig.getLgort());

        touliaoBox.setRsnum(context.getRsnum());
        touliaoBox.setRspos(context.getRspos());

        touliaoBox.setSupplierCode(stockWv.getSupplierCode());
        touliaoBox.setSupplierName(stockWv.getSupplierName());

        touliaoBox.setPdNum(new BigDecimal(apiEntity.getQuery06()));
        touliaoBox.setBoxNo(apiEntity.getQuery02());
        touliaoBox.setDrbs(System.currentTimeMillis() + apiEntity.getQuery02());

        log.debug("构建投料箱完成：boxNo={}, materialCode={}, type={}",
                touliaoBox.getBoxNo(), touliaoBox.getMaterialCode(), touliaoBox.getType());

        return touliaoBox;
    }

    /**
     * 导入投料箱数据
     */
    private void importTouliaoBox(BusiImBox touliaoBox) {
        List<BusiImBox> list = new ArrayList<>();
        list.add(touliaoBox);

        Result<?> result = wmsBusiboxUtil.importBox(list, "", "");

        if (200 != result.getCode()) {
            throw new JeecgBootException(result.getMessage());
        }

        log.info("投料箱导入成功：boxNo={}", touliaoBox.getBoxNo());
    }

    // ==================== 内部类 ====================

    /**
     * 投料上下文信息
     */
    private static class TouLiaoContext {
        private String rspos;
        private String rsnum;
        private String type;

        public String getRspos() {
            return rspos;
        }

        public void setRspos(String rspos) {
            this.rspos = rspos;
        }

        public String getRsnum() {
            return rsnum;
        }

        public void setRsnum(String rsnum) {
            this.rsnum = rsnum;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }
    }

    /**
     * 仓库配置信息
     */
    private static class WarehouseConfig {
        private String factory;
        private String lgort;

        public String getFactory() {
            return factory;
        }

        public void setFactory(String factory) {
            this.factory = factory;
        }

        public String getLgort() {
            return lgort;
        }

        public void setLgort(String lgort) {
            this.lgort = lgort;
        }
    }
}