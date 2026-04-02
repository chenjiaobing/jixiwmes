package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * 工序对象 pro_process
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pro_process")
public class ProProcess extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 工序 ID */
    @TableId(value = "process_id", type = IdType.AUTO)
    private Long processId;

    /** 工序编码 */
    private String processCode;

    /** 工序名称 */
    private String processName;

    /** 工艺要求/注意事项 */
    private String attention;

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
