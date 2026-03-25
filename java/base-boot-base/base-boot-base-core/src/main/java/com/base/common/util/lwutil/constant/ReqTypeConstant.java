package com.base.common.util.lwutil.constant;

public interface ReqTypeConstant {
    /**
     * 发货单
     */
    String REQ_TYPE_FHD = "FHD";	//发货单

    /**
     * 发货单
     */
    String REQ_TYPE_THD_STO = "THD-STO";	//发货单

    //MES
    /**
     * 配料单
     */
    String REQ_TYPE_PLD = "PLD";	//配料单
    String REQ_TYPE_SGTLD = "SGTLD";	//配料单
    String REQ_TYPE_HQZY = "HQZY";	//货权转移
    String REQ_TYPE_JHWPLD = "JHWPLD";	//配料单
    /**
     * 退料单
     */
    String REQ_TYPE_TLD = "TLD";	//退料单

    /**
     * 采购退货单
     */
    String REQ_TYPE_CGTH = "CGTH";	//采购退货单
    /**
     * 采购发货单
     */
    String REQ_TYPE_CGFH = "CGFH";	//采购发货单
    /**
     * 销售退货单
     */
    String REQ_TYPE_XSTH = "XSTH";	//销售退货单

    /**
     * 销售退货单
     */
    String REQ_TYPE_XSTH_STO = "XSTH-STO";	//销售退货单
    /**
     * 销售发货单
     */
    String REQ_TYPE_XSFH = "XSFH";	//销售发货单

    /**
     * 销售发货单
     */
    String REQ_TYPE_XSFH_STO = "XSFH-STO";	//销售发货单

    /**
     * OA冻结单
     */
    String REQ_TYPE_DJD = "DJD";	//冻结单
    /**
     * 解冻单
     */
    String REQ_TYPE_JDD = "JDD";	//解冻单
    /**
     * 报废单
     */
    String REQ_TYPE_BFD = "BFD";	//报废单
    /**
     * 成本中心领料单
     */
    String REQ_TYPE_CBLLD = "CBLLD";	//成本中心领料单
    /**
     * 成本中心退料单
     */
    String REQ_TYPE_CBTLD = "CBTLD";	//成本中心退料单
    String REQ_TYPE_DSFCK = "";
    /**
     * 文本采购默认物料代码
     */
    String REQ_TYPE_WBCG_MATNR = "Z9999";  //文本采购默认物料代码
}
