package com.base.common.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.handler.IFillRuleHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.util.SpringContextUtils;

/**
 * 填值规则自动生成工具类
 * 功能：根据规则编码自动执行对应的填值逻辑，如自动生成订单号、自动生成当前日期等
 *
 * @author qinfeng
 */
@Slf4j
public class FillRuleUtil {

    /**
     * 执行填值规则
     *
     * @param ruleCode 规则编码
     * @param formData 表单数据
     * @return 规则执行结果
     */
    @SuppressWarnings("unchecked")
    public static Object executeRule(String ruleCode, JSONObject formData) {
        if (StringUtils.isEmpty(ruleCode)) {
            return null;
        }

        try {
            // 1. 获取规则Service
            Object fillRuleService = SpringContextUtils.getBean("sysFillRuleServiceImpl");

            // 2. 查询规则配置
            QueryWrapper<?> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("rule_code", ruleCode);
            Object ruleObj = fillRuleService.getClass().getMethod("getOne", QueryWrapper.class).invoke(fillRuleService, queryWrapper);

            if (ruleObj == null) {
                log.warn("填值规则【{}】不存在", ruleCode);
                return null;
            }

            // 3. 解析规则参数
            JSONObject entity = JSON.parseObject(JSON.toJSONString(ruleObj));
            String ruleClass = entity.getString("ruleClass");
            JSONObject params = entity.getJSONObject("ruleParams");

            if (params == null) {
                params = new JSONObject();
            }
            if (formData == null) {
                formData = new JSONObject();
            }

            // 4. 反射执行规则
            IFillRuleHandler ruleHandler = (IFillRuleHandler) Class.forName(ruleClass).newInstance();
            return ruleHandler.execute(params, formData);

        } catch (Exception e) {
            log.error("执行填值规则【{}】失败", ruleCode, e);
            return null;
        }
    }
}