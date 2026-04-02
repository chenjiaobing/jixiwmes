package com.base.modules.mes.md.domain;

import com.base.common.annotation.Excel;
import com.base.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 工艺路线工序明细对象 md_route_process
 */
public class MdRouteProcess extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 路线工序 ID */
    private Long routeProcessId;
    
    /** 工艺路线 ID */
    @Excel(name = "工艺路线 ID")
    private Long routeId;
    
    /** 工序 ID */
    @Excel(name = "工序 ID")
    private Long processId;
    
    /** 工序编码 */
    @Excel(name = "工序编码")
    private String processCode;
    
    /** 工序名称 */
    @Excel(name = "工序名称")
    private String processName;
    
    /** 工序顺序 */
    @Excel(name = "工序顺序")
    private Integer orderNum;
    
    /** 工作中心 ID */
    @Excel(name = "工作中心 ID")
    private Long workcenterId;
    
    /** 标准准备时间 (分钟) */
    @Excel(name = "标准准备时间")
    private Integer defaultPreTime;
    
    /** 标准后处理时间 (分钟) */
    @Excel(name = "标准后处理时间")
    private Integer defaultSufTime;
    
    /** 甘特图显示颜色 */
    @Excel(name = "颜色代码")
    private String colorCode;
    
    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    public void setRouteProcessId(Long routeProcessId) { this.routeProcessId = routeProcessId; }
    public Long getRouteProcessId() { return routeProcessId; }
    
    public void setRouteId(Long routeId) { this.routeId = routeId; }
    public Long getRouteId() { return routeId; }
    
    public void setProcessId(Long processId) { this.processId = processId; }
    public Long getProcessId() { return processId; }
    
    public void setProcessCode(String processCode) { this.processCode = processCode; }
    public String getProcessCode() { return processCode; }
    
    public void setProcessName(String processName) { this.processName = processName; }
    public String getProcessName() { return processName; }
    
    public void setOrderNum(Integer orderNum) { this.orderNum = orderNum; }
    public Integer getOrderNum() { return orderNum; }
    
    public void setWorkcenterId(Long workcenterId) { this.workcenterId = workcenterId; }
    public Long getWorkcenterId() { return workcenterId; }
    
    public void setDefaultPreTime(Integer defaultPreTime) { this.defaultPreTime = defaultPreTime; }
    public Integer getDefaultPreTime() { return defaultPreTime; }
    
    public void setDefaultSufTime(Integer defaultSufTime) { this.defaultSufTime = defaultSufTime; }
    public Integer getDefaultSufTime() { return defaultSufTime; }
    
    public void setColorCode(String colorCode) { this.colorCode = colorCode; }
    public String getColorCode() { return colorCode; }
    
    public void setRemark(String remark) { this.remark = remark; }
    public String getRemark() { return remark; }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("routeProcessId", getRouteProcessId())
            .append("routeId", getRouteId())
            .append("processId", getProcessId())
            .append("processCode", getProcessCode())
            .append("processName", getProcessName())
            .append("orderNum", getOrderNum())
            .append("workcenterId", getWorkcenterId())
            .append("defaultPreTime", getDefaultPreTime())
            .append("defaultSufTime", getDefaultSufTime())
            .append("colorCode", getColorCode())
            .append("remark", getRemark())
            .toString();
    }
}
