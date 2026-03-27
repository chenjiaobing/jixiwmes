package com.base.common.handler;

import com.alibaba.fastjson.JSONObject;

/**
 * 填值规则接口
 * <p>
 * 如需使用填值规则功能，自定义规则实现类必须实现此接口
 *
 * @author Yan_东
 */
public interface IFillRuleHandler {

    /**
     * 执行填值规则
     *
     * @param params   页面配置的固定参数
     * @param formData 动态表单数据
     * @return 填充后的值
     */
    Object execute(JSONObject params, JSONObject formData);

}