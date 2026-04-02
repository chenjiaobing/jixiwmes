package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 生产任务对象 pro_task
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pro_task")
public class ProTask extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 任务 ID */
    @TableId(value = "task_id", type = IdType.AUTO)
    private Long taskId;

    /** 任务编码 */
    private String taskCode;

    /** 任务名称 */
    private String taskName;

    /** 工单 ID */
    private Long workorderId;

    /** 工单编码 */
    private String workorderCode;

    /** 工单名称 */
    private String workorderName;

    /** 工作站 ID */
    private Long workstationId;

    /** 工作站编码 */
    private String workstationCode;

    /** 工作站名称 */
    private String workstationName;

    /** 工艺路线 ID */
    private Long routeId;

    /** 工艺路线编码 */
    private String routeCode;

    /** 工序 ID */
    private Long processId;

    /** 工序编码 */
    private String processCode;

    /** 工序名称 */
    private String processName;

    /** 产品 ID */
    private Long itemId;

    /** 产品编码 */
    private String itemCode;

    /** 产品名称 */
    private String itemName;

    /** 规格型号 */
    private String specification;

    /** 单位 */
    private String unitOfMeasure;

    /** 单位名称 */
    private String unitName;

    /** 排产数量 */
    private BigDecimal quantity;

    /** 已生产数量 */
    private BigDecimal quantityProduced;

    /** 合格品数量 */
    private BigDecimal quantityQuanlify;

    /** 不良品数量 */
    private BigDecimal quantityUnquanlify;

    /** 已变更数量 */
    private BigDecimal quantityChanged;

    /** 客户 ID */
    private Long clientId;

    /** 客户编码 */
    private String clientCode;

    /** 客户名称 */
    private String clientName;

    /** 客户简称 */
    private String clientNick;

    /** 计划开始时间 */
    private Date startTime;

    /** 生产时长 (分钟) */
    private Integer duration;

    /** 计划结束时间 */
    private Date endTime;

    /** 甘特图颜色代码 */
    private String colorCode;

    /** 需求日期 */
    private Date requestDate;

    /** 完工日期 */
    private Date finishDate;

    /** 取消日期 */
    private Date cancelDate;

    /** 生产状态（NORMAL-正常，STARTED-已开始，FINISHED-已完成，CANCELLED-已取消） */
    private String status;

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
