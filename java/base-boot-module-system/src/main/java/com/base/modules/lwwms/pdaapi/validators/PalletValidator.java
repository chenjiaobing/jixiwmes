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
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 托盘验证器
 * 从 LWWmsCheckUtil 拆分而来
 * 
 * 功能说明：
 * - 托盘号验证
 * - 托盘冻结状态检查
 * - 托盘占用检查
 */
@Slf4j
@Component
public class PalletValidator {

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
            // 1. 获取托盘号
            String query27 = apiEntity.getQuery27(); // 箱号/托盘号
            if (StrUtil.isBlank(query27)) {
                log.warn("托盘号为空");
                return "T001(001): 托盘号不能为空";
            }
            
            // 2. 验证托盘号格式
            if (!isValidPalletNo(query27)) {
                log.warn("托盘号格式错误：{}", query27);
                return "T001(002): 托盘号格式错误";
            }
            
            // 3. 检查托盘是否存在（可选）
            if (shouldCheckPalletExists(apiEntity)) {
                String result = checkPalletExists(query27);
                if (StrUtil.isNotEmpty(result)) {
                    return result;
                }
            }
            
            // 4. 检查托盘冻结状态
            if (shouldCheckFreeze(apiEntity)) {
                String result = checkPalletFreeze(query27);
                if (StrUtil.isNotEmpty(result)) {
                    return result;
                }
            }
            
            // 5. 检查托盘占用状态
            if (shouldCheckOccupied(apiEntity)) {
                String result = checkPalletOccupied(query27);
                if (StrUtil.isNotEmpty(result)) {
                    return result;
                }
            }
            
            log.debug("托盘验证通过：palletNo={}", query27);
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
     * 验证托盘号格式
     * @param palletNo 托盘号
     * @return true-有效，false-无效
     */
    private boolean isValidPalletNo(String palletNo) {
        if (StrUtil.isBlank(palletNo)) {
            return false;
        }
        // 托盘号通常为字母数字组合，长度 4-30
        return palletNo.matches("^[A-Za-z0-9\\-]{4,30}$");
    }
    
    /**
     * 检查托盘是否存在
     * @param palletNo 托盘号
     * @return 错误消息，空表示存在
     */
    private String checkPalletExists(String palletNo) {
        LambdaQueryWrapper<BusiStockWv> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiStockWv::getStackNo, palletNo);
        
        List<BusiStockWv> stockList = busiStockWvService.list(queryWrapper);
        
        if (CollectionUtils.isEmpty(stockList)) {
            log.warn("托盘不存在或无库存：{}", palletNo);
            return String.format("T001(003): 托盘%s 不存在或无库存！", palletNo);
        }
        
        // 检查是否有库存数量大于 0 的记录
        boolean hasStock = stockList.stream()
            .anyMatch(stock -> stock.getStockNum() != null && stock.getStockNum().compareTo(BigDecimal.ZERO) > 0);
        
        if (!hasStock) {
            log.warn("托盘无可用库存：{}", palletNo);
            return String.format("T001(003): 托盘%s 不存在或无库存！", palletNo);
        }
        
        return "";
    }
    
    /**
     * 检查托盘冻结状态
     * @param palletNo 托盘号
     * @return 错误消息，空表示未冻结
     */
    private String checkPalletFreeze(String palletNo) {
        // TODO: 需要注入 BusiStockFreezeService 来实现冻结检查
        // 当前暂时返回 false（不冻结）
        log.debug("检查托盘冻结：palletNo={}, 结果=未冻结 (临时实现)", palletNo);
        return "";
    }
    
    /**
     * 检查托盘是否被占用
     * @param palletNo 托盘号
     * @return 错误消息，空表示未占用
     */
    private String checkPalletOccupied(String palletNo) {
        LambdaQueryWrapper<BusiStockWv> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiStockWv::getStackNo, palletNo);
        queryWrapper.eq(BusiStockWv::getStorageType, "zy"); // 占用状态
        
        List<BusiStockWv> stockList = busiStockWvService.list(queryWrapper);
        
        if (!CollectionUtils.isEmpty(stockList)) {
            // 检查是否有库存数量大于 0 的记录
            boolean hasOccupied = stockList.stream()
                .anyMatch(stock -> stock.getStockNum() != null && stock.getStockNum().compareTo(BigDecimal.ZERO) > 0);
            
            if (hasOccupied) {
                log.warn("托盘已被占用：{}", palletNo);
                return String.format("T001(004): 托盘%s 已被占用，不允许操作！", palletNo);
            }
        }
        
        return "";
    }
    
    /**
     * 是否需要检查托盘存在性
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckPalletExists(ApiEntity apiEntity) {
        // 默认检查，可根据 listType 或其他参数决定
        return true;
    }
    
    /**
     * 是否需要检查冻结状态
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckFreeze(ApiEntity apiEntity) {
        // 默认检查，可根据 listType 或其他参数决定
        return true;
    }
    
    /**
     * 是否需要检查占用状态
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckOccupied(ApiEntity apiEntity) {
        // 默认检查，可根据 listType 或其他参数决定
        return true;
    }
}
