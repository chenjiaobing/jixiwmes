package com.base.modules.wms.sps.util;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.sps.entity.*;
import com.base.modules.wms.sps.service.*;
import com.base.modules.wms.util.WmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Component
@Slf4j
public class SpsToAgvUtil {

    @Value("${sps.agv.agvUrl}")
    private String agvUrl;
    @Value("${sps.agv.bindingProd}")
    private String bindingProd;
    @Value("${sps.agv.releaseAGV}")
    private String releaseAGV;
    @Value("${sps.agv.agvTask}")
    private String agvTask;
    @Value("${sps.agv.mesToAGVTask}")
    private String mesToAGVTask;

    @Autowired
    private ISpsMessageService spsMessageService;
    @Autowired
    private ISpsDeviceService spsDeviceService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ISysDictService sysDictService;
    ExecutorService executor = Executors.newFixedThreadPool(20);

    /**
     * sps请求小车接口
     * @param message 请求内容
     * @return
     */
    public String spsToAgvPost(SpsMessage message){
        JSONObject json = JSONObject.parseObject(JSONObject.toJSONString(message));
        json.put("time", DateUtils.date2Str(new Date(),DateUtils.datetimeFormat.get()));
        String result;
        try {
            result = HttpUtil.post(getAgvUrl(agvUrl,message.getInterfacePath()),json.toJSONString());
        } catch (Exception e) {
            result = "{\"message\": \""+e.getMessage()+"\", \"code\": 500, \"count\": 0,\"data\": null}";
        }
        message.setJsonResutl(result);
        message.setJsonContent(json.toJSONString());
        spsMessageService.save(message);
        return result;
    }

    /**
     * AGV绑定产品接口
     * @param agvCode
     * @param productCode
     * @param productType
     * @param bindingType
     * @return
     */
    public String postBindingProd(int agvCode,String productCode,int productType,int bindingType){
        JSONObject json = new JSONObject();
        json.put("agvCode",agvCode);
        json.put("productCode",productCode);
        json.put("productType",productType);
        json.put("bindingType",bindingType);
        json.put("time", DateUtils.date2Str(new Date(),DateUtils.datetimeFormat.get()));
        String result;
        try {
            result = HttpUtil.post(getAgvUrl(agvUrl,bindingProd),json.toJSONString());
        } catch (Exception e) {
            result = "{\"message\": \""+e.getMessage()+"\", \"code\": 500, \"count\": 0,\"data\": null}";
        }
        saveMessage(JSON.parseObject(result),bindingProd,json);
        return result;
    }

    /**
     * AGV放行接口
     * @param agvCode
     * @param releaseType
     * @param targetstation
     * @return
     */
    public String postReleaseAGV(int agvCode,int releaseType,String targetstation){
        JSONObject json = new JSONObject();
        json.put("agvCode",agvCode);
        json.put("releaseType",releaseType);
        json.put("targetstation",targetstation);
        json.put("time", DateUtils.date2Str(new Date(),DateUtils.datetimeFormat.get()));
        String result = "{}";
        try {
            result = HttpUtil.post(getAgvUrl(agvUrl,releaseAGV),json.toJSONString());
        } catch (Exception e) {
            result = "{\"message\": \""+e.getMessage()+"\", \"code\": 500, \"count\": 0,\"data\": null}";
        }
        saveMessage(JSON.parseObject(result),releaseAGV,json);
        return result;
    }


