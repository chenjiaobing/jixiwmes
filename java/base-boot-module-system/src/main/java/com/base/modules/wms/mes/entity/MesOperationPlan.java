package com.base.modules.wms.mes.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: MES 工序计划
 * @Author: jeecg-boot
 * @Date: 2026-04-01
 * @Version: V1.0
 */
@Data
@TableName("mes_operation_plan")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "mes_operation_plan 对象", description = "MES 工序计划")
public class MesOperationPlan implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键 ID")
    private String id;

    /**
     * 工单 ID
     */
    @ApiModelProperty(value = "工单 ID")
    private String productionOrderId;

    /**
     * 工单编号
     */
    @ApiModelProperty(value = "工单编号")
    private String orderNo;

    /**
     * 工序编码
     */
    @ApiModelProperty(value = "工序编码")
    private String operationCode;

    /**
     * 工序名称
     */
    @ApiModelProperty(value = "工序名称")
    private String operationName;

    /**
     * 工序顺序
     */
    @ApiModelProperty(value = "工序顺序")
    private Integer operationSeq;

    /**
     * 工作中心编码
     */
    @ApiModelProperty(value = "工作中心编码")
    private String workCenterCode;

    /**
     * 工作中心名称
     */
    @ApiModelProperty(value = "工作中心名称")
    private String workCenterName;

    /**
     * 计划数量
     */
    @ApiModelProperty(value = "计划数量")
    private Integer planQty;

    /**
     * 合格数量
     */
    @ApiModelProperty(value = "合格数量")
    private Integer passQty;

    /**
     * 不合格数量
     */
    @ApiModelProperty(value = "不合格数量")
    private Integer rejectQty;

    /**
     * 报废数量
     */
    @ApiModelProperty(value = "报废数量")
    private Integer scrapQty;

    /**
     * 标准工时 (分钟)
     */
    @ApiModelProperty(value = "标准工时 (分钟)")
    private Double standardTime;

    /**
     * 实际工时 (分钟)
     */
    @ApiModelProperty(value = "实际工时 (分钟)")
    private Double actualTime;

    /**
     * 计划开始时间
     */
    @ApiModelProperty(value = "计划开始时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date planStartTime;

    /**
     * 计划结束时间
     */
    @ApiModelProperty(value = "计划结束时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date planEndTime;

    /**
     * 实际开始时间
     */
    @ApiModelProperty(value = "实际开始时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualStartTime;

    /**
     * 实际结束时间
     */
    @ApiModelProperty(value = "实际结束时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualEndTime;

    /**
     * 状态 (0-待生产，1-生产中，2-已完成，3-已暂停)
     */
    @ApiModelProperty(value = "状态 (0-待生产，1-生产中，2-已完成，3-已暂停)")
    private String status;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private String createBy;

    /**
     * 创建日期
     */
    @ApiModelProperty(value = "创建日期")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    private String updateBy;

    /**
     * 更新日期
     */
    @ApiModelProperty(value = "更新日期")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 删除标志 (0-未删除，1-已删除)
     */
    @ApiModelProperty(value = "删除标志 (0-未删除，1-已删除)")
    private Integer delFlag;
}
