package com.base.common.util;

/**
 * 系统全局常量工具类
 * 统一管理业务状态、类型、状态码等常量
 *
 * @author base-boot
 * @date 2021/9/23 9:33 上午
 */
public class ConstantUtil {

    /********************** 基本常量 *********************/

    /********************** 工单状态 *********************/
    /** 未开工 */
    public static final Integer ODER_STATUS_NOT_START = 10;
    /** 已开工 */
    public static final Integer ODER_STATUS_STARTED = 20;
    /** 已完工 */
    public static final Integer ODER_STATUS_COMPLETE = 40;

    /********************** 检验记录管理-检验状态 *********************/
    /** 未检验 */
    public static final Integer INSPECT_STATUS_10 = 10;
    /** 检验中 */
    public static final Integer INSPECT_STATUS_20 = 20;
    /** 已检验 */
    public static final Integer INSPECT_STATUS_30 = 30;

    /********************** 不良质检单状态 *********************/
    /** 未质检 */
    public static final String INSPECT_STATUS_N = "未质检";
    /** 已质检 */
    public static final String INSPECT_STATUS_Y = "已质检";

    /********************** 物料类型 *********************/
    /** 成品 */
    public static final String MM_TYPE_CP = "成品";
    /** 半成品（PCBA） */
    public static final String MM_TYPE_BCP_PCBA = "半成品（PCBA）";
    /** 半成品（线束） */
    public static final String MM_TYPE_BCP_XS = "半成品（线束）";
    /** 原材料 */
    public static final String MM_TYPE_YCL = "原材料";
    /** 原材料（电子元器件） */
    public static final String MM_TYPE_YCL_DZYQJ = "原材料（电子元器件）";
    /** 包材 */
    public static final String MM_TYPE_BC = "包材";
    /** 包材(无价值) */
    public static final String MM_TYPE_BC_WJZ = "包材(无价值)";

    /********************** 物料大类型 *********************/
    /** 成品 */
    public static final String MM_BIG_TYPE_CP = "成品";
    /** 半成品 */
    public static final String MM_BIG_TYPE_BCP = "半成品";
    /** 原材料 */
    public static final String MM_BIG_TYPE_YCL = "原材料";
    /** 包材 */
    public static final String MM_BIG_TYPE_BC = "包材";

    /********************** 物料属性 *********************/
    /** 辅料 */
    public static final String MATERIAL_SUBSIDIARY = "辅料";
    /** LED */
    public static final String MATERIAL_LED = "LED";
    /** PCB */
    public static final String MATERIAL_PCB = "PCB";

    /********************** 报工记录-状态 *********************/
    /** 未开工 */
    public static final Integer REPORT_NOT_START = 10;
    /** 已开工 */
    public static final Integer REPORT_STARTED = 20;
    /** 已完工 */
    public static final Integer REPORT_FINISHED = 30;

    /********************** 报工类型 *********************/
    /** 报工 */
    public static final String WORK_REPORT_TYPE_10 = "10";
    /** 调机 */
    public static final String WORK_REPORT_TYPE_20 = "20";
    /** 返修 */
    public static final String WORK_REPORT_TYPE_30 = "30";
    /** ng */
    public static final String WORK_REPORT_TYPE_40 = "40";
    /** 装箱 */
    public static final String WORK_REPORT_TYPE_50 = "50";

    /********************** 报工基础类型 *********************/
    /** 报工 */
    public static final String WORK_REPORT_BASIC_TYPE_10 = "10";
    /** 返工 */
    public static final String WORK_REPORT_BASIC_TYPE_20 = "20";

    /********************** 开工/完工 *********************/
    /** 开工 */
    public static final String WORK_REPORT_START = "开工";
    /** 完工 */
    public static final String WORK_REPORT_END = "完工";

    /********************** 扫完即开工/完工 *********************/
    /** 不默认扫完就提交 */
    public static final String PERSON_SCAN_0 = "0";
    /** 扫完就提交 */
    public static final String PERSON_SCAN_1 = "1";

    /********************** ng状态 *********************/
    /** 待返工 */
    public static final String NG_STATUS_10 = "10";
    /** 已返工 */
    public static final String NG_STATUS_20 = "20";
    /** 返工完成 */
    public static final String NG_STATUS_30 = "30";

