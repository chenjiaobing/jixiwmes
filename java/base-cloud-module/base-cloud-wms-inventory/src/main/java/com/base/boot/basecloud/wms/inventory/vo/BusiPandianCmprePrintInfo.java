package com.base.boot.basecloud.wms.inventory.vo;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * @Description: 综合盘点
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
@Data
@ApiModel(value="busi_pandian_cmpre对象", description="综合盘点打印信息")
public class BusiPandianCmprePrintInfo implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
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
	/**存储类型编码*/
	@Excel(name = "存储类型编码", width = 15)
    @ApiModelProperty(value = "存储类型编码")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private String stortypeno;
	/**存储类型名称*/
	@Excel(name = "存储类型名称", width = 15)
    @ApiModelProperty(value = "存储类型名称")
    private String stortypename;
	/** 物料件号*/
	@Excel(name = " 物料件号", width = 15)
    @ApiModelProperty(value = " 物料件号")
    private String goodsno;
	/** 物料名称*/
	@Excel(name = " 物料名称", width = 15)
    @ApiModelProperty(value = " 物料名称")
    private String goodsname;
	/**仓位编码*/
	@Excel(name = "仓位编码", width = 15)
    @ApiModelProperty(value = "仓位编码")
    private String goodsbinno;
	/**批次*/
	@Excel(name = "批次", width = 15)
    @ApiModelProperty(value = "批次")
    private String batch;
    /**批次*/
    @Excel(name = "原厂批次", width = 15)
    @ApiModelProperty(value = "原厂批次")
    private String batchYc;
	/**库存数量*/
	@Excel(name = "库存数量", width = 15)
    @ApiModelProperty(value = "库存数量")
    private String stocknum;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String unit;
	/**库位编码*/
	@Excel(name = "库位编码", width = 15)
    @ApiModelProperty(value = "库位编码")
    private String storagecode;
	/**托盘码*/
	@Excel(name = "托盘码", width = 15)
    @ApiModelProperty(value = "托盘码")
    private String stackno;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private String status;
	/**是否删除*/
	//@Excel(name = "是否删除", width = 15)
    @ApiModelProperty(value = "是否删除")
    private Integer isDel;
    /**盘点类型*/
    @Excel(name = "盘点类型", width = 15)
    @ApiModelProperty(value = "盘点类型")
    private String pandianType;
    /**审批状态*/
    @Excel(name = "审批状态", width = 15)
    @ApiModelProperty(value = "审批状态")
    private String actStatus;
    /**盘点人员*/
    @ApiModelProperty(value = "盘点人员")
    @Excel(name = "盘点人员", width = 15, dictTable = "base_user", dicText = "user_name", dicCode = "user_no")
    @Dict(dictTable = "base_user", dicText = "user_name", dicCode = "user_no")
    private String chkUser;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
    /**每箱数量*/
    @Excel(name = "每箱数量", width = 15)
    @ApiModelProperty(value = "每箱数量")
    private String everyBoxNum;
    /**箱数*/
    @Excel(name = "箱数", width = 15)
    @ApiModelProperty(value = "箱数")
    private String chkBoxNum;
    /**零箱数*/
    @Excel(name = "零箱数", width = 15)
    @ApiModelProperty(value = "零箱数")
    private String zeroBoxNum;
    /**任务单号*/
    @Excel(name = "任务单号", width = 15)
    @ApiModelProperty(value = "任务单号")
    private String taskNo;

    /**服务编号*/
    @ApiModelProperty(value = "服务编号")
    @TableField(exist = false)
    private String serviceCode;

    /**规格*/
    @Excel(name = "规格", width = 15)
    @ApiModelProperty(value = "规格")
    private String specs;

    /**盘点数量*/
    @ApiModelProperty(value = "已完成数量")
    private java.math.BigDecimal completeNum;

    /**差异数量*/
    @ApiModelProperty(value = "差异数量")
    private java.math.BigDecimal diffNum;

    /**抽盘数量*/
    @Excel(name = "任务数量", width = 15)
    @ApiModelProperty(value = "任务数量")
    private java.math.BigDecimal taskNum;
}
