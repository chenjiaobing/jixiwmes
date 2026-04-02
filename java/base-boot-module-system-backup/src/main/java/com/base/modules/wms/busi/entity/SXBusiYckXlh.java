package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: SX库存表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("v_busi_yckxlh")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_busi_yckxlh对象", description="已出库序列号")
public class SXBusiYckXlh implements Serializable {

    /**传票号*/
    @Excel(name = "柜号", width = 15)
    @ApiModelProperty(value = "柜号")
    private String query01;

    /**叉板*/
    @Excel(name = "交货单", width = 15)
    @ApiModelProperty(value = "交货单")
    private String query02;

    /**数量*/
    @Excel(name = "交货日期", width = 15)
    @ApiModelProperty(value = "交货日期")
    private String query03;
    /**当前位置*/
    @Excel(name = "机种", width = 15)
    @ApiModelProperty(value = "机种")
    private String query04;

    /**入库日期*/
    @Excel(name = "序列号", width = 15)
    @ApiModelProperty(value = "序列号")
    private String query05;

    /**物料名称*/
    @Excel(name = "板号", width = 15)
    @ApiModelProperty(value = "板号")
    private String query06;

    /**物料名称*/
    @Excel(name = "操作人", width = 15)
    @ApiModelProperty(value = "操作人")
    private String query07;

    /**单位*/
    @Excel(name = "操作时间", width = 15)
    @ApiModelProperty(value = "操作时间")
    private String query08;

    /**仓库*/
    @Excel(name = "售达方", width = 15)
    @ApiModelProperty(value = "售达方")
    private String query09;

    /**在库唯一叉板*/
    @Excel(name = "采购订单编号", width = 15)
    @ApiModelProperty(value = "采购订单编号")
    private String query10;

    /**库位属性*/
    @Excel(name = "参考凭证", width = 15)
    @ApiModelProperty(value = "参考凭证")
    private String query11;

    /**仓位编码*/
    @Excel(name = "参考项目", width = 15)
    @ApiModelProperty(value = "参考项目")
    private String query12;

}
