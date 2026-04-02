package com.base.modules.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.entity.BusiStockWv;
import com.base.modules.entity.DATALINE;
import com.base.modules.entity.PushStoreIn;
import com.base.modules.feign.CqwzFeign;
import com.base.modules.util.CQWZResult;
import com.base.modules.util.TypeConstantUtil;
import com.google.gson.Gson;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.spring.web.json.Json;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.util.*;

import static com.base.modules.util.TypeConstantUtil.API_RKDJJS;


@Api(tags = "获取数据")
@RestController
@RequestMapping("/cqwz/push")
@Slf4j
public class PushController {
    @Autowired
    private CqwzFeign cqwzFeign;


    @AutoLog(value = "推送数据")
    @ApiOperation(value = "推送数据", notes = "推送数据")
    @PostMapping(value = "/api")
    public Map api(@RequestBody JSONObject jsonObject) {
        Map respMap = new HashMap();
        // 接口类型
        String type = jsonObject.getString("type");
        System.out.println(type == "SPRK");
        System.out.println(type.trim().equals("SPRK"));
        System.out.println(type.trim().equals(TypeConstantUtil.API_SBRK));
        // 输入参数对象
        JSONObject jsonObject1 = new JSONObject();
        if (StringUtil.isEmpty(type)) {
            respMap.put("CODE", "002");
            respMap.put("MSG", "类型不能为空");
            return respMap;
        }
        //入库单据接收接口
        if (TypeConstantUtil.API_RKDJJS.equals(type)) {
            try {
                PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
                if (StringUtil.isEmpty(pushStoreIn.getSTORE_IN_NUM())) {
                    respMap.put("CODE", "002");
                    respMap.put("MSG", "LMS单据编号不能为空");
                    return respMap;
                }
                Map<String, Object> map = new HashMap<>();
                map.put("source", pushStoreIn);
                map.put("type", API_RKDJJS);
                Result<?> result1 = cqwzFeign.convertEntity(map);
                Map<String, String> result2 = (Map) result1.getResult();
                String code = result2.get("code");
                String msg = result2.get("msg");
                if ("200".equals(code)) {
                    respMap.put("CODE", "000");
                    respMap.put("MSG", msg);
                    return respMap;
                } else {
                    respMap.put("CODE", "002");
                    respMap.put("MSG", msg);
                    return respMap;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            //出库单据接收接口
        } else if (TypeConstantUtil.API_CKDJJS.equals(type)) {
            try {
                PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
                if (StringUtil.isEmpty(pushStoreIn.getSTORE_OUT_NUM())) {
                    respMap.put("CODE", "002");
                    respMap.put("MSG", "LMS出库单据编号不能为空");
                    return respMap;
                }
                Map<String, Object> map = new HashMap<>();
                map.put("source", pushStoreIn);
                map.put("type", type);
                Result<?> result1 = cqwzFeign.convertEntity(map);
                Object result = result1.getResult();
                Map<?, ?> resultMap = (Map<?, ?>) result;
                if (resultMap.isEmpty()) {
                    respMap.put("CODE", "000");
                    respMap.put("MSG", "执行成功");
                    return respMap;
                } else {
                    JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
                    respMap.put("CODE", "500");
                    respMap.put("MSG", "出库数据转化异常" + JSON.toJSONString(parseObject));
                    return respMap;
                }
            } catch (Exception e) {
                respMap.put("CODE", "500");
                respMap.put("MSG", "出库添加异常");
                return respMap;
            }
            //皱烟调换接口
        } else if (TypeConstantUtil.API_ZYTH.equals(type)) {
            try {
                PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
                Map<String, Object> map = new HashMap<>();
                map.put("source", pushStoreIn);
                map.put("type", type);
                //数据转换 TODO 暂不确定转换实体
                Result<?> result1 = cqwzFeign.convertEntity(map);
                Map<String, String> result2 = (Map) result1.getResult();
                String code = result2.get("code");
                String msg = result2.get("msg");
                if ("200".equals(code)) {
                    respMap.put("CODE", "000");
                    respMap.put("MSG", msg);
                    return respMap;
                } else {
                    respMap.put("CODE", "002");
                    respMap.put("MSG", msg);
                    return respMap;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            //库存冻结接口
        } else if (TypeConstantUtil.API_KCDJ.equals(type)) {
            try {
                PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
                Map<String, Object> map = new HashMap<>();
                map.put("source", pushStoreIn);
                map.put("type", type);
                //数据转换 TODO 暂不确定转换实体
                Result<?> result1 = cqwzFeign.convertEntity(map);
                Map<String, String> result2 = (Map) result1.getResult();
                String code = result2.get("code");
                String msg = result2.get("msg");
                if ("200".equals(code)) {
                    respMap.put("CODE", "000");
                    respMap.put("MSG", msg);
                    return respMap;
                } else {
                    respMap.put("CODE", "002");
                    respMap.put("MSG", msg);
                    return respMap;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            //库存解冻接口
        } else if (TypeConstantUtil.API_KCJD.equals(type)) {
            try {
                PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
                Map<String, Object> map = new HashMap<>();
                map.put("source", pushStoreIn);
                map.put("type", type);
                //数据转换 TODO 暂不确定转换实体
                Result<?> result1 = cqwzFeign.convertEntity(map);
                Map<String, String> result2 = (Map) result1.getResult();
                String code = result2.get("code");
                String msg = result2.get("msg");
                if ("200".equals(code)) {
                    respMap.put("CODE", "000");
                    respMap.put("MSG", msg);
                    return respMap;
                } else {
                    respMap.put("CODE", "002");
                    respMap.put("MSG", msg);
                    return respMap;
                }
            } catch (Exception e) {
            }
            //货位库存信息接口
        } else if (TypeConstantUtil.API_HWKCXX.equals(type)) {
            try {
                Result<?> result1 = cqwzFeign.getStorage(jsonObject);
                String code = result1.getCode().toString();
                String message = result1.getMessage();
                //TODO 后续代码待完善
                if ("200".equals(result1.getCode().toString())) {
                    Object result = result1.getResult();
                    log.info(JSON.toJSONString(result));
                    respMap.put("CODE", "000");
                    respMap.put("MSG", "执行成功");
                    respMap.put("DATASET", result);
                    return respMap;
                } else {
                    respMap.put("CODE", code);
                    respMap.put("MSG", message);
                    return respMap;
                }
            } catch (Exception e) {
            }
            //设备故障信息接口
        } else if (TypeConstantUtil.API_SBGZXX.equals(type)) {
            try {
                PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
                Map<String, Object> map = new HashMap<>();
                map.put("source", pushStoreIn);
                map.put("type", type);

                System.out.println(JSON.toJSONString(pushStoreIn));
                //TODO 后续代码待完善


                //响应
                respMap.put("CODE", "000");
                respMap.put("MSG", "执行成功");
                return respMap;
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (type.trim().equals("SPRK")) { //物料入库接口 WCS
            PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
            log.info("请求" + LocalDate.now() + "：" + JSON.toJSONString(pushStoreIn));
            if (StringUtil.isEmpty(pushStoreIn.getTASK_TYPE())) {
                respMap.put("CODE", "500");
                respMap.put("MSG", "WCS入库单据类型不能为空");
                return respMap;
            }
            System.out.println(JSON.toJSONString(pushStoreIn));
            Map<String, Object> map = new HashMap<>();

            //空托盘入库
            if (pushStoreIn.getTASK_TYPE().trim().equals("Task_PalletInbound")) {

                //采购入库
            } else if (pushStoreIn.getTASK_TYPE().trim().equals("Task_InBound")) {
                if (StringUtil.isEmpty(pushStoreIn.getWHSE_ID())) {
                    respMap.put("CODE", "500");
                    respMap.put("MSG", "WCS入库单据类型不能为空");
                    return respMap;
                }
                if (StringUtil.isEmpty(pushStoreIn.getINORDER_NUM())) {
                    respMap.put("CODE", "500");
                    respMap.put("MSG", "WCS入库单据号不能为空");
                    return respMap;
                }
                if (StringUtil.isEmpty(pushStoreIn.getITEM_ID())) {
                    respMap.put("CODE", "500");
                    respMap.put("MSG", "WCS入库单据物料代码不能为空");
                    return respMap;
                }
            }

            List<DATALINE> datalineList = new ArrayList<>();
            DATALINE dataline = new DATALINE();
            dataline.setITEM_ID(pushStoreIn.getITEM_ID());
            dataline.setITEM_QTY(pushStoreIn.getITEM_QTY());
            dataline.setITEM_UNIT(pushStoreIn.getITEM_UNIT());
            datalineList.add(dataline);
            pushStoreIn.setDATALINE(datalineList);

            map.put("source", pushStoreIn);
            map.put("type", type);
            Result<?> result1 = cqwzFeign.convertEntity(map);
            try {
                Object result = result1.getResult();
                JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
                log.info(pushStoreIn.getINORDER_NUM() + "：请求响应结果" + LocalDate.now() + "：" + JSON.toJSONString(parseObject));
                respMap.put("CODE", parseObject.getString("code").equals("200") ? "000" : parseObject.getString("code"));
                respMap.put("MSG", parseObject.getString("msg"));
                if (parseObject.getString("code").equals("200")) {
                    log.info("请求响应结果 if ：" + JSON.toJSONString(parseObject));
                    // 从 JSONObject 中获取 JSONArray 0040290092
                    JSONArray jsonArray = parseObject.getJSONArray("data");
                    List<Map> mapList = new ArrayList<>();
                    if (CollectionUtil.isNotEmpty(jsonArray)){
                        for (int i = 0; i < jsonArray.size(); i++) {
                            Object o = jsonArray.get(i);
                            JSONObject jsonObject2 = JSONObject.parseObject(JSON.toJSONString(o));
                            Map map1 = new HashMap();
                            if (StringUtil.isEmpty(jsonObject2.getString("tarStorage"))) {
                                respMap.put("CODE", "500");
                                respMap.put("MSG", pushStoreIn.getINORDER_NUM()+":"+pushStoreIn.getITEM_ID()+":任务异常,生成入库任务失败，无库位！");
                                return respMap;
                            }
                            map1.put("WMSTASK_NUM", jsonObject2.getString("taskNo"));
                            map1.put("ITEM_ID", jsonObject2.getString("materialCode"));
                            map1.put("POSITION_TO", jsonObject2.getString("tarStorage"));
                            map1.put("AREA_TO", jsonObject2.getString("attr8"));

                            mapList.add(map1);
                        }
                        respMap.put("DATASET", mapList);
                    }else {
                        log.info(pushStoreIn.getITEM_ID()+":"+"生成入库任务异常，未获取到data！");
                        respMap.put("CODE", "500");
                        respMap.put("MSG", pushStoreIn.getITEM_ID()+":"+"生成入库任务异常，未获取到data！");
                        return respMap;
                    }
                }else {
                    log.info("log.info外判断："+pushStoreIn.getITEM_ID()+":"+parseObject.getString("msg"));
                    respMap.put("CODE", "500");
                    respMap.put("MSG", pushStoreIn.getITEM_ID()+":"+"log.info生成入库任务异常！"+parseObject.getString("msg"));
                    return respMap;
                }

            } catch (Exception e) {
                log.info("SPRK::"+pushStoreIn.getINORDER_NUM()+":"+pushStoreIn.getITEM_ID()+":"+result1.getMessage());
                respMap.put("CODE", result1.getCode());
                respMap.put("MSG", "SPRK::"+pushStoreIn.getINORDER_NUM()+":"+pushStoreIn.getITEM_ID()+":"+result1.getMessage());
            }
            return respMap;
        } else if (TypeConstantUtil.API_RKDS.equals(type)) { //入库堵塞接口 WCS
            PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
            if (StringUtil.isEmpty(pushStoreIn.getSTACK_NO())) {
                respMap.put("CODE", "500");
                respMap.put("MSG", "WCS堵塞任务号不能为空");
                return respMap;
            }
            Map<String, Object> map = new HashMap<>();
            map.put("source", pushStoreIn);
            map.put("type", type);
            Result<?> result1 = cqwzFeign.convertEntity(map);
            try {
                Object result = result1.getResult();
                JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
                log.info(pushStoreIn.getINORDER_NUM() + "：请求响应结果" + LocalDate.now() + "：" + JSON.toJSONString(parseObject));
                respMap.put("CODE", parseObject.getString("code").equals("200") ? "000" : parseObject.getString("code"));
                respMap.put("MSG", parseObject.getString("msg"));
                if (parseObject.getString("code").equals("200")) {
                    log.info("请求响应结果 if ：" + JSON.toJSONString(parseObject));
                    // 从 JSONObject 中获取 JSONArray
                    JSONArray jsonArray = parseObject.getJSONArray("data");
                    List<Map> mapList = new ArrayList<>();
                    if (CollectionUtil.isNotEmpty(jsonArray)){
                        for (int i = 0; i < jsonArray.size(); i++) {
                            Object o = jsonArray.get(i);
                            JSONObject jsonObject2 = JSONObject.parseObject(JSON.toJSONString(o));
                            Map map1 = new HashMap();
                            if (StringUtil.isEmpty(jsonObject2.getString("tarStorage"))) {
                                respMap.put("CODE", "500");
                                respMap.put("MSG", pushStoreIn.getINORDER_NUM()+":"+pushStoreIn.getITEM_ID()+":任务异常");
                                return respMap;
                            }
                            map1.put("WMSTASK_NUM", jsonObject2.getString("taskNo"));
                            map1.put("ITEM_ID", jsonObject2.getString("materialCode"));
                            map1.put("POSITION_TO", jsonObject2.getString("tarStorage"));
                            map1.put("AREA_TO", jsonObject2.getString("attr8"));
                            if (StringUtil.isEmpty(jsonObject2.getString("tarStorage")) || StringUtil.isEmpty(jsonObject2.getString("taskNo"))){
                                respMap.put("CODE", "500");
                                respMap.put("MSG", pushStoreIn.getINORDER_NUM()+":"+pushStoreIn.getITEM_ID()+":"+"入库堵塞任务异常！");
                                return respMap;
                            }

                            mapList.add(map1);
                        }
                        respMap.put("DATASET", mapList);
                    }else {
                        respMap.put("CODE", "500");
                        respMap.put("MSG", pushStoreIn.getITEM_ID()+":"+"入库堵塞任务异常！");
                        return respMap;
                    }
                }

            } catch (Exception e) {
                respMap.put("CODE", result1.getCode());
                respMap.put("MSG", pushStoreIn.getINORDER_NUM()+":"+pushStoreIn.getITEM_ID()+":"+result1.getMessage());
            }
            return respMap;
        } else if (type.trim().equals("SPRKFK")) { //物料入库接口 WCS 上架反馈
            PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
            if (StringUtil.isEmpty(pushStoreIn.getSTACK_NO())) {
                respMap.put("CODE", "500");
                respMap.put("MSG", "上架任务号不能为空");
                return respMap;
            }
            Map<String, Object> map = new HashMap<>();
            map.put("source", pushStoreIn);
            map.put("type", type);
            //数据转换
            Result<?> result1 = cqwzFeign.convertEntity(map);
            log.info("任务类型：" + type + " - 响应：" + JSON.toJSONString(result1));
            Object result = result1.getResult();
            Map<?, ?> resultMap = (Map<?, ?>) result;
            if (resultMap.isEmpty()) {
                respMap.put("CODE", "000");
                respMap.put("MSG", pushStoreIn.getSTACK_NO()+":执行成功");
                return respMap;
            } else {
                JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
                respMap.put("CODE", "500");
                respMap.put("MSG", pushStoreIn.getSTACK_NO()+":上架任务异常" + JSON.toJSONString(parseObject));
                return respMap;
            }
        } else if (type.trim().equals("SPCK")) { //物料出库接口 WCS
            PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
            System.out.println(JSON.toJSONString(pushStoreIn));
            Map<String, Object> map = new HashMap<>();

            List<DATALINE> datalineList = new ArrayList<>();
            DATALINE dataline = new DATALINE();
            dataline.setITEM_ID(pushStoreIn.getITEM_ID());
            dataline.setITEM_QTY(pushStoreIn.getITEM_QTY());
            dataline.setITEM_UNIT(pushStoreIn.getITEM_UNIT());
            datalineList.add(dataline);
            pushStoreIn.setDATALINE(datalineList);

            map.put("source", pushStoreIn);
            map.put("type", type);
            Result<?> result1 = cqwzFeign.convertEntity(map);
            Object result = result1.getResult();
            JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
            respMap.put("CODE", parseObject.getString("code").equals("200") ? "000" : "500");
            respMap.put("MSG", parseObject.getString("msg"));
            if (parseObject.getString("code").equals("200")) {
                // 从 JSONObject 中获取 JSONArray
                JSONArray jsonArray = parseObject.getJSONArray("data");
                List<Map> mapList = new ArrayList<>();
                if (CollectionUtil.isNotEmpty(jsonArray)){
                    for (int i = 0; i < jsonArray.size(); i++) {
                        Object o = jsonArray.get(i);
                        JSONObject jsonObject2 = JSONObject.parseObject(JSON.toJSONString(o));
                        Map map1 = new HashMap();
                        if (StringUtil.isEmpty(jsonObject2.getString("tarStorage"))) {
                            respMap.put("CODE", "500");
                            respMap.put("MSG", pushStoreIn.getITEM_ID()+"任务异常");
                            return respMap;
                        }
                        map1.put("WMSTASK_NUM", jsonObject2.getString("taskNo"));

                        mapList.add(map1);
                    }
                }else {
                    respMap.put("CODE", "500");
                    respMap.put("MSG", pushStoreIn.getITEM_ID()+":申请出库详情为空，请检查设备是否异常！");
                    return respMap;
                }
                respMap.put("DATASET", mapList);
            }
            return respMap;
        } else if (type.trim().equals("SPCKFK")) { //物料出库接口 WCS 下架反馈
            PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
            if (StringUtil.isEmpty(pushStoreIn.getSTACK_NO())) {
                respMap.put("CODE", "500");
                respMap.put("MSG", "下架任务号不能为空");
                return respMap;
            }
            Map<String, Object> map = new HashMap<>();
            map.put("source", pushStoreIn);
            map.put("type", type);
            //数据转换
            Result<?> result1 = cqwzFeign.convertEntity(map);
            log.info("任务类型：" + type + " - 响应：" + JSON.toJSONString(result1));
            Object result = result1.getResult();
            Map<?, ?> resultMap = (Map<?, ?>) result;
            if (resultMap.isEmpty()) {
                respMap.put("CODE", "000");
                respMap.put("MSG", pushStoreIn.getSTACK_NO()+":执行成功");
                return respMap;
            } else {
                JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
                respMap.put("CODE", "500");
                respMap.put("MSG", pushStoreIn.getSTACK_NO()+":下架任务异常" + JSON.toJSONString(parseObject));
                return respMap;
            }
        } else if (type.trim().equals("YKFK")) { //物料移库反馈接口 WCS JIPEI反馈
            PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
            if (StringUtil.isEmpty(pushStoreIn.getSTACK_NO())) {
                respMap.put("CODE", "500");
                respMap.put("MSG", "JIPEI箱码不能为空");
                return respMap;
            }
            Map<String, Object> map = new HashMap<>();
            map.put("source", pushStoreIn);
            map.put("type", type);
            //数据转换
            Result<?> result1 = cqwzFeign.convertEntity(map);
            log.info("任务类型：" + type + " - 响应：" + JSON.toJSONString(result1));
            Object result = result1.getResult();
            Map<?, ?> resultMap = (Map<?, ?>) result;
            if (resultMap.isEmpty()) {
                respMap.put("CODE", "000");
                respMap.put("MSG", pushStoreIn.getSTACK_NO()+":执行成功");
                return respMap;
            } else {
                JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
                respMap.put("CODE", "500");
                respMap.put("MSG", pushStoreIn.getSTACK_NO()+":JIPEI任务异常" + JSON.toJSONString(parseObject));
                return respMap;
            }
        } else if (type.trim().equals("SPYK")) { //物料移库接口 WCS
            long start = System.currentTimeMillis();
            log.info("SPYK开始PushController==》"+start);
            PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
            Map<String, Object> map = new HashMap<>();

            List<DATALINE> datalineList = new ArrayList<>();
            DATALINE dataline = new DATALINE();
            dataline.setITEM_ID(pushStoreIn.getITEM_ID());
            dataline.setITEM_QTY(pushStoreIn.getITEM_QTY());
            dataline.setITEM_UNIT(pushStoreIn.getITEM_UNIT());
            datalineList.add(dataline);
            pushStoreIn.setDATALINE(datalineList);

            map.put("source", pushStoreIn);
            map.put("type", type);
            Result<?> result1 = cqwzFeign.convertEntity(map);
            Object result = result1.getResult();
            JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
            respMap.put("CODE", parseObject.getString("code").equals("200") ? "000" : "500");
            respMap.put("MSG", parseObject.getString("msg"));
            if (parseObject.getString("code").equals("200")) {
                // 从 JSONObject 中获取 JSONArray
                JSONArray jsonArray = parseObject.getJSONArray("data");
                List<Map> mapList = new ArrayList<>();
                if (CollectionUtil.isNotEmpty(jsonArray)) {
                    for (int i = 0; i < jsonArray.size(); i++) {
                        Object o = jsonArray.get(i);
                        JSONObject jsonObject2 = JSONObject.parseObject(JSON.toJSONString(o));
                        Map map1 = new HashMap();
                        if (StringUtil.isEmpty(jsonObject2.getString("tarStorage"))) {
                            respMap.put("CODE", "500");
                            respMap.put("MSG", "任务异常");
                            return respMap;
                        }
                        map1.put("WMSTASK_NUM", jsonObject2.getString("taskNo"));

                        mapList.add(map1);
                    }
                }

                respMap.put("DATASET", mapList);
            }
            long end = System.currentTimeMillis();
            log.info("SPYK结束PushController==》"+end);
            log.info("SPYK结束PushController结束耗时==》"+(start-end));
            return respMap;
        } else if (type.trim().equals("PDFK")) { //盘点集配反馈 WCS
            PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
            if (StringUtil.isEmpty(pushStoreIn.getSTACK_NO())) {
                respMap.put("CODE", "500");
                respMap.put("MSG", "盘点集配反馈任务号不能为空");
                return respMap;
            }

//            if (StringUtil.isEmpty(pushStoreIn.getSTOCK_NUM())) {
//                respMap.put("CODE", "500");
//                respMap.put("MSG", "盘点集配反馈数量不能为空");
//                return respMap;
//            }
            Map<String, Object> map = new HashMap<>();
            map.put("source", pushStoreIn);
            map.put("type", type);
            //数据转换
            Result<?> result1 = cqwzFeign.convertEntity(map);
            log.info("任务类型：" + type + " - 响应：" + JSON.toJSONString(result1));
            Object result = result1.getResult();
            Map<?, ?> resultMap = (Map<?, ?>) result;
            if (resultMap.isEmpty()) {
                respMap.put("CODE", "000");
                respMap.put("MSG", pushStoreIn.getSTACK_NO()+":任务号集配反馈执行成功");
                return respMap;
            } else {
                JSONObject parseObject = JSONObject.parseObject(JSON.toJSONString(result));
                respMap.put("CODE", "500");
                respMap.put("MSG", pushStoreIn.getSTACK_NO()+":" + JSON.toJSONString(parseObject));
                return respMap;
            }
        }

        respMap.put("CODE", "000");
        respMap.put("MSG", "执行成功");
        return respMap;
    }

}



