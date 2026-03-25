package com.base.modules.wms.importpage;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

@Data
@ApiModel(value="数据报表对象", description="数据报表对象")
public class ShujuZongbiaoReportImport {

    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String query01;
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String query02;
    @Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String query03;
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String query04;
//    @Excel(name = "检验类型", width = 15)
//    @ApiModelProperty(value = "检验类型")
    private String query05;
    @Excel(name = "检验类型", width = 15)
    @ApiModelProperty(value = "检验类型")
    private String query06;
//    @Excel(name = "速率托", width = 15)
//    @ApiModelProperty(value = "速率托")
    private String query07;
    @Excel(name = "期初不良品库存", width = 15)
    @ApiModelProperty(value = "期初不良品库存")
    private String query08;
    @Excel(name = "期初待检品库存", width = 15)
    @ApiModelProperty(value = "期初待检品库存")
    private String query09;
    @Excel(name = "期初待修品", width = 15)
    @ApiModelProperty(value = "期初待修品")
    private String query10;
    @Excel(name = "期初送检品", width = 15)
    @ApiModelProperty(value = "期初送检品")
    private String query11;
    @Excel(name = "期初报检品", width = 15)
    @ApiModelProperty(value = "期初报检品")
    private String query12;
    @Excel(name = "期初工废再利用", width = 15)
    @ApiModelProperty(value = "期初工废再利用")
    private String query13;
    @Excel(name = "期初良品库存", width = 15)
    @ApiModelProperty(value = "期初良品库存")
    private String query14;
    @Excel(name = "良品入库数", width = 15)
    @ApiModelProperty(value = "良品入库数")
    private String query15;
    @Excel(name = "不良品入库数", width = 15)
    @ApiModelProperty(value = "不良品入库数")
    private String query16;
    @Excel(name = "总出库", width = 15)
    @ApiModelProperty(value = "总出库")
    private String query17;
    @Excel(name = "总退货", width = 15)
    @ApiModelProperty(value = "总退货")
    private String query18;
    @Excel(name = "待检品结存", width = 15)
    @ApiModelProperty(value = "待检品结存")
    private String query19;
    @Excel(name = "待修品结存", width = 15)
    @ApiModelProperty(value = "待修品结存")
    private String query20;
    @Excel(name = "送检品结存", width = 15)
    @ApiModelProperty(value = "送检品结存")
    private String query21;
    @Excel(name = "良品结存", width = 15)
    @ApiModelProperty(value = "良品结存")
    private String query22;
    @Excel(name = "期末占用结存", width = 15)
    @ApiModelProperty(value = "期末占用结存")
    private	String	query75;
    @Excel(name = "不良品结存", width = 15)
    @ApiModelProperty(value = "不良品结存")
    private String query23;
    @Excel(name = "厂家入库", width = 15)
    @ApiModelProperty(value = "厂家入库")
    private String query24;
    @Excel(name = "三方入库", width = 15)
    @ApiModelProperty(value = "三方入库")
    private String query25;
    @Excel(name = "供应商返修良品入库", width = 15)
    @ApiModelProperty(value = "供应商返修良品入库")
    private String query26;
    @Excel(name = "供应商返修不良品入库", width = 15)
    @ApiModelProperty(value = "供应商返修不良品入库")
    private String query27;
    @Excel(name = "主机厂返修良品入库", width = 15)
    @ApiModelProperty(value = "主机厂返修良品入库")
    private String query28;
    @Excel(name = "主机厂返修不良品入库", width = 15)
    @ApiModelProperty(value = "主机厂返修不良品入库")
    private String query29;
    @Excel(name = "料废再利用", width = 15)
    @ApiModelProperty(value = "料废再利用")
    private String query30;
    @Excel(name = "工废再利用", width = 15)
    @ApiModelProperty(value = "工废再利用")
    private	String	query31;
    @Excel(name = "生产出库汇总", width = 15)
    @ApiModelProperty(value = "生产出库汇总")
    private	String	query32;
    @Excel(name = "正常出库", width = 15)
    @ApiModelProperty(value = "正常出库")
    private	String	query33;
    @Excel(name = "工废数", width = 15)
    @ApiModelProperty(value = "工废数")
    private	String	query34;
    @Excel(name = "料废数", width = 15)
    @ApiModelProperty(value = "料废数")
    private	String	query35;
    @Excel(name = "领用数", width = 15)
    @ApiModelProperty(value = "领用数")
    private	String	query74;
    @Excel(name = "非生产出库汇总", width = 15)
    @ApiModelProperty(value = "非生产出库汇总")
    private	String	query36;
    @Excel(name = "总装领料", width = 15)
    @ApiModelProperty(value = "总装领料")
    private	String	query37;
    @Excel(name = "涂装领料", width = 15)
    @ApiModelProperty(value = "涂装领料")
    private	String	query38;
    @Excel(name = "焊装领料", width = 15)
    @ApiModelProperty(value = "焊装领料")
    private	String	query39;
    @Excel(name = "整车物流领料", width = 15)
    @ApiModelProperty(value = "整车物流领料")
    private	String	query40;
    @Excel(name = "备件领料", width = 15)
    @ApiModelProperty(value = "备件领料")
    private	String	query41;
    @Excel(name = "返修领料", width = 15)
    @ApiModelProperty(value = "返修领料")
    private	String	query42;
    @Excel(name = "3c领料", width = 15)
    @ApiModelProperty(value = "3c领料")
    private	String	query43;
    @Excel(name = "退货出库汇总供应商", width = 15)
    @ApiModelProperty(value = "退货出库汇总供应商")
    private	String	query44;
    @Excel(name = "供应商良品退货", width = 15)
    @ApiModelProperty(value = "供应商良品退货")
    private	String	query45;
    @Excel(name = "料废退三方", width = 15)
    @ApiModelProperty(value = "料废退三方")
    private	String	query46;
    @Excel(name = "料废退供应商", width = 15)
    @ApiModelProperty(value = "料废退供应商")
    private	String	query47;
    @Excel(name = "良品返修供应商", width = 15)
    @ApiModelProperty(value = "良品返修供应商")
    private	String	query48;
    @Excel(name = "不良品返修供应商", width = 15)
    @ApiModelProperty(value = "不良品返修供应商")
    private	String	query49;
    @Excel(name = "EGT借出汇总", width = 15)
    @ApiModelProperty(value = "EGT借出汇总")
    private	String	query50;
    @Excel(name = "良品返修主机厂", width = 15)
    @ApiModelProperty(value = "良品返修主机厂")
    private	String	query51;
    @Excel(name = "不良品返修主机厂", width = 15)
    @ApiModelProperty(value = "不良品返修主机厂")
    private	String	query52;
    @Excel(name = "委外分装出库", width = 15)
    @ApiModelProperty(value = "委外分装出库")
    private	String	query53;
    @Excel(name = "呆滞件退货", width = 15)
    @ApiModelProperty(value = "呆滞件退货")
    private	String	query54;
    @Excel(name = "不良品汇总", width = 15)
    @ApiModelProperty(value = "不良品汇总")
    private	String	query55;
    @Excel(name = "供应商制程料废", width = 15)
    @ApiModelProperty(value = "供应商制程料废")
    private	String	query56;
    @Excel(name = "来料料废", width = 15)
    @ApiModelProperty(value = "来料料废")
    private	String	query57;
    @Excel(name = "睿博物流制程料废", width = 15)
    @ApiModelProperty(value = "睿博物流制程料废")
    private	String	query58;
    @Excel(name = "分装制程料废", width = 15)
    @ApiModelProperty(value = "分装制程料废")
    private	String	query59;
    @Excel(name = "调货出库汇总", width = 15)
    @ApiModelProperty(value = "调货出库汇总")
    private	String	query60;
    @Excel(name = "线体调货", width = 15)
    @ApiModelProperty(value = "线体调货")
    private	String	query61;
    @Excel(name = "分装调货", width = 15)
    @ApiModelProperty(value = "分装调货")
    private	String	query62;
    @Excel(name = "集配调货", width = 15)
    @ApiModelProperty(value = "集配调货")
    private	String	query63;
    @Excel(name = "拆包调货", width = 15)
    @ApiModelProperty(value = "拆包调货")
    private	String	query64;
    @Excel(name = "良品退库汇总", width = 15)
    @ApiModelProperty(value = "良品退库汇总")
    private	String	query65;
    @Excel(name = "线边退集配", width = 15)
    @ApiModelProperty(value = "线边退集配")
    private	String	query66;
    @Excel(name = "线边退良品", width = 15)
    @ApiModelProperty(value = "线边退良品")
    private	String	query67;
    @Excel(name = "分装退集配", width = 15)
    @ApiModelProperty(value = "分装退集配")
    private	String	query68;
    @Excel(name = "分装退良品", width = 15)
    @ApiModelProperty(value = "分装退良品")
    private	String	query69;
    @Excel(name = "集配退良品", width = 15)
    @ApiModelProperty(value = "集配退良品")
    private	String	query70;
    @Excel(name = "拆包退良品", width = 15)
    @ApiModelProperty(value = "拆包退良品")
    private	String	query71;
    @Excel(name = "良品调账", width = 15)
    @ApiModelProperty(value = "良品调账")
    private	String	query72;
    @Excel(name = "不良品调账", width = 15)
    @ApiModelProperty(value = "不良品调账")
    private	String	query73;
    private	String	query76;
    private	String	query77;
    private	String	query78;
    private	String	query79;
    private	String	query80;

}
