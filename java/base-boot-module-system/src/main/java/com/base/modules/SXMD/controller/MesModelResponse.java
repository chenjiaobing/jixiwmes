package com.base.modules.SXMD.controller;

public class MesModelResponse {


    private  String PRODUCT_SNO;
    private  String F_CODE;

    public String getMES_CODE() {
        return MES_CODE;
    }

    public void setMES_CODE(String MES_CODE) {
        this.MES_CODE = MES_CODE;
    }

    public String getMES_TEXT() {
        return MES_TEXT;
    }

    public void setMES_TEXT(String MES_TEXT) {
        this.MES_TEXT = MES_TEXT;
    }

    private String MES_CODE;
    private String MES_TEXT;



    public String getPRODUCT_SNO() {
        return PRODUCT_SNO;
    }

    public void setPRODUCT_SNO(String PRODUCT_SNO) {
        this.PRODUCT_SNO = PRODUCT_SNO;
    }

    public String getF_CODE() {
        return F_CODE;
    }

    public void setF_CODE(String f_CODE) {
        F_CODE = f_CODE;
    }

    public String getLINE_ID() {
        return LINE_ID;
    }

    public void setLINE_ID(String LINE_ID) {
        this.LINE_ID = LINE_ID;
    }

    public String getLOCATION() {
        return LOCATION;
    }

    public void setLOCATION(String LOCATION) {
        this.LOCATION = LOCATION;
    }

    private  String LINE_ID;
    private  String LOCATION;

    private  String PALLET_OUT_STOCK_NEWRESULT;

    public String getPALLET_OUT_STOCK_NEWRESULT() {
        return PALLET_OUT_STOCK_NEWRESULT;
    }

    public void setPALLET_OUT_STOCK_NEWRESULT(String PALLET_OUT_STOCK_NEWRESULT) {
        this.PALLET_OUT_STOCK_NEWRESULT = PALLET_OUT_STOCK_NEWRESULT;
    }

    public String getOUT_MESAGE() {
        return OUT_MESAGE;
    }

    public void setOUT_MESAGE(String OUT_MESAGE) {
        this.OUT_MESAGE = OUT_MESAGE;
    }

    private  String  OUT_MESAGE;
}
