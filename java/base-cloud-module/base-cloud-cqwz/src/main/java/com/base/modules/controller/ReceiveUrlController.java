package com.base.modules.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.util.StringUtil;
import com.base.modules.entity.*;
import com.base.modules.feign.CqwzFeign;
import com.base.modules.util.CQWZResult;
import com.base.modules.util.apiUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.base.modules.util.CQWZResult.SC_000;
import static com.base.modules.util.TypeConstantUtil.*;
import static com.base.modules.util.apiUtil.*;

@Api(tags = "获取数据")
@RestController
@RequestMapping("/cqwz/receive")
@Slf4j
public class ReceiveUrlController {
    //LMS浪潮
    private final static String LC_URL = "http://wlgk.cq.yc/gateway/lwm-server/anon/itfc/";

    //测试
    private final static String TEST_URL = "http://127.0.0.1:7777/test/";


    @Autowired
    private CqwzFeign cqwzFeign;

    @AutoLog(value = "4.3.1.物料信息接口")
    @ApiOperation(value = "4.3.1.物料信息接口", notes = "4.3.1.物料信息接口")
    @PostMapping(value = "/pushStoreIn2")
    public void pushStoreIn2(@RequestBody JSONObject jsonObject) throws Exception {
        CQWZResult<?> result = new CQWZResult<>();
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        //请求方法
        String url = LC_URL + "getItem";
        //仓库编码（必填）
        String whseId = pushStoreIn.getWHSE_ID();
        //卷烟编码（必填）
        String itemId = pushStoreIn.getITEM_ID();
        //参数
        JSONObject inJson = new JSONObject();
        inJson.put("WHSE_ID", whseId);
        inJson.put("ITEM_ID", itemId);

        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        //LMS浪潮
        String encodedJson = URLEncoder.encode(JSON.toJSONString(inJson), "UTF-8");
        String requestBodyLC = "?inJson=" + encodedJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;

        //发送请求，响应结果
        String responseResult = apiUtil.sendPostRequest2(url + requestBodyLC);
        System.out.println(responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            String datalineStr = parseObject.getString("DATASET");
            JSONArray parseArray = JSONArray.parseArray(datalineStr);
            //将JSONArray 转成 对应实体集合
            List<GoodsItem> list = parseArray.toJavaList(GoodsItem.class);
            // TODO 后续代码写在这  list 就是获取到的数据
            for (GoodsItem item : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("source", item);
                map.put("type", API_SPXX);
                //数据转换
                Result<?> result1 = cqwzFeign.convertEntity(map);
                log.info("4.3.1.物料信息接口：" + item.getITEM_ID() + JSON.toJSONString(result1));

            }
        }
    }


    @AutoLog(value = "4.3.1.物料信息接口")
    @ApiOperation(value = "4.3.1.物料信息接口", notes = "4.3.1.物料信息接口")
    @PostMapping(value = "/pushStoreIn")
    public Result<?> pushStoreIn(@RequestBody JSONObject jsonObject) throws Exception {
        CQWZResult<?> result = new CQWZResult<>();
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        //请求方法
        String url = LC_URL + "getItem";
        //仓库编码（必填）
        String whseId = pushStoreIn.getWHSE_ID();
        //卷烟编码（必填）
        String itemId = pushStoreIn.getITEM_ID();
        //参数
        JSONObject inJson = new JSONObject();
        inJson.put("WHSE_ID", whseId);
        inJson.put("ITEM_ID", itemId);

        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        if (StringUtil.isEmpty(md5Hash)) {
            return Result.error("MD5加密失败");
        }
        //LMS浪潮
        String encodedJson = URLEncoder.encode(JSON.toJSONString(inJson), "UTF-8");
        String requestBodyLC = "?inJson=" + encodedJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;

        //发送请求，响应结果
        String responseResult = apiUtil.sendPostRequest2(url + requestBodyLC);
        System.out.println(responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            String datalineStr = parseObject.getString("DATASET");
            JSONArray parseArray = JSONArray.parseArray(datalineStr);
            //将JSONArray 转成 对应实体集合
            List<GoodsItem> list = parseArray.toJavaList(GoodsItem.class);
            // TODO 后续代码写在这  list 就是获取到的数据
            for (GoodsItem item : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("source", item);
                map.put("type", API_SPXX);
                //数据转换
                Result<?> result1 = cqwzFeign.convertEntity(map);
                log.info("4.3.1.物料信息接口：" + item.getITEM_ID() + JSON.toJSONString(result1));

            }
            return Result.OK();
        } else {
            return Result.error(respCode, respMsg);
        }
    }

