package com.base.modules.controller;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.util.StringUtil;
import com.base.modules.entity.*;
import com.base.modules.feign.CqwzFeign;
import com.base.modules.util.CQWZResult;
import com.base.modules.util.TypeConstantUtil;
import com.base.modules.util.apiUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Api(tags = "获取数据")
@RestController
@RequestMapping("/cqwz/receive")
@Slf4j
public class ReceiveController {
    @Autowired
    private CqwzFeign cqwzFeign;





    @AutoLog(value = "获取数据")
    @ApiOperation(value = "获取数据", notes = "获取数据")
    @PostMapping(value = "/api")
    public CQWZResult<?> pushStoreIn(@RequestBody JSONObject jsonObject){
        String type =(String) jsonObject.get("type"); // 接口类型
        JSONObject jsonObject1 = new JSONObject(); // 输入参数对象
        if (StringUtil.isEmpty(type)){
            return CQWZResult.error("类型不能为空");
        }
        // 物料信息接口
        if (TypeConstantUtil.API_SPXX.equals(type)){
            jsonObject1.put("WHSE_ID","仓库编码");
            jsonObject1.put("ITEM_ID","卷烟编码");
            CQWZResult result = apiUtil.PostApi("http://192.168.147.50:7777/test/getItem",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                JSONArray dataset =(JSONArray) result.getDATASET();
                List<GoodsItem> list = new ArrayList<>();
                for (Object o : dataset) {
                    GoodsItem Item = new GoodsItem();
                    BeanUtil.copyProperties(o,Item);
                    list.add(Item);
                }
                // TODO 后续代码写在这  list 就是获取到的数据
                for (GoodsItem item : list) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("source",item);
                    map.put("type",type);
                    Result<?> result1 = cqwzFeign.convertEntity(map);
                    Map<String,String> result2 =(Map) result1.getResult();
                    String code = result2.get("code");
                    String msg = result2.get("msg");
                }
                System.out.println(list);
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        //零售户信息接口
        }else if (TypeConstantUtil.API_LSHXX.equals(type)){
            jsonObject1.put("COM_ID","公司编码");
            CQWZResult result = apiUtil.PostApi("http://192.168.253.50:7777/test/getCust",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                JSONArray dataset =(JSONArray) result.getDATASET();
                List<Cust> list = new ArrayList<>();
                for (Object o : dataset) {
                    Cust Item = new Cust();
                    BeanUtil.copyProperties(o,Item);
                    list.add(Item);
                }
                // TODO 后续代码写在这  list 就是获取到的数据
                for (Cust item : list) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("source",item);
                    map.put("type",type);
                    Result<?> result1 = cqwzFeign.convertEntity(map);
                    Map<String,String> result2 =(Map) result1.getResult();
                    String code = result2.get("code");
                    String msg = result2.get("msg");
                }
                System.out.println(list);
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        // 仓库信息接口   TODO 仓库拉过来策略没有配置走不了流程
        }else if (TypeConstantUtil.API_CKXX.equals(type)){
            CQWZResult result = apiUtil.PostApi("http://192.168.0.114:7777/test/getWhse",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                JSONArray dataset =(JSONArray) result.getDATASET();
                List<Whse> list = new ArrayList<>();
                for (Object o : dataset) {
                    Whse Item = new Whse();
                    BeanUtil.copyProperties(o,Item);
                    list.add(Item);
                }
                for (Whse item : list) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("source",item);
                    map.put("type",type);
                    Result<?> result1 = cqwzFeign.convertEntity(map);
                    Map<String,String> result2 =(Map) result1.getResult();
                    String code = result2.get("code");
                    String msg = result2.get("msg");
                }
                System.out.println(list);
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        // 货主信息接口
        }else if (TypeConstantUtil.API_HZXX.equals(type)) {
            CQWZResult result = apiUtil.PostApi("http://192.168.253.50:7777/test/getOwner",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                JSONArray dataset =(JSONArray) result.getDATASET();
                List<Owner> list = new ArrayList<>();
                for (Object o : dataset) {
                    Owner Item = new Owner();
                    BeanUtil.copyProperties(o,Item);
                    list.add(Item);
                }
                for (Owner item : list) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("source",item);
                    map.put("type",type);
                    Result<?> result1 = cqwzFeign.convertEntity(map);
                    Map<String,String> result2 =(Map) result1.getResult();
//                    String code = result2.get("code");
//                    String msg = result2.get("msg");
                }
                System.out.println(list);
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        // 库区信息接口
        }else if (TypeConstantUtil.API_KQXX.equals(type)) {
            jsonObject1.put("WHSE_ID","仓库编码");
            CQWZResult result = apiUtil.PostApi("http://192.168.0.114:7777/test/getArea",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                JSONArray dataset =(JSONArray) result.getDATASET();
                List<Area> list = new ArrayList<>();
                for (Object o : dataset) {
                    Area Item = new Area();
                    BeanUtil.copyProperties(o,Item);
                    list.add(Item);
                }
                for (Area item : list) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("source",item);
                    map.put("type",type);
                    Result<?> result1 = cqwzFeign.convertEntity(map);
                    Map<String,String> result2 =(Map) result1.getResult();
                    String code = result2.get("code");
                    String msg = result2.get("msg");
                }
                System.out.println(list);
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        // 分拣线信息接口
        }else if (TypeConstantUtil.API_FJX.equals(type)) {
            jsonObject1.put("DIST_CT_ID","物流中心编码");
            CQWZResult result = apiUtil.PostApi("http://192.168.0.114:7777/test/getPickLine",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                JSONArray dataset =(JSONArray) result.getDATASET();
                List<PickLine> list = new ArrayList<>();
                for (Object o : dataset) {
                    PickLine Item = new PickLine();
                    BeanUtil.copyProperties(o,Item);
                    list.add(Item);
                }
                for (PickLine item : list) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("source",item);
                    map.put("type",type);
                    Result<?> result1 = cqwzFeign.convertEntity(map);
                    Map<String,String> result2 =(Map) result1.getResult();
                    String code = result2.get("code");
                    String msg = result2.get("msg");
                }
                System.out.println(list);
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        // 设备信息接口
        }else if (TypeConstantUtil.API_SBXX.equals(type)) {
            jsonObject1.put("DIST_CT_ID","物流中心编码");
            CQWZResult result = apiUtil.PostApi("http://192.168.0.114:7777/test/getEquip",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                JSONArray dataset =(JSONArray) result.getDATASET();
                List<Equip> list = new ArrayList<>();
                for (Object o : dataset) {
                    Equip Item = new Equip();
                    BeanUtil.copyProperties(o,Item);
                    list.add(Item);
                }
                for (Equip item : list) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("source",item);
                    map.put("type",type);
                    Result<?> result1 = cqwzFeign.convertEntity(map);
                    Map<String,String> result2 =(Map) result1.getResult();
                    String code = result2.get("code");
                    String msg = result2.get("msg");
                }
                System.out.println(list);
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        // 设备状态信息接口
        }else if (TypeConstantUtil.API_SBZTXX.equals(type)) {
            jsonObject1.put("DIST_CT_ID","物流中心编码");
            jsonObject1.put("EQUIP_ID","设备编码");
            jsonObject1.put("WORK_STATUS","作业状态");
            jsonObject1.put("WORK_STATUS_DESC","作业状态变更描述");
            jsonObject1.put("UPDATE_TIME","状态变更时间");
            jsonObject1.put("USER_NAME","状态变更人");
            CQWZResult result = apiUtil.PostApi("http://192.168.0.114:7777/test/getWmsEquipStatus",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        //入库上架反馈接口
        }else if (TypeConstantUtil.API_RKSJFK.equals(type)){
            jsonObject1.put("PLAN_NUM","WZR2023110600001");
            jsonObject1.put("STORE_IN_NUM","WZR2023110600001");
            jsonObject1.put("CELL_ID","0010010011");
            jsonObject1.put("ITEM_ID","6901028227438");
            jsonObject1.put("QTY_WHSE","0");
            jsonObject1.put("QTY","0");
            jsonObject1.put("TRAY_RFID","托盘RFID");
            jsonObject1.put("STATUS","20");
            jsonObject1.put("DEAL_USER_ID","作业人员");
            CQWZResult result = apiUtil.PostApi("http://192.168.0.114:7777/test/getFinishStoreInPlan",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        //入库单据完成接口
        }else if (TypeConstantUtil.API_RKDJWC.equals(type)){
            List<DATALINE> datalineList = new ArrayList<>();
            jsonObject1.put("STORE_IN_NUM","入库单编号");

            DATALINE dataline1 = new DATALINE();
            dataline1.setITEM_ID("卷烟编码");
            dataline1.setQTY("0");
            dataline1.setQTY_OVER("0");

            DATALINE dataline2 = new DATALINE();
            dataline2.setITEM_ID("卷烟编码");
            dataline2.setQTY("0");
            dataline2.setQTY_OVER("0");

            datalineList.add(dataline1);
            datalineList.add(dataline2);

            jsonObject1.put("DATALINE",datalineList);
            CQWZResult result = apiUtil.PostApi("http://192.168.0.114:7777/test/getUploadStoreInLine",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        //出库下架反馈接口
        }else if (TypeConstantUtil.API_CKXJFK.equals(type)){
            jsonObject1.put("PLAN_NUM","出库分配流水号");
            jsonObject1.put("STORE_OUT_NUM","出库单编号");
            jsonObject1.put("CELL_ID","货位编码");
            jsonObject1.put("ITEM_ID","卷烟编码");
            jsonObject1.put("QTY_WHSE","0");
            jsonObject1.put("QTY","0");
            jsonObject1.put("BATCH_ID","批次号");
            jsonObject1.put("TRAY_RFID","托盘RFID");
            jsonObject1.put("STATUS","作业状态");
            jsonObject1.put("DEAL_USER_ID","作业人员");
            CQWZResult result = apiUtil.PostApi("http://192.168.0.114:7777/test/getFinishStoreOutPlan",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        //出库单据完成接口
        }else if (TypeConstantUtil.API_CKDJWC.equals(type)){
            List<DATALINE> datalineList = new ArrayList<>();
            jsonObject1.put("STORE_OUT_NUM","出库单编码");

            DATALINE dataline1 = new DATALINE();
            dataline1.setITEM_ID("卷烟编码");
            dataline1.setQTY("0");
            dataline1.setQTY_OVER("0");

            DATALINE dataline2 = new DATALINE();
            dataline2.setITEM_ID("卷烟编码");
            dataline2.setQTY("0");
            dataline2.setQTY_OVER("0");

            datalineList.add(dataline1);
            datalineList.add(dataline2);

            jsonObject1.put("DATALINE",datalineList);
            CQWZResult result = apiUtil.PostApi("http://192.168.0.114:7777/test/getUploadStoreOutLine",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        //仓储预出库接口
        }else if (TypeConstantUtil.API_CCYCK.equals(type)){
            jsonObject1.put("WHSE_ID","仓库编码");
            jsonObject1.put("BORN_DATE","订单日期");
            CQWZResult result = apiUtil.PostApi("http://192.168.0.114:7777/test/getPreStoreOut",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                //JSONObject 转 Entity
                JSONObject dataset =(JSONObject) result.getDATASET();
                PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(dataset)).toJavaObject(PushStoreIn.class);
                System.out.println(JSON.toJSONString(pushStoreIn));
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        //分拣订单接口
        }else if (TypeConstantUtil.API_FJDD.equals(type)){
            //仓库编码
            String whseId = jsonObject.getString("WHSE_ID");
            //订单日期
            String bornDate = jsonObject.getString("BORN_DATE");
            if (StringUtil.isEmpty(whseId) || StringUtil.isEmpty(bornDate)){
                return CQWZResult.error("仓库编码或订单日期不能为空");
            }
            jsonObject1.put("WHSE_ID",whseId);
            jsonObject1.put("BORN_DATE",bornDate);
            CQWZResult result = apiUtil.PostApi("http://192.168.147.50:7777/test/getFJDD",jsonObject1); // 发请求
            if("000".equals(result.getCODE())){
                JSONArray dataset =(JSONArray) result.getDATASET();
                System.out.println(JSON.toJSONString(result.getDATASET()));
                //JSONArray 转 Entity
                List<PushStoreIn> pushStoreIn = JSONArray.parseArray(JSON.toJSONString(dataset),PushStoreIn.class);
                for (PushStoreIn item : pushStoreIn) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("source",item);
                    map.put("type",type);
                    Result<?> result1 = cqwzFeign.convertEntity(map);
                    Map<String,String> result2 =(Map) result1.getResult();
                    String code = result2.get("code");
                    String msg = result2.get("msg");
                }
                System.out.println(JSON.toJSONString(pushStoreIn));
                return CQWZResult.OK();
            }else {
                return CQWZResult.error(result.getCODE(),result.getMSG());
            }
        }

        return CQWZResult.OK();
    }





}
