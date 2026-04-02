package com.base.modules.lwwms.pdaapi.validators;

import cn.hutool.core.util.StrUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.stereotype.Component;

/**
 * 基础信息验证器
 * 从 LWWmsCheckUtil 拆分而来
 * 
 * 功能说明：
 * - 仓库验证
 * - 用户验证
 * - 基础参数验证
 */
@Slf4j
@Component
public class BasicInfoValidator {
    
    /**
     * 执行验证
     * @param apiEntity API 实体
     * @param login 登录用户
     * @return 错误消息，空表示验证通过
     */
    public String validate(ApiEntity apiEntity, LoginUser login) {
        try {
            // 1. 验证用户
            if (login == null || StrUtil.isBlank(login.getUsername())) {
                log.warn("用户未登录或用户名?");
                return "T001(001): 用户未登录";
            }
            
            // 2. 验证仓库
            String query02 = apiEntity.getQuery02(); // 仓库代码
            if (StrUtil.isBlank(query02)) {
                log.warn("仓库代码为空");
                return "T001(002): 仓库代码不能为空";
            }
            
            // 3. 验证仓库格式（可选）
            if (!isValidWarehouseCode(query02)) {
                log.warn("仓库代码格式错误：{}", query02);
                return "T001(003): 仓库代码格式错误";
            }
            
            // 4. 其他基础参数验证
            String result = validateOtherParams(apiEntity);
            if (StrUtil.isNotEmpty(result)) {
                return result;
            }
            
            log.debug("基础信息验证通过：warehouse={}, user={}", query02, login.getUsername());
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
     * 验证仓库代码格式
     * @param code 仓库代码
     * @return true-有效，false-无效
     */
    private boolean isValidWarehouseCode(String code) {
        if (StrUtil.isBlank(code)) {
            return false;
        }
        // 仓库代码通常为字母数字组合，长度 4-20
        return code.matches("^[A-Za-z0-9]{4,20}$");
    }
    
    /**
     * 验证其他基础参数
     * @param apiEntity API 实体
     * @return 错误消息，空表示验证通过
     */
    private String validateOtherParams(ApiEntity apiEntity) {
        // 预留扩展点，可根据实际需求添加更多验证
        // 例如：验证 query01、query05 等参数的有效性
        
        return "";
    }
}
