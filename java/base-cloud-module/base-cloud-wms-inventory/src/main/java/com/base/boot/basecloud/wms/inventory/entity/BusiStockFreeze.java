package com.base.boot.basecloud.wms.inventory.entity;

import java.io.Serializable;
import java.util.List;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 冻结库存
 * @Author: base-boot
 * @Date:   2022-04-06
 * @Version: V1.0
 */
@Data
@TableName("busi_stock_freeze")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_stock_freeze对象", description="冻结库存")
public class BusiStockFreeze implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
   //	 @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
   //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**OA单号*/
    @Excel(name = "冻结单号", width = 15)
   	@ApiModelProperty(value = "冻结单号")
    private java.lang.String attr1;
	/**备用2*/
    @Excel(name = "备用2", width = 15)
   	@ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
		@Excel(name = "冻结单号", width = 15)
   	@ApiModelProperty(value = "解冻单号")
    private java.lang.String attr3;
	/**备用4*/
		@Excel(name = "解冻原因", width = 15)
   	@ApiModelProperty(value = "解冻原因")
    private java.lang.String attr4;
	/**备用5*/
		@Excel(name = "冻结凭证", width = 15)
   	@ApiModelProperty(value = "冻结凭证")
    private java.lang.String attr5;
    @Excel(name = "解冻凭证", width = 15)
    @ApiModelProperty(value = "解冻凭证")
    private java.lang.String attr6;
    @Excel(name = "返回消息", width = 15)
    @ApiModelProperty(value = "返回消息")
    private java.lang.String attr7;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
	/**是否虚拟件*/
	@Excel(name = "是否虚拟件", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否虚拟件")
    private java.lang.Integer isXuni;
	/**库位编码*/
	@Excel(name = "库位编码", width = 15)
    @ApiModelProperty(value = "库位编码")
    private java.lang.String storageCode;
	/**库存数量*/
	@Excel(name = "库存数量", width = 15)
    @ApiModelProperty(value = "库存数量")
    private java.math.BigDecimal stockNum;
	/**可用数量*/
	@Excel(name = "可用数量", width = 15)
    @ApiModelProperty(value = "可用数量")
    private java.math.BigDecimal useableNum;
	/**冻结状态*/
	@Excel(name = "冻结状态", width = 15)
    @ApiModelProperty(value = "冻结状态")
    @Dict(dicCode = "freeze_status")
    private java.lang.String freezeStatus;
	/**可用类型*/
    @Excel(name = "可用类型", width = 15)
    @ApiModelProperty(value = "可用类型")
    @Dict(dicCode = "use_type")
    private java.lang.String useType;
	/**生产批次*/
	@Excel(name = "生产批次", width = 15)
    @ApiModelProperty(value = "生产批次")
    private java.lang.String produceBatchNo;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private java.lang.String unit;
	/**库位类型*/
	@Excel(name = "库位类型", width = 15)
    @ApiModelProperty(value = "库位类型")
    @Dict(dicCode = "storage_type")
    private java.lang.String storageType;
	/**托盘码*/
	@Excel(name = "托盘码", width = 15)
    @ApiModelProperty(value = "托盘码")
    private java.lang.String stackNo;
	/**冻结类型*/
	@Excel(name = "冻结类型", width = 15)
    @ApiModelProperty(value = "冻结类型")
    @Dict(dicCode = "freeze_type")
    private java.lang.String freezeType;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**冻结时间*/
	@Excel(name = "冻结时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "冻结时间")
    private java.util.Date freezeTime;
	/**冻结人*/
	@Excel(name = "冻结人", width = 15)
    @ApiModelProperty(value = "冻结人")
    private java.lang.String freezeUser;
	/**解冻时间*/
	@Excel(name = "解冻时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "解冻时间")
    private java.util.Date jdTime;
	/**解冻人*/
	@Excel(name = "解冻人", width = 15)
    @ApiModelProperty(value = "解冻人")
    private java.lang.String jdUser;
	/**解冻原因*/
	@Excel(name = "解冻原因", width = 15)
    @ApiModelProperty(value = "解冻原因")
    private java.lang.String jdDesc;
	/**解冻备注*/
	@Excel(name = "解冻备注", width = 15)
    @ApiModelProperty(value = "解冻备注")
    private java.lang.String jdRemark;

    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;

    /**存储类型编号*/
    @Excel(name = "存储类型编号", width = 15)
    @ApiModelProperty(value = "存储类型编号")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private java.lang.String storTypeNo;
    /**存储类型名称*/
    @Excel(name = "存储类型名称", width = 15)
    @ApiModelProperty(value = "存储类型名称")
    private java.lang.String storTypeName;
    /**生产日期*/
    @Excel(name = "生产日期", width = 15)
    @ApiModelProperty(value = "生产日期")
    private java.lang.String imBatchNo;
    /**审批状态*/
    @Excel(name = "审批状态", width = 15)
    @ApiModelProperty(value = "审批状态")
    private java.lang.String actStatus;
    /**每个任务库存的唯一编号*/
    @Excel(name = "每个任务库存的唯一编号", width = 15)
    @ApiModelProperty(value = "每个任务库存的唯一编号")
    private java.lang.String uniqueNo;
    /**仓库*/
    @Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private java.lang.String warehouseCode;

    /**attr8*/
    @Excel(name = "冻结附件", width = 15)
    @ApiModelProperty(value = "attr8")
    private java.lang.String attr8;
    /**attr9*/
    @Excel(name = "解冻附件", width = 15)
    @ApiModelProperty(value = "attr9")
    private java.lang.String attr9;
    /**attr10*/
    @Excel(name = "attr10", width = 15)
    @ApiModelProperty(value = "attr10")
    private java.lang.String attr10;

    @TableField(exist = false)
    private List<BusiStock> stocks;
}
