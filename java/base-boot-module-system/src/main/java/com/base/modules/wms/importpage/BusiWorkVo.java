package com.base.modules.wms.importpage;

import com.base.modules.wms.busi.vo.BusiWorkPage;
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
