package com.base.modules.lwwms.pdaapi.validators;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 质量验证器
 * 从 LWWmsCheckUtil 拆分而来
 * 
 * 功能说明：
 * - 物料质量状态验证
 * - 质检结果检查
 * - 不合格品处理验证
 */
@Slf4j
@Component
public class QualityValidator {

    @Autowired
    private IBusiStockWvService busiStockWvService;
    
    /**
     * 执行验证
     * @param apiEntity API 实体
     * @param login 登录用户
     * @return 错误消息，空表示验证通过
     */
    public String validate(ApiEntity apiEntity, LoginUser login) {
        try {
            // 1. 获取质量相关参数
            String query01 = apiEntity.getQuery01(); // 任务类型
            String query27 = apiEntity.getQuery27(); // 箱号/托盘号
            
            if (StrUtil.isBlank(query27)) {
                log.warn("箱号/托盘号为空");
                return "T001(001): 箱号/托盘号不能为空";
            }
            
            // 2. 检查物料是否存在
            String result = checkMaterialExists(query27);
            if (StrUtil.isNotEmpty(result)) {
                return result;
            }
            
            // 3. 质量检验状态检查（如果需要）
            if (shouldCheckQualityStatus(apiEntity)) {
                String qualityResult = checkQualityStatus(query27);
                if (StrUtil.isNotEmpty(qualityResult)) {
                    return qualityResult;
                }
            }
            
            // 4. 不合格品检查（如果需要）
            if (shouldCheckNonConforming(apiEntity)) {
                String ncResult = checkNonConforming(query27);
                if (StrUtil.isNotEmpty(ncResult)) {
                    return ncResult;
                }
            }
            
            // 5. 特殊质量要求检查（如果需要）
            if (shouldCheckSpecialQuality(apiEntity)) {
                String specialResult = checkSpecialQuality(apiEntity);
                if (StrUtil.isNotEmpty(specialResult)) {
                    return specialResult;
                }
            }
            
            log.debug("质量验证通过：boxNo={}", query27);
            return "";
            
        } catch (JeecgBootException e) {
            log.error("业务验证异常：{}", e.getMessage());
            return e.getMessage();
        } catch (Exception e) {
            log.error("系统异常", e);
            return "T001(999): 系统异常：" + e.getMessage();
        }
    }
    
    /**
     * 检查物料是否存在
     * @param stackNo 叉板号/箱号
     * @return 错误消息，空表示存在
     */
    private String checkMaterialExists(String stackNo) {
        LambdaQueryWrapper<BusiStockWv> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiStockWv::getStackNo, stackNo);
        
        List<BusiStockWv> stockList = busiStockWvService.list(queryWrapper);
        
        if (stockList == null || stockList.isEmpty()) {
            log.warn("物料不存在：{}", stackNo);
            return String.format("T001(002): 物料%s 不存在！", stackNo);
        }
        
        return "";
    }
    
    /**
     * 检查质量检验状态
     * @param stackNo 叉板号/箱号
     * @return 错误消息，空表示检验通过
     */
    private String checkQualityStatus(String stackNo) {
        // TODO: 需要注入质量管理服务来实现质检状态检查
        // 当前暂时返回检验通过
        log.debug("检查质量检验状态：stackNo={}, 结果=检验通过 (临时实现)", stackNo);
        return "";
    }
    
    /**
     * 检查不合格品状态
     * @param stackNo 叉板号/箱号
     * @return 错误消息，空表示不是不合格品
     */
    private String checkNonConforming(String stackNo) {
        LambdaQueryWrapper<BusiStockWv> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiStockWv::getStackNo, stackNo);
        queryWrapper.gt(BusiStockWv::getStockNum, BigDecimal.ZERO);
        
        List<BusiStockWv> stockList = busiStockWvService.list(queryWrapper);
        
        if (stockList != null && !stockList.isEmpty()) {
            // 检查是否有不合格标记
            for (BusiStockWv stock : stockList) {
                // TODO: 需要检查不合格品标记字段
                // if (CommonConstantLW.QUALITY_STATUS_NONCONFORMING.equals(stock.getQualityStatus())) {
                //     return String.format("T001(003): %s 是不合格品，不允许操作！", stackNo);
                // }
                
                // 临时实现：检查 useType 是否为不合格品标识
                if (stock.getUseType() != null && stock.getUseType().contains("不合格")) {
                    log.warn("发现不合格品：{}", stackNo);
                    return String.format("T001(003): %s 是不合格品，不允许操作！", stackNo);
                }
            }
        }
        
        return "";
    }
    
    /**
     * 检查特殊质量要求
     * @param apiEntity API 实体
     * @return 错误消息，空表示满足特殊要求
     */
    private String checkSpecialQuality(ApiEntity apiEntity) {
        // 预留扩展点，用于检查特殊质量要求
        // 例如：
        // 1. 特定物料的保质期检查
        // 2. 特定客户的质量要求
        // 3. 特殊存储条件检查
        
        return "";
    }
    
    /**
     * 是否需要检查质量状态
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckQualityStatus(ApiEntity apiEntity) {
        // 默认检查，可根据 listType 或其他参数决定
        // 例如：入库、出库、移库等不同场景可能需要不同的质量检查
        return true;
    }
    
    /**
     * 是否需要检查不合格品
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckNonConforming(ApiEntity apiEntity) {
        // 默认检查，可根据 listType 或其他参数决定
        return true;
    }
    
    /**
     * 是否需要检查特殊质量要求
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckSpecialQuality(ApiEntity apiEntity) {
        // 默认不检查，可根据 listType 或其他参数决定
        return false;
    }
}
