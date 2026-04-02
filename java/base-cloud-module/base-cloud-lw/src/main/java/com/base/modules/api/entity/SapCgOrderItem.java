package com.base.modules.api.entity;

import lombok.Data;

@Data
public class SapCgOrderItem {
    /**
     * A(固定资产)K（成本中心）
     */
    private String KNTTP;
    /**
     * L(委外采购)K(寄售采购)C(客供料)
     */
    private String PSTYP;
    private String MATNR;
    private String TXZ01;
    private String MENGE;
    private String NETPR;
    private String LMEIN;
    private String MEINS;
    private String NETWR;
    private String factory;
    private String LGORT;
    private String EINDT;
    private String WAERS;
    private String MATKL;
    private String MWSKZ;
    private String FRGKE;
    private String KOSTL;
    private String ANLN1;
    private String SAKTO;
    private String MATNRS;
    private String MAKTX;
    private String factoryS;
    private String CHARG;
    private String BDMNG;
    private String ERFME;
}
