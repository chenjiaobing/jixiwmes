package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;

import java.math.BigDecimal;

/**
 * BOM 变更历史对象 base_bom_change_log
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_bom_change_log")
public class BaseBomChangeLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 变更记录 ID */
    @TableId(value = "log_id", type = IdType.AUTO)
    private Long logId;

    /** BOM ID */
    private Long bomId;

    /** 变更类型（ADD-新增，UPDATE-修改，DELETE-删除） */
    private String changeType;

    /** 变更前内容（JSON） */
    private String beforeContent;

    /** 变更后内容（JSON） */
    private String afterContent;

    /** 变更原因 */
    private String changeReason;

    /** 变更人 */
    private String changeBy;

    /** 变更时间 */
    private String changeTime;

    /** 备注 */
    private String remark;
}
