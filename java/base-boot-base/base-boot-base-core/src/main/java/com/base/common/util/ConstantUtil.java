package com.base.common.util;

/**
 * @Package com.base.common.util
 * @date 2021/9/23 9:33 上午
 * @description
 */
public class ConstantUtil {

    /**
     * 常量类说明：
     * 常量定义-->以全大写为主  多个单词以“_”隔开（例如：public static final String IN_STATUS = "常量";）
     * 常量状态-->用Integer类型  状态使用数值表示（例如：public static final Integer IN_STATUS_10 = 10;）
     * */
    /********************** 基本常量 START *********************/

    /********************** 基本常量 END *********************/


    /********************** 工单状态 START *********************/
    public static final Integer ODER_STATUS_NOT_START = 10;//未开工
    public static final Integer ODER_STATUS_STARTED = 20;//已开工
    //public static final Integer ODER_STATUS_REPORTED = 30;//已报工
    public static final Integer ODER_STATUS_COMPLETE= 40;//已完工
    /********************** 工单状态 END *********************/

    /********************** 检验记录管理-检验状态 START *********************/
    public static final Integer INSPECT_STATUS_10 = 10;//未检验
    public static final Integer INSPECT_STATUS_20 = 20;//检验中
    public static final Integer INSPECT_STATUS_30 = 30;//以检验
    /********************** 检验记录管理-检验状态 END *********************/

    /********************** 不良质检单状态 START *********************/
    public static final String INSPECT_STATUS_N = "未质检";//未质检
    public static final String INSPECT_STATUS_Y = "已质检";//已质检
    /********************** 不良质检单状态 END *********************/


    /********************** 物料类型 START *********************/
    public static final String MM_TYPE_CP = "成品";
    public static final String MM_TYPE_BCP_PCBA = "半成品（PCBA）";
    public static final String MM_TYPE_BCP_XS = "半成品（线束）";
    public static final String MM_TYPE_YCL = "原材料";
    public static final String MM_TYPE_YCL_DZYQJ = "原材料（电子元器件）";
    public static final String MM_TYPE_BC = "包材";
    public static final String MM_TYPE_BC_WJZ = "包材(无价值)";
    /********************** 物料类型 END *********************/

    /********************** 物料大类型 START *********************/
    public static final String MM_BIG_TYPE_CP = "成品";
    public static final String MM_BIG_TYPE_BCP = "半成品";
    public static final String MM_BIG_TYPE_YCL = "原材料";
    public static final String MM_BIG_TYPE_BC = "包材";
    /********************** 物料大类型 END *********************/

    /********************** 物料属性 START *********************/
    public static final String MATERIAL_SUBSIDIARY = "辅料";
    public static final String MATERIAL_LED = "LED";
    public static final String MATERIAL_PCB = "PCB";
    /********************** 物料属性 END *********************/

    /********************** 报工记录-状态 START *********************/
    public static final Integer REPORT_NOT_START = 10;//未开工
    public static final Integer REPORT_STARTED = 20;//已开工
    public static final Integer REPORT_FINISHED = 30;//已完工
    /********************** 报工记录-状态 END *********************/

    /********************** 报工类型 START *********************/
    public static final String WORK_REPORT_TYPE_10 = "10";//报工
    public static final String WORK_REPORT_TYPE_20 = "20";//调机
    public static final String WORK_REPORT_TYPE_30 = "30";//返修
    public static final String WORK_REPORT_TYPE_40 = "40";//ng
    public static final String WORK_REPORT_TYPE_50 = "50";//装箱
    /********************** 报工类型 END *********************/

    /********************** 报工基础类型 START *********************/
    public static final String WORK_REPORT_BASIC_TYPE_10 = "10";//报工
    public static final String WORK_REPORT_BASIC_TYPE_20 = "20";//返工
    /********************** 报工基础类型 END *********************/

    /********************** 开工完工 START *********************/
    public static final String WORK_REPORT_START = "开工";//开工
    public static final String WORK_REPORT_END = "完工";//完工
    /********************** 开工完工 END *********************/

    /********************** 扫完即开工、完工 START *********************/
    public static final String PERSON_SCAN_0 = "0";//不默认扫完就提交
    public static final String PERSON_SCAN_1 = "1";//扫完就提交
    /********************** 扫完即开工、完工 END *********************/