    @AutoLog(value = "4.3.2.零售户信息接口")
    @ApiOperation(value = "4.3.2.零售户信息接口", notes = "4.3.2.零售户信息接口")
    @PostMapping(value = "/getCust")
    public Result<?> getCust(@RequestBody JSONObject jsonObject) throws Exception {
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        CQWZResult<?> result = new CQWZResult<>();
        //请求方法
        String url = LC_URL + "getCust";
        //公司编码（必填）
        String comId = pushStoreIn.getCOM_ID();
        //物流中心编码（必填）
        String distCtId = pushStoreIn.getDIST_CT_ID();
        //参数
        JSONObject inJson = new JSONObject();
        inJson.put("COM_ID", comId);
        inJson.put("DIST_CT_ID", distCtId);

        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        if (StringUtil.isEmpty(md5Hash)) {
            return Result.error("MD5加密失败");
        }
        //LMS浪潮
        String encodedJson = URLEncoder.encode(JSON.toJSONString(inJson), "UTF-8");
        String requestBodyLC = "?inJson=" + encodedJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;

        System.out.println("请求路径：" + url + requestBodyLC);
        //发送请求，响应结果
//        String responseResult = apiUtil.sendPostRequest(url, JSON.toJSONString(requestBodyLC));
        String responseResult = apiUtil.sendPostRequest2(url + requestBodyLC);
        System.out.println(responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            String datalineStr = parseObject.getString("DATASET");
            JSONArray parseArray = JSONArray.parseArray(datalineStr);
            //将JSONArray 转成 对应实体集合
            List<Cust> list = parseArray.toJavaList(Cust.class);
            // TODO 后续代码写在这  list 就是获取到的数据
            for (Cust item : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("source", item);
                map.put("type", API_LSHXX);
                //数据转换
                Result<?> result1 = cqwzFeign.convertEntity(map);
                log.info("4.3.2.零售户信息接口：" + item.getCUST_ID() + JSON.toJSONString(result1));
            }
            return Result.OK();
        } else {
            return Result.error(respCode, respMsg);
        }
    }

    @AutoLog(value = "4.3.3.表A.3仓库信息接口")
    @ApiOperation(value = "4.3.3.表A.3仓库信息接口", notes = "4.3.3.表A.3仓库信息接口")
    @PostMapping(value = "/getWhse")
    public Result<?> getWhse(@RequestBody JSONObject jsonObject) throws Exception {
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        CQWZResult<?> result = new CQWZResult<>();
        //请求方法
        String url = LC_URL + "getWhse";
        //参数
        JSONObject inJson = new JSONObject();

        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        if (StringUtil.isEmpty(md5Hash)) {
            return Result.error("MD5加密失败");
        }
        //LMS浪潮
        String encodedJson = URLEncoder.encode(JSON.toJSONString(inJson), "UTF-8");
        String requestBodyLC = "?inJson=" + encodedJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;

        System.out.println("请求路径：" + url + requestBodyLC);
        //发送请求，响应结果
        String responseResult = apiUtil.sendPostRequest2(url + requestBodyLC);
        System.out.println(responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            String datalineStr = parseObject.getString("DATASET");
            JSONArray parseArray = JSONArray.parseArray(datalineStr);
            //将JSONArray 转成 对应实体集合
            List<Whse> list = parseArray.toJavaList(Whse.class);
            // TODO 后续代码写在这  list 就是获取到的数据
            for (Whse item : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("source", item);
                map.put("type", API_CKXX);
                //数据转换
                Result<?> result1 = cqwzFeign.convertEntity(map);
                log.info("4.3.3.表A.3仓库信息接口：" + JSON.toJSONString(result1));
            }
            return Result.OK();
        } else {
            return Result.error(respCode, respMsg);
        }
    }

