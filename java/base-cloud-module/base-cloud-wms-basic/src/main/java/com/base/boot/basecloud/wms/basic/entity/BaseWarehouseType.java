package com.base.boot.basecloud.wms.basic.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;

/**
 * @Description: 仓库类型配置
 * @Author: base-boot
 * @Date:   2024-01-01
 * @Version: V1.0
 */
@Data
@TableName("base_warehouse_type")
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="base_warehouse_type对象", description="仓库类型配置")
public class BaseWarehouseType implements Serializable {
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
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
    private java.lang.Integer isDel;
    /**租户字段*/
    private java.lang.String tenantId;

	/**仓库类型编码*/
	@Excel(name = "仓库类型编码", width = 15)
    @ApiModelProperty(value = "仓库类型编码")
    private java.lang.String warehouseTypeCode;
	/**仓库类型名称*/
	@Excel(name = "仓库类型名称", width = 15)
    @ApiModelProperty(value = "仓库类型名称")
    private java.lang.String warehouseTypeName;
	/**编码前缀*/
	@Excel(name = "编码前缀", width = 15)
    @ApiModelProperty(value = "编码前缀")
    private java.lang.String codePrefix;
	/**编码规则描述*/
	@Excel(name = "编码规则描述", width = 15)
    @ApiModelProperty(value = "编码规则描述")
    private java.lang.String ruleDescription;
	/**是否启用*/
	@Excel(name = "是否启用", width = 15)
    @ApiModelProperty(value = "是否启用")
    private java.lang.Integer enable;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
}
