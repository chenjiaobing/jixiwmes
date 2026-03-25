package com.base.modules.entity;

import lombok.Data;
import org.apache.poi.ss.formula.functions.T;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;
/**
 * 入库单据接收
 */
@Data
public class PushStoreIn {

    /**
     * 数量
     */
    private String STOCK_NUM;

    /**
     * 入库单号
     */
    private String imNo;

    /**
     * 出库目的地
     */
    private String POSITON_TO;

    /**
     * 优先级
     */
    private String PRIORITY;

    /**
     * 箱码
     */
    private String STACK_NO;

    /**
     * 收货电话
     */
    private String ORDER_TEL;

    /**
     * 送货地址
     */
    private String BUSI_ADDR;

    /**
     * 许可证编码
     */
    private String LICENSE_CODE;
    /**
     * 送货地址
     */
    private String DIST_ADDR;

    /**
     * 收货电话
     */
    private String RECEIVE_TEL;

    /**
     * 签收人
     */
    private String RECEIVER;
    /**
     * 法人名称
     */
    private String MANAGER;


    /**
     * 送货员
     */
    private String DLVMAN_NAME;

    /**
     * 配送单编码
     */
    private String DIST_NUM;

    /**
     * 配送日期
     */
    private String DIST_DATE;


    /**
     * 内管公司编码
     */
    private String COM_ID_NG;

    /**
     * WMS任务原存储位置
     */
    private String OLD_POSITON_TO;

    /**
     * 单位
     */
    private String ITEM_UNIT;

    /**
     * 数量
     */
    private String ITEM_QTY;

    /**
     * 起始位置
     */
    private String POSITON_FROM;

    /**
     * 容器号
     */
    private String PALLET_NUM;

    /**
     * 入库单据号
     */
    private String INORDER_NUM;

    /**
     * 任务类型：
     * Task_InBound：入库
     * Task_OutBound： 出库
     * Task_Move：移库
     * Task_QCInBound：盘点入库
     * Task_QCOutBound：盘点出库
     * Task_PickOutBound：分拣出库
     * Task_PalletOutbound：空托盘出库
     * Task_PalletInbound：空托盘入库
     */
    private String TASK_TYPE;

    /**
     * 请求任务号：值（1,2）
     * 1：正常分配库区库位
     * 2：只分配立库区2巷道库位
     */
    private String REQCODE;

    /**
     * WMS任务号
     */
    private String WMSTASK_NUM;

    /**
     * 存储位置
     */
    private String POSITION_TO;

    /**
     * 存储区域
     */
    private String AREA_TO;

    /**
     * 物流中心编码
     */
    private String DIST_CT_ID;

    /**
     * 故障日期
     */
    private String DATE;

    /**
     * 订单编码
     */
    private String CO_NUM;

    /**
     * 公司编码
     */
    private String COM_ID;


    /**
     * 送货部编码
     */
    private String DELIVER_ID;

    /**
     * 送货部顺序
     */
    private String DELIVER_SEQ;


    /**
     * 配送域编码
     */
    private String REGION_ID;


    /**
     * 配送域名称
     */
    private String REGION_NAME;


    /**
     * 配送域顺序
     */
    private String REGION_SEQ;


    /**
     * 线路编码
     */
    private String RUT_ID;


    /**
     * 线路名称
     */
    private String RUT_NAME;


    /**
     * 线路顺序
     */
    private String RUT_SEQ;


    /**
     * 订单送货顺序
     */
    private String SEQ;

    /**
     * 客户编码
     */
    private String CUST_ID;

    /**
     * 客户名称
     */
    private String CUST_NAME;

    /**
     * 送货车
     */
    private String DIST_CAR;

    /**
     * 订单日期
     */
    private String BORN_DATE;

    /**
     * 货位存储状态
     */
    private String INSTATUS;

    /**
     * 库区名称
     */
    private String AREA_NAME;

    /**
     * 货位名称
     */
    private String CELL_NAME;

    /**
     * 货位类型
     */
    private String CELL_TYPE;

    /**
     * 货位编码（可选）
     */
    private String CELL_ID;

    /**
     * 库区编码（可选）
     */
    private String AREA_ID;

    /**
     * 卷烟编码（可选）
     */
    private String ITEM_ID;

    /**
     * 解冻单编号
     */
    private String UNFREEZE_NUM;

    /**
     * 解冻类型 10:残损解冻,20:短少解冻
     */
    private String UNFREEZE_TYPE;

    /**
     * 冻结单编号
     */
    private String FREEZE_NUM;

    /**
     * 冻结类型 10:残损登记,20:短少登记
     */
    private String FREEZE_TYPE;

    /**
     * 作业环节10:收货环节,20:仓储环节,30:分拣环节,50:配送环节
     */
    private String WORK_LINK;


    /**
     * 冻结原因 01运输磨损，02入库机器故障，03在库机器故障，04出库机器故障，05分拣机器故障，06操作失误，07恶劣天气，08其他
     */
    private String FREEZE_REASON;


    /**
     * 制单日期 yyyyMMdd
     */
    private String CRT_DATE;

    /**
     * 调换单编码
     */
    private String CHANGE_NUM;

    /**
     * 调换原因
     */
    private String CHANGE_REASON;

    /**
     * 制单时间
     */
    private String OPER_TIME;

    /**
     * 入库单编号
     */
    private String STORE_IN_NUM;

    /**
     * 出库单编号
     */
    private String STORE_OUT_NUM;

    /**
     * 出库单类型 20:配送出库,22:采购退货出库, 23:调拨出库，24:订单出库, 25:折价订单, 26:报损出库，28:移库出库
     */
    private String STORE_OUT_TYPE;

    /**
     * 批次号
     */
    private String BATCH_ID;

    /**
     * 仓库编码
     */
    private String WHSE_ID;
    /**
     * 货主编码
     */
    private String OWNER_ID;
    /**
     * 准运证(多个准运证用逗号分隔)
     */
    private String PASS_ID;
    /**
     * 车牌号
     */
    private String CAR_NUM;
    /**
     * 入库单类型 10:采购入库, 12:退货入库, 13:调拨入库,15:损溢入库, 16:破损调换, 18:移库入库，19:分拣回库
     */
    private String STORE_IN_TYPE;
    /**
     * 业务单据编码(合同、退货单、回库单等单据编号，多个单据用逗号分隔)
     * 业务单据编码(移库单、商商调剂单等单据编号，多个单据用逗号分隔)
     */
    private String BILL_NUM;
    /**
     * 入库月台
     */
    private String PLAT_ID;

    /**
     * 仓位类型
     */
    private String BIN_TYPE;

    private List<DATALINE> DATALINE;

}
