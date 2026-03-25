package com.base.common.excel.myimport;

import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.entity.result.ExcelImportResult;
import org.jeecgframework.poi.excel.imports.ExcelImportServer;
import org.jeecgframework.poi.excel.imports.sax.SaxReadExcel;
import org.jeecgframework.poi.excel.imports.sax.parse.ISaxRowRead;
import org.jeecgframework.poi.handler.inter.IExcelReadRowHanlder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class MyExcelImportUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(MyExcelImportUtil.class);

    private MyExcelImportUtil() {
    }

    public static <T> List<T> importExcel(File file, Class<?> pojoClass, ImportParams params) {
        FileInputStream in = null;
        List result = null;

        try {
            in = new FileInputStream(file);
            result = (new MyExcelImportServer()).importExcelByIs(in, pojoClass, params).getList();
        } catch (Exception var14) {
            LOGGER.error(var14.getMessage(), var14);
        } finally {
            try {
                in.close();
            } catch (IOException var13) {
                LOGGER.error(var13.getMessage(), var13);
            }

        }

        return result;
    }

    public static <T> List<T> importExcel(InputStream inputstream, Class<?> pojoClass, ImportParams params) throws Exception {
        return (new MyExcelImportServer()).importExcelByIs(inputstream, pojoClass, params).getList();
    }

    public static <T> ExcelImportResult<T> importExcelVerify(InputStream inputstream, Class<?> pojoClass, ImportParams params) throws Exception {
        return (new MyExcelImportServer()).importExcelByIs(inputstream, pojoClass, params);
    }

    public static <T> ExcelImportResult<T> importExcelVerify(File file, Class<?> pojoClass, ImportParams params) {
        FileInputStream in = null;

        try {
            in = new FileInputStream(file);
            ExcelImportResult var4 = (new MyExcelImportServer()).importExcelByIs(in, pojoClass, params);
            return var4;
        } catch (Exception var14) {
            LOGGER.error(var14.getMessage(), var14);
        } finally {
            try {
                in.close();
            } catch (IOException var13) {
                LOGGER.error(var13.getMessage(), var13);
            }

        }

        return null;
    }

    public static <T> List<T> importExcelBySax(InputStream inputstream, Class<?> pojoClass, ImportParams params) {
        return (new SaxReadExcel()).readExcel(inputstream, pojoClass, params, null, null);
    }

    public static void importExcelBySax(InputStream inputstream, Class<?> pojoClass, ImportParams params, IExcelReadRowHanlder hanlder) {
        (new SaxReadExcel()).readExcel(inputstream, pojoClass, params, null, hanlder);
    }

    public static <T> List<T> importExcelBySax(InputStream inputstream, ISaxRowRead rowRead) {
        return (new SaxReadExcel()).readExcel(inputstream, null, null, rowRead, null);
    }

}
