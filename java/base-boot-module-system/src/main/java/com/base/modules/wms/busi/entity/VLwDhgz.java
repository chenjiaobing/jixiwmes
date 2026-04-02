package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

@Data
@TableName("v_lw_Dhgz")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_lw_dhgz对象", description="到货跟踪")
public class VLwDhgz {
    private static final long serialVersionUID = 1L;



    /**到货单号*/
//    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
//    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "到货单号")
    private  java.lang.String daohuoDn;


    /**物料编码*/
    @Excel(name = "物料编码", width = 15)
    @ApiModelProperty(value = "物料编码")
    private String materialCode;

    /**物料名称*/
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;

    /**到货单数量*/
    @Excel(name = "到货单数量", width = 15)
    @ApiModelProperty(value = "到货单数量")
    private String dhSum;

    /**箱码数量*/
    @Excel(name = "箱码数量", width = 15)
    @ApiModelProperty(value = "箱码数量")
    private String xmSum;


    /**收货数量*/
    @Excel(name = "收货数量", width = 15)
    @ApiModelProperty(value = "收货数量")
    private String shSum;


    /**上架数量*/
    @Excel(name = "上架数量", width = 15)
    @ApiModelProperty(value = "上架数量")
    private String sjSum;


}
