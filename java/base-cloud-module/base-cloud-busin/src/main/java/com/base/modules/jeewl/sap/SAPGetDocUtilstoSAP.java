package com.base.modules.jeewl.sap;

import java.util.List;

public class SAPGetDocUtilstoSAP {


//    SAP订单修改
public static List<wmientity>    setSAPOrderEdit(List<wmientity> inpara) {
    return   SAPToSAPDoc.setSAPOrderEdit(inpara);
}
//    订单下达
public static List<wmientity>    setSAPOrderRel(List<wmientity> inpara) {
    return   SAPToSAPDoc.setSAPOrderRel(inpara);
}
//    生产订单报工
public static List<wmientity>    setSAPCo11n(List<wmientity> inpara) {
    return   SAPToSAPDoc.setSAPCo11n(inpara);
}
//    生产订单发料
public static List<wmientity>    setSAPmigo261(List<wmientity> inpara) {
    return   SAPToSAPDoc.setSAPmigo261(inpara);
}
//    生产订单入库
public static List<wmientity>    setSAPmigo101(List<wmientity> inpara) {
    return   SAPToSAPDoc.setSAPmigo101(inpara);
}

}
