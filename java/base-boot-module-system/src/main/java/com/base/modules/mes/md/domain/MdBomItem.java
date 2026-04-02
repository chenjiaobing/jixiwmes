package com.base.modules.mes.md.domain;

import java.math.BigDecimal;
import com.base.common.annotation.Excel;
import com.base.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * BOM 子项对象 md_bom_item
 */
public class MdBomItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** BOM 子项 ID */
    private Long bomItemId;
    
    /** BOM ID */
    @Excel(name = "BOM ID")
    private Long bomId;
    
    /** 子项物料 ID */
    @Excel(name = "子项物料 ID")
    private Long itemId;
    
    /** 子项物料编码 */
    @Excel(name = "子项物料编码")
    private String itemCode;
    
    /** 子项物料名称 */
    @Excel(name = "子项物料名称")
    private String itemName;
    
    /** 用量 */
    @Excel(name = "用量")
    private BigDecimal quantity;
    
    /** 单位 */
    @Excel(name = "单位")
    private String unit;
    
    /** 损耗率 (%) */
    @Excel(name = "损耗率")
    private BigDecimal lossRate;
    
    /** 排序 */
    @Excel(name = "排序")
    private Integer orderNum;
    
    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    public void setBomItemId(Long bomItemId) { this.bomItemId = bomItemId; }
    public Long getBomItemId() { return bomItemId; }
    
    public void setBomId(Long bomId) { this.bomId = bomId; }
    public Long getBomId() { return bomId; }
    
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public Long getItemId() { return itemId; }
    
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }
    public String getItemCode() { return itemCode; }
    
    public void setItemName(String itemName) { this.itemName = itemName; }
    public String getItemName() { return itemName; }
    
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getQuantity() { return quantity; }
    
    public void setUnit(String unit) { this.unit = unit; }
    public String getUnit() { return unit; }
    
    public void setLossRate(BigDecimal lossRate) { this.lossRate = lossRate; }
    public BigDecimal getLossRate() { return lossRate; }
    
    public void setOrderNum(Integer orderNum) { this.orderNum = orderNum; }
    public Integer getOrderNum() { return orderNum; }
    
    public void setRemark(String remark) { this.remark = remark; }
    public String getRemark() { return remark; }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("bomItemId", getBomItemId())
            .append("bomId", getBomId())
            .append("itemId", getItemId())
            .append("itemCode", getItemCode())
            .append("itemName", getItemName())
            .append("quantity", getQuantity())
            .append("unit", getUnit())
            .append("lossRate", getLossRate())
            .append("orderNum", getOrderNum())
            .append("remark", getRemark())
            .toString();
    }
}
