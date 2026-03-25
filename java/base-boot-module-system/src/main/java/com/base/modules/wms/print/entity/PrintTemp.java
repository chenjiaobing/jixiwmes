package com.base.modules.wms.print.entity;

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
 * @Description: print_temp
 * @Author: base-boot
 * @Date:   2022-07-12
 * @Version: V1.0
 */
@ApiModel(value="print_temp对象", description="print_temp")
@Data
    @TableName("print_temp")
public class PrintTemp implements Serializable {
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
	/**模板编号*/
	@Excel(name = "模板编号", width = 15)
    @ApiModelProperty(value = "模板编号")
    private String tempNo;
	/**模板名称*/
	@Excel(name = "模板名称", width = 15)
    @ApiModelProperty(value = "模板名称")
    private String tempName;
	/**模板类型*/
	@Excel(name = "模板类型", width = 15)
    @ApiModelProperty(value = "模板类型")
    private String tempType;
	/**前端或后台*/
	@Excel(name = "前端或后台", width = 15)
    @ApiModelProperty(value = "前端或后台")
    private String serverClient;
	/**模板附件*/
	@Excel(name = "模板附件", width = 15)
    @ApiModelProperty(value = "模板附件")
    private String tempAtta;
	/**数据API*/
	@Excel(name = "数据API", width = 15)
    @ApiModelProperty(value = "数据API")
    private String dataApi;
	/**模板数据*/
	@Excel(name = "模板数据", width = 15)
    @ApiModelProperty(value = "模板数据")
    private String tempData;
    /**按钮名称*/
    @Excel(name = "按钮名称", width = 15)
    @ApiModelProperty(value = "按钮名称")
    private java.lang.String btnName;
    /**按钮URL*/
    @Excel(name = "按钮URL", width = 15)
    @ApiModelProperty(value = "按钮URL")
    private java.lang.String btnUrl;

    /**数据API(子表sql)*/
    @Excel(name = "数据API(子表sql)", width = 15)
    @ApiModelProperty(value = "数据API(子表sql)")
    private java.lang.String dataApiDetails;


    /**参数1*/
    @Excel(name = "参数1", width = 15)
    @ApiModelProperty(value = "参数1")
    private java.lang.String param1;

    /**参数2*/
    @Excel(name = "参数2", width = 15)
    @ApiModelProperty(value = "参数2")
    private java.lang.String param2;

    /**参数3*/
    @Excel(name = "参数3", width = 15)
    @ApiModelProperty(value = "参数3")
    private java.lang.String param3;

    /**参数4*/
    @Excel(name = "参数4", width = 15)
    @ApiModelProperty(value = "参数4")
    private java.lang.String param4;

    /**参数5*/
    @Excel(name = "参数5", width = 15)
    @ApiModelProperty(value = "参数5")
    private java.lang.String param5;

    /**参数6*/
    @Excel(name = "参数6", width = 15)
    @ApiModelProperty(value = "参数6")
    private java.lang.String param6;

    /**参数7*/
    @Excel(name = "参数7", width = 15)
    @ApiModelProperty(value = "参数7")
    private java.lang.String param7;

    /**参数8*/
    @Excel(name = "参数8", width = 15)
    @ApiModelProperty(value = "参数8")
    private java.lang.String param8;


    /**参数9*/
    @Excel(name = "参数9", width = 15)
    @ApiModelProperty(value = "参数9")
    private java.lang.String param9;


    /**参数10*/
    @Excel(name = "参数10", width = 15)
    @ApiModelProperty(value = "参数10")
    private java.lang.String param10;


    /**末尾sql*/
    @Excel(name = "主表末尾sql", width = 15)
    @ApiModelProperty(value = "主表末尾sql")
    private java.lang.String endsql;


    /**子表末尾sql*/
    @Excel(name = "子表末尾sql", width = 15)
    @ApiModelProperty(value = "子表末尾sql")
    private java.lang.String endsql2;








}
