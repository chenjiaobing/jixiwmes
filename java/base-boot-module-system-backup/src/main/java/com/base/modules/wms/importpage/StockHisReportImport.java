package com.base.modules.wms.importpage;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

@Data
@ApiModel(value="数据报表对象", description="数据报表对象")
public class StockHisReportImport {

    @Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private String query01;
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String query02;
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String query03;
    @Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String query04;
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String query05;
    @Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private String query06;
    @Excel(name = "库存类型", width = 15)
    @ApiModelProperty(value = "库存类型")
    private String query07;
    @Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String query08;
    @Excel(name = "批次", width = 15)
    @ApiModelProperty(value = "批次")
    private String query20;
    @Excel(name = "入库时间", width = 15)
    @ApiModelProperty(value = "入库时间")
    private String query21;
    @Excel(name = "最后出库时间", width = 15)
    @ApiModelProperty(value = "最后出库时间")
    private String query22;
    @Excel(name = "库龄天数", width = 15)
    @ApiModelProperty(value = "库龄天数")
    private String query09;
    @Excel(name = "呆滞天数", width = 15)
    @ApiModelProperty(value = "呆滞天数")
     private String query10;

    @Excel(name = "开始日期", width = 15)
    @ApiModelProperty(value = "开始日期")
    private String startTime;
    @Excel(name = "结束日期", width = 15)
    @ApiModelProperty(value = "结束日期")
    private String endTime;
    private String query23;
    private String query24;
    private String query25;
    private String query26;
    private String query27;
    private String query28;
    private String query29;
    private String query30;
    private	String	query31;
    private	String	query32;
    private	String	query33;
    private	String	query34;
    private	String	query35;
    private	String	query36;
    private	String	query37;
    private	String	query38;
    private	String	query39;
    private	String	query40;
    private	String	query41;
    private	String	query42;
    private	String	query43;
    private	String	query44;
    private	String	query45;
    private	String	query46;
    private	String	query47;
    private	String	query48;
    private	String	query49;
    private	String	query50;
    private	String	query51;
    private	String	query52;
    private	String	query53;
    private	String	query54;
    private	String	query55;
    private	String	query56;
    private	String	query57;
    private	String	query58;
    private	String	query59;
    private	String	query60;
    private	String	query61;
    private	String	query62;
    private	String	query63;
    private	String	query64;
    private	String	query65;
    private	String	query66;
    private	String	query67;
    private	String	query68;
    private	String	query69;
    private	String	query70;
    private	String	query71;
    private	String	query72;
    private	String	query73;
    private	String	query74;
    private	String	query75;
    private	String	query76;
    private	String	query77;
    private	String	query78;
    private	String	query79;
    private	String	query80;
}
