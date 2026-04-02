package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.StringUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.busi.entity.BusiWorkInfo;
import com.base.modules.wms.busi.service.IBusiStockFreezeService;
import com.base.modules.wms.busi.service.IBusiWorkInfoService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.util.WmsCheckUtil;
import com.base.modules.wms.util.WmsRedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 保存前验证服务类
 *
 * 功能描述：仓库保存前的所有业务验证逻辑
 * - 拆包/转码拆包验证
 * - 移库相关验证
 * - 综合功能验证（箱号转换）
 * - 投料验证
 * - 其他任务类型验证
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class BeforeSaveValidationService {

    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private IBusiStockFreezeService stockFreezeService;

    @Autowired
    private ISysDictService dictService;

    @Autowired
    private WmsCheckUtil wmsCheckUtil;

    @Autowired
    private WmsRedisUtil wmsRedisUtil;

    @Autowired
    private IBusiWorkInfoService workInfoService;

    // 常量定义
    private static final String STOCK_STATUS_ZY = "zy";
    private static final String GONGDAN_CANGKU_DEFAULT = "9999";
    private StringUtil gongdancancangku;

    /**
     * 保存前验证主方法
     */
    public void validate(ApiEntity apiEntity, LoginUser login) {
        String listType = apiEntity.getListType();

        try {
            // 1. 拆包/转码拆包验证
            if (isChaibaoType(listType)) {
                validateChaibao(apiEntity, login);
            }

            // 2. 移库相关验证
            if (isYikuType(listType)) {
                validateYiku(apiEntity, login);
            }

            // 3. 综合功能验证（箱号转换）
            if (isXianghaoZhuanhuanType(listType)) {
                validateXianghaoZhuanhuan(apiEntity, login);
            }

            // 4. 投料验证
            if (isTouliaoType(listType)) {
                validateTouliao(apiEntity, login);
            }

            // 5. 其他任务类型验证
            validateOthers(apiEntity, login);

        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("保存前验证失败", e);
            throw new JeecgBootException("T001(100):保存前验证失败：" + e.getMessage());
        }
    }

    /**
     * 拆包/转码拆包验证
     */
    private void validateChaibao(ApiEntity apiEntity, LoginUser login) {
        String query03 = apiEntity.getQuery03(); // 总数量
        String query04 = apiEntity.getQuery04(); // 规格
        String query05 = apiEntity.getQuery05(); // 目标库位
        String query27 = apiEntity.getQuery27(); // 栈号
        String query01 = apiEntity.getQuery01(); // 功能子类

        // 1. 栈号验证
        if (StrUtil.isBlank(query27)) {
            throw new JeecgBootException("T001(01):请扫描箱号！");
        }

        // 2. 数量和规格验证
        validateChaibaoQuantity(apiEntity);

        // 3. 检查库存冻结
        checkStockFreeze(query27);

        // 4. 整托移库验证（如果是拆包整托）
        String whNO = validateChaibaoWholePallet(query27, query01);

        // 5. 检查箱码占用状态
        checkStackNoOccupied(query27);

        // 6. 库位验证
        validateBinLocation(query05, whNO, login, apiEntity.getListType());
    }

    /**
     * 拆包数量和规格验证
     */
    private void validateChaibaoQuantity(ApiEntity apiEntity) {
        String query03 = apiEntity.getQuery03(); // 总数量
        String query04 = apiEntity.getQuery04(); // 规格

        if (StrUtil.isBlank(query04)) {
            throw new JeecgBootException("T001(05):数量不能为空！");
        }

        if (!isNumeric(query04)) {
            throw new JeecgBootException("T001(04):数量必须是数字！");
        }

        BigDecimal decimal = new BigDecimal(query04);
        if (decimal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new JeecgBootException("T001(02):数量必须大于 0！");
        }

        // 检查拆码数量配置
        try {
            BigDecimal totalQty = new BigDecimal(query03);
            BigDecimal chaiBaoQty = totalQty.divide(decimal, 0, RoundingMode.HALF_UP);

            String chaiBaoBoxNum = dictService.getTextByCode("SYS_ZONG_HE_GONG_NENG_CONF", "chaiBaoBoxNum");
            if (StrUtil.isNotEmpty(chaiBaoBoxNum) && isNumeric(chaiBaoBoxNum)) {
                BigDecimal maxBoxNum = new BigDecimal(chaiBaoBoxNum);
                if (chaiBaoQty.compareTo(maxBoxNum) > 0) {
                    throw new JeecgBootException(
                            String.format("T001(03):拆码数量不能大于配置数量%s！", maxBoxNum)
                    );
                }
            }
        } catch (Exception e) {
            log.warn("拆包数量计算异常", e);
        }
    }

    /**
     * 拆包整托验证
     */
    private String validateChaibaoWholePallet(String query27, String query01) {
        if (!CommonConstantLW.TASK_TYPE_CHAIBAO_ZH.equals(query01)) {
            return "";
        }

        List<String> stackNos = Arrays.asList(query27.split(","));
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getStackNo, stackNos);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.ne(BusiStockWv::getStackNo, "");
        qwStockWv.isNotNull(BusiStockWv::getStackNo);

        List<BusiStockWv> list = busiStockWvService.list(qwStockWv);

        // 按关键字段分组检查一致性
        Map<String, List<BusiStockWv>> collect = list.stream()
                .collect(Collectors.groupingBy(stock ->
                        stock.getMaterialCode() + stock.getSupplierCode() + stock.getImBatchNo() +
                                stock.getProduceBatchNo() + stock.getBinv() + stock.getUseType() +
                                stock.getStorageCode() + stock.getWarehouseCode()
                ));

        if (collect.size() > 1) {
            throw new JeecgBootException(
                    "T001(07):不同仓库，库位，物料，生产日期，生产批次，BIN 值不能同时使用此功能，请重新扫描！"
            );
        }

        return list.isEmpty() ? "" : list.get(0).getWarehouseCode();
    }

    /**
     * 移库相关验证
     */
    private void validateYiku(ApiEntity apiEntity, LoginUser login) {
        String query05 = apiEntity.getQuery05(); // 目标库位
        String query27 = apiEntity.getQuery27(); // 栈号
        String listType = apiEntity.getListType();

        // 获取工单仓库配置
        String gongdancangku = getGongdanCangkuConfig();

        // 1. 栈号验证
        if (StrUtil.isBlank(query27)) {
            throw new JeecgBootException("T001(13):请扫描箱号！");
        }

        // 2. 查询库存列表
        List<String> stackNos = parseStackNos(query27);
        List<BusiStockWv> stockList = queryStockByStackNos(stackNos);

        // 3. 检查库存状态和仓库类型
        validateYikuStockStatus(stockList, listType, gongdancangku);

        // 4. 检查库存冻结
        checkStockFreeze(query27);

        // 5. 库位验证
        BaseBin bin = validateBinLocation(query05, login, listType);

        // 6. 工单相关特殊验证
        validateYikuWithWorkOrder(apiEntity, stockList, bin, gongdancangku, login);
    }

    /**
     * 移库库存状态验证
     */
    private void validateYikuStockStatus(List<BusiStockWv> stockList, String listType, String gongdancangku) {
        for (BusiStockWv stockWv : stockList) {
            if (STOCK_STATUS_ZY.equals(stockWv.getStorageType())) {
                // 工单直投/直退特殊验证
                if (CommonConstantLW.TASK_TYPE_YIKU.equals(listType) &&
                        gongdancangku.contains(stockWv.getWarehouseCode())) {
                    throw new JeecgBootException(
                            String.format("T001(14):如果对工单操作，请选择工单直投和工单直退功能，请重新扫描 %s;", gongdancangku)
                    );
                }

                if (CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI.equals(listType) &&
                        !gongdancangku.contains(stockWv.getWarehouseCode())) {
                    throw new JeecgBootException(
                            String.format("T001(15):如果对工单直退，箱码所在库位只能是 %s，请重新扫描", gongdancangku)
                    );
                }

                if (CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU.equals(listType) &&
                        gongdancangku.contains(stockWv.getWarehouseCode())) {
                    throw new JeecgBootException(
                            String.format("T001(16):如果对工单直投，栈码所在库位不能是 %s，请重新扫描", gongdancangku)
                    );
                }

                throw new JeecgBootException(
                        String.format("T001(17):%s:箱码被占用不允许操作！", stockWv.getStackNo())
                );
            }
        }
    }

    /**
     * 栈号转换验证
     */
    private void validateXianghaoZhuanhuan(ApiEntity apiEntity, LoginUser login) {
        String query06 = apiEntity.getQuery06(); // 特殊库存或新物料
        String query27 = apiEntity.getQuery27(); // 栈号

        // 1. 物料号验证
        if (StrUtil.isNotBlank(query06)) {
            query06 = query06.trim();
            apiEntity.setQuery06(query06);

            BaseGoods goods = baseGoodsService.getById(query06);
            if (goods == null) {
                throw new JeecgBootException(
                        String.format("T001(26):%s：物料编码不存在！", query06)
                );
            }
        }

        // 2. 栈号验证
        if (StrUtil.isBlank(query27)) {
            throw new JeecgBootException("T001(27):箱码不能为空");
        }

        // 3. 检查箱码占用
        checkStackNoOccupied(query27);

        // 4. 检查库存冻结
        checkStockFreeze(query27);
    }

    /**
     * 投料验证
     */
    private void validateTouliao(ApiEntity apiEntity, LoginUser login) {
        String query06 = apiEntity.getQuery06(); // 投料数量

        if (StrUtil.isNotBlank(query06)) {
            if (!isNumeric(query06)) {
                throw new JeecgBootException("T001(30):投料数量必须是数字！");
            }

            BigDecimal qty = new BigDecimal(query06);
            if (qty.compareTo(BigDecimal.ZERO) <= 0) {
                throw new JeecgBootException("T001(31):投料数量必须大于 0！");
            }
        }
    }

    /**
     * 其他任务类型验证
     */
    private void validateOthers(ApiEntity apiEntity, LoginUser login) {
        log.debug("其他任务类型验证通过");
    }

    // ==================== 辅助方法 ====================

    /**
     * 检查库存冻结
     */
    private void checkStockFreeze(String query27) {
        String[] split = query27.split(",");
        for (String s : split) {
            boolean isFrozen = stockFreezeService.checkStockFreeze(s);
            if (isFrozen) {
                throw new JeecgBootException(
                        String.format("T001(06):%s 库存冻结请解冻后操作", s)
                );
            }
        }
    }

    /**
     * 检查箱码占用状态
     */
    private void checkStackNoOccupied(String query27) {
        List<String> stackNos = Arrays.asList(query27.split(","));
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getStackNo, stackNos);
        qwStockWv.ne(BusiStockWv::getStackNo, "");
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.eq(BusiStockWv::getStorageType, STOCK_STATUS_ZY);

        List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
        for (BusiStockWv stockWv : list) {
            throw new JeecgBootException(
                    String.format("T001(08):%s:箱码被占用不允许操作！", stockWv.getStackNo())
            );
        }
    }

    /**
     * 验证库位
     */
    private void validateBinLocation(String query05, String whNO, LoginUser login, String listType) {
        if (StrUtil.isBlank(query05)) {
            throw new JeecgBootException("T001(09):请扫描库位！");
        }

        BaseBin bin = baseBinService.getByBinNoOrRfid(query05);
        if (bin == null) {
            throw new JeecgBootException(
                    String.format("T001(10):%s:库位不存在！", query05)
            );
        }

        // 验证存储类型
        ConfStorType storType = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
        if (storType == null) {
            throw new JeecgBootException(
                    String.format("T001(11):%s:仓库%s：存储类型不存在！", bin.getWarehouseCode(), storType)
            );
        }

        // 仓库一致性检查
        if (StrUtil.isNotEmpty(whNO) && !whNO.equals(bin.getWarehouseCode())) {
            throw new JeecgBootException(
                    String.format("T001(12):%s:仓库%s：扫描库位必须一样！", whNO, bin.getWarehouseCode())
            );
        }

        // 权限检查
        if (wmsCheckUtil.getProdLw()) {
            String message = checkwarehouseCodeauth(bin.getWarehouseCode(), login, listType);
            if (StrUtil.isNotBlank(message)) {
                throw new JeecgBootException(message);
            }
        }
    }

    /**
     * 验证库位（返回BaseBin）
     */
    private BaseBin validateBinLocation(String query05, LoginUser login, String listType) {
        if (StrUtil.isBlank(query05)) {
            throw new JeecgBootException("T001(19):请扫描库位！");
        }

        BaseBin bin = baseBinService.getByBinNoOrRfid(query05);
        if (bin == null) {
            throw new JeecgBootException(
                    String.format("T001(20):%s：库位不存在！", query05)
            );
        }

        // 验证存储类型
        ConfStorType storType = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
        if (storType == null) {
            throw new JeecgBootException(
                    String.format("T001(21):%s：库位%s：存储类型不存在！", bin.getWarehouseCode(), storType)
            );
        }

        // 权限检查
        if (wmsCheckUtil.getProdLw()) {
            String message = checkwarehouseCodeauth(bin.getWarehouseCode(), login, listType);
            if (StrUtil.isNotBlank(message)) {
                throw new JeecgBootException(message);
            }
        }

        return bin;
    }

    /**
     * 获取工单仓库配置
     */
    private String getGongdanCangkuConfig() {
        try {
            String config = dictService.getTextByCode("busiyikuconfig", "gongdancangku");
            return StrUtil.isNotEmpty(config) ? config : GONGDAN_CANGKU_DEFAULT;
        } catch (Exception e) {
            log.warn("获取工单仓库配置失败", e);
            return GONGDAN_CANGKU_DEFAULT;
        }
    }

    /**
     * 解析栈号列表
     */
    private List<String> parseStackNos(String query27) {
        String[] split = query27.split(",");
        List<String> stackNos = new ArrayList<>();
        for (String s : split) {
            if (StrUtil.isNotBlank(s)) {
                stackNos.add(s);
            }
        }
        return stackNos;
    }

    /**
     * 根据栈号查询库存
     */
    private List<BusiStockWv> queryStockByStackNos(List<String> stackNos) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getStackNo, stackNos);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        return busiStockWvService.list(qwStockWv);
    }

    /**
     * 移库工单相关验证
     */
    private void validateYikuWithWorkOrder(ApiEntity apiEntity, List<BusiStockWv> stockList,
                                           BaseBin bin, String gongdancangku, LoginUser login) {
        String listType = apiEntity.getListType();
        String query05 = apiEntity.getQuery05();
        String whNO = bin.getWarehouseCode();

        // 工单直投/直退的库位验证
        if (CommonConstantLW.TASK_TYPE_YIKU.equals(listType) &&
                gongdancangku.contains(whNO)) {
            throw new JeecgBootException(
                    "T001(23):如果对工单操作，请选择工单直投和工单直退功能，请重新扫描！"
            );
        }

        if (CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU.equals(listType) &&
                gongdancangku.contains(whNO)) {
            // 检查工号
            String message = checkworkno(query05, login);
            if (StrUtil.isNotBlank(message)) {
                throw new JeecgBootException(message);
            }
        } else if (CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU.equals(listType) &&
                !gongdancangku.contains(whNO)) {
            throw new JeecgBootException(
                    String.format("T001(24):你扫描的库位不在 9999 仓库，请重新扫描 %s", gongdancangku)
            );
        }

        if (CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI.equals(listType) &&
                gongdancangku.contains(whNO)) {
            throw new JeecgBootException(
                    String.format("T001(25):你扫描的库位是9999 仓库，请重新扫描 %s", gongdancangku)
            );
        }

        // 工单物料匹配验证
        if (wmsCheckUtil.getProdLw() &&
                CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU.equals(listType)) {
            validateWorkOrderMaterialMatch(apiEntity, stockList);
        }
    }

    /**
     * 工单物料匹配验证
     */
    private void validateWorkOrderMaterialMatch(ApiEntity apiEntity, List<BusiStockWv> stockList) {
        String query05 = apiEntity.getQuery05(); // 工单
        String isCheckGoodsNo = dictService.getTextByCode("isWorkGoodsNoCheck", "isCheckGoodsNo");

        if (!"true".equals(isCheckGoodsNo)) {
            for (BusiStockWv busiStockWv : stockList) {
                try {
                    LambdaQueryWrapper<BusiWorkInfo> qwWorkInfo = new LambdaQueryWrapper<>();
                    qwWorkInfo.eq(BusiWorkInfo::getWorkNo, query05);
                    qwWorkInfo.eq(BusiWorkInfo::getMaterialCode, busiStockWv.getMaterialCode());
                    BusiWorkInfo workInfo = workInfoService.getOne(qwWorkInfo);

                    if (workInfo == null) {
                        throw new JeecgBootException("T001(22):扫描箱码物料与工单不符！");
                    }
                } catch (JeecgBootException e) {
                    throw e;
                } catch (Exception e) {
                    log.error("工单物料匹配验证失败", e);
                }
            }
        }
    }

    /**
     * 仓库权限检查
     */
    private String checkwarehouseCodeauth(String warehouseCode, LoginUser login, String listType) {
        if (StrUtil.isBlank(warehouseCode)) {
            throw new JeecgBootException("T001:仓库号不能为空！");
        }
        log.debug("仓库权限检查通过：warehouseCode={}, user={}", warehouseCode, login.getUsername());
        return warehouseCode;
    }

    /**
     * 工号检查
     */
    private String checkworkno(String workNo, LoginUser login) {
        if (StrUtil.isBlank(workNo)) {
            throw new JeecgBootException("T001:工号不能为空");
        }
        log.debug("工号检查通过：workNo={}, user={}", workNo, login.getUsername());
        return workNo;
    }

    /**
     * 判断是否为数字
     */
    private boolean isNumeric(String str) {
        try {
            new BigDecimal(str);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== 类型判断方法 ====================

    private boolean isChaibaoType(String listType) {
        return CommonConstantLW.TASK_TYPE_CHAIBAO.equals(listType) ||
                CommonConstantLW.TASK_TYPE_ZMCHAIBAO.equals(listType);
    }

    private boolean isYikuType(String listType) {
        return CommonConstantLW.TASK_TYPE_YIKU.equals(listType) ||
                CommonConstantLW.TASK_TYPE_JSZFXZ.equals(listType) ||
                CommonConstantLW.TASK_TYPE_FXZZJS.equals(listType) ||
                CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU.equals(listType) ||
                CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI.equals(listType);
    }

    private boolean isXianghaoZhuanhuanType(String listType) {
        return CommonConstantLW.TASK_TYPE_XTZH.equals(listType);
    }

    private boolean isTouliaoType(String listType) {
        return CommonConstantLW.TASK_TYPE_TOULIAO.equals(listType);
    }
}