package com.base.modules.jeewl.sap;

import com.sap.conn.jco.*;
import org.apache.commons.jexl3.*;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SAPToSAPDoc {

    //    SAP订单修改
    public static List<wmientity>    setSAPOrderEdit(List<wmientity> inpara) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {
            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_CHANGE_AUFNR");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
            JCoTable IT_TABLE = function.getTableParameterList().getTable("IT_TABLE");
            int i =0;
            for(wmientity t: inpara ){
                JexlEngine jexl = new JexlBuilder().create();
                // 2.做一个jexlContext并把它放入其中, MapConext类clear方法可以清空set过的值
                JexlContext jc = new MapContext();
                // 3.设置变量的值,这个值可以在执行的表达式中调用
                jc.set("t",t);
                t.getQuery01();
                IT_TABLE.insertRow(i);
                int j = 1;
                for(String s:CONSAPSAVETABLETOSAP.setSAPOrderEdit){
                    try{
                        String method = "t.getQuery"+ StringUtils.leftPad(String.valueOf(j), 2,'0')+"()";
                        JexlExpression e = jexl.createExpression(method);
                        // 5.执行并返回结果
                        Object o = e.evaluate(jc);
                        IT_TABLE.setValue(s, o.toString());
                        j++;
                    }catch (Exception e){

                    }

                }
                i++;
            }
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
            JCoTable restable = function.getExportParameterList().getTable("ET_TABLE");
            reslit = getlistbyparandrable(restable,CONSAPSAVETABLETOSAP.setSAPOrderEditreturn);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  reslit;
    }

    //    订单下达
    public static List<wmientity>    setSAPOrderRel(List<wmientity> inpara) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {

            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_RELEASE_AUFNR");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
            JCoTable IT_TABLE = function.getTableParameterList().getTable("IT_TABLE");
            int i =0;
            for(wmientity t: inpara ){
                JexlEngine jexl = new JexlBuilder().create();
                // 2.做一个jexlContext并把它放入其中, MapConext类clear方法可以清空set过的值
                JexlContext jc = new MapContext();
                // 3.设置变量的值,这个值可以在执行的表达式中调用
                jc.set("t",t);
                t.getQuery01();
                IT_TABLE.insertRow(i);
                int j = 1;
                for(String s:CONSAPSAVETABLETOSAP.setSAPOrderRel){
                    try{
                        String method = "t.getQuery"+ StringUtils.leftPad(String.valueOf(j), 2,'0')+"()";
                        JexlExpression e = jexl.createExpression(method);
                        // 5.执行并返回结果
                        Object o = e.evaluate(jc);
                        IT_TABLE.setValue(s, o.toString());
                        j++;
                    }catch (Exception e){

                    }

                }
                i++;
            }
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
            JCoTable restable = function.getExportParameterList().getTable("ET_TABLE");reslit = getlistbyparandrable(restable,CONSAPSAVETABLE.getSAPStock);
            reslit = getlistbyparandrable(restable,CONSAPSAVETABLETOSAP.setSAPOrderRelreturn);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  reslit;
    }


    //    生产订单报工
    public static List<wmientity>    setSAPCo11n(List<wmientity> inpara) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {
            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_PP007");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
            JCoTable IT_TABLE = function.getImportParameterList().getStructure("IS_INPUT").getStructure("DATA").getTable("RDATA");
            int i =0;
            for(wmientity t: inpara ){
                JexlEngine jexl = new JexlBuilder().create();
                // 2.做一个jexlContext并把它放入其中, MapConext类clear方法可以清空set过的值
                JexlContext jc = new MapContext();
                // 3.设置变量的值,这个值可以在执行的表达式中调用
                jc.set("t",t);
                t.getQuery01();
                IT_TABLE.insertRow(i);
                int j = 1;
                for(String s:CONSAPSAVETABLETOSAP.setSAPCo11n){
                    try{
                        String method = "t.getQuery"+ StringUtils.leftPad(String.valueOf(j), 2,'0')+"()";
                        JexlExpression e = jexl.createExpression(method);
                        // 5.执行并返回结果
                        Object o = e.evaluate(jc);
                        IT_TABLE.setValue(s, o.toString());
                        j++;
                    }catch (Exception e){

                    }

                }
                i++;
            }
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
            JCoTable restable = function.getExportParameterList().getStructure("ES_OUTPUT").getStructure("DATA").getTable("PP_007");

             reslit = getlistbyparandrable(restable,CONSAPSAVETABLETOSAP.setSAPCo11nreturn);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  reslit;
    }

    //    生产订单发料
    public static List<wmientity>    setSAPmigo261(List<wmientity> inpara) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {
            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_PP111");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
            JCoTable IT_TABLE = function.getImportParameterList().getStructure("IS_INPUT").getStructure("DATA").getTable("RDATA");
            int i =0;
            for(wmientity t: inpara ){
                JexlEngine jexl = new JexlBuilder().create();
                // 2.做一个jexlContext并把它放入其中, MapConext类clear方法可以清空set过的值
                JexlContext jc = new MapContext();
                // 3.设置变量的值,这个值可以在执行的表达式中调用
                jc.set("t",t);
                t.getQuery01();
                IT_TABLE.insertRow(i);
                int j = 1;
                for(String s:CONSAPSAVETABLETOSAP.setSAPmigo261){
                    try{
                        String method = "t.getQuery"+ StringUtils.leftPad(String.valueOf(j), 2,'0')+"()";
                        JexlExpression e = jexl.createExpression(method);
                        // 5.执行并返回结果
                        Object o = e.evaluate(jc);
                        IT_TABLE.setValue(s, o.toString());
                        j++;
                    }catch (Exception e){

                    }

                }
                i++;
            }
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
            JCoTable restable = function.getExportParameterList().getStructure("ES_OUTPUT").getStructure("DATA").getTable("PP_009");

            reslit = getlistbyparandrable(restable,CONSAPSAVETABLETOSAP.setSAPmigo261return);

            JCoContext.end(destination);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  reslit;
    }

    //    生产订单入库
    public static List<wmientity>    setSAPmigo101(List<wmientity> inpara) {
        Map<String, Object> result = new HashMap<String, Object>();
        List<wmientity> reslit = new ArrayList<wmientity>();
        try {

            //获取连接
            JCoDestination destination = SAPConn.connect();
            //获取接口
            JCoFunction function = destination.getRepository().getFunction("ZZKMES_FM_PP103");
            //Import
            //参数
            //function.getImportParameterList().setValue("NO_MESSAGING", "");
            //结构
            JCoTable IT_TABLE = function.getImportParameterList().getStructure("IS_INPUT").getStructure("DATA").getTable("RDATA");
            int i =0;
            for(wmientity t: inpara ){
                JexlEngine jexl = new JexlBuilder().create();
                // 2.做一个jexlContext并把它放入其中, MapConext类clear方法可以清空set过的值
                JexlContext jc = new MapContext();
                // 3.设置变量的值,这个值可以在执行的表达式中调用
                jc.set("t",t);
                t.getQuery01();
                IT_TABLE.insertRow(i);
                int j = 1;
                for(String s:CONSAPSAVETABLETOSAP.setSAPmigo101){
                    try{
                        String method = "t.getQuery"+ StringUtils.leftPad(String.valueOf(j), 2,'0')+"()";
                        JexlExpression e = jexl.createExpression(method);
                        // 5.执行并返回结果
                        Object o = e.evaluate(jc);
                        IT_TABLE.setValue(s, o.toString());
                        j++;
                    }catch (Exception e){

                    }

                }
                i++;
            }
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
            JCoTable restable = function.getExportParameterList().getStructure("ES_OUTPUT").getStructure("DATA").getTable("PP_009");
            reslit = getlistbyparandrable(restable,CONSAPSAVETABLETOSAP.setSAPmigo101return);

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
}
