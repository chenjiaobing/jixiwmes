package com.base.modules.api.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;

import java.util.List;
@Data
public class BusiWorkVo {

    @ExcelCollection(name="加工List")
    @ApiModelProperty(value = "加工List")
    private List<BusiWorkPage> busiWorkList;
}
