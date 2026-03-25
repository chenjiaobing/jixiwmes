package com.base.modules.wms.util;

import com.alibaba.druid.util.StringUtils;
import com.base.modules.wms.print.entity.DayinEntity;

import java.lang.reflect.Method;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class dbUtil {
    public static Connection getConnection(){
        Connection conn=null;
        try {
            String url="jdbc:sqlserver://localhost:1433;SelectMethod=cursor;DatabaseName=scm";
            String user="lee";
            String password="123456";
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
    public static List<DayinEntity> getbysql(String sql, String para, int i) {
        List<DayinEntity> reslit = new ArrayList<DayinEntity>();
        PreparedStatement pstmt2 = null;
        ResultSet rs = null;
        Connection conn = null;
        try {
            conn = dbUtil.getConnection();
            pstmt2 = conn.prepareStatement(sql);
            if(!StringUtils.isEmpty(para)){
                pstmt2.setString(1, para);
            }
            rs = pstmt2.executeQuery();

            while (rs.next()){
                DayinEntity t = new DayinEntity();
                try {
                    Class cl = Class.forName("com.base.modules.wms.print.entity.DayinEntity");//反射得到类
                    Object obj = cl.newInstance();//新建一个实例
                    int ilen = i;
                    for(int k =1;k<=ilen;k++){
                        try{
                            String methodstr = "setQuery"+k;
                            Method method = cl.getMethod(methodstr,String.class);
                            method.invoke(obj,rs.getString(k));
                        }catch (Exception e){
                        }
                    }
                    t = (DayinEntity) obj;
                    reslit.add(t);
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
            return reslit;

        } catch (SQLException e) {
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

}