    @AutoLog(value = "4.3.4.表A.4货主信息接口")
    @ApiOperation(value = "4.3.4.表A.4货主信息接口", notes = "4.3.4.表A.4货主信息接口")
    @PostMapping(value = "/getOwner")
    public Result<?> getOwner(@RequestBody JSONObject jsonObject) throws Exception {
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        CQWZResult<?> result = new CQWZResult<>();
        //请求方法
        String url = LC_URL + "getOwner";
        //参数
        JSONObject inJson = new JSONObject();

        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        if (StringUtil.isEmpty(md5Hash)) {
            return Result.error("MD5加密失败");
        }
        //LMS浪潮
        String requestBodyLC = "inJson=" + inJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;

        //发送请求，响应结果
        System.out.println("请求路径：" + url + requestBodyLC);
        String responseResult = apiUtil.sendPostRequest(url, requestBodyLC);
        System.out.println(responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            String datalineStr = parseObject.getString("DATASET");
            JSONArray parseArray = JSONArray.parseArray(datalineStr);
            // TODO 后续代码写在这  list 就是获取到的数据
            for (int i = 0; i < parseArray.size(); i++) {
                Map<String, Object> map = new HashMap<>();
                map.put("source", parseArray.get(i));
                map.put("type", API_HZXX);
                //数据转换
                Result<?> result1 = cqwzFeign.convertEntity(map);
                log.info("4.3.4.表A.4货主信息接口：" + JSON.toJSONString(result1));
                Map<String, String> result2 = (Map) result1.getResult();
                String code = result2.get("code");
                String msg = result2.get("msg");
            }
            return Result.OK();
        } else {
            return Result.error(respCode, respMsg);
        }
    }


    @AutoLog(value = "4.3.5.表A.5库区信息接口")
    @ApiOperation(value = "4.3.5.表A.5库区信息接口", notes = "4.3.5.表A.5库区信息接口")
    @PostMapping(value = "/getArea")
    public Result<?> getArea(@RequestBody JSONObject jsonObject) throws Exception {
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        CQWZResult<?> result = new CQWZResult<>();
        //请求方法
        String url = LC_URL + "getArea";
        //公司编码（必填）
        String whseId = pushStoreIn.getWHSE_ID();
        //参数
        JSONObject inJson = new JSONObject();
        inJson.put("WHSE_ID", whseId);

        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        if (StringUtil.isEmpty(md5Hash)) {
            return Result.error("MD5加密失败");
        }
        //LMS浪潮
        String encodedJson = URLEncoder.encode(JSON.toJSONString(inJson), "UTF-8");
        String requestBodyLC = "?inJson=" + encodedJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;

        //发送请求，响应结果
        System.out.println("请求路径：" + url + requestBodyLC);
        String responseResult = apiUtil.sendPostRequest2(url + requestBodyLC);
        System.out.println(responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            String datalineStr = parseObject.getString("DATASET");
            JSONArray parseArray = JSONArray.parseArray(datalineStr);
            //将JSONArray 转成 对应实体集合
            List<Area> list = parseArray.toJavaList(Area.class);
            // TODO 后续代码写在这  list 就是获取到的数据
            for (Area item : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("source", item);
                map.put("type", API_KQXX);
                //数据转换
                Result<?> result1 = cqwzFeign.convertEntity(map);
                log.info("4.3.5.表A.5库区信息接口：" + JSON.toJSONString(result1));
                Map<String, String> result2 = (Map) result1.getResult();
                String code = result2.get("CODE");
                String msg = result2.get("MSG");
            }
            return Result.OK();
        } else {
            return Result.error(respCode, respMsg);
        }
    }


