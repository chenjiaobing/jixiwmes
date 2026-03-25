package com.base.modules.wms.print.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 底部内容实体类
 * 用于定义打印模板中的底部内容信息
 */
@ApiModel(value = "底部内容", description = "底部内容")
public class FooterContent {
    @ApiModelProperty(value = "内容")
    private String footerContent;
    
    @ApiModelProperty(value = "样式")
    private String footerStyle;

    public String getFooterContent() {
        return footerContent;
    }

    public void setFooterContent(String footerContent) {
        this.footerContent = footerContent;
    }

    public String getFooterStyle() {
        return footerStyle;
    }

    public void setFooterStyle(String footerStyle) {
        this.footerStyle = footerStyle;
    }
}
