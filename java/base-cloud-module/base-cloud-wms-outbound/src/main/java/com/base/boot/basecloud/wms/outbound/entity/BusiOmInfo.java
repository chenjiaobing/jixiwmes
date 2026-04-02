package com.base.boot.basecloud.wms.outbound.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 出库详细表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="busi_om_info对象", description="出库详细表")
@Data
@TableName("busi_om_info")
public class BusiOmInfo implements Serializable {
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
	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**再次生成发料任务的数量越库任务使用*/
    @Excel(name = "再次生成发料任务的数量", width = 15)
   	@ApiModelProperty(value = "再次生成发料任务的数量")
    private java.lang.String attr1;
	/**线边工位*/
    @Excel(name = "线边工位", width = 15)
   	@ApiModelProperty(value = "线边工位")
    private java.lang.String attr2;
	/**上线出库子件数量*/
    @Excel(name = "上线出库子件数量", width = 15)
   	@ApiModelProperty(value = "上线出库子件数量")
    private java.lang.String attr3;
	/**起始位置*/
    @Excel(name = "起始位置", width = 15)
   	@ApiModelProperty(value = "起始位置")
    private java.lang.String attr4;
	/**目的类型*/
    @Excel(name = "目的类型", width = 15)
   	@ApiModelProperty(value = "目的类型")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**出库单号*/
    @ApiModelProperty(value = "出库单号")
    private java.lang.String omNo;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
	/**计划数量*/
	@Excel(name = "计划数量", width = 15)
    @ApiModelProperty(value = "计划数量")
    private java.math.BigDecimal planNum;
    /**已生成数量*/
    @Excel(name = "已生成数量", width = 15)
    @ApiModelProperty(value = "已生成数量")
    private java.math.BigDecimal genNum;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private java.lang.String unit;
	/**完成数量*/
	@Excel(name = "完成数量", width = 15)
    @ApiModelProperty(value = "完成数量")
    private java.math.BigDecimal completeNum;
	/**取消数量*/
	@Excel(name = "取消数量", width = 15)
    @ApiModelProperty(value = "取消数量")
    private java.math.BigDecimal clearNum;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**行项目号*/
	@Excel(name = "行项目号", width = 15)
    @ApiModelProperty(value = "行项目号")
    private java.lang.String lineItemNo;
    /**是否逆向*/
    @Excel(name = "是否逆向", width = 15)
    @ApiModelProperty(value = "是否逆向")
    private java.lang.Integer isReverse;
    /**规格*/
    @Excel(name = "规格", width = 15)
    @ApiModelProperty(value = "规格")
    private java.lang.String specs;
    /**箱数*/
    @Excel(name = "箱数", width = 15)
    @ApiModelProperty(value = "箱数")
    private BigDecimal boxNum;
    /**箱号*/
    @Excel(name = "箱号", width = 15)
    @ApiModelProperty(value = "箱号")
    private java.lang.String boxNo;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
    /**波次编号*/
    @Excel(name = "波次编号", width = 15)
    @ApiModelProperty(value = "波次编号")
    private java.lang.String bcNo;
    /**生产批次*/
    @Excel(name = "生产批次", width = 15)
    @ApiModelProperty(value = "生产批次")
    private java.lang.String batchNo;
    /**库存唯一编号*/
    @Excel(name = "库存唯一编号", width = 15)
    @ApiModelProperty(value = "库存唯一编号")
    private java.lang.String uniqueNo;
    /**关联单号*/
    @Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String linkNo;
    /**是否虚拟件*/
    @Excel(name = "是否虚拟件", width = 15)
    @ApiModelProperty(value = "是否虚拟件")
    private String isXuni;
    /**来料类型*/
    @Excel(name = "来料类型", width = 15)
    @ApiModelProperty(value = "来料类型")
    @Dict(dicCode = "im_Goods_Type")
    private String imMaterialType;
    /**是否生成*/
    @Excel(name = "是否生成", width = 15)
    @ApiModelProperty(value = "是否生成")
    @Dict(dicCode = "is_select")
    private String isGenerate;

    /**物流单号*/
    @Excel(name = "物流单号", width = 15)
    @ApiModelProperty(value = "物流单号")
    private String expressNo;


    /**状态*/
    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private String omStutas;

    /**oms订单号*/
    @ApiModelProperty(value = "oms订单号")
    private String omsOrderid;

    /**库存类型*/
    @ApiModelProperty(value = "库存类型")
    private java.lang.String kclx;
    /**出库是否同步*/
    @Excel(name = "出库是否同步", width = 15)
    @ApiModelProperty(value = "出库是否同步")
    private java.lang.String isSync;
    /***/
    @Excel(name = "出库是否同步", width = 15)
    @ApiModelProperty(value = "出库是否同步")
    private java.lang.String isSync1;


    /**计划数量*/
    @ApiModelProperty(value = "计划数量")
    @TableField(exist = false)
    private java.lang.String planNum2;

    /**BIN值*/
    @Excel(name = "BIN值", width = 15)
    @ApiModelProperty(value = "BIN值")
    private java.lang.String binv;


    //HL start
    @TableField(exist = false)
    @ApiModelProperty(value = "调换货位")
    private java.lang.String cellId;
    //HL end

    //数据库标识
    @TableField(exist = false)
    @ApiModelProperty(value = "数据库标识")
    private java.lang.String sqlType;

    //总体积
    @TableField(exist = false)
    @ApiModelProperty(value = "总体积")
    private BigDecimal sumvolume;

    /**库存数量(件)*/
    @TableField(exist = false)
    @Excel(name = "库存数量(件)", width = 15)
    @ApiModelProperty(value = "库存数量(件)")
    private BigDecimal jStockNum;

    /**库存数量(万支)*/
    @TableField(exist = false)
    @Excel(name = "库存数量(万支)", width = 15)
    @ApiModelProperty(value = "库存数量(万支)")
    private BigDecimal wStockNum;

    /**序号*/
    @TableField(exist = false)
    private Long serialNumber;

}
