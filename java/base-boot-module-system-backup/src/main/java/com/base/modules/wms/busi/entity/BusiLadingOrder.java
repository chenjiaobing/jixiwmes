package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: busi_lading_order
 * @Author: base-boot
 * @Date:   2022-11-08
 * @Version: V1.0
 */
@Data
@TableName("busi_lading_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_lading_order对象", description="busi_lading_order")
public class BusiLadingOrder implements Serializable {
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
    @ApiModelProperty(value = "创建日期")
    private String createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
    @ApiModelProperty(value = "更新日期")
    private String updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**客户编码*/
	@Excel(name = "客户编码", width = 15)
    @ApiModelProperty(value = "客户编码")
    private String customerCode;
	/**派送单号*/
	@Excel(name = "派送单号", width = 15)
    @ApiModelProperty(value = "派送单号")
    private String dispatchCode;
	/**末端派送类型(1本土派送，2本土自提)*/
	@Excel(name = "末端派送类型(1本土派送，2本土自提)", width = 15)
    @ApiModelProperty(value = "末端派送类型(1本土派送，2本土自提)")
    private String dispatchType;
	/**收件人*/
	@Excel(name = "收件人", width = 15)
    @ApiModelProperty(value = "收件人")
    private String acceptMan;
	/**收件人详细地址*/
	@Excel(name = "收件人详细地址", width = 15)
    @ApiModelProperty(value = "收件人详细地址")
    private String acceptManAddress;
	/**收件人城市*/
	@Excel(name = "收件人城市", width = 15)
    @ApiModelProperty(value = "收件人城市")
    private String acceptManCity;
	/**收件人区县*/
	@Excel(name = "收件人区县", width = 15)
    @ApiModelProperty(value = "收件人区县")
    private String acceptManCounty;
	/**收件人电话*/
	@Excel(name = "收件人电话", width = 15)
    @ApiModelProperty(value = "收件人电话")
    private String acceptManPhone;
	/**收件人省份*/
	@Excel(name = "收件人省份", width = 15)
    @ApiModelProperty(value = "收件人省份")
    private String acceptManProvince;
	/**客户名称*/
	@Excel(name = "客户名称", width = 15)
    @ApiModelProperty(value = "客户名称")
    private String customerName;
	/**提派时间*/
	@Excel(name = "提派时间", width = 15)
    @ApiModelProperty(value = "提派时间")
    private String dispatchDate;
	/**派送司机名称*/
	@Excel(name = "派送司机名称", width = 15)
    @ApiModelProperty(value = "派送司机名称")
    private String driverName;
	/**派送司机电话*/
	@Excel(name = "派送司机电话", width = 15)
    @ApiModelProperty(value = "派送司机电话")
    private String driverPhone;
	/**自提时间*/
	@Excel(name = "自提时间", width = 15)
    @ApiModelProperty(value = "自提时间")
    private String ladingDate;
	/**自提证件号*/
	@Excel(name = "自提证件号", width = 15)
    @ApiModelProperty(value = "自提证件号")
    private String ladingIdcard;
	/**自提人姓名*/
	@Excel(name = "自提人姓名", width = 15)
    @ApiModelProperty(value = "自提人姓名")
    private String ladingMan;
	/**自提人电话*/
	@Excel(name = "自提人电话", width = 15)
    @ApiModelProperty(value = "自提人电话")
    private String ladingManPhone;
	/**车牌号*/
	@Excel(name = "车牌号", width = 15)
    @ApiModelProperty(value = "车牌号")
    private String truckCode;

    /**袋子号*/
    @Excel(name = "袋子号", width = 15)
    @ApiModelProperty(value = "袋子号")
    private String bagNo;
}
