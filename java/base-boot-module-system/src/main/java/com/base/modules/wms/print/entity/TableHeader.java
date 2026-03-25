package com.base.modules.wms.print.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 表标题实体类
 * 用于定义打印模板中的表标题信息
 */
@ApiModel(value = "表标题", description = "表标题")
public class TableHeader {
    @ApiModelProperty(value = "内容")
    private String headerContent;
    
    @ApiModelProperty(value = "样式")
    private String headerStyle;
    
    @ApiModelProperty(value = "是否二维码：是，要生成二维码")
    private String isQrcode;
    
    @ApiModelProperty(value = "数据")
    private String dataIndex;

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

    public String getIsQrcode() {
        return isQrcode;
    }

    public void setIsQrcode(String isQrcode) {
        this.isQrcode = isQrcode;
    }

    public String getDataIndex() {
        return dataIndex;
    }

    public void setDataIndex(String dataIndex) {
        this.dataIndex = dataIndex;
    }
}
