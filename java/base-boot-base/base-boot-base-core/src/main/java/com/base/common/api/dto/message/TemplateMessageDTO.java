package com.base.common.api.dto.message;

import lombok.Data;
import java.io.Serializable;
import java.util.Map;

/**
 * 【模板消息 DTO】
 * 继承基础模板类 TemplateDTO，并扩展消息发送相关字段
 * 用于发送：站内信、邮件、通知、预警等模板类消息
 *
 * @author base
 */
@Data
public class TemplateMessageDTO extends TemplateDTO implements Serializable {

    /**
     * 序列化版本ID（固定不变，防止反序列化失败）
     */
    private static final long serialVersionUID = 411137565170647585L;

    /**
     * 发送人（用户登录账号）
     */
    protected String fromUser;

    /**
     * 接收人（用户登录账号）
     */
    protected String toUser;

    /**
     * 消息标题 / 主题
     */
    protected String title;

    /**
     * 无参构造函数
     * 必须保留：序列化、反射、框架自动封装必需
     */
    public TemplateMessageDTO() {
    }

    /**
     * 模板消息专用构造方法
     *
     * @param fromUser       发送人账号
     * @param toUser         接收人账号
     * @param title          消息标题
     * @param templateParam  模板参数（填充${xxx}变量）
     * @param templateCode   模板编码（对应系统配置的模板）
     */
    public TemplateMessageDTO(String fromUser,
                              String toUser,
                              String title,
                              Map<String, String> templateParam,
                              String templateCode) {
        // 调用父类构造，设置模板编码和参数
        super(templateCode, templateParam);
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.title = title;
    }
}