package com.base.modules.wms.config.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 常见问题 FAQ
 * @Author: base-boot
 * @Date:   2026-03-31
 * @Version: V1.0
 */
@Data
@TableName("comconf_wf_faq")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="comconf_wf_faq 对象", description="常见问题 FAQ")
public class ComconfWfFaq implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
    
    /**创建人*/
    @Excel(name = "创建人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    private String createBy;
    
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
    
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
    
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
    
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
    
	/**租户*/
    @ApiModelProperty(value = "租户")
    private String tenantId;
    
	/**是否删除 (0-未删除，1-已删除)*/
    @ApiModelProperty(value = "是否删除")
    private String isDel;
    
	/**模块编码*/
	@Excel(name = "模块编码", width = 15)
    @ApiModelProperty(value = "模块编码", required = true)
    private String moduleCode;
    
	/**模块名称*/
	@Excel(name = "模块名称", width = 15)
    @ApiModelProperty(value = "模块名称")
    private String moduleName;
    
	/**问题标题*/
	@Excel(name = "问题标题", width = 30)
    @ApiModelProperty(value = "问题标题", required = true)
    private String question;
    
	/**答案内容（富文本）*/
	@Excel(name = "答案内容", width = 50)
    @ApiModelProperty(value = "答案内容")
    private String answer;
    
	/**问题分类*/
	@Excel(name = "问题分类", width = 15)
    @ApiModelProperty(value = "问题分类")
    private String category;
    
	/**排序*/
	@Excel(name = "排序", width = 10)
    @ApiModelProperty(value = "排序")
    private Integer sortOrder;
    
	/**浏览次数*/
	@Excel(name = "浏览次数", width = 10)
    @ApiModelProperty(value = "浏览次数")
    private Integer viewCount;
    
	/**是否热门 (0-否，1-是)*/
	@Excel(name = "是否热门", width = 10)
    @ApiModelProperty(value = "是否热门")
    private String isHot;
    
	/**角色*/
	@Excel(name = "角色", width = 15)
    @ApiModelProperty(value = "角色")
    private String role;
    
	/**类型（WMS/MES/BMS）*/
	@Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private String type;
    
	/**备注说明*/
	@Excel(name = "备注", width = 20)
    @ApiModelProperty(value = "备注说明")
    private String remark;
}
