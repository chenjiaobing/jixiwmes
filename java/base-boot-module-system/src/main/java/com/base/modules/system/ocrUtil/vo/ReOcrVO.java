package com.base.modules.system.ocrUtil.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value="OCR重新预览传入体", description="OCR重新预览传入体")
public class ReOcrVO implements Serializable {
    @ApiModelProperty(value = "识别ID")
    private String id;
    @ApiModelProperty(value = "MPN")
    private String mpn;
    @ApiModelProperty(value = "LOT")
    private String lot;
    @ApiModelProperty(value = "周期")
    private String cycle;
    @ApiModelProperty(value = "数量")
    private String qty;
    @ApiModelProperty(value = "ledbin")
    private String ledbin;
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
    @ApiModelProperty(value = "批次规则")
    private String batchRule;
    @ApiModelProperty(value = "打印数量")
    private String printnum;
    @ApiModelProperty(value = "图片地址")
    private String ocrurl;
    @ApiModelProperty(value = "图片地址")
    private String imgpath;
}