    /********************** ng状态 START *********************/
    public static final String NG_STATUS_10 = "10";//待返工
    public static final String NG_STATUS_20 = "20";//已返工
    public static final String NG_STATUS_30 = "30";//返工完成
    /********************** ng状态 END *********************/


    /********************** 工单紧急等级 START *********************/
    public static final Integer ORDER_URGENT_LEVEL_10 = 10;//置顶
    public static final Integer ORDER_URGENT_LEVEL_20 = 20;//紧急
    public static final Integer ORDER_URGENT_LEVEL_30 = 30;//正常
    /********************** 工单紧急等级 END *********************/

    /********************** 调机申请状态 START *********************/
    public static final Integer MACHINE_STATUS_10 = 10;//待调机
    public static final Integer MACHINE_STATUS_20 = 20;//已完成
    /********************** 调机申请状态 END *********************/

    /********************** 工单类型 START *********************/
    public static final String ORDER_TYPE_10 = "10";//普通工单
    public static final String ORDER_TYPE_20 = "20";//返工工单
    /********************** 工单类型 END *********************/

    /********************** YES OR NO START *********************/
    public static final String TYPE_Y = "Y";//是
    public static final String TYPE_N = "N";//否
    public static final String TYPE_S = "是";
    public static final String TYPE_F = "否";
    /********************** YES OR NO END *********************/

    /********************** YES OR NO START *********************/
    /********************** YES OR NO END *********************/

    /********************** 消息发送-消息类型 START *********************/
    //消息类型 流程图内各种预警消息类型 做个constant -类型首字母大写简拼
    public static final String MEG_TYPE_SOLDER_FEED = "锡膏上料消息";
    public static final String MEG_TYPE_CART_UP = "台车上机消息";
    public static final String MEG_TYPE_CART_REPLACE = "台车换料消息";
    public static final String MEG_TYPE_3 = "首检判定消息";
    public static final String MEG_TYPE_4 = "巡检判定消息";
    /********************** 消息发送-消息类型 END *********************/

    /********************** 消息发送-人员类型 START *********************/
    public static final String P_TYPE_0 = "0";//本人
    public static final String P_TYPE_1 = "1";//主管
    public static final String P_TYPE_2 = "2";//本人和主管
    public static final String P_TYPE_3 = "3";//主管和经理
    /********************** 消息发送-人员类型 END *********************/

    /********************** 检验结果 START *********************/
    public static final String JUDGMENT_RESULT_Y = "合格";
    public static final String JUDGMENT_RESULT_N = "不合格";
    /********************** 审核结果 START *********************/

    /********************** 检验结果 END *********************/
    public static final String AUDIT_RESULT_1 = "退货";//退货
    public static final String AUDIT_RESULT_2 = "让步接收";//让步接收
    public static final String AUDIT_RESULT_3 = "让步接收返工";//让步接收返工
    /********************** 审核结果 END *********************/

    /********************** 采购单状态 START *********************/
    public static final String PURCHASE_STATUS_10 = "10";//待收货
    public static final String PURCHASE_STATUS_20 = "20";//收货中
    public static final String PURCHASE_STATUS_30 = "30";//完成收货
    /********************** 采购单状态 END *********************/

    /********************** 收货单状态 START *********************/
    public static final String RECEIVE_STATUS_10 = "10";//待收货
    public static final String RECEIVE_STATUS_20 = "20";//收货中
    public static final String RECEIVE_STATUS_30 = "30";//已完成
    /********************** 收货单状态 END *********************/

    public static final String INSPECT_IQC_STATUS_10 = "10";//待质检
    public static final String INSPECT_IQC_STATUS_20 = "20";//质检中
    public static final String INSPECT_IQC_STATUS_25 = "25";//审核中
    public static final String INSPECT_IQC_STATUS_30 = "30";//已完成

    /********************** 质检判定 START *********************/
    public static final String INSPECT_DETERMINE_N = "未判定";
    public static final String INSPECT_DETERMINE_Y = "已判定";
    /********************** 质检判定 END *********************/

    /********************** 质检判定 START *********************/
    public static final String INSPECT_FIRST = "首件检";
    public static final String INSPECT_EXTRACT = "抽检";
    public static final String INSPECT_PATROL = "巡检";
    public static final String INSPECT_PRODUCT = "成品检";
    /********************** 质检判定 END *********************/

