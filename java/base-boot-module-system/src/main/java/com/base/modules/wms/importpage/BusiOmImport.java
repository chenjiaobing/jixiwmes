package com.base.modules.wms.importpage;

import com.baomidou.mybatisplus.annotation.*;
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
 * @Description: 日出库导出
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="busi_om对象", description="出库主表")
@Data
@TableName("busi_om")
public class BusiOmImport implements Serializable {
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
    @Excel(name = "创建日期", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**备用1*/
//	//	@Excel(name = "备用1", width = 15)
//   //	@ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
   //	@ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private String attr4;
	/**sps分拣状态*/
//    @Excel(name = "sps分拣状态", width = 15)
//   	@ApiModelProperty(value = "sps分拣状态")
    private String attr5;
	/**出库单号*/
	@Excel(name = "出库单号", width = 15)
    @ApiModelProperty(value = "出库单号")
    private String omNo;
	/**计划编号*/
	@Excel(name = "计划编号", width = 15)
    @ApiModelProperty(value = "计划编号")
    private String planNo;
	/**要求交货时间*/
	@Excel(name = "要求交货时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "要求交货时间")
    private Date endTime;
	/**发料时间*/
	@Excel(name = "发料时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "发料时间")
    private Date planTime;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private String status;
	/**订单类型*/
	@Excel(name = "订单类型", width = 15,dicCode = "order_type_all")
    @ApiModelProperty(value = "订单类型")
    @Dict(dicCode = "order_type_all")
    private String omType;
	/**优先级*/
	@Excel(name = "优先级", width = 15,dicCode = "priority_level")
    @ApiModelProperty(value = "优先级")
    @Dict(dicCode = "priority_level")
    private String priority;
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15, dictTable = "conf_wh", dicText = "warehouse_code", dicCode = "warehouse_code")
    @Dict(dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
    private String warehouseCode;
    /**出库类型*/
    @Excel(name = "出库类型", width = 15,dicCode = "order_type_fxck")
    @ApiModelProperty(value = "出库类型")
    @Dict(dicCode = "order_type_fxck")
    private String outmType;
    /**授权人*/
    @Excel(name = "授权人", width = 15)
    @ApiModelProperty(value = "授权人")
    private String idCard;
    /**授权人名称*/
    @Excel(name = "授权人名称", width = 15)
    @ApiModelProperty(value = "授权人名称")
    private String authName;
    /**需求部门*/
    @Excel(name = "需求部门", width = 15)
    @ApiModelProperty(value = "需求部门")
    private String needDept;

    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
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
    /**生产批次*/
    @Excel(name = "生产批次", width = 15)
    @ApiModelProperty(value = "生产批次")
    private java.lang.String batchNo;
    /**来料类型*/
    @Excel(name = "来料类型", width = 15,dicCode = "im_Goods_Type")
    @ApiModelProperty(value = "来料类型")
    @Dict(dicCode = "im_Goods_Type")
    private String imGoodsType;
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
    /**行项目号*/
    @Excel(name = "行项目号", width = 15)
    @ApiModelProperty(value = "行项目号")
    private java.lang.String lineItemNo;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;

}
