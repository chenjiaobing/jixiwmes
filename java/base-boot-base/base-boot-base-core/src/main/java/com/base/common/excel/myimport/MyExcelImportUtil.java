package com.base.common.excel.myimport;

import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.entity.result.ExcelImportResult;
import org.jeecgframework.poi.excel.imports.sax.SaxReadExcel;
import org.jeecgframework.poi.excel.imports.sax.parse.ISaxRowRead;
import org.jeecgframework.poi.handler.inter.IExcelReadRowHanlder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;

/**
 * 自定义 Excel 导入工具类
 * 基于 MyExcelImportServer 实现，提供静态导入方法
 */
public class MyExcelImportUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(MyExcelImportUtil.class);

    private MyExcelImportUtil() {
        // 工具类，禁止实例化
    }

    /**
     * 从文件导入 Excel（返回列表）
     */
    public static <T> List<T> importExcel(File file, Class<?> pojoClass, ImportParams params) {
        try (FileInputStream in = new FileInputStream(file)) {
            return importExcel(in, pojoClass, params);
        } catch (Exception e) {
            LOGGER.error("Excel 导入失败", e);
            return null;
        }
    }

    /**
     * 从流导入 Excel（返回列表）
     */
    public static <T> List<T> importExcel(InputStream inputstream, Class<?> pojoClass, ImportParams params) throws Exception {
        ExcelImportResult<T> result = new MyExcelImportServer().importExcelByIs(inputstream, pojoClass, params);
        return result.getList();
    }

    /**
     * 从流导入 Excel（带校验结果）
     */
    public static <T> ExcelImportResult<T> importExcelVerify(InputStream inputstream, Class<?> pojoClass, ImportParams params) throws Exception {
        return new MyExcelImportServer().importExcelByIs(inputstream, pojoClass, params);
    }

    /**
     * 从文件导入 Excel（带校验结果）
     */
    public static <T> ExcelImportResult<T> importExcelVerify(File file, Class<?> pojoClass, ImportParams params) {
        try (FileInputStream in = new FileInputStream(file)) {
            return importExcelVerify(in, pojoClass, params);
        } catch (Exception e) {
            LOGGER.error("Excel 导入校验失败", e);
            return null;
        }
    }

    /**
     * SAX 模式导入（大数据量）
     */
    public static <T> List<T> importExcelBySax(InputStream inputstream, Class<?> pojoClass, ImportParams params) {
        return new SaxReadExcel().readExcel(inputstream, pojoClass, params, null, null);
    }

    /**
     * SAX 模式导入（带行处理器）
     */
    public static <T> void importExcelBySax(InputStream inputstream, Class<?> pojoClass, ImportParams params, IExcelReadRowHanlder handler) {
        new SaxReadExcel().readExcel(inputstream, pojoClass, params, null, handler);
    }

    /**
     * SAX 模式导入（自定义行解析）
     */
    public static <T> List<T> importExcelBySax(InputStream inputstream, ISaxRowRead rowRead) {
        return new SaxReadExcel().readExcel(inputstream, null, null, rowRead, null);
    }

}