    /********************** 工单紧急等级 *********************/
    /** 置顶 */
    public static final Integer ORDER_URGENT_LEVEL_10 = 10;
    /** 紧急 */
    public static final Integer ORDER_URGENT_LEVEL_20 = 20;
    /** 正常 */
    public static final Integer ORDER_URGENT_LEVEL_30 = 30;

    /********************** 调机申请状态 *********************/
    /** 待调机 */
    public static final Integer MACHINE_STATUS_10 = 10;
    /** 已完成 */
    public static final Integer MACHINE_STATUS_20 = 20;

    /********************** 工单类型 *********************/
    /** 普通工单 */
    public static final String ORDER_TYPE_10 = "10";
    /** 返工工单 */
    public static final String ORDER_TYPE_20 = "20";

    /********************** YES OR NO *********************/
    /** 是 */
    public static final String TYPE_Y = "Y";
    /** 否 */
    public static final String TYPE_N = "N";
    /** 是 */
    public static final String TYPE_S = "是";
    /** 否 */
    public static final String TYPE_F = "否";

    /********************** 消息发送-消息类型 *********************/
    /** 锡膏上料消息 */
    public static final String MEG_TYPE_SOLDER_FEED = "锡膏上料消息";
    /** 台车上机消息 */
    public static final String MEG_TYPE_CART_UP = "台车上机消息";
    /** 台车换料消息 */
    public static final String MEG_TYPE_CART_REPLACE = "台车换料消息";
    /** 首检判定消息 */
    public static final String MEG_TYPE_3 = "首检判定消息";
    /** 巡检判定消息 */
    public static final String MEG_TYPE_4 = "巡检判定消息";

    /********************** 消息发送-人员类型 *********************/
    /** 本人 */
    public static final String P_TYPE_0 = "0";
    /** 主管 */
    public static final String P_TYPE_1 = "1";
    /** 本人和主管 */
    public static final String P_TYPE_2 = "2";
    /** 主管和经理 */
    public static final String P_TYPE_3 = "3";

    /********************** 检验结果 *********************/
    /** 合格 */
    public static final String JUDGMENT_RESULT_Y = "合格";
    /** 不合格 */
    public static final String JUDGMENT_RESULT_N = "不合格";

    /********************** 审核结果 *********************/
    /** 退货 */
    public static final String AUDIT_RESULT_1 = "退货";
    /** 让步接收 */
    public static final String AUDIT_RESULT_2 = "让步接收";
    /** 让步接收返工 */
    public static final String AUDIT_RESULT_3 = "让步接收返工";

    /********************** 采购单状态 *********************/
    /** 待收货 */
    public static final String PURCHASE_STATUS_10 = "10";
    /** 收货中 */
    public static final String PURCHASE_STATUS_20 = "20";
    /** 完成收货 */
    public static final String PURCHASE_STATUS_30 = "30";

    /********************** 收货单状态 *********************/
    /** 待收货 */
    public static final String RECEIVE_STATUS_10 = "10";
    /** 收货中 */
    public static final String RECEIVE_STATUS_20 = "20";
    /** 已完成 */
    public static final String RECEIVE_STATUS_30 = "30";

    /********************** IQC检验状态 *********************/
    /** 待质检 */
    public static final String INSPECT_IQC_STATUS_10 = "10";
    /** 质检中 */
    public static final String INSPECT_IQC_STATUS_20 = "20";
    /** 审核中 */
    public static final String INSPECT_IQC_STATUS_25 = "25";
    /** 已完成 */
    public static final String INSPECT_IQC_STATUS_30 = "30";

    /********************** 质检判定 *********************/
    /** 未判定 */
    public static final String INSPECT_DETERMINE_N = "未判定";
    /** 已判定 */
    public static final String INSPECT_DETERMINE_Y = "已判定";

    /********************** 质检类型 *********************/
    /** 首件检 */
    public static final String INSPECT_FIRST = "首件检";
    /** 抽检 */
    public static final String INSPECT_EXTRACT = "抽检";
    /** 巡检 */
    public static final String INSPECT_PATROL = "巡检";
    /** 成品检 */
    public static final String INSPECT_PRODUCT = "成品检";