    @AutoLog(value = "4.3.5.表A.6分拣线信息接口")
    @ApiOperation(value = "4.3.5.表A.6分拣线信息接口", notes = "4.3.5.表A.6分拣线信息接口")
    @PostMapping(value = "/getPickLine")
    public Result<?> getPickLine(@RequestBody JSONObject jsonObject) throws Exception {
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        CQWZResult<?> result = new CQWZResult<>();
        //请求方法
        String url = LC_URL + "getPickLine";
        //物流中心编码（必填）
        String distCtId = pushStoreIn.getDIST_CT_ID();
        //参数
        JSONObject inJson = new JSONObject();
        inJson.put("DIST_CT_ID", distCtId);

        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        if (StringUtil.isEmpty(md5Hash)) {
            return Result.error("MD5加密失败");
        }
        //LMS浪潮
        String encodedJson = URLEncoder.encode(JSON.toJSONString(inJson), "UTF-8");
        String requestBodyLC = "?inJson=" + encodedJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;
        //测试
        String requestBody = "inJson=" + inJson;

        //发送请求，响应结果
        System.out.println("请求路径：" + url + requestBodyLC);
        String responseResult = apiUtil.sendPostRequest2(url + requestBodyLC);
        System.out.println(responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            String datalineStr = parseObject.getString("DATASET");
            JSONArray parseArray = JSONArray.parseArray(datalineStr);
            //将JSONArray 转成 对应实体集合
            List<PickLine> list = parseArray.toJavaList(PickLine.class);
            // TODO 后续代码写在这  list 就是获取到的数据
            for (PickLine item : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("source", item);
                map.put("type", API_FJX);
                //数据转换
                Result<?> result1 = cqwzFeign.convertEntity(map);
                log.info("4.3.5.表A.6分拣线信息接口：" + JSON.toJSONString(result1));
                Map<String, String> result2 = (Map) result1.getResult();
                String code = result2.get("CODE");
                String msg = result2.get("MSG");
            }
            return Result.OK();
        } else {
            return Result.error(respCode, respMsg);
        }
    }

    @AutoLog(value = "4.3.7.表A.7设备信息接口")
    @ApiOperation(value = "4.3.7.表A.7设备信息接口", notes = "4.3.7.表A.7设备信息接口")
    @PostMapping(value = "/getEquip")
    public CQWZResult<?> getEquip(@RequestBody JSONObject jsonObject) throws Exception {
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        CQWZResult<?> result = new CQWZResult<>();
        //请求方法
        String url = LC_URL + "getEquip";
        //物流中心编码（必填）
        String distCtId = pushStoreIn.getDIST_CT_ID();
        //参数
        JSONObject inJson = new JSONObject();
        inJson.put("DIST_CT_ID", distCtId);

        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        if (StringUtil.isEmpty(md5Hash)) {
            return CQWZResult.error("MD5加密失败");
        }
        //LMS浪潮
        String requestBodyLC = "?inJson=" + inJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;

        //发送请求，响应结果
        System.out.println("请求路径：" + url + requestBodyLC);
        String responseResult = apiUtil.sendPostRequest(url, requestBodyLC);
        System.out.println(responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            String datalineStr = parseObject.getString("DATASET");
            JSONArray parseArray = JSONArray.parseArray(datalineStr);
            //将JSONArray 转成 对应实体集合
            List<PickLine> list = parseArray.toJavaList(PickLine.class);
            // TODO 后续代码写在这  list 就是获取到的数据
            for (PickLine item : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("source", item);
                map.put("type", API_SBXX);
                //数据转换
                Result<?> result1 = cqwzFeign.convertEntity(map);
                log.info("4.3.7.表A.7设备信息接口：" + JSON.toJSONString(result1));
                Map<String, String> result2 = (Map) result1.getResult();
                String code = result2.get("code");
                String msg = result2.get("msg");
            }
            return CQWZResult.OK();
        } else {
            return CQWZResult.error(respCode, respMsg);
        }
    }


