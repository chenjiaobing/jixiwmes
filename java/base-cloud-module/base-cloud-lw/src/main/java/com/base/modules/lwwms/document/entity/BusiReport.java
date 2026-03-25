package com.base.modules.lwwms.document.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;

/***
 * 出荷效率表
 */
@ApiModel(value="busi_report对象", description="出荷效率表")
@Data
@TableName("busi_report")
public class BusiReport {

    private static final long serialVersionUID = 1L;


    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
    /**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;
    /**创建日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
    /**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
    /**更新日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    //	 @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
    /**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
    /**逻辑删除*/
    @TableLogic
    //	 @ApiModelProperty(value = "逻辑删除")
    private Integer isDel;

    /**唯一id*/
    @Excel(name = "唯一id", width = 15)
    @ApiModelProperty(value = "唯一id")
    private String msgid;


    /**行项目*/
    @Excel(name = "行项目", width = 15)
    @ApiModelProperty(value = "行项目")
    private String item;


    /**接口编号*/
    @Excel(name = "接口编号", width = 15)
    @ApiModelProperty(value = "接口编号")
    private String intfid;


    /**机种*/
    @Excel(name = "机种", width = 15)
    @ApiModelProperty(value = "机种")
    private String matnr;


    /**产品组*/
    @Excel(name = "产品组", width = 15)
    @ApiModelProperty(value = "产品组")
    private String spart;


    /**行项目*/
    @Excel(name = "订单数量", width = 15)
    @ApiModelProperty(value = "订单数量")
    private BigDecimal kwmeng;

    /**部门*/
    @Excel(name = "部门", width = 15)
    @ApiModelProperty(value = "部门")
    private String zdept;

}
