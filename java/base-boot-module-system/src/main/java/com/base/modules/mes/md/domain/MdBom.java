package com.base.modules.mes.md.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.base.common.annotation.Excel;
import com.base.common.core.domain.BaseEntity;

/**
 * BOM 主表对象 md_bom
 */
public class MdBom extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** BOM ID */
    private Long bomId;
    
    /** BOM 编码 */
    @Excel(name = "BOM 编码")
    private String bomCode;
    
    /** BOM 名称 */
    @Excel(name = "BOM 名称")
    private String bomName;
    
    /** 产品物料 ID */
    @Excel(name = "产品物料 ID")
    private Long productId;
    
    /** 产品编码 */
    @Excel(name = "产品编码")
    private String productCode;
    
    /** 产品名称 */
    @Excel(name = "产品名称")
    private String productName;
    
    /** 版本号 */
    @Excel(name = "版本号")
    private String version;
    
    /** 状态 (PREPARE 准备/ACTIVE 生效/OBSOLETE 作废) */
    @Excel(name = "状态")
    private String status;
    
    /** 是否启用 */
    @Excel(name = "是否启用")
    private String enableFlag;
    
    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    public void setBomId(Long bomId) { this.bomId = bomId; }
    public Long getBomId() { return bomId; }
    
    public void setBomCode(String bomCode) { this.bomCode = bomCode; }
    public String getBomCode() { return bomCode; }
    
    public void setBomName(String bomName) { this.bomName = bomName; }
    public String getBomName() { return bomName; }
    
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getProductId() { return productId; }
    
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductCode() { return productCode; }
    
    public void setProductName(String productName) { this.productName = productName; }
    public String getProductName() { return productName; }
    
    public void setVersion(String version) { this.version = version; }
    public String getVersion() { return version; }
    
    public void setStatus(String status) { this.status = status; }
    public String getStatus() { return status; }
    
    public void setEnableFlag(String enableFlag) { this.enableFlag = enableFlag; }
    public String getEnableFlag() { return enableFlag; }
    
    public void setRemark(String remark) { this.remark = remark; }
    public String getRemark() { return remark; }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("bomId", getBomId())
            .append("bomCode", getBomCode())
            .append("bomName", getBomName())
            .append("productId", getProductId())
            .append("productCode", getProductCode())
            .append("productName", getProductName())
            .append("version", getVersion())
            .append("status", getStatus())
            .append("enableFlag", getEnableFlag())
            .append("remark", getRemark())
            .toString();
    }
}
