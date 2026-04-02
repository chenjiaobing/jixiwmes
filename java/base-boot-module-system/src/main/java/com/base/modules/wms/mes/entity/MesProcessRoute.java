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
 * @Description: MES 工艺路线
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Data
@TableName("mes_process_route")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "mes_process_route 对象", description = "MES 工艺路线")
public class MesProcessRoute implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键 ID")
    private String id;

    /**
     * 工艺路线编码
     */
    @ApiModelProperty(value = "工艺路线编码")
    private String routeCode;

    /**
     * 工艺路线名称
     */
    @ApiModelProperty(value = "工艺路线名称")
    private String routeName;

    /**
     * 适用产品编码
     */
    @ApiModelProperty(value = "适用产品编码")
    private String productCode;

    /**
     * 适用产品名称
     */
    @ApiModelProperty(value = "适用产品名称")
    private String productName;

    /**
     * 版本
     */
    @ApiModelProperty(value = "版本")
    private String version;

    /**
     * 状态 (0-草稿，1-生效，2-停用)
     */
    @ApiModelProperty(value = "状态 (0-草稿，1-生效，2-停用)")
    private String status;

    /**
     * 总工序数
     */
    @ApiModelProperty(value = "总工序数")
    private Integer totalOperationQty;

    /**
     * 总标准工时 (分钟)
     */
    @ApiModelProperty(value = "总标准工时 (分钟)")
    private Double totalStandardTime;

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
