package com.base.modules.wms.busi.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;

/**
 * @Description: 库存表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("busi_stock")
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_stock对象", description="库存表")
public class BusiStock implements Serializable {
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
   //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**说明*/
    @Excel(name = "说明", width = 15)
   	@ApiModelProperty(value = "说明")
    private java.lang.String attr1;
	/**BIN值*/
//    @Excel(name = "BIN值", width = 15)
//   	@ApiModelProperty(value = "BIN值")
    private java.lang.String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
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
//	@Excel(name = "是否虚拟件", width = 15,dicCode = "is_select")
//    @ApiModelProperty(value = "是否虚拟件")
    @Dict(dicCode = "is_select")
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
    /**占用库存数量*/
    @TableField(exist = false)
    private java.math.BigDecimal occupyNum;

    /**冻结状态*/
	@Excel(name = "冻结状态", width = 15)
    @ApiModelProperty(value = "冻结状态")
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
	/**生产日期*/
	@Excel(name = "生产日期", width = 15)
    @ApiModelProperty(value = "生产日期")
    private java.lang.String imBatchNo;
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
    /**收货单号*/
    @Excel(name = "收货单号", width = 15)
    @ApiModelProperty(value = "收货单号")
    private java.lang.String imNo;
    /**每个任务库存的唯一编号*/
    @Excel(name = "每个任务库存的唯一编号", width = 15)
    @ApiModelProperty(value = "每个任务库存的唯一编号")
    private java.lang.String uniqueNo;
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String whNo;
    /**返修标志*/
    @Excel(name = "返修标志", width = 15)
    @ApiModelProperty(value = "返修标志")
    private java.lang.String fxFlag;
    /**入库日期*/
    @Excel(name = "入库日期", width = 15)
    @ApiModelProperty(value = "入库日期")
    private java.lang.String imDate;

    /**服务编号*/
    @ApiModelProperty(value = "服务编号")
    @TableField(exist = false)
    private java.lang.String serviceCode;

    /**服务类型*/
    @ApiModelProperty(value = "服务类型")
    @TableField(exist = false)
    private java.lang.String serviceType;

    /**移动数量*/
    @ApiModelProperty(value = "移动数量")
    @TableField(exist = false)
    private java.math.BigDecimal completeNum;
    /**盛具*/
    @ApiModelProperty(value = "盛具")
    @TableField(exist = false)
    private java.lang.String tarStackNo;
    /**目标储位*/
    @ApiModelProperty(value = "目标储位")
    @TableField(exist = false)
    private java.lang.String tarStorage;

    /**订单取消*/
    @ApiModelProperty(value = "订单取消")
    @TableField(exist = false)
    private java.lang.String djqx;

    /**物料条码*/
    
    @Excel(name = "物料条码", width = 15)
    @ApiModelProperty(value = "物料条码")
    private java.lang.String barCode;
    
    /**oms 订单 id*/
    @Excel(name = "源订单号", width = 15)
    @ApiModelProperty(value = "源订单号")
    private java.lang.String omsOrderid;
    /**BIN 值*/
    @Excel(name = "BIN 值", width = 15)
    @ApiModelProperty(value = "BIN 值")
    private java.lang.String binv;
    
    /**关联销售计划号*/
    @Excel(name = "关联销售计划号", width = 15)
    @ApiModelProperty(value = "关联销售计划号")
    private java.lang.String salesPlanNo;
    
    /**关联排程编号*/
    @Excel(name = "关联排程编号", width = 15)
    @ApiModelProperty(value = "关联排程编号")
    private java.lang.String scheduleNo;
    
    /**需求类型：SALES-销售需求，PROD-生产需求*/
    @Excel(name = "需求类型", width = 15)
    @ApiModelProperty(value = "需求类型")
    private java.lang.String demandType;


}
