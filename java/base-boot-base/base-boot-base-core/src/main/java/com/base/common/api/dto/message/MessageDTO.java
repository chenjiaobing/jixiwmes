package com.base.common.api.dto.message;

import com.base.common.constant.CommonConstant;
import lombok.Data;

import java.io.Serializable;

/**
 * 消息传输基础 DTO
 * <p>
 * 作用：定义系统中最基础的消息结构，作为所有消息类的父类
 * 提供：发送人、接收人、标题、内容、消息类型等基础字段
 *
 * @author base
 */
@Data
public class MessageDTO implements Serializable {

    private static final long serialVersionUID = -5690444483968058442L;

    /**
     * 发送人（用户登录账号）
     */
    protected String fromUser;

    /**
     * 接收人（用户登录账号）
     */
    protected String toUser;

    /**
     * 是否发送给所有人
     * true：全员消息
     * false：指定用户消息
     */
    protected boolean toAll;

    /**
     * 消息标题
     */
    protected String title;

    /**
     * 消息内容
     */
    protected String content;

    /**
     * 消息分类
     * 1：普通消息
     * 2：系统消息（默认）
     *
     * @see CommonConstant
     */
    protected String category;

    /**
     * 无参构造
     * 序列化、反射、框架自动封装时必须保留
     */
    public MessageDTO() {
    }

    /**
     * 构造方法 - 基础消息（默认归类为【系统消息】）
     *
     * @param fromUser 发送人账号
     * @param toUser   接收人账号
     * @param title    消息标题
     * @param content  消息内容
     */
    public MessageDTO(String fromUser, String toUser, String title, String content) {
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.title = title;
        this.content = content;
        // 默认设置为 系统消息
        this.category = CommonConstant.MSG_CATEGORY_2;
    }

    /**
     * 构造方法 - 支持自定义消息类型
     *
     * @param fromUser 发送人账号
     * @param toUser   接收人账号
     * @param title    消息标题
     * @param content  消息内容
     * @param category 消息分类 1=普通消息 / 2=系统消息
     */
    public MessageDTO(String fromUser, String toUser, String title, String content, String category) {
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.title = title;
        this.content = content;
        this.category = category;
    }

}