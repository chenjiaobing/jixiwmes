package com.base.boot.basecloud.wms.basic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: 采集数据中间表
 * @Author: base-boot
 * @Date:   2022-08-04
 * @Version: V1.0
 */
@Data
@TableName("base_data")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="base_data对象", description="采集数据中间表")
public class BaseData implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private String createBy;
	/**创建日期*/
    @ApiModelProperty(value = "创建日期")
    private String createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
    @ApiModelProperty(value = "更新日期")
    private String updateTime;
	/**用户名称*/
    @ApiModelProperty(value = "用户名称")
    private String sysOrgCode;
	/**类型*/
	@Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private String type;
	/**数据1*/
	@Excel(name = "数据1", width = 15)
    @ApiModelProperty(value = "数据1")
    private String fxjx1;
	/**数据2*/
	@Excel(name = "数据2", width = 15)
    @ApiModelProperty(value = "数据2")
    private String fxjx2;
	/**数据3*/
	@Excel(name = "数据3", width = 15)
    @ApiModelProperty(value = "数据3")
    private String fxjx3;
	/**数据4*/
	@Excel(name = "数据4", width = 15)
    @ApiModelProperty(value = "数据4")
    private String fxjx4;
	/**数据5*/
	@Excel(name = "数据5", width = 15)
    @ApiModelProperty(value = "数据5")
    private String fxjx5;
	/**数据6*/
	@Excel(name = "数据6", width = 15)
    @ApiModelProperty(value = "数据6")
    private String fxjx6;
	/**数据7*/
	@Excel(name = "数据7", width = 15)
    @ApiModelProperty(value = "数据7")
    private String fxjx7;
	/**数据8*/
	@Excel(name = "数据8", width = 15)
    @ApiModelProperty(value = "数据8")
    private String fxjx8;
	/**数据9*/
	@Excel(name = "数据9", width = 15)
    @ApiModelProperty(value = "数据9")
    private String fxjx9;
	/**数据10*/
	@Excel(name = "数据10", width = 15)
    @ApiModelProperty(value = "数据10")
    private String fxjx10;
	/**数据11*/
	@Excel(name = "数据11", width = 15)
    @ApiModelProperty(value = "数据11")
    private String fxjx11;
	/**数据12*/
	@Excel(name = "数据12", width = 15)
    @ApiModelProperty(value = "数据12")
    private String fxjx12;
	/**数据13*/
	@Excel(name = "数据13", width = 15)
    @ApiModelProperty(value = "数据13")
    private String fxjx13;
	/**数据14*/
	@Excel(name = "数据14", width = 15)
    @ApiModelProperty(value = "数据14")
    private String fxjx14;
	/**数据15*/
	@Excel(name = "数据15", width = 15)
    @ApiModelProperty(value = "数据15")
    private String fxjx15;
	/**数据16*/
	@Excel(name = "数据16", width = 15)
    @ApiModelProperty(value = "数据16")
    private String fxjx16;
	/**数据17*/
	@Excel(name = "数据17", width = 15)
    @ApiModelProperty(value = "数据17")
    private String fxjx17;
	/**数据18*/
	@Excel(name = "数据18", width = 15)
    @ApiModelProperty(value = "数据18")
    private String fxjx18;
	/**数据19*/
	@Excel(name = "数据19", width = 15)
    @ApiModelProperty(value = "数据19")
    private String fxjx19;
	/**数据20*/
	@Excel(name = "数据20", width = 15)
    @ApiModelProperty(value = "数据20")
    private String fxjx20;
	/**数据21*/
	@Excel(name = "数据21", width = 15)
    @ApiModelProperty(value = "数据21")
    private String fxjx21;
	/**数据22*/
	@Excel(name = "数据22", width = 15)
    @ApiModelProperty(value = "数据22")
    private String fxjx22;
	/**数据23*/
	@Excel(name = "数据23", width = 15)
    @ApiModelProperty(value = "数据23")
    private String fxjx23;
	/**数据24*/
	@Excel(name = "数据24", width = 15)
    @ApiModelProperty(value = "数据24")
    private String fxjx24;
	/**数据25*/
	@Excel(name = "数据25", width = 15)
    @ApiModelProperty(value = "数据25")
    private String fxjx25;
	/**数据26*/
	@Excel(name = "数据26", width = 15)
    @ApiModelProperty(value = "数据26")
    private String fxjx26;
	/**数据27*/
	@Excel(name = "数据27", width = 15)
    @ApiModelProperty(value = "数据27")
    private String fxjx27;
	/**数据28*/
	@Excel(name = "数据28", width = 15)
    @ApiModelProperty(value = "数据28")
    private String fxjx28;
	/**数据29*/
	@Excel(name = "数据29", width = 15)
    @ApiModelProperty(value = "数据29")
    private String fxjx29;
	/**数据30*/
	@Excel(name = "数据30", width = 15)
    @ApiModelProperty(value = "数据30")
    private String fxjx30;
	/**数据31*/
	@Excel(name = "数据31", width = 15)
    @ApiModelProperty(value = "数据31")
    private String fxjx31;
	/**数据32*/
	@Excel(name = "数据32", width = 15)
    @ApiModelProperty(value = "数据32")
    private String fxjx32;
	/**数据33*/
	@Excel(name = "数据33", width = 15)
    @ApiModelProperty(value = "数据33")
    private String fxjx33;
	/**数据34*/
	@Excel(name = "数据34", width = 15)
    @ApiModelProperty(value = "数据34")
    private String fxjx34;
	/**数据35*/
	@Excel(name = "数据35", width = 15)
    @ApiModelProperty(value = "数据35")
    private String fxjx35;
	/**数据36*/
	@Excel(name = "数据36", width = 15)
    @ApiModelProperty(value = "数据36")
    private String fxjx36;
	/**数据37*/
	@Excel(name = "数据37", width = 15)
    @ApiModelProperty(value = "数据37")
    private String fxjx37;
	/**数据38*/
	@Excel(name = "数据38", width = 15)
    @ApiModelProperty(value = "数据38")
    private String fxjx38;
	/**数据39*/
	@Excel(name = "数据39", width = 15)
    @ApiModelProperty(value = "数据39")
    private String fxjx39;
	/**数据40*/
	@Excel(name = "数据40", width = 15)
    @ApiModelProperty(value = "数据40")
    private String fxjx40;
	/**数据41*/
	@Excel(name = "数据41", width = 15)
    @ApiModelProperty(value = "数据41")
    private String fxjx41;
	/**数据42*/
	@Excel(name = "数据42", width = 15)
    @ApiModelProperty(value = "数据42")
    private String fxjx42;
	/**数据43*/
	@Excel(name = "数据43", width = 15)
    @ApiModelProperty(value = "数据43")
    private String fxjx43;
	/**数据44*/
	@Excel(name = "数据44", width = 15)
    @ApiModelProperty(value = "数据44")
    private String fxjx44;
	/**数据45*/
	@Excel(name = "数据45", width = 15)
    @ApiModelProperty(value = "数据45")
    private String fxjx45;
	/**数据46*/
	@Excel(name = "数据46", width = 15)
    @ApiModelProperty(value = "数据46")
    private String fxjx46;
	/**数据47*/
	@Excel(name = "数据47", width = 15)
    @ApiModelProperty(value = "数据47")
    private String fxjx47;
	/**数据48*/
	@Excel(name = "数据48", width = 15)
    @ApiModelProperty(value = "数据48")
    private String fxjx48;
	/**数据49*/
	@Excel(name = "数据49", width = 15)
    @ApiModelProperty(value = "数据49")
    private String fxjx49;
	/**数据50*/
	@Excel(name = "数据50", width = 15)
    @ApiModelProperty(value = "数据50")
    private String fxjx50;

    /**租户字段*/
    private java.lang.String tenantId;
}
