package com.base.modules.lwwms.pdaapi.validators;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.util.StringUtil;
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
 * 库存验证器
 * 从 LWWmsCheckUtil 拆分而来
 * 
 * 功能说明：
 * - 库存数量验证
 * - 库存状态检查
 * - 库位验证
 * - 库存可用性检查
 */
@Slf4j
@Component
public class StockValidator {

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
            // 1. 获取库存相关参数
            String query03 = apiEntity.getQuery03(); // 总数量
            String query05 = apiEntity.getQuery05(); // 目标库位
            String query27 = apiEntity.getQuery27(); // 箱号/托盘号
            
            if (StrUtil.isBlank(query27)) {
                log.warn("箱号/托盘号为空");
                return "T001(001): 箱号/托盘号不能为空";
            }
            
            // 2. 检查库存是否存在
            String result = checkStockExists(query27);
            if (StrUtil.isNotEmpty(result)) {
                return result;
            }
            
            // 3. 库存数量验证（如果需要）
            if (shouldCheckQuantity(apiEntity)) {
                String quantityResult = checkQuantity(query27, query03);
                if (StrUtil.isNotEmpty(quantityResult)) {
                    return quantityResult;
                }
            }
            
            // 4. 库存状态检查（如果需要）
            if (shouldCheckStockStatus(apiEntity)) {
                String statusResult = checkStockStatus(query27);
                if (StrUtil.isNotEmpty(statusResult)) {
                    return statusResult;
                }
            }
            
            // 5. 库位验证（如果需要）
            if (shouldCheckBin(apiEntity)) {
                String binResult = checkBin(query05);
                if (StrUtil.isNotEmpty(binResult)) {
                    return binResult;
                }
            }
            
            log.debug("库存验证通过：boxNo={}", query27);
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
     * 检查库存是否存在
     * @param stackNo 叉板号/箱号
     * @return 错误消息，空表示存在
     */
    private String checkStockExists(String stackNo) {
        LambdaQueryWrapper<BusiStockWv> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiStockWv::getStackNo, stackNo);
        
        List<BusiStockWv> stockList = busiStockWvService.list(queryWrapper);
        
        if (stockList == null || stockList.isEmpty()) {
            log.warn("库存不存在：{}", stackNo);
            return String.format("T001(002): %s 库存不存在！", stackNo);
        }
        
        return "";
    }
    
    /**
     * 检查库存数量
     * @param stackNo 叉板号/箱号
     * @param requiredQty 需要的数量
     * @return 错误消息，空表示数量足够
     */
    private String checkQuantity(String stackNo, String requiredQty) {
        if (StrUtil.isBlank(requiredQty)) {
            log.warn("需求数量为空");
            return "T001(003): 需求数量不能为空";
        }
        
        // 验证数量格式
        if (!StringUtil.isFloatNumeric(requiredQty)) {
            log.warn("需求数量格式错误：{}", requiredQty);
            return "T001(004): 需求数量必须是数字";
        }
        
        BigDecimal needQty = new BigDecimal(requiredQty);
        if (needQty.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("需求数量必须大于 0:{}", requiredQty);
            return "T001(005): 需求数量必须大于 0";
        }
        
        // 检查实际库存是否足够
        LambdaQueryWrapper<BusiStockWv> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiStockWv::getStackNo, stackNo);
        queryWrapper.gt(BusiStockWv::getStockNum, BigDecimal.ZERO);
        
        List<BusiStockWv> stockList = busiStockWvService.list(queryWrapper);
        
        if (stockList != null && !stockList.isEmpty()) {
            // 使用 Stream 计算总库存
            BigDecimal totalStock = stockList.stream()
                .map(BusiStockWv::getStockNum)
                .filter(num -> num != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            if (totalStock.compareTo(needQty) < 0) {
                log.warn("库存不足：stackNo={}, 需要={}, 可用={}", stackNo, needQty, totalStock);
                return String.format("T001(006): %s 库存不足，需要%s，可用%s！", stackNo, needQty, totalStock);
            }
        } else {
            log.warn("无可用库存：{}", stackNo);
            return String.format("T001(006): %s 无可用库存！", stackNo);
        }
        
        return "";
    }
    
    /**
     * 检查库存状态
     * @param stackNo 叉板号/箱号
     * @return 错误消息，空表示状态正常
     */
    private String checkStockStatus(String stackNo) {
        // TODO: 需要检查库存状态
        // 例如：冻结、锁定、质检中等状态
        
        // 当前暂时返回状态正常
        log.debug("检查库存状态：stackNo={}, 结果=正常 (临时实现)", stackNo);
        return "";
    }
    
    /**
     * 检查库位
     * @param binNo 库位号
     * @return 错误消息，空表示库位有效
     */
    private String checkBin(String binNo) {
        if (StrUtil.isBlank(binNo)) {
            log.warn("库位号为空");
            return "T001(007): 库位号不能为空";
        }
        
        // TODO: 需要注入 BaseBinService 来验证库位是否存在
        // 当前暂时认为库位有效
        log.debug("库位验证：binNo={}, 结果=有效 (临时实现)", binNo);
        return "";
    }
    
    /**
     * 是否需要检查数量
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckQuantity(ApiEntity apiEntity) {
        // 默认检查，可根据 listType 或其他参数决定
        return true;
    }
    
    /**
     * 是否需要检查库存状态
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckStockStatus(ApiEntity apiEntity) {
        // 默认不检查，可根据 listType 或其他参数决定
        return false;
    }
    
    /**
     * 是否需要检查库位
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckBin(ApiEntity apiEntity) {
        // 默认检查，可根据 listType 或其他参数决定
        return true;
    }
}
