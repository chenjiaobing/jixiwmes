package com.base.modules.jeeoms.upsEntity.vo.wmsVo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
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
 * @Description: 物料运输仓位信息(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="base_goods_transport_stor对象", description="物料运输仓位信息(子)")
@Data
@TableName("base_goods_transport_stor")
public class BaseGoodsTransportStorVo implements Serializable {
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
   //	 @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**逻辑删除*/
	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private Integer isDel;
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
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;
	/**物料件号*/
    @ApiModelProperty(value = "物料件号")
    @Excel(name = "物料件号", width = 15)
    private String materialCode;
	/**存储类型*/
    @Excel(name = "存储类型", width = 15)
    @ApiModelProperty(value = "存储类型")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private String storTypeNo;
	/**盛具标准数量*/
	@Excel(name = "盛具标准数量", width = 15)
    @ApiModelProperty(value = "盛具标准数量")
    private String transportNum1;
	/**单位1*/
	@Excel(name = "单位1", width = 15, dictTable = "base_unit", dicText = "unit", dicCode = "unit")
	@Dict(dictTable = "base_unit", dicText = "unit", dicCode = "unit")
    @ApiModelProperty(value = "单位1")
    private String transportUnit1;
	/**盛具名称*/
	@Excel(name = "盛具名称", width = 15)
    @ApiModelProperty(value = "盛具名称")
    private String transportName1;
	/**装运设备数量2*/
//	@Excel(name = "装运设备数量2", width = 15)
    @ApiModelProperty(value = "装运设备数量2")
    private String transportNum2;
	/**单位2*/
//	@Excel(name = "单位2", width = 15, dictTable = "base_unit", dicText = "unit", dicCode = "unit")
	@Dict(dictTable = "base_unit", dicText = "unit", dicCode = "unit")
    @ApiModelProperty(value = "单位2")
    private String transportUnit2;
	/**设备名称2*/
//	@Excel(name = "设备名称2", width = 15)
    @ApiModelProperty(value = "设备名称2")
    private String transportName2;
	/**装运设备数量3*/
//	@Excel(name = "装运设备数量3", width = 15)
    @ApiModelProperty(value = "装运设备数量3")
    private String transportNum3;
	/**单位3*/
//	@Excel(name = "单位3", width = 15, dictTable = "base_unit", dicText = "unit", dicCode = "unit")
	@Dict(dictTable = "base_unit", dicText = "unit", dicCode = "unit")
    @ApiModelProperty(value = "单位3")
    private String transportUnit3;
	/**设备名称3*/
//	@Excel(name = "设备名称3", width = 15)
    @ApiModelProperty(value = "设备名称3")
    private String transportName3;
	/**固定仓位*/
	@Excel(name = "固定仓位", width = 15)
    @ApiModelProperty(value = "固定仓位")
    private String fixedBin;
	/**仓位上限*/
	@Excel(name = "仓位上限", width = 15)
    @ApiModelProperty(value = "仓位上限")
    private String maxBin;
	/**仓位下限*/
	@Excel(name = "仓位下限", width = 15)
    @ApiModelProperty(value = "仓位下限")
    private String minBin;
	/**控制数量*/
	@Excel(name = "控制数量", width = 15)
    @ApiModelProperty(value = "控制数量")
    private String controlNum;
	/**补充数量*/
	@Excel(name = "补充数量", width = 15)
    @ApiModelProperty(value = "补充数量")
    private String repNum;
	/**取整数量*/
	@Excel(name = "取整数量", width = 15)
    @ApiModelProperty(value = "取整数量")
    private String intNum;
    /**长*/
    @Excel(name = "长", width = 15)
    @ApiModelProperty(value = "长")
    private java.math.BigDecimal longs;
    /**宽*/
    @Excel(name = "宽", width = 15)
    @ApiModelProperty(value = "宽")
    private java.math.BigDecimal widths;
    /**高*/
    @Excel(name = "高", width = 15)
    @ApiModelProperty(value = "高")
    private java.math.BigDecimal heighs;
    /**净重*/
    @Excel(name = "净重", width = 15)
    @ApiModelProperty(value = "净重")
    private String nw;
    /**毛重*/
    @Excel(name = "毛重", width = 15)
    @ApiModelProperty(value = "毛重")
    private String gw;
    /**最大顶部负荷*/
    @Excel(name = "最大顶部负荷", width = 15)
    @ApiModelProperty(value = "最大顶部负荷")
    private String maxLoad;
    /**是否需要打印条码*/
    @Excel(name = "是否需要打印条码", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否需要打印条码")
    private String barCode;
    /**存储类型*/
    @Excel(name = "存储类型名称", width = 15)
    @ApiModelProperty(value = "存储类型名称")
    private String storTypeName;
    /**仓储附件*/
    @Excel(name = "仓储附件", width = 15)
    @ApiModelProperty(value = "仓储附件")
    private String goodsFileId;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplyNo;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
    /**供应商物料编码*/
    @Excel(name = "供应商物料编码", width = 15)
    @ApiModelProperty(value = "供应商物料编码")
    private String supplyGoodsNo;
    /**盛具最大存放数量*/
    @Excel(name = "盛具最大存放数量", width = 15)
    @ApiModelProperty(value = "盛具最大存放数量")
    private Integer maxStackNum;
    /**是否需要确认交接*/
    @Excel(name = "是否需要确认交接", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否需要确认交接")
    private String isConfirm;
}
