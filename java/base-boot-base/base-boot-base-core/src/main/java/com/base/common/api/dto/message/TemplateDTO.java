package com.base.common.api.dto.message;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 【消息模板 DTO】
 * 功能：用于封装消息模板的编码 + 动态参数
 * 作用：发送模板消息（站内信、邮件、短信、推送通知）时，统一传输模板数据
 *
 * 子类：TemplateMessageDTO（继承此类）
 *
 * @author base
 */
@Data
public class TemplateDTO implements Serializable {

    /**
     * 序列化版本ID
     * 固定值，防止反序列化失败、版本冲突
     */
    private static final long serialVersionUID = 5848247133907528650L;

    /**
     * 消息模板编码
     * 作用：对应系统中配置的消息模板唯一标识
     * 示例：leave_apply、order_pay、audit_notice
     */
    protected String templateCode;

    /**
     * 模板动态参数
     * 作用：用于填充模板里的 ${xxx} 占位符
     * 示例：{userName:张三, leaveDays:3, reason:事假}
     */
    protected Map<String, String> templateParam;

    /**
     * 无参构造函数
     * 必须保留：序列化、反射、框架自动封装时必需
     */
    public TemplateDTO() {
    }

    /**
     * 全参构造函数
     * 用途：快速构建模板消息对象
     *
     * @param templateCode   模板编码
     * @param templateParam  模板参数（键值对）
     */
    public TemplateDTO(String templateCode, Map<String, String> templateParam) {
        this.templateCode = templateCode;
        this.templateParam = templateParam;
    }
}