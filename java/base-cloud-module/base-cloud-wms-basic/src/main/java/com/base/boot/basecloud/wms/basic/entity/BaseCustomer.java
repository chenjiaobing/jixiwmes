package com.base.boot.basecloud.wms.basic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @Description: 客户信息
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("base_customer")
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="base_customer对象", description="客户信息")
public class BaseCustomer implements Serializable {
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
	/**客户属性*/
	@Excel(name = "客户属性", width = 15)
    @ApiModelProperty(value = "客户属性")
    private java.lang.String cusAttr;
	/**客户编码*/
	@Excel(name = "客户编码", width = 15)
    @ApiModelProperty(value = "客户编码")
    private java.lang.String cusNo;
	/**中文名称*/
	@Excel(name = "中文名称", width = 15)
    @ApiModelProperty(value = "中文名称")
    private java.lang.String cusZhName;
	/**合同号*/
	@Excel(name = "合同号", width = 15)
    @ApiModelProperty(value = "合同号")
    private java.lang.String contractNo;
	/**营业执照*/
	@Excel(name = "营业执照", width = 15)
    @ApiModelProperty(value = "营业执照")
    private java.lang.String yyzz;
	/**地址*/
	@Excel(name = "地址", width = 15)
    @ApiModelProperty(value = "地址")
    private java.lang.String addr;
	/**联系人1*/
	@Excel(name = "联系人1", width = 15)
    @ApiModelProperty(value = "联系人1")
    private java.lang.String contacts1;
	/**手机1*/
	@Excel(name = "手机1", width = 15)
    @ApiModelProperty(value = "手机1")
    private java.lang.String phoneNum1;
	/**座机1*/
	@Excel(name = "座机1", width = 15)
    @ApiModelProperty(value = "座机1")
    private java.lang.String landlineNum1;
	/**联系人2*/
	@Excel(name = "联系人2", width = 15)
    @ApiModelProperty(value = "联系人2")
    private java.lang.String contacts2;
	/**手机2*/
	@Excel(name = "手机2", width = 15)
    @ApiModelProperty(value = "手机2")
    private java.lang.String phoneNum2;
	/**座机2*/
	@Excel(name = "座机2", width = 15)
    @ApiModelProperty(value = "座机2")
    private java.lang.String landlineNum2;
	/**邮箱*/
	@Excel(name = "邮箱", width = 15)
    @ApiModelProperty(value = "邮箱")
    private java.lang.String email;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**客户附件*/
	@Excel(name = "客户附件", width = 15)
    @ApiModelProperty(value = "客户附件")
    private java.lang.String supplyFileId;

    /**组织名称*/
    @Excel(name = "组织名称", width = 15)
    @ApiModelProperty(value = "组织名称")
    private String nameOrg2;	//组织名称 2
    /**组织名称*/
    @Excel(name = "业务伙伴的搜索词", width = 15)
    @ApiModelProperty(value = "业务伙伴的搜索词")
    private String buSort1;	//业务伙伴的搜索词 1
    /**组织名称*/
    @Excel(name = "业务伙伴的搜索词", width = 15)
    @ApiModelProperty(value = "业务伙伴的搜索词")
    private String buSort2;	//业务伙伴的搜索词 2
    /**组织名称*/
    @Excel(name = "街道", width = 15)
    @ApiModelProperty(value = "街道")
    private String street;	//街道
    /**组织名称*/
    @Excel(name = "城市邮政编码", width = 15)
    @ApiModelProperty(value = "城市邮政编码")
    private String postCode1;	//城市邮政编码
    /**组织名称*/
    @Excel(name = "城市", width = 15)
    @ApiModelProperty(value = "城市")
    private String city1;	//城市
    /**组织名称*/
    @Excel(name = "国家/地区代码", width = 15)
    @ApiModelProperty(value = "国家/地区代码")
    private String country;	//国家/地区代码
    /**组织名称*/
    @Excel(name = "语言代码", width = 15)
    @ApiModelProperty(value = "语言代码")
    private String langu;	//语言代码



    /**客户简称*/
    @Excel(name = "客户简称", width = 15)
    @ApiModelProperty(value = "客户简称")
    private String custShortName;

    /**城乡分类*/
    @Excel(name = "城乡分类", width = 15)
    @ApiModelProperty(value = "城乡分类")
    private String workPort;

    /**结算方式*/
    @Excel(name = "结算方式", width = 15)
    @ApiModelProperty(value = "结算方式")
    private String payType;

}
