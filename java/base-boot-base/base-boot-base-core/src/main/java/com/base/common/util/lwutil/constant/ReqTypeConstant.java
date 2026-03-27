package com.base.common.util.lwutil.constant;

/**
 * 业务单据类型常量定义
 * 功能：统一管理系统中各类业务单据的类型编码
 * 用于：接口请求类型、业务单据区分、MQ消息类型、数据同步标识等
 *
 * @author base-boot
 */
public interface ReqTypeConstant {

    // ========================== 仓储/发货类单据 ==========================
    /**
     * 发货单
     */
    String REQ_TYPE_FHD = "FHD";

    /**
     * 发货单（STO 转库专用）
     */
    String REQ_TYPE_THD_STO = "THD-STO";

    // ========================== MES 生产类单据 ==========================
    /**
     * 配料单
     */
    String REQ_TYPE_PLD = "PLD";
    /**
     * 配料单（返工/特殊）
     */
    String REQ_TYPE_SGTLD = "SGTLD";
    /**
     * 货权转移
     */
    String REQ_TYPE_HQZY = "HQZY";
    /**
     * 计划外配料单
     */
    String REQ_TYPE_JHWPLD = "JHWPLD";

    /**
     * 退料单
     */
    String REQ_TYPE_TLD = "TLD";

    // ========================== 采购类单据 ==========================
    /**
     * 采购退货单
     */
    String REQ_TYPE_CGTH = "CGTH";
    /**
     * 采购发货单
     */
    String REQ_TYPE_CGFH = "CGFH";

    // ========================== 销售类单据 ==========================
    /**
     * 销售退货单
     */
    String REQ_TYPE_XSTH = "XSTH";
    /**
     * 销售退货单（STO 转库专用）
     */
    String REQ_TYPE_XSTH_STO = "XSTH-STO";

    /**
     * 销售发货单
     */
    String REQ_TYPE_XSFH = "XSFH";
    /**
     * 销售发货单（STO 转库专用）
     */
    String REQ_TYPE_XSFH_STO = "XSFH-STO";

    // ========================== 库存操作类单据 ==========================
    /**
     * OA 冻结单
     */
    String REQ_TYPE_DJD = "DJD";
    /**
     * 解冻单
     */
    String REQ_TYPE_JDD = "JDD";
    /**
     * 报废单
     */
    String REQ_TYPE_BFD = "BFD";

    /**
     * 成本中心领料单
     */
    String REQ_TYPE_CBLLD = "CBLLD";
    /**
     * 成本中心退料单
     */
    String REQ_TYPE_CBTLD = "CBTLD";

    /**
     * 第三方出库（空类型）
     */
    String REQ_TYPE_DSFCK = "";

    // ========================== 特殊业务编码 ==========================
    /**
     * 文本采购默认物料代码
     */
    String REQ_TYPE_WBCG_MATNR = "Z9999";
}