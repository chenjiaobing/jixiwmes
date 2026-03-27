package com.base.common.constant;

/**
 * WebSocket 消息常量类
 */
public class WebsocketConst {

    /**
     * 消息JSON KEY - 命令类型
     */
    public static final String MSG_CMD = "cmd";

    /**
     * 消息JSON KEY - 消息ID
     */
    public static final String MSG_ID = "msgId";

    /**
     * 消息JSON KEY - 消息内容
     */
    public static final String MSG_TXT = "msgTxt";

    /**
     * 消息JSON KEY - 用户ID
     */
    public static final String MSG_USER_ID = "userId";

    /**
     * 命令类型 - 心跳检测
     */
    public static final String CMD_CHECK = "heartcheck";

    /**
     * 命令类型 - 用户消息
     */
    public static final String CMD_USER = "user";

    /**
     * 命令类型 - 系统主题通知
     */
    public static final String CMD_TOPIC = "topic";

    /**
     * 命令类型 - 邮件消息
     */
    public static final String CMD_EMAIL = "email";

    /**
     * 命令类型 - 会议签到
     */
    public static final String CMD_SIGN = "sign";

    /**
     * 命令类型 - 新闻发布/取消
     */
    public static final String NEWS_PUBLISH = "publish";

}