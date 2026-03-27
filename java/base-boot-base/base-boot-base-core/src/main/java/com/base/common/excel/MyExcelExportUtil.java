package com.base.common.excel;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.TemplateExportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.entity.params.ExcelExportEntity;
import org.jeecgframework.poi.excel.export.template.ExcelExportOfTemplateUtil;
import org.jeecgframework.poi.handler.inter.IExcelExportServer;
import org.jeecgframework.poi.handler.inter.IWriter;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class MyExcelExportUtil {

    public static int USE_SXSSF_LIMIT = 100000;

    private MyExcelExportUtil() {
    }

    public static Workbook exportExcel(ExportParams entity, Class<?> pojoClass, Collection<?> dataSet, String[] exportFields,String lan) {
        Workbook workbook;
        if (ExcelType.HSSF.equals(entity.getType())) {
            workbook = new HSSFWorkbook();
        } else if (dataSet.size() < 1000) {
            workbook = new XSSFWorkbook();
        } else {
            workbook = new SXSSFWorkbook();
        }

        (new MyExcelExportServer() {
            @Override
            public MyExcelBatchExportServer write(Collection<?> data) {

                return null;
            }
        }).createSheet(workbook, entity, pojoClass, dataSet, exportFields,lan);
        return workbook;
    }

    public static Workbook exportExcel(ExportParams entity, Class<?> pojoClass, Collection<?> dataSet) {
        Workbook workbook;
        if (ExcelType.HSSF.equals(entity.getType())) {
            workbook = new HSSFWorkbook();
        } else if (dataSet.size() < 1000) {
            workbook = new XSSFWorkbook();
        } else {
            workbook = new SXSSFWorkbook();
        }

        (new MyExcelExportServer() {
            @Override
            public MyExcelBatchExportServer write(Collection<?> data) {

                return null;
            }
        }).createSheet(workbook, entity, pojoClass, dataSet, null,null);
        return workbook;
    }

    public static Workbook exportExcel(ExportParams entity, List<ExcelExportEntity> entityList, Collection<? extends Map<?, ?>> dataSet) {
        Workbook workbook;
        if (ExcelType.HSSF.equals(entity.getType())) {
            workbook = new HSSFWorkbook();
        } else if (dataSet.size() < 1000) {
            workbook = new XSSFWorkbook();
        } else {
            workbook = new SXSSFWorkbook();
        }

        (new MyExcelExportServer() {
            @Override
            public MyExcelBatchExportServer write(Collection<?> data) {

                return null;
            }
        }).createSheetForMap(workbook, entity, entityList, dataSet);
        return workbook;
    }

    public static Workbook exportExcel(List<Map<String, Object>> list, ExcelType type) {
        Workbook workbook;
        if (ExcelType.HSSF.equals(type)) {
            workbook = new HSSFWorkbook();
        } else {
            workbook = new XSSFWorkbook();
        }

        Iterator var3 = list.iterator();

        while(var3.hasNext()) {
            Map<String, Object> map = (Map)var3.next();
            MyExcelExportServer server = new MyExcelExportServer() {
                @Override
                public MyExcelBatchExportServer write(Collection<?> data) {

                    return null;
                }
            };
            server.createSheet(workbook, (ExportParams)map.get("title"), (Class)map.get("entity"), (Collection)map.get("data"), null,null);
        }

        return workbook;
    }

    public static Workbook exportExcel(TemplateExportParams params, Class<?> pojoClass, Collection<?> dataSet, Map<String, Object> map) {
        return (new ExcelExportOfTemplateUtil()).createExcleByTemplate(params, pojoClass, dataSet, map);
    }

    public static Workbook exportExcel(TemplateExportParams params, Map<String, Object> map) {
        return (new ExcelExportOfTemplateUtil()).createExcleByTemplate(params, null, null, map);
    }

    public static IWriter<Workbook> exportBigExcel(ExportParams entity, Class<?> pojoClass) {
        MyExcelBatchExportServer batchServer = new MyExcelBatchExportServer();
        batchServer.init(entity, pojoClass);
        return batchServer;
    }

    public static IWriter<Workbook> exportBigExcel(ExportParams entity, List<ExcelExportEntity> excelParams) {
        MyExcelBatchExportServer batchServer = new MyExcelBatchExportServer();
        batchServer.init(entity, excelParams);
        return batchServer;
    }

    public static Workbook exportBigExcel(ExportParams entity, Class<?> pojoClass, IExcelExportServer server, Object queryParams) {
        MyExcelBatchExportServer batchServer = new MyExcelBatchExportServer();
        batchServer.init(entity, pojoClass);
        return batchServer.exportBigExcel(server, queryParams);
    }

    public static Workbook exportBigExcel(ExportParams entity, List<ExcelExportEntity> excelParams, IExcelExportServer server, Object queryParams) {
        MyExcelBatchExportServer batchServer = new MyExcelBatchExportServer();
        batchServer.init(entity, excelParams);
        return batchServer.exportBigExcel(server, queryParams);
    }
}