    /********************** 不良质检单 *********************/
    public static final String INSPECT_BAD_NG = "NG";
    public static final String INSPECT_BAD_BAD = "BAD";
    public static final String INSPECT_BAD_PASS = "PASS";
    public static final String INSPECT_BAD_SPI = "SPI";
    public static final String INSPECT_BAD_AOI = "AOI";
    /** 整板不良 */
    public static final String INSPECT_TYPE_ZBBL = "整板不良";
    /** 返工 */
    public static final String INSPECT_RESULT_FG = "返工";
    /** 报废 */
    public static final String INSPECT_RESULT_BF = "报废";

    /********************** 入库单 *********************/
    /** 待入库 */
    public static final String IM_NOTICE_STATUS_10 = "10";
    /** 入库中 */
    public static final String IM_NOTICE_STATUS_20 = "20";
    /** 已完成 */
    public static final String IM_NOTICE_STATUS_30 = "30";

    /********************** 制令单 *********************/
    /** 未开工 */
    public static final String COMMAND_STATUS_10 = "10";
    /** 已开工 */
    public static final String COMMAND_STATUS_20 = "20";
    /** 已停工 */
    public static final String COMMAND_STATUS_25 = "25";
    /** SMT已完成 */
    public static final String COMMAND_STATUS_30 = "30";
    /** 已完成 */
    public static final String COMMAND_STATUS_40 = "40";

    /********************** 制令单操作类型 *********************/
    /** 开工 */
    public static final String COMMAND_TYPE_10 = "开工";
    /** 停工 */
    public static final String COMMAND_TYPE_20 = "停工";
    /** SMT完工 */
    public static final String COMMAND_TYPE_30 = "SMT完工";
    /** 完工 */
    public static final String COMMAND_TYPE_40 = "完工";

    /********************** 配料单状态 *********************/
    /** 待出库 */
    public static final String BURDEN_STATUS_10 = "10";
    /** 出库中 */
    public static final String BURDEN_STATUS_20 = "20";
    /** 已完成 */
    public static final String BURDEN_STATUS_30 = "30";

    /********************** 物料二维码状态 *********************/
    /** 待收货 */
    public static final String QR_CODE_STATUS_10 = "10";
    /** 待质检 */
    public static final String QR_CODE_STATUS_20 = "20";
    /** 待入库 */
    public static final String QR_CODE_STATUS_30 = "30";
    /** 库存 */
    public static final String QR_CODE_STATUS_40 = "40";
    /** 待出库 */
    public static final String QR_CODE_STATUS_50 = "50";
    /** 已出库 */
    public static final String QR_CODE_STATUS_60 = "60";
    /** 已作废 */
    public static final String QR_CODE_STATUS_70 = "70";

    /********************** 湿敏常量 *********************/
    /** 入库 */
    public static final String MOISTURE_SENSITIVE_RK = "入库";
    /** 出库 */
    public static final String MOISTURE_SENSITIVE_CK = "出库";
    /** 开封 */
    public static final String MOISTURE_SENSITIVE_KF = "开封";
    /** 使用 */
    public static final String MOISTURE_SENSITIVE_SY = "使用";
    /** 报废 */
    public static final String MOISTURE_SENSITIVE_BF = "报废";

    /********************** 检验基准 *********************/
    /** 厂家 */
    public static final String INSPECT_BASIS_CJ = "厂家";
    /** 供应商 */
    public static final String INSPECT_BASIS_GYS = "供应商";
    /** MPN */
    public static final String INSPECT_BASIS_MPN = "MPN";
    /** MSL */
    public static final String INSPECT_BASIS_MSL = "MSL";
    /** 型号 */
    public static final String INSPECT_BASIS_XH = "型号";

    /********************** 出库记录状态 *********************/
    /** 待出库 */
    public static final String OUT_GOODS_STATUS_10 = "10";
    /** 已出库 */
    public static final String OUT_GOODS_STATUS_20 = "20";

    /********************** 辅料常量 *********************/
    /** 可用 */
    public static final String MATERIAL_SUBSIDIARY_Y = "可用";
    /** 不可用 */
    public static final String MATERIAL_SUBSIDIARY_N = "不可用";
    /** 已入库 */
    public static final String MATERIAL_SUBSIDIARY_IN = "已入库";
    /** 已出库 */
    public static final String MATERIAL_SUBSIDIARY_OUT = "已出库";
    /** 已回温 */
    public static final String MATERIAL_SUBSIDIARY_HW = "已回温";
    /** 已搅拌 */
    public static final String MATERIAL_SUBSIDIARY_JB = "已搅拌";
    /** 使用 */
    public static final String MATERIAL_SUBSIDIARY_SY = "使用";
    /** 废弃 */
    public static final String MATERIAL_SUBSIDIARY_FQ = "废弃";

