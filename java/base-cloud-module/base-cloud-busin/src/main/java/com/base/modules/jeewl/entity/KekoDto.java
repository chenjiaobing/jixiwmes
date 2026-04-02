package com.base.modules.jeewl.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description: keko
 * @Author: base-boot
 * @Date:   2022-03-29
 * @Version: V1.0
 */
@Data
@TableName("keko")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="keko对象", description="keko")
public class KekoDto implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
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
   //	 @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**成本估算号 - 产品成本核算*/
	@Excel(name = "成本估算号 - 产品成本核算", width = 15)
    @ApiModelProperty(value = "成本估算号 - 产品成本核算")
    private String kalnr;
	/**成本核算日期 (码)*/
	@Excel(name = "成本核算日期 (码)", width = 15)
    @ApiModelProperty(value = "成本核算日期 (码)")
    private String kadky;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String matnr;
	/**工厂*/
	@Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private String factory;
	/**估价范围*/
	@Excel(name = "估价范围", width = 15)
    @ApiModelProperty(value = "估价范围")
    private String bwkey;
	/**评估类型*/
	@Excel(name = "评估类型", width = 15)
    @ApiModelProperty(value = "评估类型")
    private String bwtar;
	/**控制范围*/
	@Excel(name = "控制范围", width = 15)
    @ApiModelProperty(value = "控制范围")
    private String kokrs;
	/**成本核算日期起于*/
	@Excel(name = "成本核算日期起于", width = 15)
    @ApiModelProperty(value = "成本核算日期起于")
    private String kadat;
	/**成本核算日期到*/
	@Excel(name = "成本核算日期到", width = 15)
    @ApiModelProperty(value = "成本核算日期到")
    private String bidat;
    /**物料描述*/
    @Excel(name = "物料描述", width = 15)
    @ApiModelProperty(value = "物料描述")
    private String maktx;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query01;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query02;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query03;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query04;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query05;
//    @ApiModelProperty(value = "物料描述")
//    List<Csku> cskuList  = new ArrayList<>();
    @ApiModelProperty(value = "成本明细")
    List<Ckis> ckisList  = new ArrayList<>();

}
