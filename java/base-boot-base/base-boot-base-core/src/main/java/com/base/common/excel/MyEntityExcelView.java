package com.base.common.excel;

import com.base.common.constant.RedisKeyConstant;
import com.base.common.util.*;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.MiniAbstractExcelView;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Controller;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Controller("MyEntityExcelView")
public class MyEntityExcelView extends MiniAbstractExcelView {

    private static final boolean DOWNLOAD = true;

    public MyEntityExcelView() {
    }

    @Override
    protected void renderMergedOutputModel(Map<String, Object> model,
                                           @NotNull HttpServletRequest request,
                                           @NotNull HttpServletResponse response) throws Exception {
        String codedFileName = "临时文件";
        Workbook workbook;
        String[] exportFields = null;

        // ====================== 1. 获取导出字段 ======================
        Object exportFieldObj = model.get("exportFields");
        if (exportFieldObj instanceof String && StringUtil.isNotEmpty(exportFieldObj)) {
            exportFields = ((String) exportFieldObj).split(",");
        }

        // ====================== 2. 获取当前用户语言 ======================
        String lan = "CN";
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser != null) {
            RedisUtil redisUtil = SpringContextHolder.getBean(RedisUtil.class);
            String userLan = (String) redisUtil.get(RedisKeyConstant.USER_INTER_EXP_PREFIX + sysUser.getUsername());
            if (StringUtil.isNotEmpty(userLan)) {
                lan = userLan;
            }
        }

        // ====================== 3. 构建 Workbook ======================
        String savePath = "";
        if (model.containsKey("mapList")) {
            List<Map<String, Object>> list = castMapList(model.get("mapList"));
            if (list.isEmpty()) {
                throw new RuntimeException("MAP_LIST IS NULL");
            }
            Map<String, Object> first = list.get(0);
            savePath = ((ExportParams) first.get("params")).getImageBasePath();

            workbook = MyExcelExportUtil.exportExcel(
                    (ExportParams) first.get("params"),
                    (Class<?>) first.get("entity"),
                    (Collection<?>) first.get("data"),
                    exportFields,
                    lan
            );
            // 多 sheet
            for (int i = 1; i < list.size(); i++) {
                Map<String, Object> map = list.get(i);
                new MyExcelExportServer() {
                    @Override
                    public MyExcelBatchExportServer write(Collection<?> data) {
                        return null;
                    }
                }.createSheet(
                        workbook,
                        (ExportParams) map.get("params"),
                        (Class<?>) map.get("entity"),
                        (Collection<?>) map.get("data"),
                        exportFields,
                        lan
                );
            }
        } else {
            ExportParams params = (ExportParams) model.get("params");
            savePath = params.getImageBasePath();
            workbook = MyExcelExportUtil.exportExcel(
                    params,
                    (Class<?>) model.get("entity"),
                    (Collection<?>) model.get("data"),
                    exportFields,
                    lan
            );
        }

        // ====================== 4. 文件名处理 ======================
        if (model.containsKey("fileName")) {
            codedFileName = (String) model.get("fileName");
        }
        codedFileName += UUIDGenerator.generate();

        // 后缀
        if (workbook instanceof HSSFWorkbook) {
            codedFileName += ".xls";
        } else {
            codedFileName += ".xlsx";
        }

        // ====================== 5. 保存文件到本地（可选） ======================
        if (DOWNLOAD) {
            String today = DateUtils.getDate("yyyyMMdd");
            if (!savePath.endsWith("/")) {
                savePath += "/";
            }
            savePath += "filedown/" + today;

            File pathFile = new File(savePath);
            if (!pathFile.exists() && !pathFile.mkdirs()) {
                throw new IOException("创建导出目录失败：" + savePath);
            }

            String fullPath = savePath + "/" + codedFileName;
            // try-with-resources 自动关闭流
            try (FileOutputStream fos = new FileOutputStream(fullPath)) {
                workbook.write(fos);
            }
            // 记录下载日志
            DownloadLogUtil.savelog(fullPath, "export");
        }

        // ====================== 6. 浏览器下载 ======================
        if (isIE(request)) {
            codedFileName = URLEncoder.encode(codedFileName, StandardCharsets.UTF_8.name());
        } else {
            codedFileName = new String(codedFileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);
        }

        response.setHeader("content-disposition", "attachment;filename=" + codedFileName);
        try (ServletOutputStream out = response.getOutputStream()) {
            workbook.write(out);
            out.flush();
        }
    }

    /**
     * 安全强转 mapList，消除泛型警告
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> castMapList(Object obj) {
        return (List<Map<String, Object>>) obj;
    }
}