package com.base.common.api.dto;

import lombok.Data;
import org.jeecg.common.system.vo.LoginUser;

import java.io.Serializable;
import java.util.Date;

/**
 * 系统日志 DTO
 * 微服务（Cloud）API 远程调用专用传输对象
 * 用于：操作日志、登录日志、定时任务日志的远程传输
 *
 * @author base
 */
@Data
public class LogDTO implements Serializable {

    private static final long serialVersionUID = 8482720462943906924L;

    /**
     * 日志内容（操作描述）
     */
    private String logContent;

    /**
     * 日志类型
     * 0：操作日志
     * 1：登录日志
     * 2：定时任务日志
     */
    private Integer logType;

    /**
     * 操作类型
     * 1：添加
     * 2：修改
     * 3：删除
     */
    private Integer operateType;

    /**
     * 登录用户信息
     * 【安全】已经实现Serializable，可正常远程传输
     */
    private LoginUser loginUser;

    /**
     * 日志ID（主键）
     */
    private String id;

    /**
     * 创建人（账号）
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 请求耗时（毫秒）
     */
    private Long costTime;

    /**
     * 操作IP地址
     */
    private String ip;

    /**
     * 请求参数（JSON格式）
     */
    private String requestParam;

    /**
     * 请求类型（GET/POST/PUT/DELETE）
     */
    private String requestType;

    /**
     * 请求路径URL
     */
    private String requestUrl;

    /**
     * 后台方法全路径（类名+方法名）
     */
    private String method;

    /**
     * 操作人用户名称
     */
    private String username;

    /**
     * 操作人用户ID（账号）
     */
    private String userid;

    /**
     * 业务数据ID
     */
    private String dataId;

    /**
     * 业务表名 / 实体全类名
     */
    private String dataTable;

    /**
     * 无参构造
     * 序列化、反射必需
     */
    public LogDTO() {
    }

    /**
     * 基础构造（仅日志内容+类型）
     * @param logContent 日志内容
     * @param logType 日志类型
     * @param operateType 操作类型
     */
    public LogDTO(String logContent, Integer logType, Integer operateType) {
        this.logContent = logContent;
        this.logType = logType;
        this.operateType = operateType;
    }

    /**
     * 带用户信息的构造（常用）
     * @param logContent 日志内容
     * @param logType 日志类型
     * @param operateType 操作类型
     * @param loginUser 登录用户
     */
    public LogDTO(String logContent, Integer logType, Integer operateType, LoginUser loginUser) {
        this.logContent = logContent;
        this.logType = logType;
        this.operateType = operateType;
        this.loginUser = loginUser;
    }
}