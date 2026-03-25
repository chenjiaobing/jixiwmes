package com.base.modules.jeeoms.upsEntity.vo.wmsVo;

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
 * @Description: 供应商主表
 * @Author: base-boot
 * @Date:   2022-05-14
 * @Version: V1.0
 */
@Data
@TableName("base_supply")
@ApiModel(value="base_supply对象", description="供应商主表")
public class BaseSupplyVo implements Serializable {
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
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**逻辑删除*/
    //@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private Integer isDel;
	/**备用1*/
    @Excel(name = "备用1", width = 15)
    @ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
    @Excel(name = "备用2", width = 15)
    @ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
    @Excel(name = "备用3", width = 15)
    @ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
    @Excel(name = "备用4", width = 15)
    @ApiModelProperty(value = "备用4")
    private String attr4;
	/**备用5*/
    @Excel(name = "备用5", width = 15)
    @ApiModelProperty(value = "备用5")
    private String attr5;
	/**租户字段*/
    //@Excel(name = "租户字段", width = 15))
    @ApiModelProperty(value = "租户字段")
    private String tenantId;
	/**供应商属性*/
    @Excel(name = "供应商属性", width = 15)
    @ApiModelProperty(value = "供应商属性")
    @Dict(dicCode = "supply_attr")
    private String supplyAttr;
	/**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplyNo;
	/**中文名称*/
    @Excel(name = "中文名称", width = 15)
    @ApiModelProperty(value = "中文名称")
    private String supplyZhName;
	/**合同号*/
    @Excel(name = "合同号", width = 15)
    @ApiModelProperty(value = "合同号")
    private String contractNo;
	/**营业执照号码*/
    @Excel(name = "营业执照号码", width = 15)
    @ApiModelProperty(value = "营业执照号码")
    private String zhucehao;
	/**营业执照*/
    @Excel(name = "营业执照", width = 15)
    @ApiModelProperty(value = "营业执照")
    private String yyzz;
	/**地址*/
    @Excel(name = "地址", width = 15)
    @ApiModelProperty(value = "地址")
    private String addr;
	/**联系人1*/
    @Excel(name = "联系人1", width = 15)
    @ApiModelProperty(value = "联系人1")
    private String contacts1;
	/**手机1*/
    @Excel(name = "手机1", width = 15)
    @ApiModelProperty(value = "手机1")
    private String phoneNum1;
	/**座机1*/
    @Excel(name = "座机1", width = 15)
    @ApiModelProperty(value = "座机1")
    private String landlineNum1;
	/**联系人2*/
    @Excel(name = "联系人2", width = 15)
    @ApiModelProperty(value = "联系人2")
    private String contacts2;
	/**手机2*/
    @Excel(name = "手机2", width = 15)
    @ApiModelProperty(value = "手机2")
    private String phoneNum2;
	/**座机2*/
    @Excel(name = "座机2", width = 15)
    @ApiModelProperty(value = "座机2")
    private String landlineNum2;
	/**邮箱*/
    @Excel(name = "邮箱", width = 15)
    @ApiModelProperty(value = "邮箱")
    private String email;
	/**备注*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
	/**供应商附件*/
    @Excel(name = "供应商附件", width = 15)
    @ApiModelProperty(value = "供应商附件")
    private String supplyFileId;
	/**账单主体*/
    @Excel(name = "账单主体", width = 15, dictTable = "bms_fi_company", dicText = "comfi_name", dicCode = "comfi_No")
    @Dict(dictTable = "bms_fi_company", dicText = "comfi_name", dicCode = "comfi_No")
    @ApiModelProperty(value = "账单主体")
    private String comfiNo;
    /**主机厂编号*/
    @Excel(name = "主机厂编号", width = 15)
    @ApiModelProperty(value = "主机厂编号")
    private String zjcNo;
    /**主机厂名称*/
    @Excel(name = "主机厂名称", width = 15)
    @ApiModelProperty(value = "主机厂名称")
    private String zjcName;
    /**类型*/
    @Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private String nowType;
}
