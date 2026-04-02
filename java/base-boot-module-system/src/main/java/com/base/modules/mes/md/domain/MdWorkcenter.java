package com.base.modules.mes.md.domain;

import java.math.BigDecimal;
import com.base.common.annotation.Excel;
import com.base.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 工作中心对象 md_workcenter
 */
public class MdWorkcenter extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 工作中心 ID */
    private Long workcenterId;
    
    /** 工作中心编码 */
    @Excel(name = "工作中心编码")
    private String workcenterCode;
    
    /** 工作中心名称 */
    @Excel(name = "工作中心名称")
    private String workcenterName;
    
    /** 类型 (WORKSTATION 工作站/PRODUCTION_LINE 生产线) */
    @Excel(name = "类型")
    private String workcenterType;
    
    /** 产能 */
    @Excel(name = "产能")
    private BigDecimal capacity;
    
    /** 产能单位 */
    @Excel(name = "产能单位")
    private String capacityUnit;
    
    /** 是否启用 */
    @Excel(name = "是否启用")
    private String enableFlag;
    
    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    public void setWorkcenterId(Long workcenterId) { this.workcenterId = workcenterId; }
    public Long getWorkcenterId() { return workcenterId; }
    
    public void setWorkcenterCode(String workcenterCode) { this.workcenterCode = workcenterCode; }
    public String getWorkcenterCode() { return workcenterCode; }
    
    public void setWorkcenterName(String workcenterName) { this.workcenterName = workcenterName; }
    public String getWorkcenterName() { return workcenterName; }
    
    public void setWorkcenterType(String workcenterType) { this.workcenterType = workcenterType; }
    public String getWorkcenterType() { return workcenterType; }
    
    public void setCapacity(BigDecimal capacity) { this.capacity = capacity; }
    public BigDecimal getCapacity() { return capacity; }
    
    public void setCapacityUnit(String capacityUnit) { this.capacityUnit = capacityUnit; }
    public String getCapacityUnit() { return capacityUnit; }
    
    public void setEnableFlag(String enableFlag) { this.enableFlag = enableFlag; }
    public String getEnableFlag() { return enableFlag; }
    
    public void setRemark(String remark) { this.remark = remark; }
    public String getRemark() { return remark; }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("workcenterId", getWorkcenterId())
            .append("workcenterCode", getWorkcenterCode())
            .append("workcenterName", getWorkcenterName())
            .append("workcenterType", getWorkcenterType())
            .append("capacity", getCapacity())
            .append("capacityUnit", getCapacityUnit())
            .append("enableFlag", getEnableFlag())
            .append("remark", getRemark())
            .toString();
    }
}
