package com.base.modules.Hl.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: pds_sortorder
 * @Author: base-boot
 * @Date:   2023-10-12
 * @Version: V1.0
 */
@ApiModel(value="pds_sortorder对象", description="pds_sortorder")
@Data
@TableName("pds_sortorder")
public class PdsSortorder implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键ID")
    private String id;
	/**订单编码*/
	@Excel(name = "订单编码", width = 15)
    @ApiModelProperty(value = "订单编码")
    private String ordercode;
	/**公司编码*/
	@Excel(name = "公司编码", width = 15)
    @ApiModelProperty(value = "公司编码")
    private String companyid;
	/**订单日期*/
	@Excel(name = "订单日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "订单日期")
    private Date orderdate;
	/**批次任务*/
	@Excel(name = "批次任务", width = 15)
    @ApiModelProperty(value = "批次任务")
    private String taskcode;
	/**送货线路编码*/
	@Excel(name = "送货线路编码", width = 15)
    @ApiModelProperty(value = "送货线路编码")
    private String linecode;
	/**送货线路名称*/
	@Excel(name = "送货线路名称", width = 15)
    @ApiModelProperty(value = "送货线路名称")
    private String linename;
	/**送货线路顺序*/
	@Excel(name = "送货线路顺序", width = 15)
    @ApiModelProperty(value = "送货线路顺序")
    private String lineseqno;
	/**零售户编码*/
	@Excel(name = "零售户编码", width = 15)
    @ApiModelProperty(value = "零售户编码")
    private String customercode;
	/**零售户名称*/
	@Excel(name = "零售户名称", width = 15)
    @ApiModelProperty(value = "零售户名称")
    private String customername;
	/**订单送货顺序*/
	@Excel(name = "订单送货顺序", width = 15)
    @ApiModelProperty(value = "订单送货顺序")
    private String customerseqno;
	/**送货地址*/
	@Excel(name = "送货地址", width = 15)
    @ApiModelProperty(value = "送货地址")
    private String distaddress;
	/**收获电话*/
	@Excel(name = "收获电话", width = 15)
    @ApiModelProperty(value = "收获电话")
    private String distphone;
	/**法人名称*/
	@Excel(name = "法人名称", width = 15)
    @ApiModelProperty(value = "法人名称")
    private String distmanager;
	/**内管公司编码*/
	@Excel(name = "内管公司编码", width = 15)
    @ApiModelProperty(value = "内管公司编码")
    private String companyidng;
	/**许可证编码*/
	@Excel(name = "许可证编码", width = 15)
    @ApiModelProperty(value = "许可证编码")
    private String licensecode;
	/**签收人*/
	@Excel(name = "签收人", width = 15)
    @ApiModelProperty(value = "签收人")
    private String receiver;
	/**配送区域编码*/
	@Excel(name = "配送区域编码", width = 15)
    @ApiModelProperty(value = "配送区域编码")
    private String regionid;
	/**配送区域名称*/
	@Excel(name = "配送区域名称", width = 15)
    @ApiModelProperty(value = "配送区域名称")
    private String regionname;
	/**配送区域顺序*/
	@Excel(name = "配送区域顺序", width = 15)
    @ApiModelProperty(value = "配送区域顺序")
    private String regionseq;
	/**送货部编码*/
	@Excel(name = "送货部编码", width = 15)
    @ApiModelProperty(value = "送货部编码")
    private String deliveryid;
	/**送货部顺序*/
	@Excel(name = "送货部顺序", width = 15)
    @ApiModelProperty(value = "送货部顺序")
    private String deliveryseq;
	/**送货员*/
	@Excel(name = "送货员", width = 15)
    @ApiModelProperty(value = "送货员")
    private String deliveryman;
	/**送货车牌号*/
	@Excel(name = "送货车牌号", width = 15)
    @ApiModelProperty(value = "送货车牌号")
    private String deliverycar;
	/**配送单编码*/
	@Excel(name = "配送单编码", width = 15)
    @ApiModelProperty(value = "配送单编码")
    private String distno;
	/**配送日期*/
	@Excel(name = "配送日期", width = 15)
    @ApiModelProperty(value = "配送日期")
    private String distributedate;
	/**包装码*/
	@Excel(name = "包装码", width = 15)
    @ApiModelProperty(value = "包装码")
    private String packbarcode;
	/**订单订购数量*/
	@Excel(name = "订单订购数量", width = 15)
    @ApiModelProperty(value = "订单订购数量")
    private java.math.BigDecimal orderqty;
	/**删除标识（0 正常，1 删除）*/
	@Excel(name = "删除标识（0 正常，1 删除）", width = 15)
    @ApiModelProperty(value = "删除标识（0 正常，1 删除）")
    private Integer deletemark;

    /**详情*/
    @TableField(exist = false)
    private List<PdsSortorderdtl> pdsSortorderdtlList;
}
