package com.base.modules.jeewl.sap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class SAPTest2 {
    public static void main(String[] args) throws Exception {
//        String url ="D:\\ruoyi\\uploadPath\\2021\\11\\28\\4900349814.png";
//        String url ="D:\\ruoyi\\uploadPath\\2021\\11\\28\\5000355807.png";
//        String url ="D:\\aaa\\71.png";
//        String codecontent = QRcodeUtil.deEncodeByPath(url);
//        String decode = QrCodeUtil.decode(new File(url));
//        System.out.println(decode);
//        HttpUtil.get()

//        JavaMailSenderImpl javaMailSender = new JavaMailSenderImpl();
//        javaMailSender.setHost("smtp.163.com");
//        javaMailSender.setPort(587);
//        javaMailSender.setUsername("erzhongxmu2021@163.com");
//        javaMailSender.setPassword("CVRPNITDLJFHLJRN");
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setFrom("erzhongxmu2021@163.com");
//        message.setTo("290813851@qq.com");
//        message.setSubject("1");
//        message.setText("mailDto.getMessage()");
//        javaMailSender.send(message);
//        String codecontent = QRcodeUtil.decode("D:\\1.png");
//        System.out.println(Math.round(Math.random()*9999));
//        Map<String, Object> result = new HashMap<String, Object>();
//        HashMap<String,List<wmientity>> hashMap = new HashMap<>();
//        try {
//
//            //获取连接
//            JCoDestination destination = SAPConn.connect();
//            //获取接口
//            JCoFunction function = destination.getRepository().getFunction("Z_BAPI_CK13N_GET");
//            //结构
//            function.getImportParameterList().setValue("BUDAT","20200101");
//            //执行函数
//            JCoContext.begin(destination);
//            function.execute(destination);
//            //Export
//            //结构
//            //JCoStructure returnStructure = function.getExportParameterList().getStructure("RETURN");
//            //if (returnStructure.getString("TYPE").equals("E")){
//            //System.out.print(returnStructure.getString("MESSAGE"));
//            //}
//            //表
//
//            JCoTable restable1 = function.getTableParameterList().getTable("IT_KEKO");
//            JCoTable restable2 = function.getTableParameterList().getTable("IT_MAKT");
//            JCoTable restable3 = function.getTableParameterList().getTable("IT_CKIS");
//            JCoTable restable4 = function.getTableParameterList().getTable("IT_CSKU");
//
//            for(int i=0;i<restable1.getNumRows();i++){
//                 try {
//                     restable1.setRow(i);
//                    System.out.println(restable1.getRecordMetaData().toString());
//                }catch (Exception e){
//                }
//            }
//
//            for(int i=0;i<restable2.getNumRows();i++){
//                try {
//                    restable2.setRow(i);
//                    System.out.println(restable2.getRecordMetaData().toString());
//                }catch (Exception e){
//                }
//            }
//            JCoContext.end(destination);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }


//        Calendar cal = Calendar.getInstance();
//
//        cal.setTime(new SimpleDateFormat("yyyy-MM-dd").parse(DateUtils.getDate("yyyy-MM-dd")));
//
//        int d = 0;
//        if(cal.get(Calendar.DAY_OF_WEEK)==1){
//            d = -6;
//        }else{
//            d = 2-cal.get(Calendar.DAY_OF_WEEK);
//        }
//        cal.add(Calendar.DAY_OF_WEEK, d);
//        //所在周开始日期
//        System.out.println(new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime()));
//        cal.add(Calendar.DAY_OF_WEEK, 6);
//        //所在周结束日期
//        System.out.println(new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime()));
        Socket clientSocket = null;
        String ip = "192.168.1.248";
        Integer port = 9100;
        try {
            try {
                clientSocket = new Socket(ip, port);
                DataOutputStream outToServer = new DataOutputStream(clientSocket.getOutputStream());

//                List<String> templates = getTemplate(printTemp.getTempData(),tList);
//                for (int i = templates.size() - 1; i >= 0; i--) {
//                    String template = templates.get(i);
//                    outToServer.writeUTF(template);
//                }


                outToServer.writeUTF("	^XA	");
                outToServer.writeUTF("	^CW1,E:Msung.TTF	");
                outToServer.writeUTF("	^SEE:GB18030.DAT^FS	");

                outToServer.writeUTF("	^CI26	");
                outToServer.writeUTF("	^FO50,50^A1N,20,20^FD客户订单号码 : {{orderNo}}^FS	");

                outToServer.writeUTF("	^XZ	");


//                outToServer.writeUTF("	^XA	");
//                outToServer.writeUTF("	^SEE:GB18030.DAT^FS	");
//                outToServer.writeUTF("	^CWJ,E:GBUNSG24.CPF	");
//                outToServer.writeUTF("	^CF0,40	");
//                outToServer.writeUTF("	^FO10,20^FD1000 Shipping 单 Lane^FS	");
//                outToServer.writeUTF("	^FO10,65^FDShelbyville TN 38102^FS	");
//                outToServer.writeUTF("	^FO10,105^FDUnited States (USA)^FS	");
//                outToServer.writeUTF("	^CFA,30	");
//                outToServer.writeUTF("	^FO10,165^FDJohn Doe^FS	");
//                outToServer.writeUTF("	^FO10,195^FD100 Main Street^FS	");
//                outToServer.writeUTF("	^FO10,225^FDSpringfield TN 39021^FS	");
//                outToServer.writeUTF("	^FO10,255^FDUnited States (USA)^FS	");
//                outToServer.writeUTF("	^CFA,15	");
//                outToServer.writeUTF("	 ^FT350,105^BQ2,2,10^A1N,10,10^FDTEST1^FS	");
//                outToServer.writeUTF("	^FO0,315^GB700,3,3^FS	");
//                outToServer.writeUTF("	^FO200,325^FDrebo^FS	");
//                outToServer.writeUTF("	^XZ	");

            } finally {
                if (clientSocket != null) {
                    clientSocket.close();
                }
            }
        } catch (IOException e1) {

        }

    }


}
