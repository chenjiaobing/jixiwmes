package com.base.boot.basecloud.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.util.List;

/**
 * @Description: SX库存表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_online_one对象", description="库存表")
public class SXOnlineFive implements Serializable {

    /**机种*/
    @Excel(name = "机种", width = 15)
    @ApiModelProperty(value = "机种")
    private String query01;

    /**机种组*/
    @Excel(name = "机种组", width = 15)
    @ApiModelProperty(value = "机种组")
    private String query02;

    /**退货数*/
    @Excel(name = "退货数", width = 15)
    @ApiModelProperty(value = "退货数")
    private String query03;
    /**退货数*/
    @Excel(name = "退货数", width = 15)
    @ApiModelProperty(value = "退货数")
    private String query04;

    /**退货数*/
    @Excel(name = "退货数", width = 15)
    @ApiModelProperty(value = "退货数")
    private String query05;

    /**在库数*/
    @Excel(name = "在库数", width = 15)
    @ApiModelProperty(value = "在库数")
    private String query06;

    /**操作时间*/
    @ApiModelProperty(value = "操作时间")
    @TableField(exist = false)
    private String beginTime;

    /**操作时间*/
    @ApiModelProperty(value = "操作时间")
    @TableField(exist = false)
    private String endTime;

    /**操作时间*/
    @ApiModelProperty(value = "操作时间")
    @TableField(exist = false)
    private List<String> ids;

    /**退货数*/
    @Excel(name = "退货数", width = 15)
    @ApiModelProperty(value = "退货数")
    @TableField(exist = false)
    private String idsStr;

}
