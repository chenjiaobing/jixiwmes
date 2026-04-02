package com.base.modules.wms.busi.entity.vo;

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

/**
 * @Description: SPS计划管理
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Data
@ApiModel(value="SPS计划管理", description="SPS计划管理")
public class SpsPlanReport implements Serializable {
    private static final long serialVersionUID = 1L;

	/**vsn*/
	@Excel(name = "vsn", width = 15)
    @ApiModelProperty(value = "vsn")
    private String vsn;
	/**描述*/
	@Excel(name = "描述", width = 15)
    @ApiModelProperty(value = "描述")
    private String name;
	/**需求时间*/
	@Excel(name = "需求时间", width = 15)
    @ApiModelProperty(value = "需求时间")
    private String sxsj;
	/**排序*/
	@Excel(name = "排序", width = 15)
    @ApiModelProperty(value = "排序")
    private String seq;
	/**MES计划号*/
	@Excel(name = "MES计划号", width = 15)
    @ApiModelProperty(value = "MES计划号")
    private String mesNo;
	/**主计划数量*/
	@Excel(name = "主计划数量", width = 15)
    @ApiModelProperty(value = "主计划数量")
    private String num;
	/**内饰一已分拣数量*/
	@Excel(name = "内饰一已分拣数量", width = 15)
    @ApiModelProperty(value = "内饰一已分拣数量")
    private String nsyywc;
    /**内饰一剩余分拣数量*/
    @Excel(name = "内饰一剩余分拣数量", width = 15)
    @ApiModelProperty(value = "内饰一剩余分拣数量")
    private String nsywwc;
	/**内饰二已分拣数量*/
	@Excel(name = "内饰二已分拣数量", width = 15)
    @ApiModelProperty(value = "内饰二已分拣数量")
    private String nseywc;
    /**内饰二剩余分拣数量*/
    @Excel(name = "内饰二剩余分拣数量", width = 15)
    @ApiModelProperty(value = "内饰二剩余分拣数量")
    private String neewwc;
	/**总装上线数*/
	@Excel(name = "总装上线数", width = 15)
    @ApiModelProperty(value = "总装上线数")
    private String zzsxs;
	/**总装未上线数*/
	@Excel(name = "总装未上线数", width = 15)
    @ApiModelProperty(value = "总装未上线数")
    private String zzwsxs;
    /**进站时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "进站时间")
    private java.util.Date inTime;
    /**出站时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "出站时间")
    private java.util.Date outTime;
    /**内饰一分拣中*/
    @Excel(name = "内饰一分拣中", width = 15)
    @ApiModelProperty(value = "内饰一分拣中")
    private String nsyfjz;
    /**内饰二分拣中*/
    @Excel(name = "内饰二分拣中", width = 15)
    @ApiModelProperty(value = "内饰二分拣中")
    private String nsefjz;
}