    @AutoLog(value = "4.3.9.表A.9设备状态信息接口")
    @ApiOperation(value = "4.3.9.表A.9设备状态信息接口", notes = "4.3.9.表A.9设备状态信息接口")
    @PostMapping(value = "/getWmsEquipStatus")
    public CQWZResult<?> getWmsEquipStatus(@RequestBody JSONObject jsonObject) throws Exception {
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        CQWZResult<?> result = new CQWZResult<>();
        //请求方法
        String url = LC_URL + "getWmsEquipStatus";
        //物流中心编码（必填）
        String distCtId = pushStoreIn.getDIST_CT_ID();
        //参数
        JSONObject inJson = new JSONObject();
        inJson.put("DIST_CT_ID", distCtId);
        inJson.put("EQUIP_ID", "设备编码");
        inJson.put("WORK_STATUS", "作业状态");
        inJson.put("WORK_STATUS_DESC", "作业状态变更描述");
        inJson.put("UPDATE_TIME", "状态变更时间");
        inJson.put("USER_NAME", "状态变更人");

        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        if (StringUtil.isEmpty(md5Hash)) {
            return CQWZResult.error("MD5加密失败");
        }
        //LMS浪潮
        String encodedJson = URLEncoder.encode(JSON.toJSONString(inJson), "UTF-8");
        String requestBodyLC = "?inJson=" + encodedJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;

        System.out.println("请求路径：" + url + requestBodyLC);
        //发送请求，响应结果
//        String responseResult = apiUtil.sendPostRequest(url, JSON.toJSONString(requestBodyLC));
        String responseResult = apiUtil.sendPostRequest2(url + requestBodyLC);
        System.out.println(responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            String datalineStr = parseObject.getString("DATASET");
            JSONArray parseArray = JSONArray.parseArray(datalineStr);
            //将JSONArray 转成 对应实体集合
            List<Cust> list = parseArray.toJavaList(Cust.class);
            // TODO 后续代码写在这  list 就是获取到的数据
            for (Cust item : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("source", item);
                map.put("type", API_SBZTXX);
                //数据转换
                Result<?> result1 = cqwzFeign.convertEntity(map);
                log.info("4.3.9.表A.9设备状态信息接口：" + JSON.toJSONString(result1));
                Map<String, String> result2 = (Map) result1.getResult();
                String code = result2.get("CODE");
                String msg = result2.get("MSG");
            }
            return CQWZResult.OK();
        } else {
            return CQWZResult.error(respCode, respMsg);
        }
    }


