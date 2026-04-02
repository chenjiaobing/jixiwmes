package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * 工艺路线对象 pro_route
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pro_route")
public class ProRoute extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 工艺路线 ID */
    @TableId(value = "route_id", type = IdType.AUTO)
    private Long routeId;

    /** 工艺路线编码 */
    private String routeCode;

    /** 工艺路线名称 */
    private String routeName;

    /** 工艺描述 */
    private String routeDesc;

    /** 是否启用 */
    private String enableFlag;

    /** 备注 */
    private String remark;

    /** 预留字段 1 */
    private String attr1;

    /** 预留字段 2 */
    private String attr2;

    /** 预留字段 3 */
    private Integer attr3;

    /** 预留字段 4 */
    private Integer attr4;
}
