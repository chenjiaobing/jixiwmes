package com.base.boot.basecloud.wms.basic.entity;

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
import java.util.List;

/**
 * @Description: 人员配置(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="base_user_conf对象", description="人员配置(子)")
@Data
@TableName("base_user_conf")
public class BaseUserConf implements Serializable {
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
	//	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**备用1*/
//	//	@Excel(name = "备用1", width = 15)
//   //	@ApiModelProperty(value = "备用1")
    private java.lang.String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
   //	@ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**员工编号*/
    @ApiModelProperty(value = "员工编号")
    @Excel(name = "员工编号", width = 15)
    private java.lang.String userNo;
	/**配置编号*/
	@Excel(name = "配置编号", width = 15)
    @ApiModelProperty(value = "配置编号")
    private java.lang.String confNo;
	/**配置项*/
	@Excel(name = "配置项", width = 15)
    @ApiModelProperty(value = "配置项")
    private java.lang.String confItem;
	/**配置值*/
	@Excel(name = "配置值", width = 15)
    @ApiModelProperty(value = "配置值")
    private java.lang.String confVal;
	/**说明*/
	@Excel(name = "说明", width = 15)
    @ApiModelProperty(value = "说明")
    private java.lang.String confDesc;
	/**配置项类型*/
	@Excel(name = "配置项类型", width = 15)
    @ApiModelProperty(value = "配置项类型")
    private java.lang.String confItemType;
    /**关联供应商*/
    @Excel(name = "关联供应商", width = 15)
    @ApiModelProperty(value = "关联供应商")
    private java.lang.String supplyNo;
    /**关联物料组*/
    @Excel(name = "关联物料组", width = 15)
    @ApiModelProperty(value = "关联物料组")
    private java.lang.String goodsGroup;
    /**关联仓库*/
    @Excel(name = "关联仓库", width = 15)
    @ApiModelProperty(value = "关联仓库")
    private java.lang.String warehouseCode;
    /**优先级*/
    @Excel(name = "优先级", width = 15)
    @ApiModelProperty(value = "优先级")
    private java.lang.Integer priority;
    /**关联仓位组*/
    @Excel(name = "关联仓位组", width = 15)
    @ApiModelProperty(value = "关联仓位组")
    private java.lang.String binGroup;

    @TableField(exist = false)
    List<String> supplyNos;
}
