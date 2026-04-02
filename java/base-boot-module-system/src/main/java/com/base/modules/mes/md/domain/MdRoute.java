package com.base.modules.mes.md.domain;

import com.base.common.annotation.Excel;
import com.base.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 工艺路线主表对象 md_route
 */
public class MdRoute extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 工艺路线 ID */
    private Long routeId;
    
    /** 工艺路线编码 */
    @Excel(name = "工艺路线编码")
    private String routeCode;
    
    /** 工艺路线名称 */
    @Excel(name = "工艺路线名称")
    private String routeName;
    
    /** 适用产品 ID */
    @Excel(name = "适用产品 ID")
    private Long productId;
    
    /** 适用产品编码 */
    @Excel(name = "适用产品编码")
    private String productCode;
    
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

    public void setRouteId(Long routeId) { this.routeId = routeId; }
    public Long getRouteId() { return routeId; }
    
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }
    public String getRouteCode() { return routeCode; }
    
    public void setRouteName(String routeName) { this.routeName = routeName; }
    public String getRouteName() { return routeName; }
    
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getProductId() { return productId; }
    
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductCode() { return productCode; }
    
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
            .append("routeId", getRouteId())
            .append("routeCode", getRouteCode())
            .append("routeName", getRouteName())
            .append("productId", getProductId())
            .append("productCode", getProductCode())
            .append("version", getVersion())
            .append("status", getStatus())
            .append("enableFlag", getEnableFlag())
            .append("remark", getRemark())
            .toString();
    }
}
