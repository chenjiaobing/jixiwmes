package com.base.modules.wms.print.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 表内容实体类
 * 用于定义打印模板中的表内容信息
 */
@ApiModel(value = "表内容", description = "表内容")
public class TableContent {
    @ApiModelProperty(value = "第几列")
    private String columNum;
    
    @ApiModelProperty(value = "内容")
    private String tableContent;
    
    @ApiModelProperty(value = "样式")
    private String tableStyle;
    
    @ApiModelProperty(value = "数据")
    private String dataIndex;

    public String getColumNum() {
        return columNum;
    }

    public void setColumNum(String columNum) {
        this.columNum = columNum;
    }

    public String getTableContent() {
        return tableContent;
    }

    public void setTableContent(String tableContent) {
        this.tableContent = tableContent;
    }

    public String getTableStyle() {
        return tableStyle;
    }

    public void setTableStyle(String tableStyle) {
        this.tableStyle = tableStyle;
    }

    public String getDataIndex() {
        return dataIndex;
    }

    public void setDataIndex(String dataIndex) {
        this.dataIndex = dataIndex;
    }
}
