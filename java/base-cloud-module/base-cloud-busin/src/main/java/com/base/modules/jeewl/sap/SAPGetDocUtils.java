package com.base.modules.jeewl.sap;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SAPGetDocUtils {
    //获取Itkeko
    public static Map<String,List<wmientity>>   getItkeko(String budat) {
        return   SAPGetDoc.getItkeko(budat);
    }





    //获取物料基本信息 返回一个表
    public static List<wmientity>    getMaterial(String factory) {
       return   SAPGetDoc.getMaterial(factory);
    }
    //获取SAP实时库存 返回一个表
    public static List<wmientity>    getSAPStock(String factory,String lgort) {
        return   SAPGetDoc.getSAPStock(factory,lgort);
    }
    //获取SAP物料凭证 返回一个表  datenow 示例 20210102   bwart 101 261
    public static List<wmientity>    getMatDoc(String DATENOW,String bwart) {
        return   SAPGetDoc.getMatdoc(DATENOW,bwart);
    }
    //获取SAP生产订单 返回3个表
    public static  HashMap<String,List<wmientity>>     getProductionOrder(String factory) {
        return   SAPGetDoc.getProductionOrder(factory);
    }
//    员工信息
    public static List<wmientity>    getUserInfo(String factory) {
    return   SAPGetDoc.getUserInfo(factory);
}

//    工艺主数据
public static Map<String,List<wmientity>>     getSAPSOP(String factory) {
    return   SAPGetDoc.getSAPSOP(factory);
}

    //获取供应商
    public static List<wmientity>    getSupplyInfo(String LIFNR,String CRDAT) {
        return   SAPGetDoc.getSAPsup(LIFNR,CRDAT);
    }

    //获取客户
    public static List<wmientity>    getCusInfo(String KUNNR,String CRDAT) {
        return   SAPGetDoc.getSAPcus(KUNNR,CRDAT);
    }

    //订单下达
    public static wmientity sendXiadaPpSapWoByIds(String ordernum) {
        return SAPGetDoc.releaseOrder(ordernum);
    }

    //在sap获取主生产计划
    public static List<wmientity>  getSAPSD(String VKORG,String ERDAT) {
        return SAPGetDoc.getSAPSD(VKORG,ERDAT);
    }




}