    @AutoLog(value = "4.4.13.表B.13分拣订单接口")
    @ApiOperation(value = "4.4.13.表B.13分拣订单接口", notes = "4.4.13.表B.13分拣订单接口")
    @PostMapping(value = "/pickDetail")
    public Result<?> pickDetail(@RequestBody JSONObject jsonObject) throws Exception {
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        CQWZResult<?> result = new CQWZResult<>();
        //请求方法
        String url = LC_URL + "pickDetail";
        //订单日期（必填）
        String bornDate = pushStoreIn.getBORN_DATE();
        // 创建SimpleDateFormat对象，指定输入日期字符串的格式
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        // 创建SimpleDateFormat对象，指定输出日期字符串的格式
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyyMMdd");
        try {
            // 将日期字符串解析为Date对象
            Date date = inputFormat.parse(bornDate);
            // 将Date对象格式化为指定格式的日期字符串
            bornDate = outputFormat.format(date);
            System.out.println(bornDate);  // 输出：20231027
        } catch (Exception e) {
            e.printStackTrace();
        }

        //仓库编码（必填）
        String whseId = pushStoreIn.getWHSE_ID();
        //参数
        JSONObject inJson = new JSONObject();
        inJson.put("BORN_DATE", bornDate);
        inJson.put("WHSE_ID", whseId);

        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        if (StringUtil.isEmpty(md5Hash)) {
            return Result.error("MD5加密失败");
        }
        //LMS浪潮
        String encodedJson = URLEncoder.encode(JSON.toJSONString(inJson), "UTF-8");
        String requestBodyLC = "?inJson=" + encodedJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;

        System.out.println("请求路径：" + url + requestBodyLC);
        //发送请求，响应结果
        String responseResult = apiUtil.sendPostRequest2(url + requestBodyLC);
        System.out.println(responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            String datalineStr = parseObject.getString("DATASET");
            JSONArray parseArray = JSONArray.parseArray(datalineStr);
            //将JSONArray 转成 对应实体集合
            List<PushStoreIn> list = parseArray.toJavaList(PushStoreIn.class);
            System.out.println(list.size());
            // TODO 后续代码写在这  list 就是获取到的数据
            for (PushStoreIn item : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("source", item);
                map.put("type", API_FJDD);
                //数据转换
                Result<?> result1 = cqwzFeign.convertEntity(map);
                log.info("4.4.13.表B.13分拣订单接口" + "" + "：" + item.getCO_NUM() + JSON.toJSONString(result1));
            }
            return Result.OK();
        } else {
            return Result.error(respCode, respMsg);
        }
    }

    @AutoLog(value = "4.4.13.表B.13分拣订单接口")
    @ApiOperation(value = "4.4.13.表B.13分拣订单接口", notes = "4.4.13.表B.13分拣订单接口")
    @PostMapping(value = "/pickDetailTwo")
    public Map pickDetailTwo(@RequestBody JSONObject jsonObject) throws Exception {
        Map map = new HashMap();
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        CQWZResult<?> result = new CQWZResult<>();
        //请求方法
        String url = LC_URL + "pickDetail";
        //订单日期（必填）
        String bornDate = pushStoreIn.getBORN_DATE();
        // 创建SimpleDateFormat对象，指定输入日期字符串的格式
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        // 创建SimpleDateFormat对象，指定输出日期字符串的格式
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyyMMdd");
        try {
            // 将日期字符串解析为Date对象
            Date date = inputFormat.parse(bornDate);
            // 将Date对象格式化为指定格式的日期字符串
            bornDate = outputFormat.format(date);
            System.out.println(bornDate);  // 输出：20231027
        } catch (Exception e) {
            e.printStackTrace();
        }

        //仓库编码（必填）
        String whseId = pushStoreIn.getWHSE_ID();
        //参数
        JSONObject inJson = new JSONObject();
        inJson.put("BORN_DATE", bornDate);
        inJson.put("WHSE_ID", whseId);

        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        if (StringUtil.isEmpty(md5Hash)) {
            map.put("CODE", "500");
            map.put("MSG", "MD5加密失败");
            return map;
        }
        //LMS浪潮
        String encodedJson = URLEncoder.encode(JSON.toJSONString(inJson), "UTF-8");
        String requestBodyLC = "?inJson=" + encodedJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;

        System.out.println("请求路径：" + url + requestBodyLC);
        //发送请求，响应结果
        String responseResult = apiUtil.sendPostRequest2(url + requestBodyLC);
        System.out.println(responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            String datalineStr = parseObject.getString("DATASET");
            JSONArray parseArray = JSONArray.parseArray(datalineStr);
            //将JSONArray 转成 对应实体集合
            List<PushStoreIn> list = parseArray.toJavaList(PushStoreIn.class);
            System.out.println(JSON.toJSONString(list.get(0)));
            map.put("MSC", respMsg);
            map.put("CODE", respCode);
            map.put("DATASET", parseArray);
            return map;
        } else {
            map.put("CODE", respCode);
            map.put("MSG", respMsg);
            return map;
        }
    }


