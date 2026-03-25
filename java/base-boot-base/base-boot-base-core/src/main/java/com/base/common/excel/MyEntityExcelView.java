package com.base.common.excel;

import com.base.common.constant.RedisKeyConstant;
import com.base.common.util.*;
import com.base.modules.base.service.IBaseDownloadLogService;
import com.base.modules.base.service.impl.BaseDownloadLogServiceImpl;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.MiniAbstractExcelView;
import org.springframework.stereotype.Controller;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Controller("MyEntityExcelView")
public class MyEntityExcelView extends MiniAbstractExcelView {

    private final static boolean download = true;

    public MyEntityExcelView() {
    }

    protected void renderMergedOutputModel(Map<String, Object> model, HttpServletRequest request, HttpServletResponse response) throws Exception {
        String codedFileName = "临时文件";
        Workbook workbook = null;
        String[] exportFields = null;
        Object exportFieldStr = model.get("exportFields");
        if (exportFieldStr != null && exportFieldStr != "") {
            exportFields = exportFieldStr.toString().split(",");
        }

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        RedisUtil redisUtil = SpringContextHolder.getBean(RedisUtil.class);
        String lan = "CN";
        if(sysUser!=null){
            lan = (String)redisUtil.get(RedisKeyConstant.USER_INTER_EXP_PREFIX+sysUser.getUsername());
            if(StringUtil.isEmpty(lan)){
                lan = "CN";
            }
        }

        String savepath = "";
        if (model.containsKey("mapList")) {
            List<Map<String, Object>> list = (List)model.get("mapList");
            if (list.size() == 0) {
                throw new RuntimeException("MAP_LIST IS NULL");
            }
            savepath = ((ExportParams) list.get(0).get("params")).getImageBasePath();
            workbook = MyExcelExportUtil.exportExcel((ExportParams) list.get(0).get("params"), (Class) list.get(0).get("entity"), (Collection) list.get(0).get("data"), exportFields,lan);

            for(int i = 1; i < list.size(); ++i) {
                (new MyExcelExportServer()).createSheet(workbook, (ExportParams) list.get(i).get("params"), (Class) list.get(i).get("entity"), (Collection) list.get(i).get("data"), exportFields,lan);
            }
        } else {
            savepath = ((ExportParams)model.get("params")).getImageBasePath();
            workbook = MyExcelExportUtil.exportExcel((ExportParams)model.get("params"), (Class)model.get("entity"), (Collection)model.get("data"), exportFields,lan);
        }

        if (model.containsKey("fileName")) {
            codedFileName = (String)model.get("fileName");
        }

        codedFileName = codedFileName+ UUIDGenerator.generate();

        if (workbook instanceof HSSFWorkbook) {
            codedFileName = codedFileName + ".xls";
        } else {
            codedFileName = codedFileName + ".xlsx";
        }
        if(download){
            String today = DateUtils.getDate("yyyyMMdd");
            if(!savepath.endsWith("/")){
                savepath=savepath+"/";
            }
            savepath+="filedown/"+today;
            File mypath = new File(savepath);
            if(!mypath.exists()){
                mypath.mkdirs();
            }
            savepath+="/"+codedFileName;
            //保存下载地址到本地
            FileOutputStream fileOutputStream = new FileOutputStream(savepath);
            workbook.write(fileOutputStream);
            fileOutputStream.close();
            //记录日志
            DownloadLogUtil.savelog(savepath,"export");
        }

        if (this.isIE(request)) {
            codedFileName = URLEncoder.encode(codedFileName, "UTF8");
        } else {
            codedFileName = new String(codedFileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);
        }

        response.setHeader("content-disposition", "attachment;filename=" + codedFileName);
        ServletOutputStream out = response.getOutputStream();
        workbook.write(out);
        out.flush();
    }
}
