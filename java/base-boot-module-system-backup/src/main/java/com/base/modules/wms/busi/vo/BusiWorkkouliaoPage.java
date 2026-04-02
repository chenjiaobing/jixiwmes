package com.base.modules.wms.busi.vo;

import com.base.common.aspect.annotation.Dict;
import com.base.modules.wms.busi.entity.BusiProcessInfo;
import com.base.modules.wms.busi.entity.BusiWorkInfo;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 扣料
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@ApiModel(value="busi_workPage对象", description="加工主表")
public class BusiWorkkouliaoPage {


	/**加工编号*/
	@Excel(name = "加工编号", width = 15)
	@ApiModelProperty(value = "加工编号")
    private String workNo;

	@Excel(name = "扣料数量", width = 15)
	@ApiModelProperty(value = "扣料数量")
    private BigDecimal planNum;

	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
    private String remark;

	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
	@ApiModelProperty(value = "关联单号")
	private String linkNo;

}
