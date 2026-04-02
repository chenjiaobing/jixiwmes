package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @Description: 物料扫描表
 * @Author: base-boot
 * @Date:   2022-11-30
 * @Version: V1.0
 */
@Data
@TableName("busi_scan_goods")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_scan_goods对象", description="物料扫描表")
public class BusiScanGoods implements Serializable {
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
	/**逻辑删除*/
	@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**备用1*/
	@Excel(name = "备用1", width = 15)
    @ApiModelProperty(value = "备用1")
    private java.lang.String attr1;
	/**备用2*/
	@Excel(name = "备用2", width = 15)
    @ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	@Excel(name = "备用3", width = 15)
    @ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	@Excel(name = "备用4", width = 15)
    @ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	@Excel(name = "备用5", width = 15)
    @ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	@Excel(name = "租户字段", width = 15)
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**页面路径*/
	@Excel(name = "页面路径", width = 15)
    @ApiModelProperty(value = "页面路径")
    private java.lang.String path;
	/**扫描类型*/
	@Excel(name = "扫描类型", width = 15)
    @ApiModelProperty(value = "扫描类型")
    private java.lang.String scanType;
	/**标签类型*/
	@Excel(name = "标签类型", width = 15)
    @ApiModelProperty(value = "标签类型")
    private java.lang.String markType;
	/**JSON内容*/
	@Excel(name = "JSON内容", width = 15)
    @ApiModelProperty(value = "JSON内容")
    private java.lang.String jsonContent;
	/**标签编码*/
	@Excel(name = "标签编码", width = 15)
    @ApiModelProperty(value = "标签编码")
    private java.lang.String markNo;
	/**硬件ID*/
	@Excel(name = "硬件ID", width = 15)
    @ApiModelProperty(value = "硬件ID")
    private java.lang.String macId;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
	/**生产批次*/
	@Excel(name = "生产批次", width = 15)
    @ApiModelProperty(value = "生产批次")
    private java.lang.String produceBatchNo;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
	/**员工编号*/
	@Excel(name = "员工编号", width = 15)
    @ApiModelProperty(value = "员工编号")
    private java.lang.String userNo;
	/**物料类型*/
	@Excel(name = "物料类型", width = 15)
    @ApiModelProperty(value = "物料类型")
    private java.lang.String imGoodsType;
	/**唯一编号*/
	@Excel(name = "唯一编号", width = 15)
    @ApiModelProperty(value = "唯一编号")
    private java.lang.String scanUniqueNo;
	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String linkNo;
	/**关联行项目号*/
	@Excel(name = "关联行项目号", width = 15)
    @ApiModelProperty(value = "关联行项目号")
    private java.lang.String lineLinkItemNo;
	/**托盘码*/
	@Excel(name = "托盘码", width = 15)
    @ApiModelProperty(value = "托盘码")
    private java.lang.String stackNo;
	/**统计状态*/
	@Excel(name = "统计状态", width = 15)
    @ApiModelProperty(value = "统计状态")
    private java.lang.String countStatus;
	/**扫描批次号*/
	@Excel(name = "扫描批次号", width = 15)
    @ApiModelProperty(value = "扫描批次号")
    private java.lang.String scanBatchNo;
}
