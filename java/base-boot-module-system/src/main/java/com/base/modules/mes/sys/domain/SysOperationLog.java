package com.base.modules.mes.sys.domain;

import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统操作日志实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysOperationLog extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 日志 ID */
    private Long operationId;

    /** 模块标题 */
    private String title;

    /** 业务类型 */
    private String businessType;

    /** 请求方法 */
    private String method;

    /** 请求方式 */
    private String requestMethod;

    /** 操作类别 */
    private String operatorType;

    /** 操作人员 ID */
    private Long operId;

    /** 操作人员姓名 */
    private String operName;

    /** 部门名称 */
    private String deptName;

    /** 请求 URL */
    private String operUrl;

    /** 主机地址 */
    private String operIp;

    /** 操作地点 */
    private String operLocation;

    /** 浏览器类型 */
    private String browser;

    /** 操作系统 */
    private String os;

    /** 请求参数 */
    private String operParam;

    /** 返回参数 */
    private String jsonResult;

    /** 操作状态 */
    private Integer status;

    /** 错误消息 */
    private String errorMsg;

    /** 开始时间 */
    private Long startTime;

    /** 完成时间 */
    private Long endTime;

    /** 消耗时间 (毫秒) */
    private Long costTime;

    /** 备注 */
    private String remark;
}
