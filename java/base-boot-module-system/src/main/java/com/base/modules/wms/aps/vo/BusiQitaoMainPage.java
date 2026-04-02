package com.base.modules.wms.aps.vo;

import java.util.List;

import com.base.modules.wms.aps.entity.BusiQitaoItem1;
import com.base.modules.wms.aps.entity.BusiQitaoItem2;
import com.base.modules.wms.aps.entity.BusiQtResourcePlan;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 齐套
 * @Author: base-boot
 * @Date:   2022-10-12
 * @Version: V1.0
 */
@Data
@ApiModel(value="busi_qitao_mainPage对象", description="齐套")
public class BusiQitaoMainPage {

	/**主键*/
	@ApiModelProperty(value = "主键")
    private String id;
	/**创建人*/
	@ApiModelProperty(value = "创建人")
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
	/**编号*/
	@Excel(name = "编号", width = 15)
	@ApiModelProperty(value = "编号")
    private String qtmNo;
	/**开始计算时间*/
//	@Excel(name = "开始计算时间", width = 15)
	@ApiModelProperty(value = "开始计算时间")
    private String startTime;
	/**完成计算时间*/
//	@Excel(name = "完成计算时间", width = 15)
	@ApiModelProperty(value = "完成计算时间")
    private String endTime;
	/**耗时（秒）*/
//	@Excel(name = "耗时（秒）", width = 15)
	@ApiModelProperty(value = "耗时（秒）")
    private String countDur;
	/**序号*/
	@Excel(name = "序号", width = 15)
	@ApiModelProperty(value = "序号")
    private String seq;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
	@ApiModelProperty(value = "物料件号")
    private String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
	@ApiModelProperty(value = "物料名称")
    private String materialName;
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "qt_status")
    @Dict(dicCode = "qt_status")
	@ApiModelProperty(value = "状态")
    private String status;
	/**数量*/
	@Excel(name = "数量", width = 15)
	@ApiModelProperty(value = "数量")
    private String plannum;
	/**齐套数量*/
	@Excel(name = "齐套数量", width = 15)
	@ApiModelProperty(value = "齐套数量")
    private String qtnum;
	/**不齐套数量*/
	@Excel(name = "不齐套数量", width = 15)
	@ApiModelProperty(value = "不齐套数量")
    private String bqtnum;
	/**单位*/
//	@Excel(name = "单位", width = 15)
	@ApiModelProperty(value = "单位")
    private String unit;
	/**备注*/
//	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
    private String remark;
	/**备用1*/
	//@Excel(name = "备用1", width = 15)
	@ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
	//@Excel(name = "备用2", width = 15)
	@ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
	//@Excel(name = "备用3", width = 15)
	@ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
	//@Excel(name = "备用4", width = 15)
	@ApiModelProperty(value = "备用4")
    private String attr4;
	/**备用5*/
	//@Excel(name = "备用5", width = 15)
	@ApiModelProperty(value = "备用5")
    private String attr5;

	@ExcelCollection(name="物料需求详情")
	@ApiModelProperty(value = "物料需求详情")
	private List<BusiQitaoItem1> busiQitaoItem1List;
	@ExcelCollection(name="物料齐套详情")
	@ApiModelProperty(value = "物料齐套详情")
	private List<BusiQitaoItem2> busiQitaoItem2List;
	@ExcelCollection(name="盛具储位资源齐套详情")
	@ApiModelProperty(value = "盛具储位资源齐套详情")
	private List<BusiQtResourcePlan> busiQtResourcePlanList;

}