    /********************** 不良质检单 START *********************/
    public static final String INSPECT_BAD_NG = "NG";
    public static final String INSPECT_BAD_BAD = "BAD";
    public static final String INSPECT_BAD_PASS = "PASS";
    public static final String INSPECT_BAD_SPI = "SPI";
    public static final String INSPECT_BAD_AOI = "AOI";
    public static final String INSPECT_TYPE_ZBBL = "整板不良";
    public static final String INSPECT_RESULT_FG = "返工";
    public static final String INSPECT_RESULT_BF = "报废";
    /********************** 不良质检单 END *********************/

    /********************** 入库单 START *********************/
    public static final String IM_NOTICE_STATUS_10 = "10";//待入库
    public static final String IM_NOTICE_STATUS_20 = "20";//入库中
    public static final String IM_NOTICE_STATUS_30 = "30";//已完成
    /********************** 入库单 END *********************/

    /********************** 制令单 START *********************/
    public static final String COMMAND_STATUS_10 = "10";//未开工
    public static final String COMMAND_STATUS_20 = "20";//已开工
    public static final String COMMAND_STATUS_25 = "25";//已停工
    public static final String COMMAND_STATUS_30 = "30";//SMT已完成
    public static final String COMMAND_STATUS_40 = "40";//已完成
    /********************** 制令单 END *********************/

    /********************** 制令单操作类型 START *********************/
    public static final String COMMAND_TYPE_10 = "开工";
    public static final String COMMAND_TYPE_20 = "停工";
    public static final String COMMAND_TYPE_30 = "SMT完工";
    public static final String COMMAND_TYPE_40 = "完工";
    /********************** 制令单操作类型 END *********************/

    /********************** 配料单状态 START *********************/
    public static final String BURDEN_STATUS_10 = "10";//待出库
    public static final String BURDEN_STATUS_20 = "20";//出库中
    public static final String BURDEN_STATUS_30 = "30";//已完成
    /********************** 制令单 END *********************/


    /********************** 物料二维码状态 START *********************/
    public static final String QR_CODE_STATUS_10 = "10";//待收货
    public static final String QR_CODE_STATUS_20 = "20";//待质检
    public static final String QR_CODE_STATUS_30 = "30";//待入库
    public static final String QR_CODE_STATUS_40 = "40";//库存
    public static final String QR_CODE_STATUS_50 = "50";//待出库
    public static final String QR_CODE_STATUS_60 = "60";//已出库
    public static final String QR_CODE_STATUS_70 = "70";//已作废
    /********************** 物料二维码状态 END *********************/

    /********************** 湿敏常量 START *********************/
    public static final String MOISTURE_SENSITIVE_RK = "入库";
    public static final String MOISTURE_SENSITIVE_CK = "出库";
    public static final String MOISTURE_SENSITIVE_KF = "开封";
    public static final String MOISTURE_SENSITIVE_SY = "使用";
    public static final String MOISTURE_SENSITIVE_BF = "报废";
    /********************** 湿敏常量 END *********************/

    /********************** 检验基准 START *********************/
    public static final String INSPECT_BASIS_CJ  = "厂家";
    public static final String INSPECT_BASIS_GYS = "供应商";
    public static final String INSPECT_BASIS_MPN = "MPN";
    public static final String INSPECT_BASIS_MSL = "MSL";
    public static final String INSPECT_BASIS_XH = "型号";
    /********************** 检验基准 END *********************/

    /********************** 出库记录状态 START *********************/
    public static final String OUT_GOODS_STATUS_10 = "10";//待出库
    public static final String OUT_GOODS_STATUS_20 = "20";//已出库
    /********************** 出库记录状态 END *********************/

    /********************** 辅料常量 START *********************/
    public static final String MATERIAL_SUBSIDIARY_Y = "可用";
    public static final String MATERIAL_SUBSIDIARY_N = "不可用";
    public static final String MATERIAL_SUBSIDIARY_IN = "已入库";
    public static final String MATERIAL_SUBSIDIARY_OUT = "已出库";
    public static final String MATERIAL_SUBSIDIARY_HW = "已回温";
    public static final String MATERIAL_SUBSIDIARY_JB = "已搅拌";
    public static final String MATERIAL_SUBSIDIARY_SY = "使用";
    public static final String MATERIAL_SUBSIDIARY_FQ = "废弃";
    /********************** 辅料常量 END *********************/

