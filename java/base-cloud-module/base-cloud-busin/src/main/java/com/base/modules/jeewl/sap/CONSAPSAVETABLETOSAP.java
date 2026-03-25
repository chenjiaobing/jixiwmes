package com.base.modules.jeewl.sap;

public  class CONSAPSAVETABLETOSAP {
    //工单修改
    public static  String setSAPOrderEdit[] =  {
            "AUFNR",
            "GSTRP",
            "GLTRP"

    };
    public static  String setSAPOrderEditreturn[] =  {
            "AUFNR",
            "TYPE",
            "MSG"
    };

    //工单下达
    public static  String setSAPOrderRel[] =  {
            "AUFNR"

    };
    public static  String setSAPOrderRelreturn[] =  {
            "AUFNR",
            "TYPE",
            "MSG"
    };

    //生产报工
    public static  String setSAPCo11n[] =  {
            "POSTG_DATE",
            "ORDERID",
            "OPERATION",
            "YIELD",
            "SCRAP",
            "CONF_ACTIVITY1",
            "CONF_ACTIVITY2",
            "CONF_ACTIVITY3",
            "CONF_ACTIVITY4",
            "CONF_ACTIVITY5",
            "ZEQUNR",
            "REPORT_ID",
            "CONF_ACTI_UNIT1",
            "CONF_ACTI_UNIT2",
            "CONF_ACTI_UNIT3",
            "CONF_ACTI_UNIT4",
            "CONF_ACTI_UNIT5"
    };
    public static  String setSAPCo11nreturn[] =  {
            "CONF_NO",
            "CONF_CNT",
            "TYPE",
            "MESG",
            "REPORT_ID"

    };
    //生产发料
    public static  String setSAPmigo261[] =  {
            "PSTNG_DATE",
            "DOC_DATE",
            "HEADER_TXT",
            "MATERIAL",
            "PLANT",
            "STGE_LOC",
            "BATCH",
            "ENTRY_QNT",
            "ENTRY_UOM",
            "MOVE_TYP",
            "ORDERID",
            "ORDER_ITNO",
            "COSTCENTER",
            "RESERV_NO",
            "RES_ITEM",
            "VAL_SALES_ORD",
            "VAL_S_ORD_ITEM",
            "REPORT_ID"
    };
    public static  String setSAPmigo261return[] =  {
            "MATERIALDOCUMENT",
            "MATDOCUMENTYEAR",
            "FLAG",
            "MSEG",
            "REPORT_ID",
            "HEADER_TXT",
            "ID",
            "NUMBER"
    };
    //生产入库
    public static  String setSAPmigo101[] =  {
            "PSTNG_DATE",
            "MATERIAL",
            "PLANT",
            "STGE_LOC",
            "MOVE_TYPE",
            "QUANTITY",
            "BASE_UOM",
            "ORDERID",
            "BATCH",
            "PROD_DATE",
            "REPORT_ID",
            "HEADER_TXT"
    };
    public static  String setSAPmigo101return[] =  {
            "MATERIALDOCUMENT",
            "MATDOCUMENTYEAR",
            "FLAG",
            "MSEG",
            "REPORT_ID",
            "HEADER_TXT",
            "ID",
            "NUMBER"
    };
}
