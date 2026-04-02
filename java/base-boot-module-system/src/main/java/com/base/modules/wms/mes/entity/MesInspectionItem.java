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
 * @Description: MES 检验项目
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Data
@TableName("mes_inspection_item")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "mes_inspection_item 对象", description = "MES 检验项目")
public class MesInspectionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键 ID")
    private String id;

    /**
     * 检验项目编码
     */
    @ApiModelProperty(value = "检验项目编码")
    private String itemCode;

    /**
     * 检验项目名称
     */
    @ApiModelProperty(value = "检验项目名称")
    private String itemName;

    /**
     * 检验类型 (1-尺寸，2-外观，3-性能，4-材质，5-功能)
     */
    @ApiModelProperty(value = "检验类型 (1-尺寸，2-外观，3-性能，4-材质，5-功能)")
    private Integer inspectionType;

    /**
     * 检验方法 (1-目视，2-量具，3-仪器，4-试验)
     */
    @ApiModelProperty(value = "检验方法 (1-目视，2-量具，3-仪器，4-试验)")
    private Integer inspectionMethod;

    /**
     * 标准值
     */
    @ApiModelProperty(value = "标准值")
    private String standardValue;

    /**
     * 上限值
     */
    @ApiModelProperty(value = "上限值")
    private String upperLimit;

    /**
     * 下限值
     */
    @ApiModelProperty(value = "下限值")
    private String lowerLimit;

    /**
     * 单位
     */
    @ApiModelProperty(value = "单位")
    private String unit;

    /**
     * 抽样方案
     */
    @ApiModelProperty(value = "抽样方案")
    private String samplingPlan;

    /**
     * AQL 值
     */
    @ApiModelProperty(value = "AQL 值")
    private String aqlValue;

    /**
     * 检验等级
     */
    @ApiModelProperty(value = "检验等级")
    private String inspectionLevel;

    /**
     * 状态 (0-停用，1-启用)
     */
    @ApiModelProperty(value = "状态 (0-停用，1-启用)")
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
