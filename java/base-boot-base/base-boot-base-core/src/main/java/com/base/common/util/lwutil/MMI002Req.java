package com.base.common.util.lwutil;

import lombok.Data;

/**
 * SAP接口 MMI002 请求参数实体
 * 用途：物料主数据查询接口请求参数
 *
 * @author base-boot
 */
@Data
public class MMI002Req {

        /**
         * 物料编码（起始）
         */
        private String beginMatnr;

        /**
         * 物料编码（结束）
         */
        private String endMatnr;

        /**
         * 开始日期（格式：YYYYMMDD）
         */
        private String beginDate;

        /**
         * 开始时间（格式：HHMMSS）
         */
        private String beginTime;

        /**
         * 结束日期（格式：YYYYMMDD）
         */
        private String endDate;

        /**
         * 结束时间（格式：HHMMSS）
         */
        private String endTime;

        /**
         * 工厂代码
         */
        private String factory;

        /**
         * 是否获取MRP视图
         * 空：不获取 | 有值：获取
         */
        private String ztab3;
}