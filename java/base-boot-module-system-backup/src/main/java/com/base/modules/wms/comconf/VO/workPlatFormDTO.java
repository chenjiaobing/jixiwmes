package com.base.modules.wms.comconf.VO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Package com.base.modules.jeewms.controller.dto
 * @date 2021/5/20 14:27
 * @description
 */
@Data
public class workPlatFormDTO {

    /**库位编码*/
    @ApiModelProperty(value = "模块编号")
    private String moudleNo;

    @ApiModelProperty(value = "模块名称")
    private String moudleName;

    @ApiModelProperty(value = "功能类型 tongji;anniu,lianjie")
    private String funType;
    @ApiModelProperty(value = "功能编号")
    private String funNo;

    @ApiModelProperty(value = "功能名称")
    private String funName;

    @ApiModelProperty(value = "query01")
    private String query01;
    @ApiModelProperty(value = "query02")
    private String query02;
    @ApiModelProperty(value = "query03")
    private String query03;
    @ApiModelProperty(value = "query04")
    private String query04;
    @ApiModelProperty(value = "query05")
    private String query05;
    @ApiModelProperty(value = "query06")
    private String query06;
    @ApiModelProperty(value = "query07")
    private String query07;
    @ApiModelProperty(value = "query08")
    private String query08;
    @ApiModelProperty(value = "query09")
    private String query09;
    @ApiModelProperty(value = "query10")
    private String query10;
}
