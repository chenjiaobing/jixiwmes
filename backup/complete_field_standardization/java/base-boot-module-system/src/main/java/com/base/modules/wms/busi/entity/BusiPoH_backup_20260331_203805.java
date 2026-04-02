package com.base.modules.wms.busi.entity;

import java.io.Serializable;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 采购订单
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@ApiModel(value="busi_po_h对象", description="采购订单")
@Data
@TableName("busi_po_h")
public class BusiPoH implements Serializable {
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
	/**租户*/
	//	@Excel(name = "租户", width = 15)
    @ApiModelProperty(value = "租户")
    private String tenantId;
	/**是否删除*/
	//@Excel(name = "是否删除", width = 15)
    @ApiModelProperty(value = "是否删除")
    private String isDel;
	/**采购单号*/
	@Excel(name = "采购单号", width = 15)
    @ApiModelProperty(value = "采购单号")
    private String poNo;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplyNo;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplyName;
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
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
	/**计划到货时间*/
	@Excel(name = "计划到货时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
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
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "po_status")
    @Dict(dicCode = "po_status")
    @ApiModelProperty(value = "状态")
    private String status;
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private String whNo;
    /**工厂*/
    @Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private String factory;
    
	// ==================== 销售计划驱动新增字段 ====================
    
	/**采购类型：PR-采购申请，PO-采购订单*/
	@Excel(name = "采购类型", width = 15, dicCode = "po_type")
    @Dict(dicCode = "po_type")
    @ApiModelProperty(value = "采购类型")
    private String poType;
    
	/**关联销售计划号*/
	@Excel(name = "关联销售计划号", width = 15)
    @ApiModelProperty(value = "关联销售计划号")
    private String salesPlanNo;
    
	/**关联采购申请号*/
	@Excel(name = "关联采购申请号", width = 15)
    @ApiModelProperty(value = "关联采购申请号")
    private String purchaseReqNo;
    
	/**紧急标志：0-普通，1-紧急*/
	@Excel(name = "紧急标志", width = 15)
    @ApiModelProperty(value = "紧急标志")
    private String urgentFlag;
    
	/**审核备注*/
	@Excel(name = "审核备注", width = 15)
    @ApiModelProperty(value = "审核备注")
    private String auditRemark;
    
	/**审核时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "审核时间")
    private Date auditTime;
}
