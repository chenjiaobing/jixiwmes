package com.base.modules.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 加工用料详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="busi_work_info对象", description="加工用料详细")
@Data
public class BusiWorkInfo implements Serializable {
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
	/**逻辑删除*/
	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private Integer isDel;
	/**消耗数量*/
    @Excel(name = "消耗数量", width = 15)
   	@ApiModelProperty(value = "消耗数量")
    private String attr1;
	/**备用2*/
		@Excel(name = "预留项目", width = 15)
   	@ApiModelProperty(value = "预留项目")
    private String attr2;
	/**已送达数量*/
    @Excel(name = "已送达数量", width = 15)
   	@ApiModelProperty(value = "已送达数量")
    private String attr3;
	/**已消耗数量*/
    @Excel(name = "已消耗数量", width = 15)
   	@ApiModelProperty(value = "已消耗数量")
    private String attr4;
	/**加工确认标记*/
    @Excel(name = "加工确认标记", width = 15)
   	@ApiModelProperty(value = "加工确认标记")
    private String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private String tenantId;
	/**加工编号*/
    @ApiModelProperty(value = "加工编号")
    private String workNo;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;
	/**计划数量*/
	@Excel(name = "计划数量", width = 15)
    @ApiModelProperty(value = "计划数量")
    private BigDecimal planNum;
    /**完成数量*/
    @Excel(name = "完成数量", width = 15)
    @ApiModelProperty(value = "完成数量")
    private BigDecimal completeNum;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String unit;
	/**行项目号*/
	@Excel(name = "行项目号", width = 15)
    @ApiModelProperty(value = "行项目号")
    private String lineItemNo;
	/**是否副产品*/
	@Excel(name = "是否副产品", width = 15)
    @ApiModelProperty(value = "是否副产品")
    private Integer isFcp;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
    /**取消数量*/
    // @Excel(name = "取消数量", width = 15)
    @ApiModelProperty(value = "取消数量")
    private BigDecimal clearNum;


    /**工厂*/
    @Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private String factory;


    /**库存地点*/
    @Excel(name = "库存地点", width = 15)
    @ApiModelProperty(value = "库存地点")
    private String lgort;

}
