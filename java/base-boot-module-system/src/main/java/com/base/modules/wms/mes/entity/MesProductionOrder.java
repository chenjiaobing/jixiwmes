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
 * @Description: MES 生产工单
 * @Author: jeecg-boot
 * @Date: 2026-04-01
 * @Version: V1.0
 */
@Data
@TableName("mes_production_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "mes_production_order 对象", description = "MES 生产工单")
public class MesProductionOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键 ID")
    private String id;

    /**
     * 工单编号
     */
    @ApiModelProperty(value = "工单编号")
    private String orderNo;

    /**
     * 产品编码
     */
    @ApiModelProperty(value = "产品编码")
    private String productCode;

    /**
     * 产品名称
     */
    @ApiModelProperty(value = "产品名称")
    private String productName;

    /**
     * 产品规格型号
     */
    @ApiModelProperty(value = "产品规格型号")
    private String productSpec;

    /**
     * 计划数量
     */
    @ApiModelProperty(value = "计划数量")
    private Integer planQty;

    /**
     * 已完成数量
     */
    @ApiModelProperty(value = "已完成数量")
    private Integer completedQty;

    /**
     * 不合格品数量
     */
    @ApiModelProperty(value = "不合格品数量")
    private Integer rejectQty;

    /**
     * 单位
     */
    @ApiModelProperty(value = "单位")
    private String unit;

    /**
     * 计划开始日期
     */
    @ApiModelProperty(value = "计划开始日期")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date planStartDate;

    /**
     * 计划结束日期
     */
    @ApiModelProperty(value = "计划结束日期")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date planEndDate;

    /**
     * 实际开始日期
     */
    @ApiModelProperty(value = "实际开始日期")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualStartDate;

    /**
     * 实际结束日期
     */
    @ApiModelProperty(value = "实际结束日期")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualEndDate;

    /**
     * 优先级 (1-紧急，2-优先，3-普通，4-低)
     */
    @ApiModelProperty(value = "优先级 (1-紧急，2-优先，3-普通，4-低)")
    private Integer priority;

    /**
     * 状态 (0-待下达，1-已下达，2-生产中，3-已完工，4-已关闭)
     */
    @ApiModelProperty(value = "状态 (0-待下达，1-已下达，2-生产中，3-已完工，4-已关闭)")
    private String status;

    /**
     * 车间编码
     */
    @ApiModelProperty(value = "车间编码")
    private String workshopCode;

    /**
     * 生产线编码
     */
    @ApiModelProperty(value = "生产线编码")
    private String productionLineCode;

    /**
     * 工作中心编码
     */
    @ApiModelProperty(value = "工作中心编码")
    private String workCenterCode;

    /**
     * 工艺路线编码
     */
    @ApiModelProperty(value = "工艺路线编码")
    private String processRouteCode;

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
     * 所属部门
     */
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;

    /**
     * 删除标志 (0-未删除，1-已删除)
     */
    @ApiModelProperty(value = "删除标志 (0-未删除，1-已删除)")
    private Integer delFlag;
}
