package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * 工艺路线工序对象 pro_route_process
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pro_route_process")
public class ProRouteProcess extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 记录 ID */
    @TableId(value = "record_id", type = IdType.AUTO)
    private Long recordId;

    /** 工艺路线 ID */
    private Long routeId;

    /** 工序 ID */
    private Long processId;

    /** 工序编码 */
    private String processCode;

    /** 工序名称 */
    private String processName;

    /** 工序顺序号 */
    private Integer orderNum;

    /** 下一工序 ID */
    private Long nextProcessId;

    /** 下一工序编码 */
    private String nextProcessCode;

    /** 下一工序名称 */
    private String nextProcessName;

    /** 衔接类型 (SS-完成开始，FF-开始完成等) */
    private String linkType;

    /** 默认准备时间 (分钟) */
    private Integer defaultPreTime;

    /** 默认后续时间 (分钟) */
    private Integer defaultSufTime;

    /** 甘特图颜色代码 */
    private String colorCode;

    /** 关键工序标识 */
    private String keyFlag;

    /** 是否检验 (Y:是，N:否) */
    private String isCheck;

    /** 备注 */
    private String remark;

    /** 预留字段 1 */
    private String attr1;

    /** 预留字段 2 */
    private String attr2;

    /** 预留字段 3 */
    private Integer attr3;

    /** 预留字段 4 */
    private Integer attr4;
}
