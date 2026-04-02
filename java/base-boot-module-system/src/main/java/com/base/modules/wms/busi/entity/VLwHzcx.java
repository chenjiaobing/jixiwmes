package com.base.modules.wms.busi.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 明细库存
 * @Author: base-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
@Data
@TableName("v_lw_hzcx")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_lw_hzcx对象", description="明细库存")
public class VLwHzcx implements Serializable {
    private static final long serialVersionUID = 1L;
    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    /**创建日期*/
//    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
//    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private  java.lang.String createTime;
	/**类型*/
	@Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private String storageType;
	/**储位*/
	@Excel(name = "储位", width = 15)
    @ApiModelProperty(value = "储位")
    private String storageCode;
	/**物料编码*/
	@Excel(name = "物料编码", width = 15)
    @ApiModelProperty(value = "物料编码")
    private String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;
	/**特殊库存*/
	@Excel(name = "特殊库存", width = 15)
    @ApiModelProperty(value = "特殊库存")
    private String useType;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String unit;
	/**生产日期*/
	@Excel(name = "生产日期", width = 15)
    @ApiModelProperty(value = "生产日期")
    private String imBatchNo;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
	/**生成批次*/
	@Excel(name = "生成批次", width = 15)
    @ApiModelProperty(value = "生成批次")
    private String produceBatchNo;
	/**仓库*/
	@Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private String warehouseCode;
	/**箱码*/
	@Excel(name = "箱码", width = 15)
    @ApiModelProperty(value = "箱码")
    private String stackNo;
	/**库存*/
	@Excel(name = "库存", width = 15)
    @ApiModelProperty(value = "库存")
    private Double stockNum;
	/**可用数量*/
	@Excel(name = "可用数量", width = 15)
    @ApiModelProperty(value = "可用数量")
    private Double useableNum;
}
