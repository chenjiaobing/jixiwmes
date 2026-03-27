package com.base.common.api.dto.message;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 【业务模板消息 DTO】
 * 继承模板消息基类，扩展业务关联字段（busType + busId）
 * 用于：流程通知、审批消息、系统提醒、邮件/短信模板消息等带业务跳转的场景
 *
 * @author base
 */
@Data
public class BusTemplateMessageDTO extends TemplateMessageDTO implements Serializable {

    /**
     * 序列化版本ID
     * 固定值，防止反序列化失败、版本冲突
     */
    private static final long serialVersionUID = -4277810906346929459L;

    /**
     * 业务类型
     * 用于标识消息属于哪个业务模块
     * 示例：order（订单）、leave（请假）、audit（审批）、notice（公告）
     */
    private String busType;

    /**
     * 业务ID
     * 对应业务表的主键ID
     * 作用：点击消息可跳转到业务详情页
     */
    private String busId;

    /**
     * 无参构造函数
     * 必须保留：序列化、反射、MyBatis/Feign 传输时必需
     */
    public BusTemplateMessageDTO() {
        // 空构造，保证框架正常使用
    }

    /**
     * 全参构造函数
     *
     * @param fromUser       消息发送人（用户名/账号）
     * @param toUser         消息接收人（用户名/账号）
     * @param title          消息标题
     * @param templateParam  模板参数（键值对，用于填充模板内容）
     * @param templateCode   消息模板编码（对应系统配置的模板）
     * @param busType        业务类型（订单/请假/审批等）
     * @param busId          业务数据ID（详情页跳转用）
     */
    public BusTemplateMessageDTO(
            String fromUser,
            String toUser,
            String title,
            Map<String, String> templateParam,
            String templateCode,
            String busType,
            String busId
    ) {
        // 调用父类构造方法，初始化模板消息基础字段
        super(fromUser, toUser, title, templateParam, templateCode);
        // 赋值业务类型
        this.busType = busType;
        // 赋值业务ID
        this.busId = busId;
    }
}