package com.base.boot.basecloud.wms.inventory.entity;

import java.io.Serializable;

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
 * @Description: 综合盘点
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
@Data
@TableName("busi_pandian_cmpre")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_pandian_cmpre对象", description="综合盘点")
public class BusiPandianCmpre implements Serializable {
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
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
    /**复盘标记*/
//	//	@Excel(name = "备用1", width = 15)
    @ApiModelProperty(value = "复盘标记")
    private java.lang.String attr1;
    /**关联单号*/
    //	@Excel(name = "备用2", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String attr2;
    /**备用3*/
    //	@Excel(name = "备用3", width = 15)
    @ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
    /**备用4*/
    //	@Excel(name = "备用4", width = 15)
    @ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
    /**备用5*/
    //	@Excel(name = "备用5", width = 15)
    @ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**存储类型编码*/
	@Excel(name = "存储类型编码", width = 15)
    @ApiModelProperty(value = "存储类型编码")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private java.lang.String stortypeno;
	/**存储类型名称*/
	@Excel(name = "存储类型名称", width = 15)
    @ApiModelProperty(value = "存储类型名称")
    private java.lang.String stortypename;
	/** 物料件号*/
	@Excel(name = " 物料件号", width = 15)
    @ApiModelProperty(value = " 物料件号")
    private java.lang.String goodsno;
	/** 物料名称*/
	@Excel(name = " 物料名称", width = 15)
    @ApiModelProperty(value = " 物料名称")
    private java.lang.String goodsname;
	/**仓位编码*/
	@Excel(name = "仓位编码", width = 15)
    @ApiModelProperty(value = "仓位编码")
    private java.lang.String goodsbinno;
	/**批次*/
	@Excel(name = "批次", width = 15)
    @ApiModelProperty(value = "批次")
    private java.lang.String batch;
    /**批次*/
    @Excel(name = "原厂批次", width = 15)
    @ApiModelProperty(value = "原厂批次")
    private java.lang.String batchYc;
	/**库存数量*/
	@Excel(name = "库存数量", width = 15)
    @ApiModelProperty(value = "库存数量")
    private java.lang.String stocknum;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private java.lang.String unit;
	/**库位编码*/
	@Excel(name = "库位编码", width = 15)
    @ApiModelProperty(value = "库位编码")
    private java.lang.String storagecode;
	/**托盘码*/
	@Excel(name = "托盘码", width = 15)
    @ApiModelProperty(value = "托盘码")
    private java.lang.String stackno;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
	/**是否删除*/
	//@Excel(name = "是否删除", width = 15)
    @ApiModelProperty(value = "是否删除")
    private java.lang.Integer isDel;
    /**盘点类型*/
    @Excel(name = "盘点类型", width = 15)
    @ApiModelProperty(value = "盘点类型")
    private java.lang.String pandianType;
    /**审批状态*/
    @Excel(name = "审批状态", width = 15)
    @ApiModelProperty(value = "审批状态")
    private java.lang.String actStatus;
    /**盘点人员*/
    @ApiModelProperty(value = "盘点人员")
    @Excel(name = "盘点人员", width = 15, dictTable = "base_user", dicText = "user_name", dicCode = "user_no")
    @Dict(dictTable = "base_user", dicText = "user_name", dicCode = "user_no")
    private java.lang.String chkUser;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
    /**每箱数量*/
    @Excel(name = "每箱数量", width = 15)
    @ApiModelProperty(value = "每箱数量")
    private java.lang.String everyBoxNum;
    /**箱数*/
    @Excel(name = "箱数", width = 15)
    @ApiModelProperty(value = "箱数")
    private java.lang.String chkBoxNum;
    /**零箱数*/
    @Excel(name = "零箱数", width = 15)
    @ApiModelProperty(value = "零箱数")
    private java.lang.String zeroBoxNum;
    /**任务单号*/
    @Excel(name = "任务单号", width = 15)
    @ApiModelProperty(value = "任务单号")
    private java.lang.String taskNo;

    /**服务编号*/
    @ApiModelProperty(value = "服务编号")
    @TableField(exist = false)
    private java.lang.String serviceCode;

    /**仓库*/
    @ApiModelProperty(value = "仓库")
    private java.lang.String warehouseCode;

    /**特殊库存*/
    @ApiModelProperty(value = "特殊库存")
    private java.lang.String useType;
}
