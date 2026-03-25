package com.base.modules.wms.report.web.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.util.BrowserUtils;
import com.base.modules.wms.report.utils.webReportSqlUtil;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.DynamicDataSourceModel;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.online.cgreport.entity.OnlCgreportHead;
import org.jeecg.modules.online.cgreport.entity.OnlCgreportItem;
import org.jeecg.modules.online.cgreport.entity.OnlCgreportParam;
import org.jeecg.modules.online.cgreport.mapper.OnlCgreportHeadMapper;
import org.jeecg.modules.online.cgreport.service.IOnlCgreportItemService;
import org.jeecg.modules.online.cgreport.service.IOnlCgreportParamService;
import org.jeecg.modules.online.cgreport.service.a.b;
import org.jeecg.modules.online.cgreport.service.a.c;
import org.jeecg.modules.online.cgreport.util.CgReportSqlUtil;
import org.jeecgframework.poi.excel.ExcelExportUtil;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.params.ExcelExportEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.*;

/**
* @Description: 报表控制器
* @Author:
* @Date:   2022-03-13
* @Version: V1.0
*/
@Api(tags="报表")
@RestController
@RequestMapping("/busi/report")
@Slf4j
public class webReportApiController {
    private static final Logger a = LoggerFactory.getLogger(org.jeecg.modules.online.cgreport.a.a.class);
    @Autowired
    private b cgreportAPIService;
    @Autowired
    private c onlCgreportHeadService;
    @Autowired
    private IOnlCgreportItemService onlCgreportItemService;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private IOnlCgreportParamService onlCgreportParamService;
    @GetMapping({"/getColumnsAndData/{code}"})
    @PermissionData
    public org.jeecg.common.api.vo.Result<?> a(@PathVariable("code") String code, HttpServletRequest req) {
        OnlCgreportHead onlCgreportHead = this.onlCgreportHeadService.getById(code);
        if (onlCgreportHead == null) {
            return org.jeecg.common.api.vo.Result.error("C201(01):[code:%s]实体不存在",code);
        } else {
            org.jeecg.common.api.vo.Result result = this.getDataBycode(code, req);
            if (!result.getCode().equals(200)) {
                return result;
            } else {
                JSONObject jsonObject = JSON.parseObject(JSONObject.toJSONString(result.getResult()));
                JSONArray jsonArray = jsonObject.getJSONArray("records");
                Map mapres = this.onlCgreportHeadService.queryColumnInfo(code, false);
                JSONArray jsonArraycolumns = (JSONArray)mapres.get("columns");
                HashMap dictOptions = new HashMap();
                if (jsonArraycolumns != null) {
                    for(int i = 0; i < jsonArraycolumns.size(); ++i) {
                        JSONObject dictOption = jsonArraycolumns.getJSONObject(i);
                        Object dictcode = dictOption.get("dictCode");
                        if (dictcode != null) {
                            String dictcodestr = dictcode.toString();
                            String dictcodesindex = jsonArraycolumns.getJSONObject(i).getString("dataIndex");
                            List DictModellist = this.onlCgreportHeadService.queryColumnDict(dictcodestr, jsonArray, dictcodesindex);
                            if (DictModellist != null) {
                                dictOptions.put(dictcodesindex, DictModellist);
                                dictOption.put("customRender", dictcodesindex);
                            }
                        }
                    }
                }
                mapres.put("cgreportHeadName", onlCgreportHead.getName());
                mapres.put("data", result.getResult());
                mapres.put("dictOptions", dictOptions);
                return org.jeecg.common.api.vo.Result.ok(mapres);
            }
        }
    }

