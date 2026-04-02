package com.base.modules.mes.md.domain;

import com.base.common.annotation.Excel;
import com.base.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 标准工序库对象 md_process
 */
public class MdProcess extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 工序 ID */
    private Long processId;
    
    /** 工序编码 */
    @Excel(name = "工序编码")
    private String processCode;
    
    /** 工序名称 */
    @Excel(name = "工序名称")
    private String processName;
    
    /** 工序类型 (MANUAL 手动/AUTO 自动) */
    @Excel(name = "工序类型")
    private String processType;
    
    /** 工艺要求/注意事项 */
    @Excel(name = "工艺要求")
    private String attention;
    
    /** 是否启用 */
    @Excel(name = "是否启用")
    private String enableFlag;
    
    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    public void setProcessId(Long processId) { this.processId = processId; }
    public Long getProcessId() { return processId; }
    
    public void setProcessCode(String processCode) { this.processCode = processCode; }
    public String getProcessCode() { return processCode; }
    
    public void setProcessName(String processName) { this.processName = processName; }
    public String getProcessName() { return processName; }
    
    public void setProcessType(String processType) { this.processType = processType; }
    public String getProcessType() { return processType; }
    
    public void setAttention(String attention) { this.attention = attention; }
    public String getAttention() { return attention; }
    
    public void setEnableFlag(String enableFlag) { this.enableFlag = enableFlag; }
    public String getEnableFlag() { return enableFlag; }
    
    public void setRemark(String remark) { this.remark = remark; }
    public String getRemark() { return remark; }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("processId", getProcessId())
            .append("processCode", getProcessCode())
            .append("processName", getProcessName())
            .append("processType", getProcessType())
            .append("attention", getAttention())
            .append("enableFlag", getEnableFlag())
            .append("remark", getRemark())
            .toString();
    }
}
