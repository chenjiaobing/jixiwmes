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
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: MES 工作中心
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Data
@TableName("mes_work_center")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "mes_work_center 对象", description = "MES 工作中心")
public class MesWorkCenter implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键 ID")
    private String id;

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
     * 工作中心类型 (1-加工中心，2-装配线，3-检验站，4-仓库)
     */
    @ApiModelProperty(value = "工作中心类型 (1-加工中心，2-装配线，3-检验站，4-仓库)")
    private Integer type;

    /**
     * 所属车间编码
     */
    @ApiModelProperty(value = "所属车间编码")
    private String workshopCode;

    /**
     * 所属车间名称
     */
    @ApiModelProperty(value = "所属车间名称")
    private String workshopName;

    /**
     * 产能单位
     */
    @ApiModelProperty(value = "产能单位")
    private String capacityUnit;

    /**
     * 日产能
     */
    @ApiModelProperty(value = "日产能")
    private BigDecimal dailyCapacity;

    /**
     * 标准人数
     */
    @ApiModelProperty(value = "标准人数")
    private Integer standardHeadcount;

    /**
     * 设备数量
     */
    @ApiModelProperty(value = "设备数量")
    private Integer equipmentQty;

    /**
     * 状态 (0-停用，1-启用)
     */
    @ApiModelProperty(value = "状态 (0-停用，1-启用)")
    private String status;

    /**
     * 地址
     */
    @ApiModelProperty(value = "地址")
    private String address;

    /**
     * 负责人
     */
    @ApiModelProperty(value = "负责人")
    private String manager;

    /**
     * 联系电话
     */
    @ApiModelProperty(value = "联系电话")
    private String contactPhone;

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