    @AutoLog(value = "4.4.2.表B.2入库上架反馈接口")
    @ApiOperation(value = "4.4.2.表B.2入库上架反馈接口", notes = "4.4.2.表B.2入库上架反馈接口")
    @PostMapping(value = "/finishStoreInPlan")
    public Result<?> finishStoreInPlan(@RequestBody JSONObject jsonObject) throws Exception {
        DATALINE dataline = jsonObject.toJavaObject(DATALINE.class);
        CQWZResult<?> result = new CQWZResult<>();
        //请求方法
        String url = LC_URL + "finishStoreInPlan";

        //参数
        JSONObject inJson = new JSONObject();

        //入库分配流水号（必填）
        String planNum = dataline.getPLAN_NUM();
        if (StringUtil.isNotEmpty(planNum)) {
            inJson.put("PLAN_NUM", planNum);
        } else {
            return Result.error("入库分配流水号（必填）");
        }
        //入库单编号（必填）
        String storeInNum = dataline.getSTORE_IN_NUM();
        if (StringUtil.isNotEmpty(storeInNum)) {
            inJson.put("STORE_IN_NUM", storeInNum);
        } else {
            return Result.error("入库单编号（必填）");
        }
        //货位编码（必填）
        String cellId = dataline.getCELL_ID();
        if (StringUtil.isNotEmpty(cellId)) {
            inJson.put("CELL_ID", cellId);
        } else {
            return Result.error("货位编码（必填）");
        }
        //卷烟编码（必填）
        String itemId = dataline.getITEM_ID();
        if (StringUtil.isNotEmpty(itemId)) {
            inJson.put("ITEM_ID", itemId);
        } else {
            return Result.error("卷烟编码（必填）");
        }
        //货位作业完成后的库存量（条）（必填）
        String qtyWhse = dataline.getQTY_WHSE();
        if (StringUtil.isNotEmpty(qtyWhse)) {
            inJson.put("QTY_WHSE", qtyWhse);
        } else {
            return Result.error("货位作业完成后的库存量（条）（必填）");
        }
        //入库数量（条）（必填）
        String qty = dataline.getQTY();
        if (StringUtil.isNotEmpty(qty)) {
            inJson.put("QTY", qty);
        } else {
            return Result.error("入库数量（条）（必填）");
        }
        //托盘RFID（非必填）
        String trayRfid = dataline.getTRAY_RFID();
        if (StringUtil.isNotEmpty(trayRfid)) {
            inJson.put("TRAY_RFID", trayRfid);
        }
        //作业状态 00:未处理,10:正在处理,20:已处理（必填）
        String status = dataline.getSTATUS();
        if (StringUtil.isNotEmpty(status)) {
            inJson.put("STATUS", status);
        } else {
            return Result.error("作业状态 00:未处理,10:正在处理,20:已处理（必填）");
        }
        //作业人员（非必填）
        String dealUserId = dataline.getDEAL_USER_ID();
        if (StringUtil.isNotEmpty(dealUserId)) {
            inJson.put("DEAL_USER_ID", dealUserId);
        }


        //时间戳
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        if (StringUtil.isEmpty(md5Hash)) {
            return Result.error("MD5加密失败");
        }
        //LMS浪潮
        String encodedJson = URLEncoder.encode(JSON.toJSONString(inJson), "UTF-8");
        String requestBodyLC = "?inJson=" + encodedJson + "&ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;

        System.out.println("请求路径：" + url + requestBodyLC);
        //发送请求，响应结果
        String responseResult = apiUtil.sendPostRequest2(url + requestBodyLC);
        System.out.println("响应结果：" + responseResult);
        JSONObject parseObject = JSONObject.parseObject(responseResult);
        //响应码
        String respCode = parseObject.getString("CODE");
        //响应说明
        String respMsg = parseObject.getString("MSG");
        if (respCode.equals(SC_000)) {
            //响应数据
            return Result.OK(respMsg);
        } else {
            return Result.error(respCode, respMsg);
        }
    }


