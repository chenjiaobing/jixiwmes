package com.base.modules.api;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.aspect.annotation.PermissionData;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.checkerframework.checker.units.qual.C;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.util.BrowserUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.online.cgreport.a.a;
import org.jeecg.modules.online.cgreport.service.IOnlCgreportAPIService;
import org.jeecg.modules.online.cgreport.service.IOnlCgreportHeadService;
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
import org.springframework.web.bind.annotation.*;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Api(tags="在线报表")
@RestController
@RequestMapping("/sys/cgreport")
@Slf4j
public class CgReportController {

    @Autowired
    private IOnlCgreportAPIService cgreportAPIService;
    @Autowired
    private IOnlCgreportHeadService onlCgreportHeadService;
    @Autowired
    private IOnlCgreportItemService onlCgreportItemService;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private IOnlCgreportParamService onlCgreportParamService;

    @GetMapping({"/getData/{code}"})
    public Result<?> b(@PathVariable("code") String var1, HttpServletRequest var2) {
        Map var3 = CgReportSqlUtil.a(var2);
        var3.put("getAll", var2.getAttribute("getAll"));

        try {
            return Result.OK(this.cgreportAPIService.getDataById(var1, var3));
        } catch (JeecgBootException var5) {
            return Result.error(var5.getMessage());
        }
    }

    @RequestMapping({"/exportXls"})
    public void a(HttpServletRequest var2, HttpServletResponse var3,@RequestParam(name="reportId") String reportId) {
        String var1 = reportId;
        String var4 = "报表";
        String var5 = "导出信息";
        if (!oConvertUtils.isNotEmpty(var1)) {
            throw new JeecgBootException("C231(001):参数错误");
        } else {
            Map var6 = null;

            try {
                var6 = this.onlCgreportHeadService.queryCgReportConfig(var1);
            } catch (Exception var35) {
                throw new JeecgBootException("C231(002):动态报表配置不存在!");
            }

            List var7 = (List)var6.get("items");
            var2.setAttribute("getAll", true);
            Result var8 = this.b(var1, var2);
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
                System.out.println("exportxls==1："+var1);
//                var15 = BrowserUtils.checkBrowse(var2);
                var15 = "GOOGLE";
                System.out.println("exportxls==11");
                if ("MSIE".equalsIgnoreCase(var15.substring(0, 4))) {
                    var3.setHeader("content-disposition", "attachment;filename=" + URLEncoder.encode(var4, "UTF-8") + ".xls");
                } else {
                    System.out.println("exportxls==12");
                    var40 = new String(var4.getBytes(StandardCharsets.UTF_8), "ISO8859-1");
                    var3.setHeader("content-disposition", "attachment;filename=" + var40 + ".xls");
                    System.out.println("exportxls==13");
                }
                System.out.println("exportxls==2");
                Workbook var44 = ExcelExportUtil.exportExcel(new ExportParams(null, var5), var13, var9);
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                var44.write(bos);
                var3.addHeader("Content-Length", bos.toByteArray().length + "");
                var39 = var3.getOutputStream();
                bos.writeTo(var39);
                System.out.println("exportxls==3");
            } catch (Exception var33) {
            } finally {
                try {
                    System.out.println("exportxls==4");
                    var39.flush();
                    var39.close();
                    System.out.println("exportxls==5");
                } catch (Exception var32) {
                }

            }

        }
    }
}
