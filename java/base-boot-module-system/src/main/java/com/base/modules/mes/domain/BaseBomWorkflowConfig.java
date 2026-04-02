package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;

/**
 * BOM 工作流配置对象 base_bom_workflow_config
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_bom_workflow_config")
public class BaseBomWorkflowConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 配置 ID */
    @TableId(value = "config_id", type = IdType.AUTO)
    private Long configId;

    /** 工作流类型（BOM_CHANGE-变更审批，VERSION_RELEASE-版本发布，SUBSTITUTE_ENABLE-替代料启用） */
    private String workflowType;

    /** 流程定义 Key */
    private String processKey;

    /** 流程名称 */
    private String processName;

    /** 审批级别数 */
    private Integer approvalLevels;

    /** 是否启用 */
    private String enableFlag;

    /** 备注 */
    private String remark;
}
