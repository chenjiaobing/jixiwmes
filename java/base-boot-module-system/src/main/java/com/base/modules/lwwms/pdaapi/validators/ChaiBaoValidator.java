package com.base.modules.lwwms.pdaapi.validators;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.StringUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.service.IConfStorTypeService;
import com.base.modules.wms.util.WmsCheckUtil;
import com.base.modules.wms.util.WmsRedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.base.modules.system.service.ISysDictService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;

/**
 * 拆包验证器
 * 从 LWWmsCheckUtil.beforeSavecheck 拆分而来 (行 268-371 行)
 */
@Slf4j
@Component
public class ChaiBaoValidator {

    @Autowired
    private IBusiStockWvService busiStockWvService;
    
    @Autowired
    private IBaseBinService baseBinService;
    
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    
    @Autowired
    private IConfStorTypeService confStorTypeService;
    
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    
    @Autowired
    private ISysDictService dictService;
    
    // TODO: 需要注入 BusiStockFreezeService 来实现冻结检查
    // private IBusiStockFreezeService stockFreezeService;

    /**
     * 拆包验证主方法
     * @param apiEntity API 实体
     * @param login 登录用户
     * @return 错误消息，空表示验证通过
     */
    public String validate(ApiEntity apiEntity, LoginUser login) {
        String message = "";
        
        String query01 = apiEntity.getQuery01();
        String query03 = apiEntity.getQuery03();
        String query04 = apiEntity.getQuery04();
        String query05 = apiEntity.getQuery05();
        String query27 = apiEntity.getQuery27();
        
        // 拆包和转码拆包验证
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_CHAIBAO) || 
            apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_ZMCHAIBAO)) {
            
            message = validateChaiBao(apiEntity, login, query01, query03, query04, query05, query27);
        }
        
        return message;
    }
    
    /**
     * 拆包核心验证逻辑
     */
    private String validateChaiBao(ApiEntity apiEntity, LoginUser login, 
                                   String query01, String query03, String query04, 
                                   String query05, String query27) {
        String message = "";
        String whNO = "";
        
        // 1. 验证箱号
        String[] split = query27.split(",");
        if (StringUtils.isBlank(query27)) {
            return "T001(01):请扫描箱号！";
        }
        
        // 2. 验证数量
        message = validateQuantity(query03, query04);
        if (StringUtils.isNotBlank(message)) {
            return message;
        }
        
        // 3. 检查库存冻结
        for (String s : split) {
            boolean stockFlag = checkStockFreeze(s);
            if (stockFlag) {
                return String.format("T001(06):%s库存冻结请解冻后操作", s);
            }
        }
        
        // 4. 组合验证（仅工单直投/直退）
        if (CommonConstantLW.TASK_TYPE_CHAIBAO_ZH.equals(query01)) {
            message = validateCombination(split);
            if (StringUtils.isNotBlank(message)) {
                return message;
            }
            whNO = getWarehouseCodeFromSplit(split);
        }
        
        // 5. 检查箱码占用
        if (StringUtils.isBlank(message)) {
            message = checkStackNoOccupied(split);
            if (StringUtils.isNotBlank(message)) {
                return message;
            }
        }
        
        // 6. 验证仓位
        if (StringUtils.isBlank(query05)) {
            return "T001(09):请扫描仓位！";
        } else {
            message = validateBin(query05, whNO, login, apiEntity);
            if (StringUtils.isNotBlank(message)) {
                return message;
            }
        }
        
        return message;
    }
    
    /**
     * 验证数量逻辑
     */
    private String validateQuantity(String query03, String query04) {
        if (StringUtils.isNotBlank(query04)) {
            if (!StringUtil.isFloatNumeric(query04)) {
                return "T001(04):数量必须是数字！";
            }
            
            BigDecimal decimal = new BigDecimal(query04);
            if (decimal.compareTo(BigDecimal.ZERO) <= 0) {
                return "T001(02):数量必须大于 0！";
            }
            
            // 检查拆包数量限制
            try {
                BigDecimal decimalQuery03 = new BigDecimal(query03);
                BigDecimal divide = decimalQuery03.divide(decimal, 0, RoundingMode.HALF_UP);
                
                String chaiBaoBoxNum = dictService.getTextByCode("SYS_ZONG_HE_GONG_NENG_CONF", "chaiBaoBoxNum");
                if (StringUtil.isNotEmpty(chaiBaoBoxNum)) {
                    if (StringUtil.isFloatNumeric(chaiBaoBoxNum)) {
                        BigDecimal BoxNum = new BigDecimal(chaiBaoBoxNum);
                        if (divide.compareTo(BoxNum) > 0) {
                            return String.format("T001(03):拆码数量不能大于配置数量%s！", BoxNum);
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                log.info("综合功能 - 拆包捕捉异常");
            }
        } else {
            return "T001(05):数量不能为空！";
        }
        
        return "";
    }
    
    /**
     * 检查库存冻结
     * @param stackNo 叉板号/托盘号
     * @return true-已冻结，false-未冻结
     */
    private boolean checkStockFreeze(String stackNo) {
        try {
            // TODO: 需要注入 BusiStockFreezeService 来实现冻结检查
            // 当前暂时返回 false（不冻结）
            log.debug("检查库存冻结：stackNo={}, 结果=未冻结 (临时实现)", stackNo);
            return false;
            
            // 完整实现应该使用：
            // if (stockFreezeService != null) {
            //     return stockFreezeService.checkFreezeByStackNo(stackNo);
            // }
            // return false;
        } catch (Exception e) {
            log.error("检查库存冻结异常", e);
            return false;
        }
    }
    
    /**
     * 组合验证（不同维度一致性检查）
     */
    private String validateCombination(String[] split) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getStackNo, Arrays.asList(split));
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.ne(BusiStockWv::getStackNo, "");
        qwStockWv.isNotNull(BusiStockWv::getStackNo);
        
        List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
        
        Map<String, List<BusiStockWv>> collect = list.stream()
            .collect(groupingBy(item -> 
                item.getMaterialCode() + 
                item.getSupplierCode() + 
                item.getImBatchNo() +
                item.getProduceBatchNo() + 
                item.getBinv() + 
                item.getUseType() +
                item.getStorageCode() + 
                item.getWarehouseCode()
            ));
        
        if (collect.size() > 1) {
            return "T001(07):不同仓库，储位，物料，生产日期，生产批次，BIN 值不能同时使用此功能，请重新扫描！";
        }
        
        return "";
    }
    
    /**
     * 获取第一个箱码的仓库编号
     */
    private String getWarehouseCodeFromSplit(String[] split) {
        try {
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.in(BusiStockWv::getStackNo, Arrays.asList(split));
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
            
            if (!CollectionUtils.isEmpty(list)) {
                return list.get(0).getWarehouseCode();
            }
        } catch (Exception e) {
            log.error("获取仓库编号失败", e);
        }
        return "";
    }
    
    /**
     * 检查箱码是否被占用
     */
    private String checkStackNoOccupied(String[] split) {
        List<String> stackNos = Arrays.asList(split);
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getStackNo, stackNos);
        qwStockWv.ne(BusiStockWv::getStackNo, "");
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.eq(BusiStockWv::getStorageType, CommonConstant.STOCK_STATUS_ZY);
        
        List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
        
        for (BusiStockWv stockWv : list) {
            return String.format("T001(08):%s:箱码被占用不允许操作！", stockWv.getStackNo());
        }
        
        return "";
    }
    
    /**
     * 验证仓位信息
     */
    private String validateBin(String query05, String whNO, LoginUser login, ApiEntity apiEntity) {
        BaseBin bin = baseBinService.getByBinNoOrRfid(query05);
        
        if (bin == null) {
            return String.format("T001(10):%s:仓位不存在！", query05);
        }
        
        String goodsStorTypeNo = bin.getGoodsStorTypeNo();
        ConfStorType storType = wmsRedisUtil.queryStorType(goodsStorTypeNo, bin.getWarehouseCode());
        
        if (storType == null) {
            return String.format("T001(11):%s:仓库%s：存储类型不存在！", bin.getWarehouseCode(), goodsStorTypeNo);
        }
        
        if (StringUtil.isNotEmpty(whNO) && !whNO.equals(bin.getWarehouseCode())) {
            return String.format("T001(12):%s:仓库%s：扫描仓库必须一样！", whNO, bin.getWarehouseCode());
        }
        
        // TODO: 权限检查 - 当前简化版本暂不实现
        // 完整实现应该调用：checkwarehouseCodeauth(whNO, login, apiEntity.getListType())
        // 但该方法在 BeforeSaveValidationService 中，需要通过依赖注入获取
        // 如果后续需要实现，请添加：@Autowired private BeforeSaveValidationService beforeSaveValidationService;
        
        return "";
    }
}