    /**
     * AGV上下料车接口
     * @param taskCode
     * @param mainTaskType
     * @param taskLine
     * @param spareField1 备用
     * @param spareField2 备用
     * @param spareField3 备用
     * @param spareField4 备用
     * @return
     */
    public String postMesToAGVTask(String taskCode,String mainTaskType,int taskLine,int spareField1,int spareField2,String spareField3,String spareField4){
        JSONObject json = new JSONObject();
        json.put("TaskCode",taskCode);
        json.put("MainTaskType",mainTaskType);
        json.put("TaskLine",taskLine);
        json.put("time", DateUtils.date2Str(new Date(),DateUtils.datetimeFormat.get()));
        json.put("spareField1",spareField1);
        json.put("spareField2",spareField2);
        json.put("spareField3",spareField3);
        json.put("spareField4",spareField4);
        String result;
        try {
            result = HttpUtil.post(getAgvUrl(agvUrl,mesToAGVTask),json.toJSONString());
        } catch (Exception e) {
            result = "{\"message\": \""+e.getMessage()+"\", \"code\": 500, \"count\": 0,\"data\": null}";
        }
        saveMessage(JSON.parseObject(result),mesToAGVTask,json);
        return result;
    }

    /**
     * AGV上下料车接口
     * @param taskCode
     * @param mainTaskType
     * @param taskLine
     * @return
     */
    public String postMesToAGVTask(String taskCode,String mainTaskType,int taskLine){
        JSONObject json = new JSONObject();
        json.put("TaskCode",taskCode);
        json.put("MainTaskType",mainTaskType);
        json.put("TaskLine",taskLine);
        json.put("time", DateUtils.date2Str(new Date(),DateUtils.datetimeFormat.get()));
        String result;
        try {
            result = HttpUtil.post(getAgvUrl(agvUrl, mesToAGVTask), json.toJSONString());
        } catch (Exception e) {
            result = "{\"message\": \""+e.getMessage()+"\", \"code\": 500, \"count\": 0,\"data\": null}";
        }
        saveMessage(JSON.parseObject(result),mesToAGVTask,json);
        return result;
    }

