package com.base.modules.wms.config.entity;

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
import lombok.experimental.Accessors;

/**
 * @Description: 配置表-组织定义-门区
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Data
@TableName("conf_door")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="conf_door对象", description="配置表-组织定义-门区")
public class ConfDoor implements Serializable {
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
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15, dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
	@Dict(dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
	/**门编号*/
	@Excel(name = "门编号", width = 15)
    @ApiModelProperty(value = "门编号")
    private java.lang.String doorNo;
	/**门*/
	@Excel(name = "门", width = 15)
    @ApiModelProperty(value = "门")
    private java.lang.String doorName;
	/**是否收货*/
	@Excel(name = "是否收货", width = 15)
    @ApiModelProperty(value = "是否收货")
    private java.lang.Integer isGr;
	/**是否发货*/
	@Excel(name = "是否发货", width = 15)
    @ApiModelProperty(value = "是否发货")
    private java.lang.Integer isGi;
	/**是否交叉入库*/
	@Excel(name = "是否交叉入库", width = 15)
    @ApiModelProperty(value = "是否交叉入库")
    private java.lang.Integer crossGiGr;
	/**IP1*/
	@Excel(name = "IP1", width = 15)
    @ApiModelProperty(value = "IP1")
    private java.lang.String doorIp1;
	/**IP2*/
	@Excel(name = "IP2", width = 15)
    @ApiModelProperty(value = "IP2")
    private java.lang.String doorIp2;
	/**IP3*/
	@Excel(name = "IP3", width = 15)
    @ApiModelProperty(value = "IP3")
    private java.lang.String doorIp3;
}
