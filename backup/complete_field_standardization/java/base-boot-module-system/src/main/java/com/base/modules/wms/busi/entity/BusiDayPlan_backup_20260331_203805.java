package com.base.modules.wms.busi.entity;

import java.io.Serializable;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;


/**
 * @Description: 日计划
 * @Author: base-boot
 * @Date:   2022-04-26
 * @Version: V1.0
 */
@Data
@TableName("busi_day_plan")
//@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_day_plan对象", description="日计划")
public class BusiDayPlan implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
    /**仓库编码*/
    @Excel(name = "仓库编码", width = 15,dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouseCode")
    @ApiModelProperty(value = "仓库编码")
    @Dict(dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouseCode")
    private String whCusCode;
    /**仓库编码*/
//    @Excel(name = "仓库编码", width = 15)
//    @ApiModelProperty(value = "仓库编码")
    private String whNo;
    /**工厂*/
    @Excel(name = "工厂", width = 15,dictTable = "conf_factory",dicText = "factory_name",dicCode = "factory_no")
    @ApiModelProperty(value = "工厂")
    @Dict(dictTable = "conf_factory",dicText = "factory_name",dicCode = "factory_no")
    private String facName;
    /**采购计划号*/
    @Excel(name = "采购计划号", width = 15)
    @ApiModelProperty(value = "采购计划号")
    private String planId;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supCusCode;

    /**平台编码*/
    @Excel(name = "平台编码", width = 15)
    @ApiModelProperty(value = "平台编码")
    private String platFormCode;


    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supCusName;
    /**物料自编号*/
    @Excel(name = "物料自编号", width = 15)
    @ApiModelProperty(value = "物料自编号")
    private String xkGoodsNo;
    /**采购计划数量*/
    @Excel(name = "采购计划数量", width = 15)
    @ApiModelProperty(value = "采购计划数量")
    private Integer num;
    /**物料名称*/
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String partName;
    /**物料件号*/
    @Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String partCode;
    /**需求日期*/
    @Excel(name = "需求日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "需求日期")
    private Date needTime;
    /**货运代理*/
    @Excel(name = "货运代理", width = 15)
    @ApiModelProperty(value = "货运代理")
    private String hyProxy;
    /**货运代理名称*/
    @Excel(name = "货运代理名称", width = 15)
    @ApiModelProperty(value = "货运代理名称")
    private String hyProxyName;
    /**交货日期*/
//     @Excel(name = "交货日期", width = 15)
    @ApiModelProperty(value = "交货日期")
    private String arriTime;
    /**创建日期*/
    @Excel(name = "创建日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建日期")
    private Date datee;
    /**创建人*/
    @Excel(name = "创建人", width = 15)
    @ApiModelProperty(value = "创建人")
    private String planMen;
    /**到货时间*/
    @Excel(name = "到货时间", width = 15)
    @ApiModelProperty(value = "到货时间")
    private String dhTime;
    /**到货地点*/
    @Excel(name = "到货地点", width = 15)
    @ApiModelProperty(value = "到货地点")
    private String facAddr;
    /**到货日期*/
    @Excel(name = "到货日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "到货日期")
    private Date arriDate;
    /**发料时间*/
    // @Excel(name = "发料时间", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "发料时间")
    private Date faliaoDate;
    /**提前准备时间*/
     @Excel(name = "提前准备时间", width = 15)
    @ApiModelProperty(value = "提前准备时间")
    private String tqzbDate;


    /**生产批次*/
     @Excel(name = "生产批次", width = 15)
    @ApiModelProperty(value = "生产批次")
    private String noo;
    /**生产日期*/
    // @Excel(name = "生产日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "生产日期")
    private Date proDate;
	/**新车件标识*/
	 @Excel(name = "新车件标识", width = 15)
    @ApiModelProperty(value = "新车件标识")
    private String otherId;
	/**是否审核*/
	// @Excel(name = "是否审核", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否审核")
    private String isShenhe;
    /**计划类型*/
    // @Excel(name = "计划类型", width = 15)
    @ApiModelProperty(value = "计划类型")
    private java.lang.String planType;
	/**是否打印*/
	// @Excel(name = "是否打印", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否打印")
    private String isPrint;
	/**是否拒绝*/
	// @Excel(name = "是否拒绝", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否拒绝")
    private String isRefuse;
	/**序号*/
	// @Excel(name = "序号", width = 15)
    @ApiModelProperty(value = "序号")
    private String xuHao;
	/**计划是否删除*/
	 @Excel(name = "计划是否删除", width = 15)
    @ApiModelProperty(value = "计划是否删除")
    private String vimPostt;
	/**条形码编码*/
	// @Excel(name = "条形码编码", width = 15)
    @ApiModelProperty(value = "条形码编码")
    private String barCode;
	/**计量单位*/
	// @Excel(name = "计量单位", width = 15)
    @ApiModelProperty(value = "计量单位")
    private String meaUnit;
	/**工位代码*/
	// @Excel(name = "工位代码", width = 15)
    @ApiModelProperty(value = "工位代码")
    private String staCode;
	/**包装标准量*/
	// @Excel(name = "包装标准量", width = 15)
    @ApiModelProperty(value = "包装标准量")
    private String pallStadNum;
	/**箱数*/
	// @Excel(name = "箱数", width = 15)
    @ApiModelProperty(value = "箱数")
    private String boxs;
	/**起始箱数*/
	// @Excel(name = "起始箱数", width = 15)
    @ApiModelProperty(value = "起始箱数")
    private String startBoxs;
	/**结束箱数*/
	// @Excel(name = "结束箱数", width = 15)
    @ApiModelProperty(value = "结束箱数")
    private String endBoxs;
	/**拆包数量*/
	// @Excel(name = "拆包数量", width = 15)
    @ApiModelProperty(value = "拆包数量")
    private String unpackNum;
	/**配送线路及物料类别*/
	// @Excel(name = "配送线路及物料类别", width = 15)
    @ApiModelProperty(value = "配送线路及物料类别")
    private String deliLine;
	/**包装型号*/
	// @Excel(name = "包装型号", width = 15)
    @ApiModelProperty(value = "包装型号")
    private String pallModel;
	/**计划序号*/
	// @Excel(name = "计划序号", width = 15)
    @ApiModelProperty(value = "计划序号")
    private String planXu;
	/**分线工位代码*/
	// @Excel(name = "分线工位代码", width = 15)
    @ApiModelProperty(value = "分线工位代码")
    private String branLocaCode;
	/**说明*/
	// @Excel(name = "说明", width = 15)
    @ApiModelProperty(value = "说明")
    private String explainDes;
	/**备注*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
	/**是否终止计划*/
	// @Excel(name = "是否终止计划", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否终止计划")
    private String isEndPlan;
	/**是否无效*/
	// @Excel(name = "是否无效", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否无效")
    private String isInvalid;
	/**物料分类*/
    @ApiModelProperty(value = "物料分类")
    @Excel(name = "物料分类", width = 15, dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_desc", dicCode = "mat_stor_type_no")
    @Dict(dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_desc", dicCode = "mat_stor_type_no")
    private String refuReas;
	/**打印时间*/
	// @Excel(name = "打印时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "打印时间")
    private Date printTime;
	/**收货地址*/
	// @Excel(name = "收货地址", width = 15)
    @ApiModelProperty(value = "收货地址")
    private String imAddr;
	/**生产订单号*/
	 @Excel(name = "生产订单号", width = 15)
    @ApiModelProperty(value = "生产订单号")
    private String rdcPostt;
	/**生产线工段*/
	// @Excel(name = "生产线工段", width = 15)
    @ApiModelProperty(value = "生产线工段")
    private String proLineSect;
	/**异常数量*/
	// @Excel(name = "异常数量", width = 15)
    @ApiModelProperty(value = "异常数量")
    private String abnorNum;
	/**租户*/
//	// @Excel(name = "租户", width = 15)
    @ApiModelProperty(value = "租户")
    private String tenantId;
	/**是否删除*/
//	// //@Excel(name = "是否删除", width = 15)
    @ApiModelProperty(value = "是否删除")
    private Integer isDel;
    /**是否已生成*/
    // @Excel(name = "是否已生成", width = 15)
    @ApiModelProperty(value = "是否已生成")
    private String isGenerate;
    /**优先级*/
    // @Excel(name = "优先级", width = 15)
    @ApiModelProperty(value = "优先级")
    private String priority;
    /**波次编号*/
    // @Excel(name = "波次编号", width = 15)
    @ApiModelProperty(value = "波次编号")
    private String bcNo;
    /**计划状态*/
    // @Excel(name = "计划状态", width = 15)
    @ApiModelProperty(value = "计划状态")
    private String status;
    /**取消数量*/
    // @Excel(name = "取消数量", width = 15)
    @ApiModelProperty(value = "取消数量")
    private Integer clearNum;
    /**是否虚拟件*/
    // @Excel(name = "是否虚拟件", width = 15)
    @ApiModelProperty(value = "是否虚拟件")
    private String isXuni;

    /**物流单号*/
    @ApiModelProperty(value = "物流单号")
    private String expressNo;

    /**oms订单号*/
    @ApiModelProperty(value = "oms订单号")
    private String omsOrderid;

    /**oms订单号*/
    @ApiModelProperty(value = "oms订单状态")
    private String state;


    /**重量*/
    @ApiModelProperty(value = "bdt数量")
    @TableField(exist = false)
    private java.lang.String nums;

   /* *指定库存类型*/
    @ApiModelProperty(value = "指定库存类型")
    private java.lang.String imGoodsType;

    /* *指定库存类型*/
    @ApiModelProperty(value = "提货类型")
    private java.lang.String pickingType;


    /*订单类型**/
    @Excel(name = "订单类型", width = 15)
    @ApiModelProperty(value = "订单类型")
    private java.lang.String typeoforder;

    /**出货库存组*/
    @ApiModelProperty(value = "出货库存组")
    private java.lang.String imGoodsTypes;


    /**清关状态*/
    @ApiModelProperty(value = "清关状态")
    private java.lang.String customsStatus;

    /**订单状态*/
    @ApiModelProperty(value = "订单状态")
    private java.lang.String orderStatus;


    /**订单拦截*/
    @ApiModelProperty(value = "订单拦截")
    private java.lang.String orderIntercept;


    /**篮号*/
    @ApiModelProperty(value = "篮号")
    private java.lang.String basketNo;

    /**报关状态*/
    @ApiModelProperty(value = "报关状态")
    private java.lang.String customsClearance;


    /**jsonBdt*/
    @ApiModelProperty(value = "json_bdt")
    private java.lang.String jsonBdt;

    /**混包*/
    @ApiModelProperty(value = "混包")
    private java.lang.String mixedBag;


    /**快递编码*/
    @ApiModelProperty(value = "快递编码")
    private java.lang.String dispServiceCode;

    /**快递json*/
    @ApiModelProperty(value = "快递json")
    private java.lang.String expressageJson;


    /**仓储单号*/
    @ApiModelProperty(value = "仓储单号")
    private java.lang.String warehouseCode;



    /**产品链路*/
    @ApiModelProperty(value = "产品链路")
    private java.lang.String productLink;


    /**是否秒杀*/
    @TableField(exist = false)
     private java.lang.String ismiaosha;

    /**销售计划号*/
    @Excel(name = "销售计划号", width = 15)
    @ApiModelProperty(value = "销售计划号")
    private java.lang.String salesPlanNo;

    /**排程类型：MONTHLY-月度，WEEKLY-周，DAILY-日*/
    @Excel(name = "排程类型", width = 15)
    @ApiModelProperty(value = "排程类型")
    private java.lang.String scheduleType;

    /**MRP 运算状态：0-未运算，1-已运算*/
    @Excel(name = "MRP 运算状态", width = 15)
    @ApiModelProperty(value = "MRP 运算状态")
    private java.lang.Integer mrpStatus;

    /**缺料标志：0-不缺料，1-缺料*/
    @Excel(name = "缺料标志", width = 15)
    @ApiModelProperty(value = "缺料标志")
    private java.lang.Integer shortageFlag;
}
