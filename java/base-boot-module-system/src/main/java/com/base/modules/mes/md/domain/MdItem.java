package com.base.modules.mes.md.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.base.common.annotation.Excel;
import com.base.common.core.domain.BaseEntity;

/**
 * 物料主数据对象 md_item
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public class MdItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 物料 ID */
    private Long itemId;
    
    /** 物料编码 */
    @Excel(name = "物料编码")
    private String itemCode;
    
    /** 物料名称 */
    @Excel(name = "物料名称")
    private String itemName;
    
    /** 物料类型 (PRODUCT 产品/SEMI 半成品/MATERIAL 原材料/AUXILIARY 辅料) */
    @Excel(name = "物料类型")
    private String itemType;
    
    /** 规格型号 */
    @Excel(name = "规格型号")
    private String specModel;
    
    /** 单位 (PCS 个/KG 千克/M 米) */
    @Excel(name = "单位")
    private String unit;
    
    /** 安全库存 */
    @Excel(name = "安全库存")
    private BigDecimal safetyStock;
    
    /** 最大库存 */
    @Excel(name = "最大库存")
    private BigDecimal maxStock;
    
    /** 是否启用 (Y 是/N 否) */
    @Excel(name = "是否启用")
    private String enableFlag;
    
    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    public void setItemId(Long itemId) 
    {
        this.itemId = itemId;
    }

    public Long getItemId() 
    {
        return itemId;
    }

    public void setItemCode(String itemCode) 
    {
        this.itemCode = itemCode;
    }

    public String getItemCode() 
    {
        return itemCode;
    }

    public void setItemName(String itemName) 
    {
        this.itemName = itemName;
    }

    public String getItemName() 
    {
        return itemName;
    }

    public void setItemType(String itemType) 
    {
        this.itemType = itemType;
    }

    public String getItemType() 
    {
        return itemType;
    }

    public void setSpecModel(String specModel) 
    {
        this.specModel = specModel;
    }

    public String getSpecModel() 
    {
        return specModel;
    }

    public void setUnit(String unit) 
    {
        this.unit = unit;
    }

    public String getUnit() 
    {
        return unit;
    }

    public void setSafetyStock(BigDecimal safetyStock) 
    {
        this.safetyStock = safetyStock;
    }

    public BigDecimal getSafetyStock() 
    {
        return safetyStock;
    }

    public void setMaxStock(BigDecimal maxStock) 
    {
        this.maxStock = maxStock;
    }

    public BigDecimal getMaxStock() 
    {
        return maxStock;
    }

    public void setEnableFlag(String enableFlag) 
    {
        this.enableFlag = enableFlag;
    }

    public String getEnableFlag() 
    {
        return enableFlag;
    }

    public void setRemark(String remark) 
    {
        this.remark = remark;
    }

    public String getRemark() 
    {
        return remark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("itemId", getItemId())
            .append("itemCode", getItemCode())
            .append("itemName", getItemName())
            .append("itemType", getItemType())
            .append("specModel", getSpecModel())
            .append("unit", getUnit())
            .append("safetyStock", getSafetyStock())
            .append("maxStock", getMaxStock())
            .append("enableFlag", getEnableFlag())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
