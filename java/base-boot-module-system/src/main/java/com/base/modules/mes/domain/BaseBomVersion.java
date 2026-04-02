package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * BOM 版本管理对象 base_bom_version
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_bom_version")
public class BaseBomVersion extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 版本号 ID */
    @TableId(value = "version_id", type = IdType.AUTO)
    private Long versionId;

    /** BOM ID */
    private Long bomId;

    /** 版本号（如 V1.0, V1.1） */
    private String versionCode;

    /** 版本名称 */
    private String versionName;

    /** 父项物料 ID */
    private Long itemId;

    /** 子项物料 ID */
    private Long bomItemId;

    /** 子项物料编码 */
    private String bomItemCode;

    /** 子项物料名称 */
    private String bomItemName;

    /** 规格型号 */
    private String bomItemSpec;

    /** 单位 */
    private String unitOfMeasure;

    /** 使用比例 */
    private BigDecimal quantity;

    /** 生效日期 */
    private Date effectiveDate;

    /** 失效日期 */
    private Date invalidDate;

    /** 版本状态（DRAFT-草稿，ACTIVE-激活，OBSOLETE-作废） */
    private String status;

    /** 变更原因 */
    private String changeReason;

    /** 备注 */
    private String remark;
}
