package com.base.modules.Hl.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.io.UnsupportedEncodingException;

/**
 * @Description: pds_sortorderdtl
 * @Author: base-boot
 * @Date:   2023-10-12
 * @Version: V1.0
 */
@ApiModel(value="pds_sortorderdtl对象", description="pds_sortorderdtl")
@Data
@TableName("pds_sortorderdtl")
public class PdsSortorderdtl implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键ID")
    private String id;
	/**卷烟编码*/
	@Excel(name = "卷烟编码", width = 15)
    @ApiModelProperty(value = "卷烟编码")
    private String itemid;
	/**数量*/
	@Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private java.math.BigDecimal qty;
	/**金额*/
	@Excel(name = "金额", width = 15)
    @ApiModelProperty(value = "金额")
    private java.math.BigDecimal atm;
	/**送货线路编码*/
	@Excel(name = "送货线路编码", width = 15)
    @ApiModelProperty(value = "送货线路编码")
    private String linecode;
	/**订单编号*/
    @ApiModelProperty(value = "订单编号")
    private String ordercode;
	/**批次任务*/
	@Excel(name = "批次任务", width = 15)
    @ApiModelProperty(value = "批次任务")
    private String taskcode;
	/**卷烟名称*/
	@Excel(name = "卷烟名称", width = 15)
    @ApiModelProperty(value = "卷烟名称")
    private String itemname;
	/**原始物料编码*/
	@Excel(name = "原始物料编码", width = 15)
    @ApiModelProperty(value = "原始物料编码")
    private String orgitemcode;
	/**明细行号*/
	@Excel(name = "明细行号", width = 15)
    @ApiModelProperty(value = "明细行号")
    private String num;
}
