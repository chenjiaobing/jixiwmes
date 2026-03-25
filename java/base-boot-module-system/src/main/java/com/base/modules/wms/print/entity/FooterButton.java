package com.base.modules.wms.print.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 底部按钮实体类
 * 用于定义打印模板中的底部按钮信息
 */
@ApiModel(value = "底部按钮", description = "底部按钮")
public class FooterButton {
    @ApiModelProperty(value = "内容")
    private String btnContent;
    
    @ApiModelProperty(value = "样式")
    private String btnStyle;
    
    @ApiModelProperty(value = "URL")
    private String btnUrl;

    public String getBtnContent() {
        return btnContent;
    }

    public void setBtnContent(String btnContent) {
        this.btnContent = btnContent;
    }

    public String getBtnStyle() {
        return btnStyle;
    }

    public void setBtnStyle(String btnStyle) {
        this.btnStyle = btnStyle;
    }

    public String getBtnUrl() {
        return btnUrl;
    }

    public void setBtnUrl(String btnUrl) {
        this.btnUrl = btnUrl;
    }
}
