package com.base.modules.Hl.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: wms_product
 * @Author: base-boot
 * @Date:   2023-10-23
 * @Version: V1.0
 */
@ApiModel(value="wms_product对象", description="wms_product")
@Data
@TableName("wms_product")
public class WmsProduct implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键ID")
    private String productid;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String productcode;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String fullname;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String shortname;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String quickcode;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String unit;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String manufacturer;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String brandcode;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String categorycode;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String abnormityflag;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String cigarflag;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String brandbarcode;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String piecebarcode;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String barbarcode;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String packagebarcode;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String stackqty;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String stackmode;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String mtrrateqty;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String tlength;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String twidth;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String theight;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String tweight;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String grabspeed;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String dropspeed;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String sortseq;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String createuserid;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String createusername;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String createtime;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String enablemark;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String memo;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String grabtype;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String orderno;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String producttype;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String pushspeed;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String runspeed;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String pressspeed;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String columns;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String numofcolumns;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String plength;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String pwidth;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String pheigth;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String quantityt;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String quantityj;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String quantityx;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String quantityb;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String piecemtr;

    /** */
    @Excel(name = "", width = 15)
    @ApiModelProperty(value = " ")
    private String manualaotusupply;


}



