package com.base.common.excel;

import com.base.common.util.InterExpUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.jeecgframework.poi.excel.annotation.ExcelTarget;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.entity.params.ExcelExportEntity;
import org.jeecgframework.poi.excel.export.styler.IExcelExportStyler;
import org.jeecgframework.poi.exception.excel.ExcelExportException;
import org.jeecgframework.poi.exception.excel.enums.ExcelExportEnum;
import org.jeecgframework.poi.util.PoiExcelGraphDataUtil;
import org.jeecgframework.poi.util.PoiPublicUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.*;

public abstract class MyExcelExportServer extends MyExcelExportBase {
    private static final Logger LOGGER = LoggerFactory.getLogger(MyExcelExportServer.class);
    private static final int MAX_NUM = 60000;

    public MyExcelExportServer() {
    }

    protected int createHeaderAndTitle(ExportParams entity, Sheet sheet, Workbook workbook, List<ExcelExportEntity> excelParams) {
        int rows = 0;
        int fieldWidth = getFieldWidth(excelParams);
        if (entity.getTitle() != null) {
            rows += createHeaderRow(entity, sheet, workbook, fieldWidth);
        }
        rows += createTitleRow(entity, sheet, workbook, rows, excelParams);
        if (entity.isFixedTitle()) {
            sheet.createFreezePane(0, rows, 0, rows);
        }
        return rows;
    }

