package com.base.modules.mes.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;

/**
 * BOM Excel 模板生成器
 * 
 * @author MES
 * @date 2026-03-28
 */
@Component
public class BomExcelTemplateGenerator {

    /**
     * 生成 BOM 导入模板
     */
    public void generateTemplate(OutputStream outputStream) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("BOM 导入模板");

        // 设置列宽
        sheet.setColumnWidth(0, 20 * 256);
        sheet.setColumnWidth(1, 30 * 256);
        sheet.setColumnWidth(2, 20 * 256);
        sheet.setColumnWidth(3, 15 * 256);
        sheet.setColumnWidth(4, 15 * 256);
        sheet.setColumnWidth(5, 15 * 256);
        sheet.setColumnWidth(6, 15 * 256);
        sheet.setColumnWidth(7, 30 * 256);

        // 创建标题行
        Row titleRow = sheet.createRow(0);
        titleRow.setHeightInPoints(25);
        
        String[] headers = {
            "父项物料 ID*", "子项物料 ID*", "子项物料编码*", "子项物料名称*",
            "规格型号", "单位", "使用比例*", "是否启用 (Y/N)*", "备注"
        };

        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 11);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = titleRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 创建示例数据行
        Row dataRow = sheet.createRow(1);
        String[] exampleData = {
            "100", "101", "ITEM-001", "示例物料 A",
            "SPEC-001", "PCS", "1.0", "Y", "示例备注"
        };

        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setAlignment(HorizontalAlignment.LEFT);
        dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);

        for (int i = 0; i < exampleData.length; i++) {
            Cell cell = dataRow.createCell(i);
            cell.setCellValue(exampleData[i]);
            cell.setCellStyle(dataStyle);
        }

        // 设置数据验证（下拉框）
        setDataValidation(sheet, workbook);

        // 自动调整行高
        sheet.setDefaultRowHeightInPoints(18);

        // 写入输出流
        workbook.write(outputStream);
        outputStream.flush();
        outputStream.close();
        workbook.close();
    }

    /**
     * 设置数据验证
     */
    private void setDataValidation(Sheet sheet, Workbook workbook) {
        // 创建是否启用的下拉列表
        String[] enableFlags = {"Y", "N"};
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = helper.createExplicitListConstraint(enableFlags);
        
        CellRangeAddressList addressList = new CellRangeAddressList(2, 1000, 7, 7);
        DataValidation validation = helper.createValidation(constraint, addressList);
        validation.setErrorStyle(DataValidation.ErrorStyle.STOP);
        sheet.addValidationData(validation);
    }
}
