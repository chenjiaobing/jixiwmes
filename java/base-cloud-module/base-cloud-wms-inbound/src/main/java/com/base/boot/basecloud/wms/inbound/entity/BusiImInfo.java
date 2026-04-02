package com.base.boot.basecloud.wms.inbound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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

/**
 * @Description: 入库详细表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@ApiModel(value = "busi_im_info对象", description = "入库详细表")
@Data
@TableName("busi_im_info")
public class BusiImInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    /**
     * 创建人
     */
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private java.lang.String createBy;
    /**
     * 创建日期
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
    /**
     * 更新日期
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    //	 @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
    /**
     * 所属部门
     */
    //	@ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
    /**
     * 逻辑删除
     */
//    @TableLogic
    //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
    /**
     * 备用1
     */
//	//	@Excel(name = "备用1", width = 15)
//   //	@ApiModelProperty(value = "备用1")
    private java.lang.String attr1;
    /**
     * 备用2
     */
    //	@Excel(name = "备用2", width = 15)
    //	@ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
    /**
     * 备用3
     */
    @Excel(name = "采购订单号", width = 15)
    @ApiModelProperty(value = "采购订单号")
    private java.lang.String attr3;
    /**
     * 备用4
     */
    @Excel(name = "采购订单行项目", width = 15)
    @ApiModelProperty(value = "采购订单行项目")
    private java.lang.String attr4;
    /**
     * 采购订单号
     */
