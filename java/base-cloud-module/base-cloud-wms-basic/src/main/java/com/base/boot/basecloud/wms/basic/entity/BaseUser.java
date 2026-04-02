package com.base.boot.basecloud.wms.basic.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @Description: 人员管理(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="base_user对象", description="人员管理(主)")
@Data
@TableName("base_user")
public class BaseUser implements Serializable {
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
	/**员工编号*/
	@Excel(name = "员工编号", width = 15)
    @ApiModelProperty(value = "员工编号")
    private java.lang.String userNo;
	/**员工姓名*/
	@Excel(name = "员工姓名", width = 15)
    @ApiModelProperty(value = "员工姓名")
    private java.lang.String userName;
	/**班次*/
	@Excel(name = "班次", width = 15)
    @ApiModelProperty(value = "班次")
    private java.lang.String workClass;
	/**技能*/
	@Excel(name = "技能", width = 15)
    @ApiModelProperty(value = "技能")
    private java.lang.String skill;
	/**图片*/
	@Excel(name = "图片", width = 15)
    @ApiModelProperty(value = "图片")
    private java.lang.String fileId;
	/**联系方式*/
	@Excel(name = "联系方式", width = 15)
    @ApiModelProperty(value = "联系方式")
    private java.lang.String phoneNum;
	/**标签ID*/
	@Excel(name = "标签ID", width = 15)
    @ApiModelProperty(value = "标签ID")
    private java.lang.String rfid;
	/**第三方登录ID*/
	@Excel(name = "第三方登录ID", width = 15)
    @ApiModelProperty(value = "第三方登录ID")
    private java.lang.String thirdPartyId;
	/**接收消息方式*/
	@Excel(name = "接收消息方式", width = 15)
    @ApiModelProperty(value = "接收消息方式")
    private java.lang.String msgType;
	/**员工类型*/
	@Excel(name = "员工类型", width = 15)
    @ApiModelProperty(value = "员工类型")
    private java.lang.String userType;
    /**存储类型*/
    @Excel(name = "存储类型", width = 15)
    @ApiModelProperty(value = "存储类型")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private java.lang.String storeType;
    /**定位id*/
    @Excel(name = "定位id", width = 15)
    @ApiModelProperty(value = "定位id")
    private java.lang.String gpsId;

    /**密码*/
    @Excel(name = "定位id", width = 15)
    @ApiModelProperty(value = "定位id")
    private java.lang.String password;

    /**多租户标识*/
    @Excel(name = "定位id", width = 15)
    @ApiModelProperty(value = "定位id")
    private java.lang.String relTenantIds;

    /**角色*/
    @TableField(exist = false)
    @Excel(name = "角色", width = 15)
    private java.lang.String selectedRole;

    /**关联仓库*/
    @TableField(exist = false)
    private java.lang.String warehouseCode;
}
