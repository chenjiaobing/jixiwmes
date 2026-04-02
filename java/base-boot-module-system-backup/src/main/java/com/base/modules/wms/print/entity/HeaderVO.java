package com.base.modules.wms.print.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 顶部内容实体类
 * 用于定义打印模板中的顶部内容信息
 */
@ApiModel(value = "顶部内容", description = "顶部内容")
public class HeaderVO {
    @ApiModelProperty(value = "内容")
    private String headerContent;
    
    @ApiModelProperty(value = "样式")
    private String headerStyle;

    public String getHeaderContent() {
        return headerContent;
    }

    public void setHeaderContent(String headerContent) {
        this.headerContent = headerContent;
    }

    public String getHeaderStyle() {
        return headerStyle;
    }

    public void setHeaderStyle(String headerStyle) {
        this.headerStyle = headerStyle;
    }
}
