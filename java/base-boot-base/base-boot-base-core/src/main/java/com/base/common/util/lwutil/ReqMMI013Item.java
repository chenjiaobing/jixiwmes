package com.base.common.util.lwutil;

import lombok.Data;

/**
 * SAP 接口 MMI013 请求行项目参数
 * 功能：物料移动、收发、转储、消耗等业务行项目
 *
 * @author base-boot
 */
@Data
public class ReqMMI013Item {

    /**
     * 行项目号
     */
    private String zeile;

    /**
     * 移动类型
     */
    private String bwart;

    /**
     * 移动标识
     * B = 采购订单货物移动
     * F = 生产订单货物移动
     */
    private String kzbew;

    /**
     * 物料编码
     */
    private String matnr;

    /**
     * 工厂
     */
    private String factory;

    /**
     * 库存地点
     */
    private String lgort;

    /**
     * 批次
     */
    private String charg;

    /**
     * 转入物料号（转储时使用）
     */
    private String ummat;

    /**
     * 收货工厂（转储）
     */
    private String umwrk;

    /**
     * 收货库存地点（转储）
     */
    private String umlgo;

    /**
     * 转入批次（转储）
     */
    private String umcha;

    /**
     * 数量
     */
    private String menge;

    /**
     * 单位
     */
    private String meins;

    /**
     * 评估类型
     */
    private String bwtar;

    /**
     * 原因代码
     */
    private String grund;

    /**
     * 序列号
     */
    private String sernr;

    /**
     * 保质期/生产日期
     */
    private String hsdat;

    /**
     * 供应商
     */
    private String lifnr;

    /**
     * 客户
     */
    private String kunnr;

    /**
     * 特殊库存标识
     */
    private String sobkz;

    /**
     * 成本中心
     */
    private String kostl;

    /**
     * 生产订单号
     */
    private String aufnr;

    /**
     * 资产主号
     */
    private String anln1;

    /**
     * 资产次号
     */
    private String anln2;

    /**
     * 销售订单号
     */
    private String kdauf;

    /**
     * 销售订单行项目
     */
    private String kdpos;

    /**
     * 交货单
     */
    private String vbeln;

    /**
     * 交货单行项目
     */
    private String posnr;

    /**
     * 采购订单号
     */
    private String ebeln;

    /**
     * 采购订单行项目
     */
    private String ebelp;

    /**
     * 预留号
     */
    private String rsnum;

    /**
     * 预留行项目
     */
    private String rspos;

    /**
     * 凭证年份
     */
    private String lfbja;

    /**
     * 物料凭证号
     */
    private String lfbnr;

    /**
     * 物料凭证行号
     */
    private String lfpos;

    /**
     * 项目文本
     */
    private String sgtxt;

    /**
     * SRM 收货单号
     */
    private String srms;

    /**
     * SRM 收货行号
     */
    private String srmshh;

    /**
     * WMS 唯一标识 GUID
     */
    private String guid;

    /**
     * 凭证编号（IM）
     */
    private String vbeln_im;

    /**
     * 凭证行项目（IM）
     */
    private String vbelp_im;
}