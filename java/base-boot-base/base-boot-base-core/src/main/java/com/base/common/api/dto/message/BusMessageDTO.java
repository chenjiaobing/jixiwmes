package com.base.common.api.dto.message;

import lombok.Data;

import java.io.Serializable;

/**
 * 业务消息 DTO
 * <p>
 * 继承基础消息类，扩展【业务类型】和【业务ID】
 * 用于系统消息、通知、待办、审批等带业务关联的消息场景
 *
 * @author base
 */
@Data
public class BusMessageDTO extends MessageDTO implements Serializable {

    /**
     * 序列化版本ID（固定值，防止反序列化失败）
     */
    private static final long serialVersionUID = 9104793287983367669L;

    // ====================== 业务字段 ======================
    /**
     * 业务类型
     * 示例：order（订单）、leave（请假）、audit（审批）、task（任务）
     */
    private String busType;

    /**
     * 业务ID
     * 对应业务表的主键ID，用于点击消息跳转详情页
     */
    private String busId;

    /**
     * 无参构造函数
     * 序列化、反射实例化时必须
     */
    public BusMessageDTO() {
        // 无参构造必须保留，否则序列化会报错
    }

    /**
     * 全参构造函数
     *
     * @param fromUser    发送人
     * @param toUser      接收人
     * @param title       消息标题
     * @param msgContent  消息内容
     * @param msgCategory 消息分类
     * @param busType     业务类型（如：订单/请假/审批）
     * @param busId       业务ID（数据主键）
     */
    public BusMessageDTO(String fromUser, String toUser, String title, String msgContent, String msgCategory, String busType, String busId) {
        // 调用父类构造，初始化基础消息字段
        super(fromUser, toUser, title, msgContent, msgCategory);
        this.busType = busType;
        this.busId = busId;
    }
}