    /** @deprecated */
    @Deprecated
    @GetMapping({"/getColumns/{code}"})
    public org.jeecg.common.api.vo.Result<?> a(@PathVariable("code") String code) {
        OnlCgreportHead onlCgreportHead = this.onlCgreportHeadService.getById(code);
        if (onlCgreportHead == null) {
            return org.jeecg.common.api.vo.Result.error("C201(02):[code:%s]实体不存在",code);
        } else {
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("cgrhead_id", code);
            queryWrapper.eq("is_show", 1);
            queryWrapper.orderByAsc("order_num");
            List list = this.onlCgreportItemService.list(queryWrapper);
            ArrayList arrayList = new ArrayList();
            HashMap hashMap = new HashMap();
            Iterator iterator = list.iterator();

            while(iterator.hasNext()) {
                OnlCgreportItem onlCgreportItem = (OnlCgreportItem)iterator.next();
                HashMap columnmap = new HashMap(3);
                columnmap.put("title", onlCgreportItem.getFieldTxt());
                columnmap.put("dataIndex", onlCgreportItem.getFieldName());
                columnmap.put("align", "center");
                columnmap.put("sorter", "true");
                arrayList.add(columnmap);
                String dictCode = onlCgreportItem.getDictCode();
                if (oConvertUtils.isNotEmpty(dictCode)) {
                    List listdict = null;
                    if (dictCode.toLowerCase().indexOf("select ") == 0) {
                        List var12 = this.onlCgreportHeadService.getBaseMapper().executeSelete(dictCode);
                        if (var12 != null && var12.size() != 0) {
                            String var13 = JSON.toJSONString(var12);
                            listdict = JSON.parseArray(var13, DictModel.class);
                        }
                    } else {
                        listdict = this.sysBaseAPI.queryDictItemsByCode(dictCode);
                    }

                    if (listdict != null) {
                        hashMap.put(onlCgreportItem.getFieldName(), listdict);
                        columnmap.put("customRender", onlCgreportItem.getFieldName());
                    }
                }
            }

            HashMap hashMapres = new HashMap(1);
            hashMapres.put("columns", arrayList);
            hashMapres.put("dictOptions", hashMap);
            hashMapres.put("cgreportHeadName", onlCgreportHead.getName());
            return org.jeecg.common.api.vo.Result.ok(hashMapres);
        }
    }

    @GetMapping({"/getData/{code}"})
//    @PermissionData
    public org.jeecg.common.api.vo.Result<?> getDataBycode(@PathVariable("code") String code, HttpServletRequest req) {
        Map map = CgReportSqlUtil.a(req);
        map.put("getAll", req.getAttribute("getAll"));

        try {
            return org.jeecg.common.api.vo.Result.OK(this.cgreportAPIService.getDataById(code, map));
        } catch (JeecgBootException e) {
            return org.jeecg.common.api.vo.Result.error(e.getMessage());
        }
    }

