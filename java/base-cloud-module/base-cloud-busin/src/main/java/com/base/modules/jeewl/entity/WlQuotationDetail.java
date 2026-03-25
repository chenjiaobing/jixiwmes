package com.base.modules.jeewl.entity;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 报价单明细
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Data
@TableName("wl_quotation_detail")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="wl_quotation_detail对象", description="报价单明细")
public class WlQuotationDetail implements Serializable {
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
   //	 @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**引擎编号*/
	@Excel(name = "引擎编号", width = 15)
    @ApiModelProperty(value = "引擎编号")
    private String emergencyCode;
	/**引擎名称*/
	@Excel(name = "引擎名称", width = 15)
    @ApiModelProperty(value = "引擎名称")
    private String emergencyName;
	/**引擎单位*/
	@Excel(name = "引擎单位", width = 15)
    @ApiModelProperty(value = "引擎单位")
    private String emergencyUnit;
	/**引擎数量*/
	@Excel(name = "引擎数量", width = 15)
    @ApiModelProperty(value = "引擎数量")
    private String emergencyNumber;
	/**报价单编号*/
	@Excel(name = "报价单编号", width = 15)
    @ApiModelProperty(value = "报价单编号")
    private String quotationCode;
	/**金额*/
	@Excel(name = "金额", width = 15)
    @ApiModelProperty(value = "金额")
    private String emergencyPrice;
}
