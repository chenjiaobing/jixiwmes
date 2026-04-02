package com.base.modules.mes.md.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.base.common.annotation.Excel;
import com.base.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 设备台账对象 md_machine
 */
public class MdMachine extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 设备 ID */
    private Long machineId;
    
    /** 设备编码 */
    @Excel(name = "设备编码")
    private String machineCode;
    
    /** 设备名称 */
    @Excel(name = "设备名称")
    private String machineName;
    
    /** 所属工作中心 ID */
    @Excel(name = "所属工作中心 ID")
    private Long workcenterId;
    
    /** 规格型号 */
    @Excel(name = "规格型号")
    private String specModel;
    
    /** 制造商 */
    @Excel(name = "制造商")
    private String manufacturer;
    
    /** 购买日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "购买日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date purchaseDate;
    
    /** 是否启用 */
    @Excel(name = "是否启用")
    private String enableFlag;
    
    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    public void setMachineId(Long machineId) { this.machineId = machineId; }
    public Long getMachineId() { return machineId; }
    
    public void setMachineCode(String machineCode) { this.machineCode = machineCode; }
    public String getMachineCode() { return machineCode; }
    
    public void setMachineName(String machineName) { this.machineName = machineName; }
    public String getMachineName() { return machineName; }
    
    public void setWorkcenterId(Long workcenterId) { this.workcenterId = workcenterId; }
    public Long getWorkcenterId() { return workcenterId; }
    
    public void setSpecModel(String specModel) { this.specModel = specModel; }
    public String getSpecModel() { return specModel; }
    
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public String getManufacturer() { return manufacturer; }
    
    public void setPurchaseDate(Date purchaseDate) { this.purchaseDate = purchaseDate; }
    public Date getPurchaseDate() { return purchaseDate; }
    
    public void setEnableFlag(String enableFlag) { this.enableFlag = enableFlag; }
    public String getEnableFlag() { return enableFlag; }
    
    public void setRemark(String remark) { this.remark = remark; }
    public String getRemark() { return remark; }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("machineId", getMachineId())
            .append("machineCode", getMachineCode())
            .append("machineName", getMachineName())
            .append("workcenterId", getWorkcenterId())
            .append("specModel", getSpecModel())
            .append("manufacturer", getManufacturer())
            .append("purchaseDate", getPurchaseDate())
            .append("enableFlag", getEnableFlag())
            .append("remark", getRemark())
            .toString();
    }
}
