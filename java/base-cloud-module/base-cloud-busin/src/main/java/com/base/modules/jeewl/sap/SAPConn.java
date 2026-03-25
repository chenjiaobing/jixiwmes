package com.base.modules.jeewl.sap;

import com.sap.conn.jco.JCoDestination;
import com.sap.conn.jco.JCoDestinationManager;
import com.sap.conn.jco.JCoException;
import com.sap.conn.jco.ext.DestinationDataProvider;
import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Properties;

public class SAPConn {

    @Value("${base.rfc.host}")
    private static String host;
    @Value("${base.rfc.userid}")
    private static String userid;
    @Value("${base.rfc.password}")
    private static String password;
    @Value("${base.rfc.language}")
    private static String language;
    @Value("${base.rfc.system}")
    private static String system;
    @Value("${base.rfc.limits}")
    private static String limits;
    @Value("${base.rfc.capacity}")
    private static String capacity;

    private static final String ABAP_AS_POOLED = "ABAP_AS_WITH_POOL";
    static {
        Properties connectProperties = new Properties();
//        connectProperties.setProperty(DestinationDataProvider.JCO_ASHOST, host); //服务器
//        connectProperties.setProperty(DestinationDataProvider.JCO_SYSNR, system); //系统编号
//        connectProperties.setProperty(DestinationDataProvider.JCO_USER, userid); // SAP用户名
//        connectProperties.setProperty(DestinationDataProvider.JCO_PASSWD, password); // 密码
//        connectProperties.setProperty(DestinationDataProvider.JCO_LANG, language); // 登录语言:ZH ZF EN
//        connectProperties.setProperty(DestinationDataProvider.JCO_POOL_CAPACITY, capacity); // 最大连接数
//        connectProperties.setProperty(DestinationDataProvider.JCO_PEAK_LIMIT, limits); // 最大连接线程

        connectProperties.setProperty(DestinationDataProvider.JCO_ASHOST, "172.27.1.10"); //服务器
        connectProperties.setProperty(DestinationDataProvider.JCO_SYSNR, "02"); //系统编号
        connectProperties.setProperty(DestinationDataProvider.JCO_CLIENT, "100"); //SAP环境
        connectProperties.setProperty(DestinationDataProvider.JCO_USER, "xuan"); // SAP用户名
        connectProperties.setProperty(DestinationDataProvider.JCO_PASSWD, "xad-098"); // 密码
        connectProperties.setProperty(DestinationDataProvider.JCO_LANG, "DE"); // 登录语言:ZH ZF EN
        connectProperties.setProperty(DestinationDataProvider.JCO_POOL_CAPACITY, "30"); // 最大连接数
        connectProperties.setProperty(DestinationDataProvider.JCO_PEAK_LIMIT, "100"); // 最大连接线程
        createDataFile(ABAP_AS_POOLED,"jcoDestination",connectProperties);
    }

    /**
     * 创建SAP接口属性文件
     * @param name
     *             ABAP管道名称
     * @param suffix
     *             属性文件后缀
     * @param properties
     *             属性文件内容
     */

    private static void createDataFile(String name, String suffix, Properties properties) {
        // TODO Auto-generated method stub
        File cfg = new File(name + "." + suffix);
        if    (cfg.exists()) {
            cfg.deleteOnExit();
        }
        try {
            FileOutputStream fos = new FileOutputStream(cfg,false);
            properties.store(fos, "for test only!");
        } catch (Exception e) {
            // TODO: handle exception
//            System.out.println("Create Data file fault,error msg:" + e.toString());
            throw new RuntimeException("无法创建目标文件" + cfg.getName());
        }
    }

    public static JCoDestination connect() {
        JCoDestination destination = null;
        try {
            destination = JCoDestinationManager.getDestination(ABAP_AS_POOLED);
//            System.out.println(destination.getAttributes());
        } catch (JCoException e) {
            // TODO: handle exception
//            System.out.println("连接SAP失败，错误: " + e.toString());
        }
        return destination;
    }

}
