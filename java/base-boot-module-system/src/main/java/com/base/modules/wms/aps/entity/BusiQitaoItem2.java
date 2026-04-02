package com.base.modules.wms.aps.entity;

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
import java.util.Date;

/**
 * @Description: 齐套详情
 * @Author: base-boot
 * @Date:   2022-10-12
 * @Version: V1.0
 */
@ApiModel(value="busi_qitao_item2对象", description="齐套详情")
@Data
@TableName("busi_qitao_item2")
public class BusiQitaoItem2 implements Serializable {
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
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
    /**租户*/
//    @Excel(name = "租户", width = 15)
//    @ApiModelProperty(value = "租户")
    private String tenantId;
    /**是否删除*/
//    //@Excel(name = "是否删除", width = 15)
//    @ApiModelProperty(value = "是否删除")
    private String isDel;
	/**齐套编号*/
    @ApiModelProperty(value = "齐套编号")
    private String qtmNo;
	/**齐套状态*/
	@Excel(name = "齐套状态", width = 15)
    @ApiModelProperty(value = "齐套状态")
    private String qtStatus;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;
	/**存储类型*/
//	@Excel(name = "存储类型", width = 15)
    @ApiModelProperty(value = "存储类型")
    private String storTypeNo;
	/**存储类型描述*/
//	@Excel(name = "存储类型描述", width = 15)
    @ApiModelProperty(value = "存储类型描述")
    private String storTypeName;
	/**库存类型*/
	@Excel(name = "库存类型", width = 15)
    @ApiModelProperty(value = "库存类型")
    private String storageType;
	/**储位*/
//	@Excel(name = "储位", width = 15)
    @ApiModelProperty(value = "储位")
    private String storageCode;
	/**托盘号*/
//	@Excel(name = "托盘号", width = 15)
    @ApiModelProperty(value = "托盘号")
    private String stackNo;
	/**供应商*/
	@Excel(name = "供应商", width = 15)
    @ApiModelProperty(value = "供应商")
    private String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private String warehouseCode;
	/**库存数量*/
	@Excel(name = "库存数量", width = 15)
    @ApiModelProperty(value = "库存数量")
    private String stockNum;
	/**可用数量*/
	@Excel(name = "可用数量", width = 15)
    @ApiModelProperty(value = "可用数量")
    private String useableNum;
	/**单个需求量*/
	@Excel(name = "单个需求量", width = 15)
    @ApiModelProperty(value = "单个需求量")
    private String unitNum;
	/**总需求量*/
	@Excel(name = "总需求量", width = 15)
    @ApiModelProperty(value = "总需求量")
    private String totalNum;
	/**齐套数量*/
	@Excel(name = "齐套数量", width = 15)
    @ApiModelProperty(value = "齐套数量")
    private String qtNum;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String unit;
	/**需求编号*/
	@Excel(name = "需求编号", width = 15)
    @ApiModelProperty(value = "需求编号")
    private String xuqiuId;
	/**备用1*/
//	@Excel(name = "备用1", width = 15)
    @ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
//	@Excel(name = "备用2", width = 15)
    @ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
//	@Excel(name = "备用3", width = 15)
    @ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
//	@Excel(name = "备用4", width = 15)
    @ApiModelProperty(value = "备用4")
    private String attr4;
	/**备用5*/
//	@Excel(name = "备用5", width = 15)
    @ApiModelProperty(value = "备用5")
    private String attr5;
}
