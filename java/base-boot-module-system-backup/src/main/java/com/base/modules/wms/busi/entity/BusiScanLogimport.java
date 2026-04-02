package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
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
 * @Description: 硬件扫描记录表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("busi_scan_log")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_scan_log对象", description="硬件扫描记录表")
public class BusiScanLogimport implements Serializable {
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
    private java.util.Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
   //	 @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**逻辑删除*/
	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private Integer isDel;
	/**加工单号*/
//    @Excel(name = "加工单号", width = 15)
//   	@ApiModelProperty(value = "加工单号")
    private String attr1;
	/**页面路径*/
//    @Excel(name = "页面路径", width = 15)
//   	@ApiModelProperty(value = "页面路径")
    private String attr2;
	/**备用3*/
		@Excel(name = "仓库", width = 15)
   	@ApiModelProperty(value = "仓库")
    private String attr3;
	/**备用4*/
	@Excel(name = "物料编码", width = 15)
   	@ApiModelProperty(value = "物料编号")
    private String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private String tenantId;
	/**扫描类型*/
//	@Excel(name = "扫描类型", width = 15)
//    @ApiModelProperty(value = "扫描类型")
//    @Dict(dicCode = "scan_type")
    private String scanType;
	/**标签类型*/
//	@Excel(name = "标签类型", width = 15)
//    @ApiModelProperty(value = "标签类型")
//    @Dict(dicCode = "tag_type")
    private String markType;
	/**标签编码*/
	@Excel(name = "序列号", width = 15)
    @ApiModelProperty(value = "序列号")
    private String markNo;
	/**硬件设备ID*/
//	@Excel(name = "硬件设备ID", width = 15)
//    @ApiModelProperty(value = "硬件设备ID")
    private String macId;
	/**操作结果*/
//	@Excel(name = "操作结果", width = 15)
//    @ApiModelProperty(value = "操作结果")
    private String operResult;
	/**备注*/
	@Excel(name = "冻结原因", width = 15)
    @ApiModelProperty(value = "冻结原因")
    private String remark;
	/**关联单号*/
//	@Excel(name = "关联单号", width = 15)
//    @ApiModelProperty(value = "关联单号")
    private String linkNo;
	/**关联类型*/
//	@Excel(name = "关联类型", width = 15)
//    @ApiModelProperty(value = "关联类型")
//    @Dict(dicCode = "link_type")
    private String linkType;
	/**关联行项目号*/
//	@Excel(name = "关联行项目号", width = 15)
//    @ApiModelProperty(value = "关联行项目号")
    private String linkLineItemNo;
}
