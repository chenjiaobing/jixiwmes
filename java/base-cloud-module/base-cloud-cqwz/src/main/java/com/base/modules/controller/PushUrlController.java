package com.base.modules.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.util.StringUtil;
import com.base.modules.entity.Cust;
import com.base.modules.entity.PushStoreIn;
import com.base.modules.feign.CqwzFeign;
import com.base.modules.util.CQWZResult;
import com.base.modules.util.TypeConstantUtil;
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
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.base.modules.util.CQWZResult.SC_000;
import static com.base.modules.util.TypeConstantUtil.*;
import static com.base.modules.util.apiUtil.*;
import static com.base.modules.util.apiUtil.AK;


@Api(tags = "获取数据")
@RestController
@RequestMapping("/cqwz/push")
@Slf4j
public class PushUrlController {
    @Autowired
    private CqwzFeign cqwzFeign;

    @AutoLog(value = "4.4.1.表B.1入库单据接收接口")
    @ApiOperation(value = "4.4.1.表B.1入库单据接收接口", notes = "4.4.1.表B.1入库单据接收接口")
    @PostMapping(value = "/pushStoreIn")
    public CQWZResult<?> pushStoreIn(@RequestBody JSONObject jsonObject) throws Exception {
        CQWZResult<?> result = new CQWZResult<>();
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
        try{
            Map<String,Object> map = new HashMap<>();
            map.put("source",pushStoreIn);
            map.put("type",API_RKDJJS);
            Result<?> result1 = cqwzFeign.convertEntity(map);
            Map<String,String> result2 =(Map) result1.getResult();
            String code = result2.get("CODE");
            String msg = result2.get("MSG");
            //TODO 后续代码待完善

        }catch (Exception e){
            e.printStackTrace();
        }
        return CQWZResult.OK();
    }

    @AutoLog(value = "4.4.4.表B.4出库单据接收接口")
    @ApiOperation(value = "4.4.4.表B.4出库单据接收接口", notes = "4.4.4.表B.4出库单据接收接口")
    @PostMapping(value = "/pushStoreOut")
    public CQWZResult<?> pushStoreOut(@RequestBody JSONObject jsonObject) throws Exception {
        CQWZResult<?> result = new CQWZResult<>();
        PushStoreIn pushStoreIn = jsonObject.toJavaObject(PushStoreIn.class);
//        PushStoreIn pushStoreIn = JSONObject.parseObject(JSON.toJSONString(jsonObject)).toJavaObject(PushStoreIn.class);
        try{
            Map<String,Object> map = new HashMap<>();
            map.put("source",pushStoreIn);
            map.put("type",API_CKDJJS);
            Result<?> result1 = cqwzFeign.convertEntity(map);
            Map<String,String> result2 =(Map) result1.getResult();
            String code = result2.get("CODE");
            String msg = result2.get("MSG");
            //TODO 后续代码待完善

        }catch (Exception e){
            e.printStackTrace();
        }
        return CQWZResult.OK();
    }

}