    /********************** 台车、机器、飞达、物料绑定状态 START *********************/
    public static final String FEED_STATUS_10 = "10";//已绑定（上料）
    public static final String FEED_STATUS_20 = "20";//已上机（台车上机）
    public static final String FEED_STATUS_30 = "30";//已下机（台车下机）
    //public static final String FEED_STATUS_40 = "40";//闲置（退料之后）
    /********************** 台车、机器、飞达、物料绑定状态 END *********************/

    /********************** 治具类型 START *********************/
    public static final String FIXTURE_TYPE_GW = "钢网";
    public static final String FIXTURE_TYPE_GD = "刮刀";
    public static final String FIXTURE_TYPE_FD = "飞达";
    public static final String FIXTURE_TYPE_DZ = "顶针";
    /********************** 治具类型 END *********************/

    /********************** 治具使用类型 START *********************/
    public static final String FIXTURE_USE_TYPE_SJ = "治具上机";
    public static final String FIXTURE_USE_TYPE_SPI = "SPI使用记录";
    public static final String FIXTURE_USE_TYPE_QX = "治具清洗";
    public static final String FIXTURE_USE_TYPE_XJ = "治具下机";
    /********************** 治具使用类型 END *********************/

    /********************** 治具状态 START *********************/
    public static final String FIXTURE_STATUS_SYZ = "使用中";
    public static final String FIXTURE_STATUS_XZ = "闲置";
    public static final String FIXTURE_STATUS_BKY = "不可用";
    /********************** 治具状态 END *********************/

    /********************** 治具保养状态 START *********************/
    public static final String FIXTURE_STATUS_ZC = "正常";
    public static final String FIXTURE_STATUS_GZ = "故障";
    /********************** 治具保养状态 END *********************/

    /********************** 工装类型/状态 START *********************/
    public static final String WORK_TOOL_TC = "台车";
    public static final String WORK_TOOL_FEEDER = "Feeder";
    public static final String WORK_TOOL_XZ = "闲置";
    public static final String WORK_TOOL_SYZ = "使用中";
    /********************** 工装类型/状态 END *********************/

    /********************** 入库单子表状态 START *********************/
    public static final String IM_NOTICE_I_STATUS_10 = "10";//待入库
    public static final String IM_NOTICE_I_STATUS_20 = "20";//已入库
    /********************** 入库单子表状态 END *********************/

    /********************** 出库是否可选库位 START *********************/
    public static final String OUT_GOODS_PIC_KW_0 = "否";//否
    public static final String OUT_GOODS_PIC_KW_1 = "是";//是
    /********************** 出库是否可选库位 END *********************/

    /********************** 返工单状态 START *********************/
    public static final String REPAIR_STATUS_10 = "10";//待返工
    public static final String REPAIR_STATUS_20 = "20";//返工中
    public static final String REPAIR_STATUS_30 = "30";//返工结束
    /********************** 返工单状态 END *********************/

    /********************** 返工单子表状态 START *********************/
    public static final String REPAIR_ITEM_STATUS_10 = "10";//待更换物料
    public static final String REPAIR_ITEM_STATUS_20 = "20";//已更换物料
    /********************** 返工单子表状态 END *********************/

    /********************** 替代料状态 START *********************/
    public static final String MM_REPLACE_STATUS_10 = "10";//待审核
    public static final String MM_REPLACE_STATUS_15 = "15";//未通过
    public static final String MM_REPLACE_STATUS_20 = "20";//已通过
    /********************** 替代料状态 END *********************/

    /********************** 退料单状态 START *********************/
    public static final String MM_RETURN_STATUS_10 = "10";//待退料
    public static final String MM_RETURN_STATUS_20 = "20";//退料中
    public static final String MM_RETURN_STATUS_30 = "30";//已完成
    /********************** 退料单状态 END *********************/

    /********************** 线别 START *********************/
    public static final String LINE_CODE_F = "SMTSCX_003";//1线 F线
    public static final String LINE_CODE_R = "SMTSCX_003_R";//2线 R线
    /********************** 线别 END *********************/
}

