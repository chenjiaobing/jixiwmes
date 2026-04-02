package com.base.modules.wms.busi.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.util.List;

@Data
public class BusiTaskImTreeVo {

    /**父id*/
    @Excel(name = "父id", width = 15)
    @ApiModelProperty(value = "父id")
    private String parentId;
    /**菜单名称*/
    @Excel(name = "菜单名称", width = 15)
    @ApiModelProperty(value = "菜单名称")
    private String query01;
    /**菜单编码*/
    @Excel(name = "菜单编码", width = 15)
    @ApiModelProperty(value = "菜单编码")
    private String query02;
    /**查询字段*/
    @Excel(name = "查询字段", width = 15)
    @ApiModelProperty(value = "查询字段")
    private String query03;

    /**子树*/
    @Excel(name = "子树", width = 15)
    @ApiModelProperty(value = "子树")
    private List<BusiTaskImTreeVo> sonTrees;
}