    public void saveMessage(JSONObject result,String method,JSONObject content){
        String strResult = result.toJSONString();
        Class<SpsMessage> clzss = SpsMessage.class;
        SpsMessage message = null;
        try {
            message = clzss.newInstance();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (message != null) {
            for (String s : content.keySet()) {
                String fieldName = StringUtils.uncapitalize(s);

                Field field = null;
                try {
                    field = clzss.getDeclaredField(fieldName);
                    boolean accessible = field.isAccessible();
                    if (!accessible){
                        field.setAccessible(true);
                        field.set(message,content.get(s)+"");
                        field.setAccessible(accessible);
                    }else{
                        field.set(message,content.get(s)+"");
                    }
                } catch (Exception e) {

                }
            }
            message.setIsSuccess(result.getInteger("code"));
            message.setInterfacePath(method);
            message.setJsonContent(content.toJSONString());
            message.setJsonResutl(strResult);
            spsMessageService.save(message);
        }
    }
    public void sendCmd(Map<String,Map<String,List<String>>> map2){
        for (Map.Entry<String, Map<String, List<String>>> entry : map2.entrySet()) {
            Map<String, List<String>> listMap = entry.getValue();
            for (Map.Entry<String, List<String>> listEntry : listMap.entrySet()) {
                List<String> value = listEntry.getValue();
                for (String cmd : value) {
                    String redisKeyPre = CommonConstant.SPS_MSP_ML_IN + listEntry.getKey();
                    String key = redisKeyPre + getCount(redisKeyPre);
                    sendtogateWay(listEntry.getKey(),key,cmd);
                }
            }
        }
    }

    // 点亮编号，点亮状态，显示数据：物料名称 物料编号 库存数量 目标盛具名称 目标盛具编号 拣货数量
    public void postMsp(SpsDevice device ,Map<String,String> mapParam,Map<String,Map<String,List<String>>> map2){
        Map<String, List<String>> ldmap = map2.get("ld");
        if (ldmap == null) {
            ldmap = new HashMap<>();
            map2.put("ld",ldmap);
        }
        List<String> ld = ldmap.get(device.getWgIp());
        if (ld == null) {
            ld = new ArrayList<>();
            ldmap.put(device.getWgIp(),ld);
        }
        ldmap.put("ld",ld);
        String isOFF = mapParam.remove("isOFF");
        String isBut = mapParam.remove("isBut");
        String taskId = device.getAttr4();
        // KEY
        String wgIp = device.getWgIp();
        String redisKeyPre = CommonConstant.SPS_MSP_ML_IN + wgIp;
        // VALUE
        String onLight = device.getOnLight();
        String bqId = device.getBqId();
        String valueLight = CommonConstant.SPS_MSP_ML_31+bqId+onLight; // 亮灯
        String valueMd = CommonConstant.SPS_MSP_ML_31+bqId+CommonConstant.SPS_MSP_ML_MD; // 灭灯
        String valueQp = CommonConstant.SPS_MSP_ML_31+bqId+CommonConstant.SPS_MSP_ML_QP; // 清屏
        // 先清屏
        String redisKey = "";
        // 亮灯
        if ("true".equals(isOFF)){
            redisKey = redisKeyPre + getCount(redisKeyPre);
//            redisUtil.set(redisKey,valueLight); // 亮灯
            //发送数据 替换
//            String msg = sendtogateWay(wgIp,redisKey,valueLight);
            saveMspMessage(redisKey,valueLight,taskId,device.getProdNo(),"");
            ld.add(valueLight);
        }else if ("false".equals(isOFF)){
            // 灭灯
            redisKey = redisKeyPre + getCount(redisKeyPre);
//            redisUtil.set(redisKey,valueMd);
            // 按键灭灯的情况下不在发送灭灯命令
            if (!"1".equals(isBut)) {
//                String msg = sendtogateWay(wgIp,redisKey,valueMd);
                saveMspMessage(redisKey,valueMd,taskId,device.getProdNo(),"");
            }
            ld.add(valueMd);
        }
        if (!mapParam.isEmpty()) {
            setRedisCont(device,mapParam,map2);
        }
    }

    public String sendtogateWay(String gateWay,String data01,String data02){
        String Url = sysDictService.queryDictTextByKey("gateWayUrl", gateWay);
        if(StringUtil.isNotEmpty(Url)){
            Uwmsdata uwmsdata = new Uwmsdata();
            uwmsdata.setData01(data01);
            uwmsdata.setData02(data02);
            try {
                log.info("亮灯命令已发送==》"+data01);
                uwmsUtil.senddata(Url,uwmsdata);
            } catch (Exception e) {
                String msg = "MSP远程接口错误！"+e.getMessage();
                log.info(msg);
                return msg;
            }
        }
        return "";
    }
    // 点亮编号，点亮状态，显示数据：物料名称 物料编号 库存数量 目标盛具名称 目标盛具编号 拣货数量
    public void postMsp(SpsDevice device,String type){
        // KEY
        String wgIp = device.getWgIp();
        String redisKeyPre = CommonConstant.SPS_MSP_ML_IN + wgIp;
        String bqId = device.getBqId();
        String valuecq = null; // 重启
        if ("cq".equals(type)) {
            // VALUE
            valuecq = CommonConstant.SPS_MSP_ML_31+bqId+CommonConstant.SPS_MSP_ML_CQ;
            device.setAttr3("1");
            spsDeviceService.updateById(device);
        }
        if ("qp".equals(type)){
            valuecq = CommonConstant.SPS_MSP_ML_31+bqId+CommonConstant.SPS_MSP_ML_QP;
            device.setAttr2("1");
            spsDeviceService.updateById(device);
        }
        if ("glzd".equals(type)){

            String textByCode = sysDictService.getTextByCode("sps_msp_cmd", "glzd");
            String[] split = textByCode.split(",");
            for (String s : split) {
                String redisKey = redisKeyPre + getCount(redisKeyPre);
                valuecq = s;
                String msg = sendtogateWay(wgIp,redisKey,valuecq);
            }

        }else{
            String redisKey = redisKeyPre + getCount(redisKeyPre);
//        redisUtil.set(redisKey,valuecq);
            //发送数据 替换
            String msg = sendtogateWay(wgIp,redisKey,valuecq);
            saveMspMessage(redisKey,valuecq,device.getAttr4(),device.getProdNo(),msg);
        }



    }

    /**
     * 保存墨水屏调用记录
     * @param redisKey
     * @param valueQp
     */
    private void saveMspMessage(String redisKey,String valueQp,String taskId,String proNo,String msg){
        SpsMessage message = new SpsMessage();
        message.setIsSuccess(200);
        message.setInterfacePath("MSPCMD");
        message.setJsonContent(valueQp);
        message.setJsonResutl(msg);
        message.setAttr5(taskId);
        message.setAgvCode(proNo);
        message.setTaskCode(redisKey);
        spsMessageService.save(message);
    }

    private void setRedisCont(SpsDevice device ,Map<String,String> mapParam,Map<String,Map<String,List<String>>> map2){
        Map<String, List<String>> xs = map2.get("xs");
        if (xs == null) {
            xs = new HashMap<>();
            map2.put("xs",xs);
        }
        List<String> list1 = xs.get(device.getWgIp());
        if (list1 == null) {
            list1 = new ArrayList<>();
            xs.put(device.getWgIp(),list1);
        }
        Class<SpsDevice> aClass = SpsDevice.class;
        String wgIp = device.getWgIp();
        String redisKeyPre = CommonConstant.SPS_MSP_ML_IN + wgIp;
        String redisKey = "";

        HashMap<String, String> map = new HashMap<>();
        StringBuilder value = new StringBuilder(CommonConstant.SPS_MSP_ML_35 + device.getBqId()); // 前缀
        for (String key : mapParam.keySet()) {
            // 每行内容
            Field[] fields = aClass.getDeclaredFields();
            List<String> list = Arrays.stream(fields).map(Field::getName).collect(Collectors.toList());
            String content = mapParam.get(key);
            List<Map<String, String>> listStr = StringUtil.subByZH(content);


            if (list.contains(key)){
                int xzb = 75;
                int xzbz = 0;
                int yzb = 0;
                int xzb1 = 0;
                String yzbStr = WmsUtil.setBean("device", device, key) ; // Yzb

                if (StringUtils.isNotBlank(yzbStr)){
                    yzb = Integer.parseInt(yzbStr);
                }

                for (Map<String, String> countMap : listStr) {
                    for (String s : countMap.keySet()) {
                        boolean flag = false;
                        String str = countMap.get(s);
                        if (str.startsWith("{") && str.lastIndexOf("}") != -1){
                            str = str.substring(1,str.length()-1);
                            str = String.format("%-13s", str);
                            str = str.replaceAll(" ",".");
                            flag = true;
                        }
                        if (str.startsWith("[") && str.lastIndexOf("]") != -1){
                            str = str.substring(1,str.length()-1);
                            flag = true;
                        }
                        String code = null;
                        if (flag) {
                            code = StringUtil.get16Code(str, "ASCII");
                        }else{
                            code = StringUtil.get16Code(str, "GB2312");
                        }
                        int len = code.length() / 2;

                        String lengStr = String.format("%04x",len);

                        if ("zh".equals(s)){
                            // 这里用中文
                            value.append(CommonConstant.SPS_MSP_ML_XS_TYPE01); // 拼接命令
                            if ("lineCont3".equals(key)) {
                                value.append(String.format("%04x",xzb1)); // X坐标
                            }else{
                                value.append(String.format("%04x",xzbz)); // X坐标
                            }
                            value.append(String.format("%04x",yzb+8)); // Y坐标
                            value.append(CommonConstant.SPS_MSP_ML_ZZFF); // 拼接命令
                            value.append(lengStr); // 数据长度

                            value.append(code); // 拼接数据
                            xzb1 += str.length()*CommonConstant.SPS_MSP_ML_ZZJG;
                        }else{
                            // 这里用ASC字符
                            value.append(CommonConstant.SPS_MSP_ML_XS_TYPE01); // 拼接命令
                            if ("lineCont3".equals(key)) {
                                value.append(String.format("%04x",xzb1)); // X坐标
                            }else{
                                value.append(String.format("%04x",xzb)); // X坐标
                            }
                            if (flag){
                                value.append(String.format("%04x",yzb-8)); // Y坐标
                                value.append(CommonConstant.SPS_MSP_ML_ENFF08); // 拼接命令
                            }else{
                                value.append(CommonConstant.SPS_MSP_ML_ENFF06); // 拼接命令
                            }
                            value.append(lengStr); // 数据长度
                            value.append(code); // 拼接数据
                            xzb1 += str.length()*CommonConstant.SPS_MSP_ML_ZZJG;
                        }
                    }
                }
            }
        }
        redisKey = redisKeyPre + getCount(redisKeyPre);
        map.put(redisKey,value.toString());
//        redisUtil.setMulti(map);
//        String msg = sendtogateWay(wgIp,redisKey,value.toString());
        saveMspMessage(redisKey,value.toString(),device.getAttr4(),device.getProdNo(),"");
        list1.add(value.toString());
    }


    /**
     * 局部刷新
     * @param device
     * @param mapParam
     * @param map2
     */
    private void setRedisCont1(SpsDevice device ,Map<String,String> mapParam,Map<String,Map<String,List<String>>> map2){
        Map<String, List<String>> xs = map2.get("xs");
        if (xs == null) {
            xs = new HashMap<>();
            map2.put("xs",xs);
        }
        List<String> list1 = xs.get(device.getWgIp());
        if (list1 == null) {
            list1 = new ArrayList<>();
            xs.put(device.getWgIp(),list1);
        }
        Class<SpsDevice> aClass = SpsDevice.class;
        String wgIp = device.getWgIp();
        String redisKeyPre = CommonConstant.SPS_MSP_ML_IN + wgIp;
        String redisKey = "";

        HashMap<String, String> map = new HashMap<>();
        StringBuilder value = new StringBuilder(CommonConstant.SPS_MSP_ML_35 + device.getBqId()); // 前缀
        for (String key : mapParam.keySet()) {
            // 每行内容
            Field[] fields = aClass.getDeclaredFields();
            List<String> list = Arrays.stream(fields).map(Field::getName).collect(Collectors.toList());
            String content = mapParam.get(key);
            List<Map<String, String>> listStr = StringUtil.subByZH(content);


            if (list.contains(key)){
                int xzb = 75;
                int xzbz = 0;
                int yzb = 0;
                int xzb1 = 0;
                String yzbStr = WmsUtil.setBean("device", device, key) ; // Yzb

                if (StringUtils.isNotBlank(yzbStr)){
                    yzb = Integer.parseInt(yzbStr);
                }

                for (Map<String, String> countMap : listStr) {
                    for (String s : countMap.keySet()) {
                        boolean flag = false;
                        String str = countMap.get(s);
                        if (str.startsWith("{") && str.lastIndexOf("}") != -1){
                            str = str.substring(1,str.length()-1);
                            str = String.format("%-13s", str);
                            str = str.replaceAll(" ",".");
                            flag = true;
                        }
                        if (str.startsWith("[") && str.lastIndexOf("]") != -1){
                            str = str.substring(1,str.length()-1);
                            flag = true;
                        }
                        String code = null;
                        if (flag) {
                            code = StringUtil.get16Code(str, "ASCII");
                        }else{
                            code = StringUtil.get16Code(str, "GB2312");
                        }
                        int len = code.length() / 2;

                        String lengStr = String.format("%04x",len);

                        if ("zh".equals(s)){
                            // 这里用中文
                            value.append(CommonConstant.SPS_MSP_ML_XS_TYPE01); // 拼接命令
                            if ("lineCont3".equals(key)) {
                                value.append(String.format("%04x",xzb1)); // X坐标
                            }else{
                                value.append(String.format("%04x",xzbz)); // X坐标
                            }
                            value.append(String.format("%04x",yzb+8)); // Y坐标
                            value.append(CommonConstant.SPS_MSP_ML_ZZFF); // 拼接命令
                            value.append(lengStr); // 数据长度

                            value.append(code); // 拼接数据
                            xzb1 += str.length()*CommonConstant.SPS_MSP_ML_ZZJG;
                        }else{
                            // 这里用ASC字符
                            value.append(CommonConstant.SPS_MSP_ML_XS_TYPE01); // 拼接命令
                            if ("lineCont3".equals(key)) {
                                value.append(String.format("%04x",xzb1)); // X坐标
                            }else{
                                value.append(String.format("%04x",xzb)); // X坐标
                            }
                            if (flag){
                                value.append(String.format("%04x",yzb-8)); // Y坐标
                                value.append(CommonConstant.SPS_MSP_ML_ENFF08); // 拼接命令
                            }else{
                                value.append(CommonConstant.SPS_MSP_ML_ENFF06); // 拼接命令
                            }
                            value.append(lengStr); // 数据长度
                            value.append(code); // 拼接数据
                            xzb1 += str.length()*CommonConstant.SPS_MSP_ML_ZZJG;
                        }
                    }
                }
            }
        }
        redisKey = redisKeyPre + getCount(redisKeyPre);
        map.put(redisKey,value.toString());
        saveMspMessage(redisKey,value.toString(),device.getAttr4(),device.getProdNo(),"");
        list1.add(value.toString());
    }

    private String getCount(String redisKeyPre){
        int count = 1;
        if (redisUtil.hasKey(CommonConstant.SPS_REDIS_KEY_NUM)){
            Object o = redisUtil.get(CommonConstant.SPS_REDIS_KEY_NUM);
            if (o != null) {
                int i = Integer.parseInt(o.toString());
                count = ++i;
                redisUtil.set(CommonConstant.SPS_REDIS_KEY_NUM,count,CommonConstant.REDIS_TIME_SECONDS_20);
            }else{
                redisUtil.set(CommonConstant.SPS_REDIS_KEY_NUM,count,CommonConstant.REDIS_TIME_SECONDS_20);
            }
        }else{
            // 墨水瓶的key保存20小时；
            redisUtil.set(CommonConstant.SPS_REDIS_KEY_NUM,count,CommonConstant.REDIS_TIME_SECONDS_20);
        }

        return String.format("%08d", count);
    }


    private String getAgvUrl(String agvUrl,String method){
        return agvUrl+method;
    }

    public void getDevicMspStatus(SpsDevice device) {
        String wgIp = device.getWgIp();
        String redisKeyPre = CommonConstant.SPS_MSP_ML_IN + wgIp;


        String redisKeyStatus = device.getRedisKey();

        // 拿到设备存的上一次查询的key不为空的话就去redis中取出来
        if (StringUtils.isNotBlank(redisKeyStatus)){
            String result = null;
            try {
                result = (String) redisUtil.get(redisKeyStatus);
            } catch (Exception e) {
            }
            // 解析状态是否正常
            int code = StringUtil.parseMSPML(result);
            // 保存到设备状态
            device.setIsOnline(code);
            // 删除key
            redisUtil.del(redisKeyStatus);
        }

        // 查询
        String redisKey = redisKeyPre + getCount(redisKeyPre); // 查询的key
        String mlContent = "";

        if (CommonConstant.SPS_DEVICE_TYPE_GATEWAY.equals(device.getDeviceType())){

            mlContent = CommonConstant.SPS_MSP_ML_CX_00+device.getBqId()+CommonConstant.SPS_MSP_ML_XS_TYPE09;   // 执行的命令

        }else if (CommonConstant.SPS_DEVICE_TYPE_MSP.equals(device.getDeviceType())){

            mlContent = CommonConstant.SPS_MSP_ML_CX_01+device.getBqId()+CommonConstant.SPS_MSP_ML_XS_TYPE09;   // 执行的命令

        }
        redisUtil.set(redisKey,mlContent); // 执行命令

        String mspStatusPer = CommonConstant.SPS_MSP_ML_MSP_STATUS + redisKey;   // 墨水屏状态的key

        // 保存查询状态的key
        device.setRedisKey(mspStatusPer);
        spsDeviceService.updateById(device);
    }
}
