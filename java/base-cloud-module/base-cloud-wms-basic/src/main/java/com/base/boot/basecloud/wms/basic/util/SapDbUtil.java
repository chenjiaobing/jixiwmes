package com.base.boot.basecloud.wms.basic.util;


import com.base.boot.basecloud.wms.basic.entity.BaseData;
import org.apache.commons.lang3.StringUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SapDbUtil {

    public static Connection getConnection(){
        Connection conn=null;
        try {
            String url="jdbc:sqlserver://202.98.56.35:11433;SelectMethod=cursor;DatabaseName=SAPDXDB;encrypt=false;trustServerCertificate=true";
            String user="SPS_USER";
            String password="spsuser20181008";
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");//加载数据驱动
            conn = DriverManager.getConnection(url, user, password);// 连接数据库
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            System.out.println("加载数据库驱动失败");
        }catch(Exception e){
            e.printStackTrace();
            System.out.println("连接数据库失败");
        }
        return conn;
    }
    //弃用
    public static List<BaseData> getMesPlan(String query01, String query02){
        List<BaseData> retList= new ArrayList<>();
        PreparedStatement pstmt2 = null;
        ResultSet rs = null;
        Connection conn = null;
        String sql="SELECT ID, PLAN_SEQUENCE, MESPLAN_CODE, VSN, PLAN_QUANTITY, PLINE_CODE, SHIFT_CODE,[CREATE TIME],\n" +
                "IsRead,\n" +
                "ReadTime \n" +
                "FROM\n" +
                "\tMESPLAN_SPS WHERE 1=1 and VSN like 'RD%' ";

        if (StringUtils.isNotBlank(query02)){
            sql+=" and id > '"+query02+"' ";
            query01 = "0";
        }

        if ("1".equals(query01)){
            sql+=" and datediff(day, [CREATE TIME],getdate())=0 ";
        }
        try {
            conn = SapDbUtil.getConnection();
            pstmt2 = conn.prepareStatement(sql);
//            if(!StringUtils.isEmpty(para)){
//                pstmt2.setString(1, para);
//            }
            rs = pstmt2.executeQuery();
            List<Map<String, Map<String, String>>> resultout = new ArrayList<>();
            resultout = SapDbUtil.processResulttoMap(rs);
            retList = SapDbUtil.processMaptoList(resultout,"PLAN");
            return retList;

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                if (pstmt2 != null) {
                    pstmt2.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static void main(String[] args) {
        List<BaseData> bom = getBom("0");
        for (BaseData baseData : bom) {
            System.out.println(baseData);
        }
    }

    public static List<BaseData> getBom(String query01){
        List<BaseData> retList= new ArrayList<>();
        PreparedStatement pstmt2 = null;
        ResultSet rs = null;
        Connection conn = null;
        String sql="SELECT\n" +
                "\ttop 10\n" +
                "\tfactory,\n" +
                "\tVSNID,\n" +
                "\tMATNR,\n" +
                "\tSTLAN,\n" +
                "\tIDNRK,\n" +
                "\tMENGE,\n" +
                "\tMEINS,\n" +
                "\tYJYID,\n" +
                "\tOPERA,\n" +
                "\tYJYOPERATBIT,\n" +
                "\tYJYACCDATE,\n" +
                "\tYJYNEWID,\n" +
                "\tYJYPCNEWID \n" +
                "FROM\n" +
                "\tT_BOM WHERE 1=1  ";
        if ("1".equals(query01)){
            sql+="and datediff(day, YJYACCDATE,getdate())=0";
        }
        try {
            conn = SapDbUtil.getConnection();
            pstmt2 = conn.prepareStatement(sql);
//            if(!StringUtils.isEmpty(para)){
//                pstmt2.setString(1, para);
//            }
            rs = pstmt2.executeQuery();
            List<Map<String, Map<String, String>>> resultout = new ArrayList<>();
            resultout = SapDbUtil.processResulttoMap(rs);
            retList = SapDbUtil.processMaptoList(resultout,"BOM");
            return retList;

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                if (pstmt2 != null) {
                    pstmt2.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    private static List<Map<String, Map<String, String>>> processResulttoMap(ResultSet rs) throws Exception {
        List<Map<String, Map<String, String>>> result = new ArrayList<>();
        if (rs.next()) {
            ResultSetMetaData rsmd = rs.getMetaData();
            int colNum = rsmd.getColumnCount();
            do {
                Map<String, Map<String, String>> maprow = new HashMap<String, Map<String, String>>();
                Map<String, String> map = new HashMap<String, String>();
                for (int i = 1; i <= colNum; i++) {
                    map.put(Integer.toString(i), rs.getString(i));
                }
                maprow.put("0", map);
                result.add(maprow);
            } while (rs.next());
        }
        return result;
    }

    public static List<BaseData> processMaptoList(List<Map<String, Map<String, String>>> result, String type) {
        List<BaseData> listres = new ArrayList<>();
        for (int i = 0; i < result.size(); i++) {
            BaseData wmientity = new BaseData();
            Map<String, Map<String, String>> mapall = result.get(i);
            wmientity.setFxjx1(mapall.get("0").get("1"));
            wmientity.setFxjx2(mapall.get("0").get("2"));
            wmientity.setFxjx3(mapall.get("0").get("3"));
            wmientity.setFxjx4(mapall.get("0").get("4"));
            try {
                wmientity.setFxjx5(mapall.get("0").get("5"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx6(mapall.get("0").get("6"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx7(mapall.get("0").get("7"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx8(mapall.get("0").get("8"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx9(mapall.get("0").get("9"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx10(mapall.get("0").get("10"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx11(mapall.get("0").get("11"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx12(mapall.get("0").get("12"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx13(mapall.get("0").get("13"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx14(mapall.get("0").get("14"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx15(mapall.get("0").get("15"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx16(mapall.get("0").get("16"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx17(mapall.get("0").get("17"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx18(mapall.get("0").get("18"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx19(mapall.get("0").get("19"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx20(mapall.get("0").get("20"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx21(mapall.get("0").get("21"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx22(mapall.get("0").get("22"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx23(mapall.get("0").get("23"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx24(mapall.get("0").get("24"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx25(mapall.get("0").get("25"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx26(mapall.get("0").get("26"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx27(mapall.get("0").get("27"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx28(mapall.get("0").get("28"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx29(mapall.get("0").get("29"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx30(mapall.get("0").get("30"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx31(mapall.get("0").get("31"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx32(mapall.get("0").get("32"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx33(mapall.get("0").get("33"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                wmientity.setFxjx34(mapall.get("0").get("34"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            wmientity.setType(type);
            wmientity.setTenantId("");
            listres.add(wmientity);
        }
        return listres;
    }


}