    @AutoLog(value = "4.4.3.表B.3入库单据完成接口")
    @ApiOperation(value = "4.4.3.表B.3入库单据完成接口", notes = "4.4.3.表B.3入库单据完成接口")
    @PostMapping(value = "/uploadStoreInLineBody")
    public Result<?> uploadStoreInLineBody(@RequestBody List<PushStoreIn> storeInList) throws Exception {
        System.out.println("storeInList = " + JSON.toJSONString(storeInList));
        if (CollectionUtil.isEmpty(storeInList)) {
            return Result.error("入库反馈数据不能为空");
        }
        JSONObject jsonObject = new JSONObject();
        List<JSONObject> datalineListReq = new ArrayList<>();

        //请求方法
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String concatenatedStr = AK + SK + timestamp;
        String md5Hash = generateMD5(concatenatedStr);
        String url = LC_URL + "uploadStoreInLineBody"+"?ak=" + AK + "&signature=" + md5Hash + "&reqtime=" + timestamp;
        System.out.println(url);
        for (int j = 0; j < storeInList.size(); j++) {
            PushStoreIn pushStoreIn = storeInList.get(j);
            //入库单编号（必填）
            String storeInNum = pushStoreIn.getImNo();
            if (StringUtil.isEmpty(storeInNum)) {
                return Result.error("入库单编号必填");
            }
            jsonObject.put("STORE_IN_NUM", storeInNum);
            Result<?> cqwzFeignImInfo = cqwzFeign.getImInfo(storeInNum);
            log.info("入库详情查询结果：" + JSON.toJSONString(cqwzFeignImInfo));
            Integer code = cqwzFeignImInfo.getCode();
            if (cqwzFeignImInfo.getCode() == 200) {
                Object o = cqwzFeignImInfo.getResult();
                System.out.println(JSON.toJSONString(o));
                JSONArray parseArray = JSONArray.parseArray(JSON.toJSONString(o));
                log.info("入库详情：" + JSON.toJSONString(parseArray));
                if (CollectionUtil.isNotEmpty(parseArray)) {
                    for (int i = 0; i < parseArray.size(); i++) {
                        Object o1 = parseArray.get(i);
                        JSONObject object = new JSONObject();
                        JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(o1));
                        String materialCode = parseObject.getString("materialCode");
                        object.put("ITEM_ID", materialCode);
                        String planNum = parseObject.getString("planNum");
                        object.put("QTY", planNum);
                        String ysNum = parseObject.getString("planNum");
                        object.put("QTY_OVER", ysNum);

                        datalineListReq.add(object);
                    }
                }
            } else {
                return Result.error(storeInNum + ":入库单无详情");
            }

        }
        jsonObject.put("DATALINE", datalineListReq);
        System.out.println("最终结果：" + JSON.toJSONString(jsonObject));
        //发送请求，响应结果
        CQWZResult responseResult = PostApi(url, jsonObject);
        log.info("入库完成反馈LMS - 响应结果：" + JSON.toJSONString(responseResult));
        //响应码
        String respCode = responseResult.getCODE();
        //响应说明
        String respMsg = responseResult.getMSG();
        if (respCode.equals(SC_000)) {
            //响应数据
            return Result.OK(respMsg);
        } else {
            return Result.error(respCode, respMsg);
        }
    }

    //                   WCS

    @AutoLog(value = "3.1 物料入库接口")
    @ApiOperation(value = "3.1 物料入库接口", notes = "3.1 物料入库接口")
    @PostMapping(value = "/getInBoundTask")
    public Result<?> getInBoundTask(@RequestBody JSONObject jsonObject) throws Exception {
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        List<DATALINE> datalineList = pushStoreIn.getDATALINE();

        //如果是空托盘入库，值为二时，只分配二巷道，一共三个巷道
        //base_bin仓位表巷道字段 axisZ0 :1一巷道，2二巷道，3三巷道


        //入库任务生成任务后要有储位类型现在用的是


        return Result.OK();
    }

}
