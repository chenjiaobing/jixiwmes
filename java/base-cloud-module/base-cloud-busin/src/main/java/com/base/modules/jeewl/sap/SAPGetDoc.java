package com.base.modules.jeewl.sap;

import com.sap.conn.jco.*;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SAPGetDoc {

    //获取Itkeko
    public static Map<String,List<wmientity> >     getItkeko(String budat) {
        Map<String,List<wmientity> > map = new HashMap<>();
        List<wmientity> reslit1 = new ArrayList<wmientity>();

        List<wmientity> reslit2 = new ArrayList<wmientity>();

        List<wmientity> reslit3 = new ArrayList<wmientity>();

        List<wmientity> reslit4 = new ArrayList<wmientity>();

        try {
            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("Z_BAPI_CK13N_GET");
            //结构
            function.getImportParameterList().setValue("BUDAT",budat);
            //执行函数
            JCoContext.begin(destination);
            function.execute(destination);
            //表
            JCoTable restable1 = function.getTableParameterList().getTable("IT_KEKO");
            reslit1 = getlistbyparandrable(restable1,CONSAPSAVETABLE.getItkeko);
            JCoTable restable2 = function.getTableParameterList().getTable("IT_MAKT");
            reslit2 = getlistbyparandrable(restable2,CONSAPSAVETABLE.getItmAKT);
            JCoTable restable3 = function.getTableParameterList().getTable("IT_CKIS");
            reslit3 = getlistbyparandrable(restable3,CONSAPSAVETABLE.getItCKIS);
            JCoTable restable4 = function.getTableParameterList().getTable("IT_CSKU");
            reslit4 = getlistbyparandrable(restable4,CONSAPSAVETABLE.getItCSKU);
            map.put("IT_KEKO",reslit1);
            map.put("IT_MAKT",reslit2);
            map.put("IT_CKIS",reslit3);
            map.put("IT_CSKU",reslit4);
            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  map;
    }


    //获取SAP员工信息
    public static List<wmientity>    getUserInfo(String factory) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {

            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_HR014");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
            JCoStructure tablein = function.getImportParameterList().getStructure("IS_INPUT").getStructure("RDATA");
            tablein.setValue("factory", factory);
            //执行函数
            JCoContext.begin(destination);
            function.execute(destination);
            //Export
            //结构
            //JCoStructure returnStructure = function.getExportParameterList().getStructure("RETURN");
            //if (returnStructure.getString("TYPE").equals("E")){
            //System.out.print(returnStructure.getString("MESSAGE"));
            //}
            //表
            JCoTable restable = function.getExportParameterList().getStructure("ES_OUTPUT").getStructure("DATA").getTable("RDATA");
            reslit = getlistbyparandrable(restable,CONSAPSAVETABLE.getUserInfo);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  reslit;
    }

    //获取SAP工艺
    public static  Map<String,List<wmientity> >    getSAPSOP(String ERDAT) {
        Map<String, Object> result = new HashMap<String, Object>();
        Map<String,List<wmientity> > map = new HashMap<>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        List<wmientity> reslit1 = new ArrayList<wmientity>();
        try {

            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_PP005");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
            JCoStructure tablein = function.getImportParameterList().getStructure("IS_INPUT").getStructure("DATA");

            tablein.setValue("ERDAT", ERDAT);

            //执行函数
            JCoContext.begin(destination);
            function.execute(destination);
            //Export
            //结构
            //JCoStructure returnStructure = function.getExportParameterList().getStructure("RETURN");
            //if (returnStructure.getString("TYPE").equals("E")){
            //System.out.print(returnStructure.getString("MESSAGE"));
            //}
            //表
            //
            JCoTable restable = function.getExportParameterList().getStructure("ES_OUTPUT").getStructure("DATA").getTable("ROUTING_HEAD");
            reslit = getlistbyparandrable(restable,CONSAPSAVETABLE.getSAPSOPH);
            map.put("h",reslit);
            JCoTable restable1 = function.getExportParameterList().getStructure("ES_OUTPUT").getStructure("DATA").getTable("ROUTING_ITEM");
            reslit1 = getlistbyparandrable(restable1,CONSAPSAVETABLE.getSAPSOPI);
            map.put("i",reslit1);
            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  map;
    }


    //获取SAP销售订单
    public static List<wmientity>    getSAPSD(String VKORG,String ERDAT) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {



            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_VBELN");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
//            JCoStructure tablein = function.getImportParameterList().getStructure("IS_INPUT").getStructure("DATA").getStructure("RDATA");
            function.getImportParameterList().setValue("VKORG",VKORG);
            function.getImportParameterList().setValue("ERDAT",ERDAT);

//            tablein.setValue("factory", "3130");

            //执行函数
            JCoContext.begin(destination);
            function.execute(destination);
            //Export
            //结构
            //JCoStructure returnStructure = function.getExportParameterList().getStructure("RETURN");
            //if (returnStructure.getString("TYPE").equals("E")){
            //System.out.print(returnStructure.getString("MESSAGE"));
            //}
            //表
            JCoTable restable = function.getTableParameterList().getTable("ET_TABLE");
            reslit = getlistbyparandrable(restable,CONSAPSAVETABLE.getSAPSD);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  reslit;
    }
    //获取SAP客户主数据
    public static List<wmientity>    getSAPcus(String KUNNR,String CRDAT) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {
            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_MD_KUNNR");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
//            JCoStructure tablein = function.getImportParameterList().getStructure("IS_INPUT").getStructure("DATA").getStructure("RDATA");
            function.getImportParameterList().setValue("KUNNR",KUNNR);
            function.getImportParameterList().setValue("CRDAT",CRDAT);

//            tablein.setValue("factory", "3130");

            //执行函数
            JCoContext.begin(destination);
            function.execute(destination);
            //Export
            //结构
            //JCoStructure returnStructure = function.getExportParameterList().getStructure("RETURN");
            //if (returnStructure.getString("TYPE").equals("E")){
            //System.out.print(returnStructure.getString("MESSAGE"));
            //}
            //表
            JCoTable restable = function.getTableParameterList().getTable("ET_TABLE");
            reslit = getlistbyparandrable(restable,CONSAPSAVETABLE.getSAPcus);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  reslit;
    }
    //获取SAP供应商主数据
    public static List<wmientity>    getSAPsup(String LIFNR,String CRDAT) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {
            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_MD_LIFNR");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
//            JCoStructure tablein = function.getImportParameterList().getStructure("IS_INPUT").getStructure("DATA").getStructure("RDATA");
            function.getImportParameterList().setValue("LIFNR",LIFNR);
            function.getImportParameterList().setValue("CRDAT",CRDAT);

//            tablein.setValue("factory", "3130");

            //执行函数
            JCoContext.begin(destination);
            function.execute(destination);
            //Export
            //结构
            //JCoStructure returnStructure = function.getExportParameterList().getStructure("RETURN");
            //if (returnStructure.getString("TYPE").equals("E")){
            //System.out.print(returnStructure.getString("MESSAGE"));
            //}
            //表
            JCoTable restable = function.getTableParameterList().getTable("ET_TABLE");
            reslit = getlistbyparandrable(restable,CONSAPSAVETABLE.getSAPsup);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  reslit;
    }

    //获取SAP生产订单
    public static HashMap<String,List<wmientity>>  getProductionOrder(String factory) {
        Map<String, Object> result = new HashMap<String, Object>();
        HashMap<String,List<wmientity>> hashMap = new HashMap<>();
        try {

            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_PP110");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
//            function.getImportParameterList().setValue("CPUDT","20210102");
            JCoStructure Structin = function.getImportParameterList().getStructure("IS_INPUT");

            Structin.setValue("factory", factory);
//            JCoTable tablein = function.getImportParameterList().getStructure("IT_BWART");
//            tablein.appendRow();
//            tablein.appendRows(0);
//            tablein.setValue("BWART", "101");
            //执行函数
            JCoContext.begin(destination);
            function.execute(destination);
            //Export
            //结构
            //JCoStructure returnStructure = function.getExportParameterList().getStructure("RETURN");
            //if (returnStructure.getString("TYPE").equals("E")){
            //System.out.print(returnStructure.getString("MESSAGE"));
            //}
            //表
            List<wmientity> reslit10 = new ArrayList<wmientity>();
            JCoTable restable110 = function.getExportParameterList().getStructure("ES_OUTPUT").getStructure("DATA").getTable("AUFK_110");
            reslit10 = getlistbyparandrable(restable110,CONSAPSAVETABLE.getProductionOrderh);
            hashMap.put("IT_OUT_10",reslit10);

            List<wmientity> reslit20 = new ArrayList<wmientity>();

            JCoTable restable20 = function.getExportParameterList().getStructure("ES_OUTPUT").getStructure("DATA").getTable("BOM_110");
            reslit20 = getlistbyparandrable(restable20,CONSAPSAVETABLE.getProductionOrderi1);
            hashMap.put("IT_OUT_20",reslit20);


            List<wmientity> reslit30 = new ArrayList<wmientity>();
            JCoTable restable30 = function.getExportParameterList().getStructure("ES_OUTPUT").getStructure("DATA").getTable("AFVC_110");
            reslit30 = getlistbyparandrable(restable30,CONSAPSAVETABLE.getProductionOrderi2);
            hashMap.put("IT_OUT_30",reslit30);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  hashMap;
    }

    //获取SAP实时库存
    public static List<wmientity>    getSAPStock(String factory,String lgort) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {

            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_PP102");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
            JCoTable tablein = function.getTableParameterList().getTable("IT_TABLE");
            tablein.insertRow(0);
            System.out.println("ZZKMES_FM_PP102factory"+factory);
            System.out.println("ZZKMES_FM_PP102lgort"+lgort);

            tablein.setValue("factory", factory);
            tablein.setValue("LGORT", lgort);

            //执行函数
            JCoContext.begin(destination);
            function.execute(destination);
            //Export
            //结构
            //JCoStructure returnStructure = function.getExportParameterList().getStructure("RETURN");
            //if (returnStructure.getString("TYPE").equals("E")){
            //System.out.print(returnStructure.getString("MESSAGE"));
            //}
            //表
            JCoTable restable =   function.getTableParameterList().getTable("ET_TABLE");

            reslit = getlistbyparandrable(restable,CONSAPSAVETABLE.getSAPStock);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  reslit;
    }

    //获取物料凭证
    public static List<wmientity>    getMatdoc(String DATENOW,String bwart) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {
            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_MD_MBLNR");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
            function.getImportParameterList().setValue("CPUDT",DATENOW);
            JCoTable tablein = function.getTableParameterList().getTable("IT_BWART");
            tablein.insertRow(0);
            System.out.println("ZZKMES_MD_MBLNR"+bwart);
            tablein.setValue("BWART", bwart);
            //执行函数
            JCoContext.begin(destination);
            function.execute(destination);
            //Export
            //结构
            //JCoStructure returnStructure = function.getExportParameterList().getStructure("RETURN");
            //if (returnStructure.getString("TYPE").equals("E")){
            //System.out.print(returnStructure.getString("MESSAGE"));
            //}
            //表
            JCoTable restable = function.getTableParameterList().getTable("ET_TABLE");
            reslit = getlistbyparandrable(restable,CONSAPSAVETABLE.getMatDoc);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  reslit;
    }

    //获取物料基本信息
    public static List<wmientity>    getMaterial(String factory) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {
            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_MM001");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
            JCoStructure poHeaderStructure = function.getImportParameterList().getStructure("IS_INPUT");
            poHeaderStructure.setValue("factory", factory); //工厂
            //执行函数
            JCoContext.begin(destination);
            function.execute(destination);
            //Export
            //结构
            //JCoStructure returnStructure = function.getExportParameterList().getStructure("RETURN");
            //if (returnStructure.getString("TYPE").equals("E")){
            //System.out.print(returnStructure.getString("MESSAGE"));
            //}
            //表
            JCoTable restable = function.getExportParameterList().getStructure("ES_OUTPUT").getStructure("DATA").getTable("RDATA");
            reslit = getlistbyparandrable(restable,CONSAPSAVETABLE.getMaterial);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  reslit;
    }

    private static List<wmientity> getlistbyparandrable(JCoTable restable, String par[]){
        List<wmientity> reslit = new ArrayList<wmientity>();
        for(int i=0;i<restable.getNumRows();i++){
            wmientity t = new wmientity();
            try {
                Class cl = Class.forName("com.ruoyi.common.core.utils.sap.wmientity");//反射得到类
                restable.setRow(i);
                Object obj = cl.newInstance();//新建一个实例
                for(int j = 1;j<=par.length;j++){
                    String methodstr = "setQuery"+ StringUtils.leftPad(String.valueOf(j), 2,'0');
                    Method method = cl.getMethod(methodstr,String.class);
                    method.invoke(obj,restable.getString(par[j-1]));
                }
                t = (wmientity) obj;
                reslit.add(t);
            }catch (Exception e){

            }

        }
        return reslit;
    }
//    //订单下达
//    public static wmientity getSendXiadaPpSapWoByIds(String ordernum) {
//        wmientity wmientity = new wmientity();
//        try {
//            //获取连接
//            JCoDestination destination = SAPConn.connect();
//            //获取接口
//            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_RELEASE_AUFNR");
//            function.getImportParameterList().setValue("AUFNR",ordernum);
//            JCoContext.begin(destination);
//            function.execute(destination);
//            JCoTable restable = function.getTableParameterList().getTable("ET_TABLE");
//            wmientity = getlistbyparandrable(restable,CONSAPSAVETABLE.getSAPsup).get(0);
//            JCoContext.end(destination);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return  wmientity;
//    }

    public static wmientity releaseOrder(String ordernum) {
        wmientity wmientity = new  wmientity();
        try {
            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_RELEASE_AUFNR");
            //参数
            //结构
            JCoTable tablein = function.getTableParameterList().getTable("IT_TABLE");
            tablein.insertRow(0);
            tablein.setValue("AUFNR", ordernum);
            //执行函数
            JCoContext.begin(destination);
            function.execute(destination);
            JCoTable restable = function.getExportParameterList().getStructure("ET_TABLE").getStructure("DATA").getTable("RDATA");
            List<wmientity> getlistbyparandrable = getlistbyparandrable(restable, CONSAPSAVETABLE.getMatDoc);
            wmientity = getlistbyparandrable.get(0);
            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  wmientity;
    }
}
