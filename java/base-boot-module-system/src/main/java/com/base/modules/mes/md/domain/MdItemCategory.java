package com.base.modules.mes.md.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.base.common.annotation.Excel;
import com.base.common.core.domain.BaseEntity;

/**
 * 物料分类对象 md_item_category
 */
public class MdItemCategory extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 分类 ID */
    private Long categoryId;
    
    /** 父分类 ID */
    @Excel(name = "父分类 ID")
    private Long parentId;
    
    /** 分类编码 */
    @Excel(name = "分类编码")
    private String categoryCode;
    
    /** 分类名称 */
    @Excel(name = "分类名称")
    private String categoryName;
    
    /** 排序 */
    @Excel(name = "排序")
    private Integer orderNum;
    
    /** 是否启用 */
    @Excel(name = "是否启用")
    private String enableFlag;
    
    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Long getCategoryId() { return categoryId; }
    
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public Long getParentId() { return parentId; }
    
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public String getCategoryCode() { return categoryCode; }
    
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getCategoryName() { return categoryName; }
    
    public void setOrderNum(Integer orderNum) { this.orderNum = orderNum; }
    public Integer getOrderNum() { return orderNum; }
    
    public void setEnableFlag(String enableFlag) { this.enableFlag = enableFlag; }
    public String getEnableFlag() { return enableFlag; }
    
    public void setRemark(String remark) { this.remark = remark; }
    public String getRemark() { return remark; }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("categoryId", getCategoryId())
            .append("parentId", getParentId())
            .append("categoryCode", getCategoryCode())
            .append("categoryName", getCategoryName())
            .append("orderNum", getOrderNum())
            .append("enableFlag", getEnableFlag())
            .append("remark", getRemark())
            .toString();
    }
}