//    @Excel(name = "采购订单号", width = 15)
//   	@ApiModelProperty(value = "采购订单号")
    private java.lang.String attr5;
    /**
     * 租户字段
     */
    //	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
    /**
     * 收货计划单号
     */
    @ApiModelProperty(value = "收货计划单号")
    private java.lang.String imNo;
    /**
     * 物料件号
     */
    @Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
    /**
     * 物料名称
     */
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
    /**
     * 物料单位
     */
    @Excel(name = "物料单位", width = 15)
    @ApiModelProperty(value = "物料单位")
    private java.lang.String unit;
    /**
     * 计划数量
     */
    @Excel(name = "计划数量", width = 15)
    @ApiModelProperty(value = "计划数量")
    private java.math.BigDecimal planNum;
    /**
     * 实际数量
     */
    @Excel(name = "实际数量", width = 15)
    @ApiModelProperty(value = "实际数量")
    private java.math.BigDecimal actNum;
    /**
     * 备注
     */
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
    /**
     * 生产批次
     */
    @Excel(name = "生产批次", width = 15)
    @ApiModelProperty(value = "生产批次")
    private java.lang.String batchNo;
    /**
     * 行项目号
     */
    @Excel(name = "行项目号", width = 15)
    @ApiModelProperty(value = "行项目号")
    private java.lang.String lineItemNo;
    /**
     * 是否免检
     */
    @Excel(name = "免检类型", width = 15)
    @ApiModelProperty(value = "免检类型")
    @Dict(dicCode = "is_mianjian")
    private java.lang.String mianjianType;
    /**
     * 是否送检
     */
    @Excel(name = "是否送检", width = 15)
    @ApiModelProperty(value = "是否送检")
    @Dict(dicCode = "is_select")
    private java.lang.Integer isSongjian;
    /**
     * 送检数量
     */
    @Excel(name = "送检数量", width = 15)
    @ApiModelProperty(value = "送检数量")
    private BigDecimal songjianNum;
    /**
     * 送检比例
     */
    @Excel(name = "送检比例", width = 15)
    @ApiModelProperty(value = "送检比例")
    private BigDecimal songjianBl;
    /**
     * 规格
     */
    @Excel(name = "规格", width = 15)
    @ApiModelProperty(value = "规格")
    private java.lang.String specs;
    /**
     * 箱数
     */
    @Excel(name = "箱数", width = 15)
    @ApiModelProperty(value = "箱数")
    private BigDecimal boxNum;
    /**
     * 箱数
     */
    @Excel(name = "每箱数量", width = 15)
    @ApiModelProperty(value = "每箱数量")
    private BigDecimal boxNumUnit;
    /**
     * 来料类型
     */
    @Excel(name = "来料类型", width = 15, dicCode = "im_Goods_Type")
    @ApiModelProperty(value = "来料类型")
    @Dict(dicCode = "im_Goods_Type")
    private java.lang.String imMaterialType;
    /**
     * 箱号
     */
    @Excel(name = "箱号", width = 15)
    @ApiModelProperty(value = "箱号")
    private java.lang.String boxNo;
    /**
     * 状态
     */
    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
    /**
     * 是否退货
     */
    @Excel(name = "是否退货", width = 15)
    @ApiModelProperty(value = "是否退货")
    @Dict(dicCode = "is_select")
    private java.lang.Integer isReturn;
    /**
     * 供应商编码
     */
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    /**
     * 供应商名称
     */
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
    /**
     * 已收数量
     */
    @Excel(name = "已收数量", width = 15)
    @ApiModelProperty(value = "已收数量")
    private java.math.BigDecimal ysNum;
    /**
     * 未收数量
     */
    @Excel(name = "未收数量", width = 15)
    @ApiModelProperty(value = "未收数量")
    private java.math.BigDecimal wsNum;
    /**
     * 返修标志
     */
    @Excel(name = "返修标志", width = 15)
    @ApiModelProperty(value = "返修标志")
    private java.lang.String fxFlag;

    /*到货审核标识**/
    @Excel(name = "审核标记", width = 15)
    @ApiModelProperty(value = "审核标记")
    private java.lang.String imSta;

    /*总共几箱**/
    @Excel(name = "箱数量", width = 15)
    @ApiModelProperty(value = "箱数量")
    private java.lang.String boxCount;

    /*托数**/
    @Excel(name = "托数", width = 15)
    @ApiModelProperty(value = "托数")
    private java.lang.String stockCount;


    /*每托数量**/
    @Excel(name = "每托数量", width = 15)
    @ApiModelProperty(value = "每托数量")
    private java.lang.String stockNum;

    /**
     * 生产日期
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "生产日期")
    private java.lang.String productionTime;

    /**
     * 是否同步
     */
    @Excel(name = "是否同步", width = 15)
    @ApiModelProperty(value = "是否同步")
    private java.lang.String isSync;
    /**
     * 是否同步
     */
    @Excel(name = "是否同步", width = 15)
    @ApiModelProperty(value = "是否同步")
    private java.lang.String isSync1;

    /**
     * bdt总件数
     */
    @Excel(name = "bdt总件数", width = 15)
    @TableField(exist = false)
    private java.lang.String bdtNum;

    /**
     * 关联id
     */
    @ApiModelProperty(value = "客户料编码")
    private String supplierMaterialNumber;
    //    @Excel(name = "bin值", width = 15)
    @ApiModelProperty(value = "bin值")
    private String binv;

    @Excel(name = "码垛口", width = 15)
    @ApiModelProperty(value = "码垛口")
    private java.lang.String imCrenel;

    @Excel(name = "库位类型", width = 15)
    @ApiModelProperty(value = "库位类型")
    private java.lang.String imBinType;

    /**
     * attr6
     */
    //	@Excel(name = "attr6", width = 15)
    //	@ApiModelProperty(value = "attr6")
    private java.lang.String attr6;


    /**
     * attr7
     */
    //	@Excel(name = "attr7", width = 15)
    //	@ApiModelProperty(value = "attr7")
    private java.lang.String attr7;

    /**
     * attr8
     */
    //	@Excel(name = "attr8", width = 15)
    //	@ApiModelProperty(value = "attr8")
    private java.lang.String attr8;

    /**
     * attr8
     */
    //	@Excel(name = "attr8", width = 15)
    //	@ApiModelProperty(value = "attr8")
    private java.lang.String attr9;


    /**
     * attr10
     */
    //	@Excel(name = "attr10", width = 15)
    //	@ApiModelProperty(value = "attr10")
    private java.lang.String attr10;
}
