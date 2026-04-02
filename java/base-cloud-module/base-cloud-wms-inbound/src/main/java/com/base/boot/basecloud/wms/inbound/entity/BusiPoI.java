package com.base.boot.basecloud.wms.inbound.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import java.util.Date;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 采购订单详情
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@ApiModel(value="busi_po_i对象", description="采购订单详情")
@Data
@TableName("busi_po_i")
public class BusiPoI implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**采购订单号*/
    @ApiModelProperty(value = "采购订单号")
    @Excel(name = "采购订单号", width = 15)
    private String poNo;
	/**项目号*/
	@Excel(name = "项目号", width = 15)
    @ApiModelProperty(value = "项目号")
    private String poItem;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;
	/**订单数量*/
	@Excel(name = "订单数量", width = 15)
    @ApiModelProperty(value = "订单数量")
    private java.math.BigDecimal poNum;
	/**已清数量*/
	@Excel(name = "已清数量", width = 15)
    @ApiModelProperty(value = "已清数量")
    private java.math.BigDecimal yqNum;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String unit;
	/**批次*/
	@Excel(name = "批次", width = 15)
    @ApiModelProperty(value = "批次")
    private String batchNo;
	/**是否退货*/
	@Excel(name = "是否退货", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否退货")
    private String isReturn;
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "po_item_status")
	@Dict(dicCode = "po_item_status")
    @ApiModelProperty(value = "状态")
    private String status;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private String linkNo;
    /**来料类型*/
    @Excel(name = "来料类型", width = 15, dicCode = "im_Goods_Type")
    @ApiModelProperty(value = "来料类型")
    @Dict(dicCode = "im_Goods_Type")
    private java.lang.String imMaterialType;
}
