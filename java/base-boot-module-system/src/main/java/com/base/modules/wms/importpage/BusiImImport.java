package com.base.modules.wms.importpage;

import com.baomidou.mybatisplus.annotation.IdType;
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
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 采购订单
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@ApiModel(value="busi_im对象", description="入库预约导入模板")
@Data
@TableName("busi_im")
public class BusiImImport implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    @Excel(name = "主键", width = 15)
    private String id;
    /**创建人*/
    @ApiModelProperty(value = "创建人")
//    @Excel(name = "创建人", width = 15)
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
//	//@Excel(name = "是否删除", width = 15)
    @ApiModelProperty(value = "是否删除")
    private String isDel;
    /**仓库编码*/
    @Excel(name = "仓库编码", width = 15)
    @ApiModelProperty(value = "仓库编码")
    private String warehouseCode;
    /**工厂*/
    @Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private String factory;
    /**采购计划号*/
    @Excel(name = "采购计划号", width = 15)
    @ApiModelProperty(value = "采购计划号")
    private String poNo;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplyNo;
    /**物料自编号*/
    @Excel(name = "物料自编号", width = 15)
    @ApiModelProperty(value = "物料自编号")
    private String xkGoodsNo;
    /**采购计划数量*/
    @Excel(name = "采购计划数量", width = 15)
    @ApiModelProperty(value = "采购计划数量")
    private BigDecimal poNum;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
    /**物料名称*/
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;
    /**物料件号*/
    @Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String materialCode;
    /**需求日期*/
    @Excel(name = "需求日期", width = 15, format = "yyyyMMdd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyyMMdd")
    @DateTimeFormat(pattern="yyyyMMdd")
    @ApiModelProperty(value = "需求日期")
    private Date needTime;
    /**货运代理*/
    @Excel(name = "货运代理", width = 15)
    @ApiModelProperty(value = "货运代理")
    private String hyProxy;
    /**货运代理名称*/
    @Excel(name = "货运代理名称", width = 15)
    @ApiModelProperty(value = "货运代理名称")
    private String hyProxyName;
    /**交货日期*/
    @Excel(name = "交货日期", width = 15, format = "yyyyMMdd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyyMMdd")
    @DateTimeFormat(pattern="yyyyMMdd")
    @ApiModelProperty(value = "交货日期")
    private Date jhTime;
    /**创建日期*/
    @Excel(name = "创建日期", width = 15, format = "yyyyMMdd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyyMMdd")
    @DateTimeFormat(pattern="yyyyMMdd")
    @ApiModelProperty(value = "创建日期")
    private Date datee;
    /**创建人*/
    @Excel(name = "创建人", width = 15)
    @ApiModelProperty(value = "创建人")
    private String planMen;
    /**到货时间*/
    @Excel(name = "到货时间", width = 15)
    @ApiModelProperty(value = "到货时间")
    private String planTime;
    /**到货地点*/
    @Excel(name = "到货地点", width = 15)
    @ApiModelProperty(value = "到货地点")
    private String facAddr;
    /**到货日期*/
    @Excel(name = "到货日期", width = 15)
    @ApiModelProperty(value = "到货日期")
    private String planDate;
    /**采购计划计量单位*/
    @Excel(name = "采购计划计量单位", width = 15)
    @ApiModelProperty(value = "采购计划计量单位")
    private String unit;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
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
    @ApiModelProperty(value = "采购员")
    private String poCgy;
    /**状态*/
//	@Excel(name = "状态", width = 15, dicCode = "po_status")
    @Dict(dicCode = "po_status")
    @ApiModelProperty(value = "状态")
    private String status;
    /**规格*/
    @Excel(name = "来料类型(必填):量产件/试装件/设变件/市场备件", width = 15, dicCode = "im_Goods_Type")
    @ApiModelProperty(value = "来料类型")
    @Dict(dicCode = "im_Goods_Type")
    private java.lang.String imGoodsType;
    /**生产批次*/
    @Excel(name = "生产批次(必填)", width = 15)
    @ApiModelProperty(value = "生产批次")
    private java.lang.String batchNo;
    /**货物来源*/
    @Excel(name = "货物来源(必填):供应商/主机厂/第三方", width = 15, dicCode = "sh_place")
    @ApiModelProperty(value = "货物来源")
    private java.lang.String shPlace;
}