    @GetMapping({"/getDataList/{code}"})
//    @PermissionData
    public ResponseEntity<?> getDataList(@PathVariable("code") String code, HttpServletRequest req) {
        Map map = CgReportSqlUtil.a(req);
        map.put("getAll", req.getAttribute("getAll"));
        map.put("pageNo", "1");
        map.put("pageSize", "999999");

        try {
            Object result = this.cgreportAPIService.getDataById(code, map).get("records");
            return new ResponseEntity(result, HttpStatus.OK);
        } catch (JeecgBootException e) {
            return new ResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping({"/getDataObj/{code}"})
    public ResponseEntity<?> getDataObj(@PathVariable("code") String code, HttpServletRequest req) {
        Map map = CgReportSqlUtil.a(req);
        map.put("getAll", req.getAttribute("getAll"));

        try {
            Object records = this.cgreportAPIService.getDataById(code, map).get("records");
            List list;
            String result = JSON.toJSONString(new Object());
            if (records instanceof List){
                list = (List) records;
                if (!CollectionUtils.isEmpty(list)){
                    result = JSON.toJSONString(list.get(0));
                }
            }
            return new ResponseEntity(result, HttpStatus.OK);
        } catch (JeecgBootException e) {
            return new ResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @GetMapping({"/getDataOrderByValue/{code}"})
    @PermissionData
    public org.jeecg.common.api.vo.Result<?> c(@PathVariable("code") String code, HttpServletRequest req) {
        OnlCgreportHead onlCgreportHead = this.onlCgreportHeadService.getById(code);
        if (onlCgreportHead == null) {
            return org.jeecg.common.api.vo.Result.error("C201(03):[code:%s]实体不存在",code);
        } else {
            String sqlstr = onlCgreportHead.getCgrSql().trim();
            String dbSource = onlCgreportHead.getDbSource();

            try {
                Map var6 = webReportSqlUtil.a(req);
                Object var7 = var6.get("order_field");
                Object var8 = var6.get("order_value");
                if (!oConvertUtils.isEmpty(var7) && !oConvertUtils.isEmpty(var8)) {
                    String var9 = "force_" + var7;
                    var6.put(var9, var8);
                    var6.put("getAll", true);
                    Map var10 = this.cgreportAPIService.executeSelectSqlRoute(dbSource, sqlstr, var6, onlCgreportHead.getId());
                    JSONArray var11 = JSON.parseArray(JSON.toJSONString(var10.get("records")));
                    var6.remove(var7.toString());
                    var6.remove(var9);
                    var6.remove("order_field");
                    var6.remove("order_value");
                    var6.put("getAll", req.getAttribute("getAll"));
                    Map var12 = this.cgreportAPIService.executeSelectSqlRoute(dbSource, sqlstr, var6, onlCgreportHead.getId());
                    JSONArray var13 = JSON.parseArray(JSON.toJSONString(var12.get("records")));
                    this.a(var11, var13);
                    var12.put("records", var13);
                    return org.jeecg.common.api.vo.Result.ok(var12);
                } else {
                    return org.jeecg.common.api.vo.Result.error("C201(04):order_field 和 order_value 参数不能为空！");
                }
            } catch (Exception var14) {
                a.error(var14.getMessage(), var14);
                return org.jeecg.common.api.vo.Result.error("C201(05):SQL执行失败：%s" , var14.getMessage());
            }
        }
    }

    private void a(JSONArray var1, JSONArray var2) {
        for(int var3 = 0; var3 < var1.size(); ++var3) {
            JSONObject var4 = var1.getJSONObject(var3);
            String var5 = var4.getString("id");
            int var6 = (int)var2.stream().filter((var1x) -> {
                return var5.equals(((JSONObject)var1x).getString("id"));
            }).count();
            if (var6 == 0) {
                var2.add(0, var4);
            }
        }

    }

    @GetMapping({"/getQueryInfo/{code}"})
    public org.jeecg.common.api.vo.Result<?> b(@PathVariable("code") String var1) {
        try {
            List var2 = this.onlCgreportItemService.getAutoListQueryInfo(var1);
            return org.jeecg.common.api.vo.Result.ok(var2);
        } catch (Exception var3) {
            a.info(var3.getMessage(), var3);
            return org.jeecg.common.api.vo.Result.error("C201(06):[var1:%s]查询失败",var1);
        }
    }

    @GetMapping({"/getParamsInfo/{code}"})
    public org.jeecg.common.api.vo.Result<?> c(@PathVariable("code") String var1) {
        try {
            LambdaQueryWrapper<OnlCgreportParam> var2 = new LambdaQueryWrapper();
            var2.eq(OnlCgreportParam::getCgrheadId, var1);
            List var3 = this.onlCgreportParamService.list(var2);
            return org.jeecg.common.api.vo.Result.ok(var3);
        } catch (Exception var4) {
            a.info(var4.getMessage(), var4);
            return org.jeecg.common.api.vo.Result.error("C201(07):[var1:%s]查询失败",var1);
        }
    }

    @PermissionData
    @RequestMapping({"/exportXls/{reportId}"})
    public void a(@PathVariable("reportId") String var1, HttpServletRequest var2, HttpServletResponse var3) {
        String var4 = "报表";
        String var5 = "导出信息";
        if (!oConvertUtils.isNotEmpty(var1)) {
            throw new JeecgBootException("参数错误");
        } else {
            Map var6 = null;

            try {
                var6 = this.onlCgreportHeadService.queryCgReportConfig(var1);
            } catch (Exception var35) {
                throw new JeecgBootException("动态报表配置不存在!");
            }

            List var7 = (List)var6.get("items");
            var2.setAttribute("getAll", true);
            org.jeecg.common.api.vo.Result var8 = this.getDataBycode(var1, var2);
            List var9 = null;
            if (var8.getCode().equals(200)) {
                Map var10 = (Map)var8.getResult();
                var9 = (List)var10.get("records");
            }

            ArrayList var36 = new ArrayList();
            HashMap var11 = new HashMap();
            HashMap var12 = new HashMap();
            ArrayList var13 = new ArrayList();

            String var15;
            for(int var14 = 0; var14 < var7.size(); ++var14) {
                if ("1".equals(oConvertUtils.getString(((Map)var7.get(var14)).get("is_show")))) {
                    var15 = ((Map)var7.get(var14)).get("field_name").toString();
                    ExcelExportEntity var16 = new ExcelExportEntity(((Map)var7.get(var14)).get("field_txt").toString(), var15, 15);
                    Object var17 = ((Map)var7.get(var14)).get("dict_code");
                    JSONArray var18 = JSONObject.parseArray(JSONObject.toJSONString(var9));
                    List var19 = this.onlCgreportHeadService.queryColumnDict(oConvertUtils.getString(var17), var18, var15);
                    if (var19 != null && var19.size() > 0) {
                        ArrayList var20 = new ArrayList();
                        Iterator var21 = var19.iterator();

                        while(var21.hasNext()) {
                            DictModel var22 = (DictModel)var21.next();
                            var20.add(var22.getText() + "_" + var22.getValue());
                        }

                        var16.setReplace((String[])var20.toArray(new String[var20.size()]));
                    }

                    Object var49 = ((Map)var7.get(var14)).get("replace_val");
                    if (oConvertUtils.isNotEmpty(var49)) {
                        var16.setReplace(var49.toString().split(","));
                    }

                    if (oConvertUtils.isNotEmpty(((Map)var7.get(var14)).get("group_title"))) {
                        String var51 = ((Map)var7.get(var14)).get("group_title").toString();
                        Object var52 = new ArrayList();
                        if (var12.containsKey(var51)) {
                            var52 = var12.get(var51);
                            ((List)var52).add(var15);
                        } else {
                            ExcelExportEntity var23 = new ExcelExportEntity(var51, var51, true);
                            var13.add(var23);
                            ((List)var52).add(var15);
                        }

                        var12.put(var51, var52);
                        var16.setColspan(true);
                    }

                    var13.add(var16);
                }

                if ("1".equals(oConvertUtils.getString(((Map)var7.get(var14)).get("is_total")))) {
                    var36.add(((Map)var7.get(var14)).get("field_name").toString());
                }
            }

            Iterator var37 = var12.entrySet().iterator();

            String var40;
            while(var37.hasNext()) {
                Map.Entry var38 = (Map.Entry)var37.next();
                var40 = (String)var38.getKey();
                List var42 = (List)var38.getValue();
                Iterator var45 = var13.iterator();

                while(var45.hasNext()) {
                    ExcelExportEntity var47 = (ExcelExportEntity)var45.next();
                    if (var40.equals(var47.getName()) && var47.isColspan()) {
                        var47.setSubColumnList(var42);
                    }
                }
            }

            if (var36 != null && var36.size() > 0) {
                var37 = var36.iterator();

                while(var37.hasNext()) {
                    var15 = (String)var37.next();
                    BigDecimal var41 = new BigDecimal("0.0");
                    Iterator var43 = var9.iterator();

                    while(var43.hasNext()) {
                        Map var46 = (Map)var43.next();
                        String var48 = var46.get(var15).toString();
                        if (var48.matches("\\d+(.\\d+)?")) {
                            BigDecimal var50 = new BigDecimal(var48);
                            var41 = var41.add(var50);
                        }
                    }

                    var11.put(var15, var41);
                }

                var9.add(var11);
            }

            var3.setContentType("application/vnd.ms-excel");
            ServletOutputStream var39 = null;

            try {
                var15 = BrowserUtils.checkBrowse(var2);
                if ("MSIE".equalsIgnoreCase(var15.substring(0, 4))) {
                    var3.setHeader("content-disposition", "attachment;filename=" + URLEncoder.encode(var4, "UTF-8") + ".xls");
                } else {
                    var40 = new String(var4.getBytes(StandardCharsets.UTF_8), "ISO8859-1");
                    var3.setHeader("content-disposition", "attachment;filename=" + var40 + ".xls");
                }

                Workbook var44 = ExcelExportUtil.exportExcel(new ExportParams(null, var5), var13, var9);
                var39 = var3.getOutputStream();
                var44.write(var39);
            } catch (Exception var33) {
            } finally {
                try {
                    var39.flush();
                    var39.close();
                } catch (Exception var32) {
                }

            }

        }
    }

    @GetMapping({"/getRpColumns/{code}"})
    public org.jeecg.common.api.vo.Result<?> d(@PathVariable("code") String var1) {
        LambdaQueryWrapper<OnlCgreportHead> var2 = new LambdaQueryWrapper();
        var2.eq(OnlCgreportHead::getCode, var1);
        OnlCgreportHead var3 = this.onlCgreportHeadService.getOne(var2);
        if (var3 == null) {
            return org.jeecg.common.api.vo.Result.error("C201(08):[code:%s]实体不存在",var1);
        } else {
            Map var4 = this.onlCgreportHeadService.queryColumnInfo(var3.getId(), true);
            var4.put("cgRpConfigId", var3.getId());
            var4.put("cgRpConfigName", var3.getName());
            return org.jeecg.common.api.vo.Result.ok(var4);
        }
    }

    @PostMapping({"/testConnection"})
    public org.jeecg.common.api.vo.Result a(@RequestBody DynamicDataSourceModel var1) {
        Connection var2 = null;

        org.jeecg.common.api.vo.Result var4;
        try {
            Class.forName(var1.getDbDriver());
            var2 = DriverManager.getConnection(var1.getDbUrl(), var1.getDbUsername(), var1.getDbPassword());
            org.jeecg.common.api.vo.Result var3;
            if (var2 != null) {
                var3 = org.jeecg.common.api.vo.Result.ok("数据库连接成功");
                return var3;
            }

            var3 = org.jeecg.common.api.vo.Result.error("C201(09):数据库连接失败：错误未知");
            return var3;
        } catch (ClassNotFoundException var17) {
            a.error(var17.toString());
            var4 = org.jeecg.common.api.vo.Result.error("C201(10):数据库连接失败：驱动类不存在");
        } catch (Exception var18) {
            a.error(var18.toString());
            var4 = org.jeecg.common.api.vo.Result.error("C201(11):数据库连接失败：%s" , var18.getMessage());
            return var4;
        } finally {
            try {
                if (var2 != null && !var2.isClosed()) {
                    var2.close();
                }
            } catch (SQLException var16) {
                a.error(var16.toString());
            }

        }

        return var4;
    }

    @GetMapping({"/getReportDictList"})
    public org.jeecg.common.api.vo.Result<?> a(@RequestParam("sql") String var1, @RequestParam(name = "keyword",required = false) String var2) {
        List var3 = this.onlCgreportHeadService.queryDictSelectData(var1, var2);
        return Result.ok(var3);
    }
}
