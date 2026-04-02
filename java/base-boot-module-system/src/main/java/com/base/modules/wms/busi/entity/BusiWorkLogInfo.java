package com.base.modules.wms.busi.entity;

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
import java.util.Date;

/**
 * @Description: 工单操作明细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="busi_work_log_info对象", description="工单操作明细")
@Data
public class BusiWorkLogInfo implements Serializable {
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

    @Excel(name = "加工编号", width = 15)
    @ApiModelProperty(value = "加工编号")
    private java.lang.String workNo;

    @Excel(name = "工序编号", width = 15)
    @ApiModelProperty(value = "工序编号")
    private String workSeq;

    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;

    @Excel(name = "工序名称", width = 15)
    @ApiModelProperty(value = "工序名称")
    private String workSeqName;

    @Excel(name = "开始操作类型", width = 15)
    @ApiModelProperty(value = "开始操作类型")
    private String workBeginType;

    @Excel(name = "结束操作类型", width = 15)
    @ApiModelProperty(value = "结束操作类型")
    private String workEndType;

    @Excel(name = "机台编号", width = 15)
    @ApiModelProperty(value = "机台编号")
    private String macNo;

    @Excel(name = "机器储位", width = 15)
    @ApiModelProperty(value = "机器储位")
    private String macBin;

    @Excel(name = "开始操作时间", width = 15)
    @ApiModelProperty(value = "开始操作时间")
    private String workBeginTime;

    @Excel(name = "结束操作时间", width = 15)
    @ApiModelProperty(value = "结束操作时间")
    private String workEndTime;

    @Excel(name = "操作人", width = 15)
    @ApiModelProperty(value = "操作人")
    private String workUserName;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query11;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query12;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query13;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query14;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query15;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query16;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query17;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query18;

    @Excel(name = "良品数量", width = 15)
    @ApiModelProperty(value = "良品数量")
    private String query19;

    @Excel(name = "不良品数量", width = 15)
    @ApiModelProperty(value = "不良品数量")
    private String query20;
}
