package com.base.common.util.lwutil.constant;

/**
 * 系统标识常量
 * 定义系统内部集成的第三方/业务系统编码
 * 用于：接口调用、日志区分、数据来源标记
 *
 * @author base-boot
 */
public interface SystemConstant {

    /**
     * SAP 系统
     */
    String SYS_SAP = "SAP";

    /**
     * MES 生产执行系统
     */
    String SYS_MES = "MES";

    /**
     * SRM 供应商管理系统（注意：代码写的是 SRN，保持原值不变）
     */
    String SYS_SRM = "SRN";

    /**
     * OA 办公自动化系统
     */
    String SYS_OA = "OA";
}