package com.base.common.util.lwutil;

import lombok.Data;

@Data
public class ReqMMI013Item {
    //行项目
    private String zeile;
//    移动类型
    private String bwart;
//    移动标识
//    B - Goods movement for purchase order 采购订单的货物移动
//    F - Goods movement for production order 货物移动为生产订单
    private String kzbew;
//    物料编码
    private String matnr;
//    工厂
    private String werks;
//    库存地点
    private String lgort;
//    批次不需要
    private String charg;
//    转入物料号
    private String ummat;
//    收货工厂
    private String umwrk;
//    收货库存地点
    private String umlgo;
//    转入批次
    private String umcha;
//    数量
    private String menge;
//    单位
    private String meins;
    private String bwtar;
    private String grund;
    private String sernr;
    private String hsdat;
//    供应商
    private String lifnr;
//    客户
    private String kunnr;
//    特殊库存标识
    private String sobkz;
//    成本中心
    private String kostl;
//    生产订单号
    private String aufnr;
    private String anln1;
    private String anln2;
//    销售订单号
    private String kdauf;
//    销售订单行项目
    private String kdpos;
//    交货单
    private String vbeln;
//    交货单行项目
    private String posnr;
//    采购订单号
    private String ebeln;
//    采购订单行项目
    private String ebelp;
//    预留号
    private String rsnum;
//    预留行项目
    private String rspos;
    private String lfbja;
    private String lfbnr;
    private String lfpos;
    private String sgtxt;
//    SRM收货单号
    private String srms;
    //SRM收货行号
    private String srmshh;
//    wms唯一标识
    private String guid;
    private String  vbeln_im;
    private String  vbelp_im;

}
