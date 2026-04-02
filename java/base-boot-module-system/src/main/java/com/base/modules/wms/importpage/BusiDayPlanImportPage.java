package com.base.modules.wms.importpage;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class BusiDayPlanImportPage implements Serializable {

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
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private String tenantId;
    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
    /**创建人*/
    @ApiModelProperty(value = "创建人")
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
    /**仓库编码*/
    @Excel(name = "仓库编码", width = 15,dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
    @ApiModelProperty(value = "仓库编码")
    @Dict(dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
    private String whCusCode;
    /**仓库编码*/
//    @Excel(name = "仓库编码", width = 15)
//    @ApiModelProperty(value = "仓库编码")
    private String warehouseCode;
    /**工厂*/
    @Excel(name = "工厂", width = 15,dictTable = "conf_factory",dicText = "factory_name",dicCode = "factory")
    @ApiModelProperty(value = "工厂")
    @Dict(dictTable = "conf_factory",dicText = "factory_name",dicCode = "factory")
    private String facName;
    /**采购计划号*/
    @Excel(name = "采购计划号", width = 15)
    @ApiModelProperty(value = "采购计划号")
    private String planId;
    /**供应商*/
    @Excel(name = "供应商", width = 15)
    @ApiModelProperty(value = "供应商")
    private String supCusCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supCusName;
    /**物料自编号*/
    @Excel(name = "物料自编号", width = 15)
    @ApiModelProperty(value = "物料自编号")
    private String xkGoodsNo;
    /**发货数量*/
    @Excel(name = "发货数量", width = 15)
    @ApiModelProperty(value = "发货数量")
    private Integer num;
    /**物料名称*/
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String partName;
    /**物料件号*/
    @Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String partCode;
    /**需求日期*/
    @Excel(name = "需求日期", width = 15)
    @ApiModelProperty(value = "需求日期")
    private String needTime;
    /**货运代理*/
    @Excel(name = "货运代理", width = 15)
    @ApiModelProperty(value = "货运代理")
    private String hyProxy;
    /**货运代理名称*/
    @Excel(name = "货运代理名称", width = 15)
    @ApiModelProperty(value = "货运代理名称")
    private String hyProxyName;
    /**交货日期*/
//    @Excel(name = "交货日期", width = 15)
    @ApiModelProperty(value = "交货日期")
    private String arriTime;
    /**创建日期*/
    @Excel(name = "创建日期", width = 15)
    @ApiModelProperty(value = "创建日期")
    private String datee;
    /**创建人*/
    @Excel(name = "创建人", width = 15)
    @ApiModelProperty(value = "创建人")
    private String planMen;
    /**上线时间*/
    @Excel(name = "上线时间", width = 15)
    @ApiModelProperty(value = "上线时间")
    private String dhTime;
    /**到货地点*/
    @Excel(name = "到货地点", width = 15)
    @ApiModelProperty(value = "到货地点")
    private String facAddr;
    /**上线日期*/
    @Excel(name = "上线日期", width = 15)
    @ApiModelProperty(value = "上线日期")
    private String arriDate;

    /**提前准备时间(时)*/
    @Excel(name = "提前准备时间(时)", width = 15)
    @ApiModelProperty(value = "提前准备时间(时)")
    private String tqzbDate;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;


}