    /********************** 台车、机器、飞达、物料绑定状态 *********************/
    /** 已绑定（上料） */
    public static final String FEED_STATUS_10 = "10";
    /** 已上机（台车上机） */
    public static final String FEED_STATUS_20 = "20";
    /** 已下机（台车下机） */
    public static final String FEED_STATUS_30 = "30";

    /********************** 治具类型 *********************/
    /** 钢网 */
    public static final String FIXTURE_TYPE_GW = "钢网";
    /** 刮刀 */
    public static final String FIXTURE_TYPE_GD = "刮刀";
    /** 飞达 */
    public static final String FIXTURE_TYPE_FD = "飞达";
    /** 顶针 */
    public static final String FIXTURE_TYPE_DZ = "顶针";

    /********************** 治具使用类型 *********************/
    /** 治具上机 */
    public static final String FIXTURE_USE_TYPE_SJ = "治具上机";
    /** SPI使用记录 */
    public static final String FIXTURE_USE_TYPE_SPI = "SPI使用记录";
    /** 治具清洗 */
    public static final String FIXTURE_USE_TYPE_QX = "治具清洗";
    /** 治具下机 */
    public static final String FIXTURE_USE_TYPE_XJ = "治具下机";

    /********************** 治具状态 *********************/
    /** 使用中 */
    public static final String FIXTURE_STATUS_SYZ = "使用中";
    /** 闲置 */
    public static final String FIXTURE_STATUS_XZ = "闲置";
    /** 不可用 */
    public static final String FIXTURE_STATUS_BKY = "不可用";

    /********************** 治具保养状态 *********************/
    /** 正常 */
    public static final String FIXTURE_STATUS_ZC = "正常";
    /** 故障 */
    public static final String FIXTURE_STATUS_GZ = "故障";

    /********************** 工装类型/状态 *********************/
    /** 台车 */
    public static final String WORK_TOOL_TC = "台车";
    /** Feeder */
    public static final String WORK_TOOL_FEEDER = "Feeder";
    /** 闲置 */
    public static final String WORK_TOOL_XZ = "闲置";
    /** 使用中 */
    public static final String WORK_TOOL_SYZ = "使用中";

    /********************** 入库单子表状态 *********************/
    /** 待入库 */
    public static final String IM_NOTICE_I_STATUS_10 = "10";
    /** 已入库 */
    public static final String IM_NOTICE_I_STATUS_20 = "20";

    /********************** 出库是否可选库位 *********************/
    /** 否 */
    public static final String OUT_GOODS_PIC_KW_0 = "否";
    /** 是 */
    public static final String OUT_GOODS_PIC_KW_1 = "是";

    /********************** 返工单状态 *********************/
    /** 待返工 */
    public static final String REPAIR_STATUS_10 = "10";
    /** 返工中 */
    public static final String REPAIR_STATUS_20 = "20";
    /** 返工结束 */
    public static final String REPAIR_STATUS_30 = "30";

    /********************** 返工单子表状态 *********************/
    /** 待更换物料 */
    public static final String REPAIR_ITEM_STATUS_10 = "10";
    /** 已更换物料 */
    public static final String REPAIR_ITEM_STATUS_20 = "20";

    /********************** 替代料状态 *********************/
    /** 待审核 */
    public static final String MM_REPLACE_STATUS_10 = "10";
    /** 未通过 */
    public static final String MM_REPLACE_STATUS_15 = "15";
    /** 已通过 */
    public static final String MM_REPLACE_STATUS_20 = "20";

    /********************** 退料单状态 *********************/
    /** 待退料 */
    public static final String MM_RETURN_STATUS_10 = "10";
    /** 退料中 */
    public static final String MM_RETURN_STATUS_20 = "20";
    /** 已完成 */
    public static final String MM_RETURN_STATUS_30 = "30";

    /********************** 线别 *********************/
    /** 1线 F线 */
    public static final String LINE_CODE_F = "SMTSCX_003";
    /** 2线 R线 */
    public static final String LINE_CODE_R = "SMTSCX_003_R";
}