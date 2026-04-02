package com.base.modules.wms.ot.vo;

import java.util.List;

import com.base.modules.wms.ot.entity.OtInspRecordSon;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 设备点检记录
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
@Data
@ApiModel(value="ot_insp_recordPage对象", description="设备点检记录")
public class OtInspRecordPage {

	/**主键*/
	@ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**创建人*/
	@ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
	@ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
	@ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**设备编号*/
	@Excel(name = "设备编号", width = 15)
	@ApiModelProperty(value = "设备编号")
    private java.lang.String macNo;
	/**设备名称*/
	@Excel(name = "设备名称", width = 15)
	@ApiModelProperty(value = "设备名称")
    private java.lang.String macName;
	/**点检单号*/
	@Excel(name = "点检单号", width = 15)
	@ApiModelProperty(value = "点检单号")
    private java.lang.String checkNo;
	/**点检时间*/
	@Excel(name = "点检时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "点检时间")
    private java.util.Date checkTime;
	/**点检状态*/
	@Excel(name = "点检状态", width = 15)
	@ApiModelProperty(value = "点检状态")
    private java.lang.String checkStatus;
	/**点检人*/
	@Excel(name = "点检人", width = 15)
	@ApiModelProperty(value = "点检人")
    private java.lang.String checkPeo;
	/**备注*/
	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**是否删除*/
	//@Excel(name = "是否删除", width = 15)
	@ApiModelProperty(value = "是否删除")
    private java.lang.Integer isDel;

	@ExcelCollection(name="点检项目")
	@ApiModelProperty(value = "点检项目")
	private List<OtInspRecordSon> otInspRecordSonList;

}