    public int createHeaderRow(ExportParams entity, Sheet sheet, Workbook workbook, int fieldWidth) {
        Row row = sheet.createRow(0);
        row.setHeight(entity.getTitleHeight());
        CellStyle headerStyle = getExcelExportStyler().getHeaderStyle(entity.getHeaderColor());
        createStringCell(row, 0, entity.getTitle(), headerStyle, null);

        for (int i = 1; i <= fieldWidth; i++) {
            createStringCell(row, i, "", headerStyle, null);
        }

        try {
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, fieldWidth));
        } catch (Exception e) {
            LOGGER.error("合并单元格错误：{}", e.getMessage());
        }

        if (entity.getSecondTitle() == null) {
            return 1;
        } else {
            row = sheet.createRow(1);
            row.setHeight(entity.getSecondTitleHeight());
            CellStyle style = workbook.createCellStyle();
            style.setAlignment(HorizontalAlignment.RIGHT);
            createStringCell(row, 0, entity.getSecondTitle(), style, null);

            for (int i = 1; i <= fieldWidth; i++) {
                createStringCell(row, i, "", headerStyle, null);
            }

            try {
                sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, fieldWidth));
            } catch (Exception e) {
                LOGGER.error("合并单元格错误：{}", e.getMessage());
            }
            return 2;
        }
    }

    public void createSheet(Workbook workbook, ExportParams entity, Class<?> pojoClass,
                            Collection<?> dataSet, String[] exportFields, String lan) {
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Excel export start ,class is {}", pojoClass);
            LOGGER.debug("Excel version is {}", entity.getType() == ExcelType.HSSF ? "03" : "07");
        }

        if (workbook == null || entity == null || pojoClass == null || dataSet == null) {
            throw new ExcelExportException(ExcelExportEnum.PARAMETER_ERROR);
        }

        super.type = entity.getType();
        int maxNum = (type == ExcelType.XSSF) ? 1000000 : MAX_NUM;

        Sheet sheet;
        try {
            sheet = workbook.createSheet(InterExpUtil.exp(entity.getSheetName()));
        } catch (Exception e) {
            sheet = workbook.createSheet();
        }

        try {
            this.dataHanlder = entity.getDataHanlder();
            if (dataHanlder != null && dataHanlder.getNeedHandlerFields() != null) {
                needHanlderList = Arrays.asList(dataHanlder.getNeedHandlerFields());
            }

            IExcelExportStyler styler = (IExcelExportStyler) entity.getStyle().getConstructor(Workbook.class).newInstance(workbook);
            setExcelExportStyler(styler);

            Drawing<?> patriarch = sheet.createDrawingPatriarch();
            List<ExcelExportEntity> excelParams = new ArrayList<>();
            if (entity.isAddIndex()) {
                excelParams.add(indexExcelEntity(entity));
            }

            Field[] fields = PoiPublicUtil.getClassFields(pojoClass);
            if (exportFields != null && exportFields.length > 0) {
                List<Field> fieldList = new ArrayList<>(Arrays.asList(fields));
                fieldList.removeIf(f -> !Arrays.asList(exportFields).contains(f.getName()));
                fields = fieldList.toArray(new Field[0]);
            }

            String targetId = getTargetId(pojoClass);
            getAllExcelField(entity.getExclusions(), targetId, fields, excelParams, pojoClass, null, lan);
            reConfigExcelExportParams(excelParams, entity);

            int index = entity.isCreateHeadRows() ? createHeaderAndTitle(entity, sheet, workbook, excelParams) : 0;
            setCellWith(excelParams, sheet);
            setColumnHidden(excelParams, sheet);
            short rowHeight = getRowHeight(excelParams);
            setCurrentIndex(1);

            List<Object> tempList = new ArrayList<>();
            Iterator<?> it = dataSet.iterator();
            while (it.hasNext() && index < maxNum) {
                Object obj = it.next();
                index += createCells(patriarch, index, obj, excelParams, sheet, workbook, rowHeight);
                tempList.add(obj);
            }

            mergeCells(sheet, excelParams, index);
            if (entity.getFreezeCol() != 0) {
                sheet.createFreezePane(entity.getFreezeCol(), 0, entity.getFreezeCol(), 0);
            }

            // 移除已导出数据
            for (Object o : tempList) {
                dataSet.remove(o);
            }

            addStatisticsRow(getExcelExportStyler().getStyles(true, null), sheet);
            if (!dataSet.isEmpty()) {
                createSheet(workbook, entity, pojoClass, dataSet, exportFields, lan);
            }

        } catch (Exception e) {
            LOGGER.error("Excel 导出失败", e);
            throw new ExcelExportException(ExcelExportEnum.EXPORT_ERROR, e);
        }
    }

    public void createSheetForMap(Workbook workbook, ExportParams entity,
                                  List<ExcelExportEntity> entityList,
                                  Collection<? extends Map<?, ?>> dataSet) {
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Excel version is {}", entity.getType() == ExcelType.HSSF ? "03" : "07");
        }

        if (workbook == null || entity == null || entityList == null || dataSet == null) {
            throw new ExcelExportException(ExcelExportEnum.PARAMETER_ERROR);
        }

        super.type = entity.getType();
        int maxNum = (type == ExcelType.XSSF) ? 1000000 : MAX_NUM;

        Sheet sheet;
        try {
            sheet = workbook.createSheet(entity.getSheetName());
        } catch (Exception e) {
            sheet = workbook.createSheet();
        }

        try {
            this.dataHanlder = entity.getDataHanlder();
            if (dataHanlder != null && dataHanlder.getNeedHandlerFields() != null) {
                needHanlderList = Arrays.asList(dataHanlder.getNeedHandlerFields());
            }

            IExcelExportStyler styler = (IExcelExportStyler) entity.getStyle().getConstructor(Workbook.class).newInstance(workbook);
            setExcelExportStyler(styler);

            Drawing<?> patriarch = sheet.createDrawingPatriarch();
            List<ExcelExportEntity> excelParams = new ArrayList<>();
            if (entity.isAddIndex()) {
                excelParams.add(indexExcelEntity(entity));
            }
            excelParams.addAll(entityList);
            sortAllParams(excelParams);

            int index = entity.isCreateHeadRows() ? createHeaderAndTitle(entity, sheet, workbook, excelParams) : 0;
            setCellWith(excelParams, sheet);
            setColumnHidden(excelParams, sheet);
            short rowHeight = getRowHeight(excelParams);
            setCurrentIndex(1);

            List<Object> tempList = new ArrayList<>();
            Iterator<?> it = dataSet.iterator();
            while (it.hasNext() && index < maxNum) {
                Object obj = it.next();
                index += createCells(patriarch, index, obj, excelParams, sheet, workbook, rowHeight);
                tempList.add(obj);
            }

            if (entity.getFreezeCol() != 0) {
                sheet.createFreezePane(entity.getFreezeCol(), 0, entity.getFreezeCol(), 0);
            }
            mergeCells(sheet, excelParams, index);

            // 移除已导出数据
            for (Object o : tempList) {
                dataSet.remove(o);
            }

            if (!dataSet.isEmpty()) {
                createSheetForMap(workbook, entity, entityList, dataSet);
            }

        } catch (Exception e) {
            LOGGER.error("Excel 导出失败", e);
            throw new ExcelExportException(ExcelExportEnum.EXPORT_ERROR, e);
        }
    }

    private int createTitleRow(ExportParams title, Sheet sheet, Workbook workbook,
                               int index, List<ExcelExportEntity> excelParams) {
        Row row = sheet.createRow(index);
        int rows = getRowNums(excelParams);
        row.setHeight((short) 450);
        Row listRow = null;
        if (rows == 2) {
            listRow = sheet.createRow(index + 1);
            listRow.setHeight((short) 450);
        }

        int cellIndex = 0;
        CellStyle titleStyle = getExcelExportStyler().getTitleStyle(title.getColor());

        for (ExcelExportEntity entity : excelParams) {
            if (entity.isColspan()) {
                entity.initSubExportEntity(excelParams);
            }

            if (StringUtils.isNotBlank(entity.getName())) {
                createStringCell(row, cellIndex, entity.getName(), titleStyle, entity);
            }

            if (entity.getList() != null) {
                List<ExcelExportEntity> subList = entity.getList();
                if (StringUtils.isNotBlank(entity.getName())) {
                    try {
                        sheet.addMergedRegion(new CellRangeAddress(index, index, cellIndex, cellIndex + subList.size() - 1));
                    } catch (Exception e) {
                        LOGGER.error("合并单元格错误：{}", e.getMessage());
                    }
                }

                for (ExcelExportEntity sub : subList) {
                    createStringCell(rows == 2 ? listRow : row, cellIndex++, sub.getName(), titleStyle, entity);
                }
                cellIndex--;

            } else if (rows == 2) {
                createStringCell(listRow, cellIndex, "", titleStyle, entity);
                try {
                    sheet.addMergedRegion(new CellRangeAddress(index, index + 1, cellIndex, cellIndex));
                } catch (Exception e) {
                    LOGGER.error("合并单元格错误：{}", e.getMessage());
                }
            }
            cellIndex++;
        }
        return rows;
    }

    private int getRowNums(List<ExcelExportEntity> excelParams) {
        for (ExcelExportEntity entity : excelParams) {
            if ((entity.getList() != null || entity.isColspan()) && StringUtils.isNotBlank(entity.getName())) {
                return 2;
            }
        }
        return 1;
    }

    protected ExcelExportEntity indexExcelEntity(ExportParams entity) {
        ExcelExportEntity exportEntity = new ExcelExportEntity();
        exportEntity.setOrderNum(0);
        exportEntity.setName(entity.getIndexName());
        exportEntity.setWidth(10);
        exportEntity.setFormat("isAddIndex");
        return exportEntity;
    }

    protected void insertDataToSheet(Workbook workbook, ExportParams entity,
                                     List<ExcelExportEntity> entityList,
                                     Collection<? extends Map<?, ?>> dataSet, Sheet sheet) {
        try {
            this.dataHanlder = entity.getDataHanlder();
            if (dataHanlder != null && dataHanlder.getNeedHandlerFields() != null) {
                needHanlderList = Arrays.asList(dataHanlder.getNeedHandlerFields());
            }

            IExcelExportStyler styler = (IExcelExportStyler) entity.getStyle().getConstructor(Workbook.class).newInstance(workbook);
            setExcelExportStyler(styler);

            Drawing<?> patriarch = PoiExcelGraphDataUtil.getDrawingPatriarch(sheet);
            List<ExcelExportEntity> excelParams = new ArrayList<>();
            if (entity.isAddIndex()) {
                excelParams.add(indexExcelEntity(entity));
            }
            excelParams.addAll(entityList);
            sortAllParams(excelParams);

            int index = entity.isCreateHeadRows() ? createHeaderAndTitle(entity, sheet, workbook, excelParams) : 0;
            setCellWith(excelParams, sheet);
            setColumnHidden(excelParams, sheet);
            short rowHeight = entity.getHeight() != 0 ? entity.getHeight() : getRowHeight(excelParams);
            setCurrentIndex(1);

            List<Object> tempList = new ArrayList<>();
            Iterator<?> it = dataSet.iterator();
            int maxNum = (type == ExcelType.XSSF) ? 1000000 : MAX_NUM;

            while (it.hasNext() && index < maxNum) {
                Object obj = it.next();
                index += createCells(patriarch, index, obj, excelParams, sheet, workbook, rowHeight, 0)[0];
                tempList.add(obj);
            }

            if (entity.getFreezeCol() != 0) {
                sheet.createFreezePane(entity.getFreezeCol(), 0, entity.getFreezeCol(), 0);
            }
            mergeCells(sheet, excelParams, index);

            // 移除已导出数据
            for (Object o : tempList) {
                dataSet.remove(o);
            }

            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("List data more than max ,data size is {}", dataSet.size());
            }

            if (!dataSet.isEmpty()) {
                createSheetForMap(workbook, entity, entityList, dataSet);
            } else {
                addStatisticsRow(getExcelExportStyler().getStyles(true, null), sheet);
            }

        } catch (Exception e) {
            LOGGER.error("Excel 插入数据失败", e);
            throw new ExcelExportException(ExcelExportEnum.EXPORT_ERROR, e);
        }
    }

    private String getTargetId(Class<?> pojoClass) {
        ExcelTarget target = pojoClass.getAnnotation(ExcelTarget.class);
        return target == null ? null : target.value();
    }

    public void reConfigExcelExportParams(List<ExcelExportEntity> excelParams, ExportParams entity) {
        // 可根据需要重写配置
    }
}