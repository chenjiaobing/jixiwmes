package com.base.modules.wms.config.entity;

import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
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
import lombok.experimental.Accessors;

/**
 * @Description: 波次配置
 * @Author: base-boot
 * @Date:   2022-04-20
 * @Version: V1.0
 */
@Data
@TableName("conf_wave")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="conf_wave对象", description="波次配置")
public class ConfWave implements Serializable {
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
	/**租户*/
	//	@Excel(name = "租户", width = 15)
    @ApiModelProperty(value = "租户")
    private String tenantId;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
	//	@TableLogic
    private String isDel;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15, dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
	@Dict(dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
    @ApiModelProperty(value = "仓库编号")
    private String warehouseCode;
	/**相同仓库*/
	@Excel(name = "相同仓库", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "相同仓库")
    private String sameCangku;
	/**相同的库存类型*/
	@Excel(name = "相同的库存类型", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "相同的库存类型")
    private String sameImGoodsType;
	/**相同的优先级*/
	@Excel(name = "相同的优先级", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "相同的优先级")
    private String sameYouxianji;
	/**相同的载具*/
	@Excel(name = "相同的载具", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "相同的载具")
    private String sameZaiju;
	/**相同的序列*/
	@Excel(name = "相同的序列", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "相同的序列")
    private String sameXulie;
	/**相同班次*/
	@Excel(name = "相同班次", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "相同班次")
    private String sameBanci;
	/**相同的物流*/
	@Excel(name = "相同的物流", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "相同的物流")
    private String sameWuliu;
	/**相同的店铺/工位*/
	@Excel(name = "相同的店铺/工位", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "相同的店铺/工位")
    private String sameShop;
	/**区分一单一品/一单多品*/
	@Excel(name = "区分一单一品/一单多品", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "区分一单一品/一单多品")
    private String orderOne;
	/**相同的说明*/
	@Excel(name = "相同的说明", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "相同的说明")
    private String sameBiaoji;
	/**相同通道*/
	@Excel(name = "相同通道仓位组别", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "相同通道仓位组别")
    private String sameTongdao;
	/**相同的物料组*/
	@Excel(name = "相同的物料组", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "相同的物料组")
	private String sameGoodsGroup;
	/**无物流单号*/
	@Excel(name = "无物流单号", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "无物流单号")
    private String paichuWwldh;
	/**无计划单号*/
	@Excel(name = "无计划单号", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "无计划单号")
    private String paichuWjhdh;
	/**相同货品的订单数小于等于*/
	@Excel(name = "相同货品的订单数小于等于", width = 15)
    @ApiModelProperty(value = "相同货品的订单数小于等于")
    private Integer paichuXthpdds;
	/**货品种类超过*/
	@Excel(name = "货品种类超过", width = 15)
    @ApiModelProperty(value = "货品种类超过")
    private Integer paichuHpzl;
	/**货品总数超过*/
	@Excel(name = "货品总数超过", width = 15)
    @ApiModelProperty(value = "货品总数超过")
    private BigDecimal paichuHpzs;
	/**物料分类*/
	@Excel(name = "物料分类", width = 15, dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_desc", dicCode = "mat_stor_type_no")
	@Dict(dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_desc", dicCode = "mat_stor_type_no")
    @ApiModelProperty(value = "物料分类")
    private String paichuSpfl;
	/**盛具类型*/
	@Excel(name = "盛具类型", width = 15, dictTable = "base_container", dicText = "container_Type", dicCode = "container_Type")
	@Dict(dictTable = "base_container", dicText = "container_Type", dicCode = "container_Type")
    @ApiModelProperty(value = "盛具类型")
    private String paichuSjlx;
	/**一单一品订单数*/
	@Excel(name = "一单一品订单数", width = 15)
    @ApiModelProperty(value = "一单一品订单数")
    private Integer rongliangDanpin;
	/**一单多品订单数*/
	@Excel(name = "一单多品订单数", width = 15)
    @ApiModelProperty(value = "一单多品订单数")
    private Integer rongliangDuopin;
	/**备注1*/
	@Excel(name = "备注1", width = 15)
    @ApiModelProperty(value = "备注1")
    private String remark1;
	/**备注2*/
	@Excel(name = "备注2", width = 15)
    @ApiModelProperty(value = "备注2")
    private String remark2;
	/**备注3*/
	@Excel(name = "备注3", width = 15)
    @ApiModelProperty(value = "备注3")
    private String remark3;
	/**备注4*/
	@Excel(name = "备注4", width = 15)
    @ApiModelProperty(value = "备注4")
    private String remark4;
	/**波次编号*/
	@Excel(name = "波次编号", width = 15)
	@ApiModelProperty(value = "波次编号")
	private String bcNo;
	/**波次名称*/
	@Excel(name = "波次名称", width = 15)
	@ApiModelProperty(value = "波次名称")
	private String bcName;
	/**合并条件相同的订单类型*/
	@Excel(name = "合并条件相同的订单类型", width = 15)
	@ApiModelProperty(value = "合并条件相同的订单类型")
	private String sameTypeOfOrder;

	/**合并条件相同的供应商类型*/
	@Excel(name = "合并条件相同的供应商类型", width = 15)
	@ApiModelProperty(value = "合并条件相同的供应商类型")
	private String supCus;

	/**合并条件相同的平台类型*/
	@Excel(name = "合并条件相同的平台类型", width = 15)
	@ApiModelProperty(value = "合并条件相同的平台类型")
	private String platform;


	/**是否是秒杀波次*/
	@Excel(name = "是否是秒杀波次", width = 15)
	@ApiModelProperty(value = "是否是秒杀波次")
	private String isSeckill; // 1秒杀  0 正常波次
}
