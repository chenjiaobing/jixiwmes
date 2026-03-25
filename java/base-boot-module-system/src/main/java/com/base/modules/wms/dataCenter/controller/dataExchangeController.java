package com.base.modules.wms.dataCenter.controller;

import java.util.*;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.oss.common.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.util.StringUtil;
import com.base.common.util.dynamic.db.DynamicDBUtil;
import com.base.modules.wms.di.entity.DiItLog;
import com.base.modules.wms.di.entity.DiItMethod;
import com.base.modules.wms.di.mapper.DiItMethodMapper;
import com.base.modules.wms.di.service.IDiItLogService;
import com.base.modules.wms.di.service.IDiItMethodService;
import com.xkcoding.http.HttpUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.online.cgreport.service.a.b;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.hutool.core.date.DateTime.now;

@Api(tags = "数据交换控制器")
@RestController
@RequestMapping("/di/exchange")
@Slf4j
public class dataExchangeController {
    @Autowired
    private IDiItMethodService diItMethodService;
    @Autowired
    private DiItMethodMapper diItMethodMapper;
    @Autowired
    private IDiItLogService diItLogService;
    @Autowired
    private b cgreportAPIService;

    /**
     * 执行数据交换
     *
     * @return
     */
//    @AutoLog(value = "执行数据交换")
    @ApiOperation(value = "执行数据交换", notes = "执行数据交换")
    @GetMapping(value = "/run")
    public Result<?> dataexchange(@RequestParam("ruleno") String ruleno,
                                  @RequestParam(value = "map", required = false) HashMap<String, String> map) {
        log.info("采集规则；ruleno：{}", ruleno);
        return Result.OK(createmesEmMachineDatacoll(ruleno, map));
    }

    public int createmesEmMachineDatacoll(String ruleno, HashMap<String, String> map) {
        LambdaQueryWrapper<DiItMethod> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(DiItMethod::getDiItRuleNo, ruleno);
        List<DiItMethod> list = diItMethodService.list(queryWrapper);
        for (DiItMethod t : list) {
            if ("API".equalsIgnoreCase(t.getDiDsType()) && "SQL".equalsIgnoreCase(t.getDiDdsType())) {
                try {
                    //接口地址  getDiSapi 暂时只能读取返回值为JSONARRAY实体
                    String res = HttpUtil.get(t.getDiSapi());
                    JSONObject jsonres = JSON.parseObject(res);
                    //状态码节点state getDiSstatus
                    String rescode = jsonres.get(t.getDiSstatus()).toString();
                    //保存状态码200 getDiSdata
                    // TODO: 2022/4/16
                    if (rescode.equals(t.getDiSdata())) {
                        //数据码节点	data getDiDatasource
                        JSONArray recordMap = JSON.parseArray(jsonres.get(t.getDiDatasource()).toString());
                        String sql1 = t.getDiDsql();
                        String dcgreportheadkey = t.getDiDdatasource();
                        for (int i = 0; i < recordMap.size(); i++) {
                            //数据保存SQL
                            String sqlout = sql1;
                            JSONObject jsonObject = JSONObject.parseObject(recordMap.getJSONObject(i).toString());
                            for (Map.Entry entry : jsonObject.entrySet()) {
                                sqlout = StringUtils.replace(sqlout, "{" + entry.getKey().toString() + "}", entry.getValue().toString());
                            }
                            try {
                                if (StringUtils.isNullOrEmpty(dcgreportheadkey)) {
                                    diItMethodMapper.creatDatacoll(sqlout);
                                } else {
                                    DynamicDBUtil.findList(dcgreportheadkey, sqlout);
                                }
                            } catch (Exception e) {

                            }
                        }
                    }
                } catch (Exception e) {

                }
            }
            if ("SQL".equalsIgnoreCase(t.getDiDsType())
                    && "SQL".equalsIgnoreCase(t.getDiDdsType())) {
                String scgreportheadkey = t.getDiSdata();//源数据源
                String sSQL = t.getDiSsql();
                String dcgreportheadkey = t.getDiDdatasource();//目的数据源
                List<Map<String, Object>> list1 = new ArrayList<>();
                if (!StringUtils.isNullOrEmpty(sSQL)) {
                    if (map != null) {
                        sSQL = StringUtils.replace(sSQL, "query01", map.get("{query01}") );

                    }
                    if (StringUtils.isNullOrEmpty(scgreportheadkey)) {

                        list1 = diItMethodMapper.selectDatacoll(sSQL);
                    } else {
                        list1 = DynamicDBUtil.findList(scgreportheadkey, sSQL);
                    }
                }
                String code = t.getDiDatasource();//如果是在线开发的数据源则用此种方法
                try {
                    if (StringUtil.isNotEmpty(code)) {
                        Map maps = new HashMap();
                        //map替换sql中数据
                        if (map != null) {
                            for (String key : map.keySet()) {
                                String keys = StringUtil.replace(key, "{", "");
                                keys = StringUtil.replace(keys, "}", "");
                                maps.put(keys, map.get(key));
                            }
                            maps.put("getAll", null);
                            maps.put("pageNo", 1);
                            maps.put("pageSize", 9999);
                            maps.put("_t", "");
                        } else {
                            maps.put("getAll", "true");
                        }
                        Object result = this.cgreportAPIService.getDataById(code, maps).get("records");
                        list1 = (List<Map<String, Object>>) result;
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
                for (Map<String, Object> stringObjectMap : list1) {
                    String dSQL = t.getDiDsql();
                    for (int i = 1; i <= stringObjectMap.size(); i++) {
                        String dataelement = "query" + i;
                        String query01 = "";
                        try {
                            Object o = stringObjectMap.get(dataelement);
                            if (o != null) {
                                query01 = o.toString();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        dSQL = StringUtils.replace(dSQL, "{" + dataelement + "}", query01);
                    }
                    try {
                        if (StringUtils.isNullOrEmpty(dcgreportheadkey)) {
                            String[] split = dSQL.split(";");
                            for (String s : split) {
                                if (!StringUtils.isNullOrEmpty(s)) {
                                    diItMethodMapper.creatDatacoll(s);
                                }
                            }
                        } else {
                            DynamicDBUtil.update(dcgreportheadkey, dSQL);
                        }
                        try{
                            DiItLog diItLog = new DiItLog();
                            diItLog.setCreateTime(now());
                            diItLog.setDiItNo(ruleno);
                            diItLog.setDiItName("");
                            diItLog.setRemark("");
                            diItLog.setDiSdata(stringObjectMap.toString());
                            diItLog.setDiSstatus("");
                            diItLog.setDiDrundata(dSQL);
                            diItLog.setDiDrunstatus("");
                            diItLogService.save(diItLog);
                        }catch (Exception e){
                            e.printStackTrace();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }
            }
        }
        return 1;
    }

}
