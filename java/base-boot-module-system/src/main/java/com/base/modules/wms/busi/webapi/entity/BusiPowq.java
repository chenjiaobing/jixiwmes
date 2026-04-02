package com.base.modules.wms.busi.webapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 采购订单详情
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@ApiModel(value="busi_po_wq对象", description="采购订单未清")
@Data
@TableName("v_busi_po_wq")
public class BusiPowq implements Serializable {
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
    private String poNo;


    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private String warehouseCode;
    /**工厂*/
    @Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private String factory;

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
    /**订单数量*/
    @Excel(name = "未清数量", width = 15)
    @ApiModelProperty(value = "未清数量")
    private java.math.BigDecimal wqNum;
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


    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplyNo;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
    /**联系人*/
    @Excel(name = "联系人", width = 15)
    @ApiModelProperty(value = "联系人")
    private String contacts;
    /**手机*/
    @Excel(name = "手机", width = 15)
    @ApiModelProperty(value = "手机")
    private String phoneNum;
    /**地址*/
    @Excel(name = "地址", width = 15)
    @ApiModelProperty(value = "地址")
    private String addr;
    /**备注*/
    @Excel(name = "抬头备注", width = 15)
    @ApiModelProperty(value = "抬头备注")
    private String hremark;
    /**计划到货时间*/
    @Excel(name = "计划到货时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "计划到货时间")
    private Date planTime;
    /**附件*/
    @Excel(name = "附件", width = 15)
    @ApiModelProperty(value = "附件")
    private String poFileId;
    /**采购组织*/
    @Excel(name = "采购组织", width = 15, dicCode = "po_org")
    @Dict(dicCode = "po_org")
    @ApiModelProperty(value = "采购组织")
    private String poOrg;
    /**采购组*/
    @Excel(name = "采购组", width = 15, dicCode = "po_group")
    @Dict(dicCode = "po_group")
    @ApiModelProperty(value = "采购组")
    private String poGroup;
    /**采购员*/
    @Excel(name = "采购员", width = 15, dicCode = "PO_cgy")
    @Dict(dicCode = "PO_cgy")
    @ApiModelProperty(value = "采购员")
    private String poCgy;
    /**地址*/
    @Excel(name = "来料类型", width = 15)
    @ApiModelProperty(value = "来料类型")
    @TableField(exist = false)
    private String imGoodsType = "lcj";
}
