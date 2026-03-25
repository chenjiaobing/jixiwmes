package com.base.modules.api.entity;

import java.math.BigDecimal;

public class SapGoodsResponse {

    private String MSGID;
    private String MSGTY;
    private String MESGE;
    private String ITEM;
    private String INTFID;
    private  String VBELN;
    private  String POSNR;

    private  String FEFLAG;

    public String getFEFLAG() {
        return FEFLAG;
    }

    public void setFEFLAG(String FEFLAG) {
        this.FEFLAG = FEFLAG;
    }


    public String getVBELN() {
        return VBELN;
    }

    public void setVBELN(String VBELN) {
        this.VBELN = VBELN;
    }

    public String getPOSNR() {
        return POSNR;
    }

    public void setPOSNR(String POSNR) {
        this.POSNR = POSNR;
    }

    private  String LGORT;

    public String getMATNR() {
        return MATNR;
    }

    public void setMATNR(String MATNR) {
        this.MATNR = MATNR;
    }

    private  String MATNR;

    public String getLGORT() {
        return LGORT;
    }

    public void setLGORT(String LGORT) {
        this.LGORT = LGORT;
    }

    public BigDecimal getMENGE() {
        return MENGE;
    }

    public void setMENGE(BigDecimal MENGE) {
        this.MENGE = MENGE;
    }

    public String getZDEPT() {
        return ZDEPT;
    }

    public void setZDEPT(String ZDEPT) {
        this.ZDEPT = ZDEPT;
    }

    private BigDecimal MENGE;

    private String ZDEPT;

    public String getITEM() {
        return ITEM;
    }

    public void setITEM(String ITEM) {
        this.ITEM = ITEM;
    }

    public String getINTFID() {
        return INTFID;
    }

    public void setINTFID(String INTFID) {
        this.INTFID = INTFID;
    }

    public SapGoodsResponse() {
    }

    public String getMSGID() {
        return MSGID;
    }

    public void setMSGID(String MSGID) {
        this.MSGID = MSGID;
    }

    public String getMSGTY() {
        return MSGTY;
    }

    public void setMSGTY(String MSGTY) {
        this.MSGTY = MSGTY;
    }

    public String getMESGE() {
        return MESGE;
    }

    public void setMESGE(String MESGE) {
        this.MESGE = MESGE;
    }
}
