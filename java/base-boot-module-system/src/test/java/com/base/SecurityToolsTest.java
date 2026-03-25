package com.base;

import com.alibaba.fastjson.JSONObject;
import com.base.common.util.StringUtil;
import com.base.common.util.security.SecurityTools;
import com.base.common.util.security.entity.*;
import com.base.common.util.voice.voiceUtil;
import com.base.modules.wms.busi.entity.BdtState;
import com.base.modules.wms.busi.entity.BusiDayPlan;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.junit.Test;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.*;


public class SecurityToolsTest {
    @Test
    public void Test(){
//        MyKeyPair mkeyPair = SecurityTools.generateKeyPair();

//        JSONObject msg = new JSONObject();
//        msg.put("name", "党政辉");
//        msg.put("age", 50);
//        JSONObject identity = new JSONObject();
//        identity.put("type", "01");
//        identity.put("no", "210882165896524512");
//        msg.put("identity", identity);
//
//        // 签名加密部分
//        SecuritySignReq signReq = new SecuritySignReq();
//        // data为要加密的报文字符串
//        signReq.setData(msg.toString());
//        // 为rsa私钥
//        signReq.setPrikey(mkeyPair.getPriKey());
//        // 调用签名方法
//        SecuritySignResp sign = SecurityTools.sign(signReq);
//        // 打印出来加密数据
//        // signData为签名数据
//        // data为aes加密数据
//        // asekey为ras加密过的aeskey
//        System.out.println(JSONObject.toJSON(sign));
//
//        // 验签解密部分
//        SecurityReq req = new SecurityReq();
//        //对方传过来的数据一一对应
//        req.setAesKey(sign.getAesKey());
//        req.setData(sign.getData());
//        req.setSignData(sign.getSignData());
//        //我们的公钥
//        req.setPubKey(mkeyPair.getPubKey());
//        //验签方法调用
//        SecurityResp securityResp = SecurityTools.valid(req);
//        //解密报文data为解密报文
//        //sucess 为验签成功失败标志 true代码验签成功，false代表失败
//        System.out.println(JSONObject.toJSON(securityResp));
//String className = "com.base.modules.wms.busi.entity.BusiIm";
//        HashMap<String,String> titleMap = new HashMap<>();
//        String entityname = "";
//        try {
//            // 通过反射获取注解中的说明
//            Class<?> aClass = Class.forName(className);
//            ApiModel apiModel = aClass.getAnnotation(ApiModel.class);
//            entityname = apiModel.description();
//            Field[] fields = aClass.getDeclaredFields();
//            for (Field field : fields) {
//                boolean bool = field.isAnnotationPresent(ApiModelProperty.class);
//                if(bool){
//                    ApiModelProperty apiModelProperty = field.getAnnotation(ApiModelProperty.class);
//                    String name = field.getName();
//                    String fieldName = apiModelProperty.value();
//                    titleMap.put(name,fieldName);
//                    System.out.println(name+fieldName);
//                }
//
//            }
//        } catch (ClassNotFoundException e) {
//            e.printStackTrace();
//        }


            try {
                //创建客户端的Socket对象
                Socket socket = new Socket("192.168.1.123", 9100);

                //获取输出流，写数据
                OutputStream outputStream = socket.getOutputStream();
                String zhiling = "^XA~TA000~JSN^LT0^MNW^MTT^PON^PMN^LH0,0^JMA^PR6,6~SD15^JUS^LRN^CI0^RR6^RS8,,,3^XZ\n" +
                        "^XA\n" +
                        "^MMT\n" +
                        "^PW440\n" +
                        "^LL0264\n" +
                        "^LS0\n" +
                        "^BY2,3,60^FT96,184^BCN,,N,N\n" +
                        "^FD>:7N>5903185>61^FS\n" +
                        "^BY2,3,60^FT8,79^BCN,,N,N\n" +
                        "^FD>:LDP42A968N>5903235>69^FS\n" +
                        "^FT285,239^A@N,23,22,TT0003M_^FH\\^CI17^F8^FDDXK6410PKH^FS^CI0\n" +
                        "^FT164,207^A0N,23,24^FB111,1,0,C^FH\\^FD7N9031851^FS\n" +
                        "^FT75,112^A0N,34,33^FB288,1,0,C^FH\\^FDLDP42A968N9032359^FS\n" +
                        "^WVN\n" +
                        "^RFW,H,1,14,1^FD3000{query1=01}^FS\n" +
                        "^PQ1,0,1,Y^XZ";
                outputStream.write(zhiling.getBytes());

                //接收服务器的反馈
                InputStream inputStream = socket.getInputStream();
                byte[] bys = new byte[1024];
                int len = inputStream.read(bys);

                //释放资源
                socket.close();
            }catch (Exception e){
                e.printStackTrace();
            }




//        String s = "20号工位预警";
//        voiceUtil.textToSpeech(s);
    }

    public static void main(String[] args) {

    }
}
