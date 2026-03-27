package com.base.common.excel;

import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.jeecgframework.poi.excel.annotation.ExcelTarget;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.entity.params.ExcelExportEntity;
import org.jeecgframework.poi.excel.export.styler.IExcelExportStyler;
import org.jeecgframework.poi.exception.excel.ExcelExportException;
import org.jeecgframework.poi.exception.excel.enums.ExcelExportEnum;
import org.jeecgframework.poi.handler.inter.IExcelExportServer;
import org.jeecgframework.poi.handler.inter.IWriter;
import org.jeecgframework.poi.util.PoiExcelGraphDataUtil;
import org.jeecgframework.poi.util.PoiPublicUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.*;

/**
 * 大数据量 Excel 批量导出服务
 * 基于 SXSSF 实现，避免内存溢出
 */
public class MyExcelBatchExportServer extends MyExcelExportServer implements IWriter<Workbook> {
    private static final Logger LOGGER = LoggerFactory.getLogger(MyExcelBatchExportServer.class);

    private final Workbook workbook;
    private Sheet sheet;
    private List<ExcelExportEntity> excelParams;
    private ExportParams entity;
    private int titleHeight;
    private Drawing patriarch;
    private short rowHeight;
    private int index;

    public MyExcelBatchExportServer() {
        this.workbook = new SXSSFWorkbook();
    }

    /**
     * 初始化导出配置
     */
    public void init(ExportParams entity, Class<?> pojoClass) {
        List<ExcelExportEntity> excelParams = createExcelExportEntityList(entity, pojoClass);
        init(entity, excelParams);
    }

    /**
     * 初始化导出配置
     */
    public void init(ExportParams entity, List<ExcelExportEntity> excelParams) {
        LOGGER.debug("ExcelBatchExportServer only support SXSSFWorkbook");
        entity.setType(ExcelType.XSSF);
        this.entity = entity;
        this.excelParams = excelParams;
        super.type = entity.getType();

        createSheet(this.workbook, entity, excelParams);
        if (entity.getMaxNum() == 0) {
            entity.setMaxNum(10000);
        }
        insertDataToSheet(this.workbook, entity, excelParams, null, this.sheet);
    }

    /**
     * 创建导出字段列表
     */
    public List<ExcelExportEntity> createExcelExportEntityList(ExportParams entity, Class<?> pojoClass) {
        try {
            List<ExcelExportEntity> excelParams = new ArrayList<>();
            if (entity.isAddIndex()) {
                excelParams.add(indexExcelEntity(entity));
            }

            Field[] fields = PoiPublicUtil.getClassFields(pojoClass);
            String targetId = getTargetId(pojoClass);
            getAllExcelField(entity.getExclusions(), targetId, fields, excelParams, pojoClass, null, null);
            sortAllParams(excelParams);
            return excelParams;
        } catch (Exception e) {
            throw new ExcelExportException(ExcelExportEnum.EXPORT_ERROR, e);
        }
    }

    /**
     * 获取 ExcelTarget ID
     */
    private String getTargetId(Class<?> pojoClass) {
        ExcelTarget target = pojoClass.getAnnotation(ExcelTarget.class);
        return target == null ? null : target.value();
    }

    /**
     * 创建 Sheet
     */
    public void createSheet(Workbook workbook, ExportParams entity, List<ExcelExportEntity> excelParams) {
        if (workbook == null || entity == null || excelParams == null) {
            throw new ExcelExportException(ExcelExportEnum.PARAMETER_ERROR);
        }
        try {
            this.sheet = workbook.createSheet(entity.getSheetName());
        } catch (Exception e) {
            this.sheet = workbook.createSheet();
        }
    }

    /**
     * 插入表头和基础配置
     */
    protected void insertDataToSheet(Workbook workbook, ExportParams entity, List<ExcelExportEntity> entityList,
                                     Collection<? extends Map<?, ?>> dataSet, Sheet sheet) {
        try {
            this.dataHanlder = entity.getDataHanlder();
            if (this.dataHanlder != null && this.dataHanlder.getNeedHandlerFields() != null) {
                this.needHanlderList = Arrays.asList(this.dataHanlder.getNeedHandlerFields());
            }

            IExcelExportStyler styler = (IExcelExportStyler) entity.getStyle().getConstructor(Workbook.class).newInstance(workbook);
            setExcelExportStyler(styler);

            this.patriarch = PoiExcelGraphDataUtil.getDrawingPatriarch(sheet);
            List<ExcelExportEntity> excelParams = new ArrayList<>();
            if (entity.isAddIndex()) {
                excelParams.add(indexExcelEntity(entity));
            }

            excelParams.addAll(entityList);
            sortAllParams(excelParams);
            this.index = entity.isCreateHeadRows() ? createHeaderAndTitle(entity, sheet, workbook, excelParams) : 0;
            this.titleHeight = this.index;
            setCellWith(excelParams, sheet);
            setColumnHidden(excelParams, sheet);
            this.rowHeight = getRowHeight(excelParams);
            setCurrentIndex(1);
        } catch (Exception e) {
            LOGGER.error("Excel 表头创建失败", e);
            throw new ExcelExportException(ExcelExportEnum.EXPORT_ERROR, e);
        }
    }

    /**
     * 大数据量分页导出
     */
    public Workbook exportBigExcel(IExcelExportServer server, Object queryParams) {
        int page = 1;
        List<?> list;
        while ((list = server.selectListForExcelExport(queryParams, page++)) != null && !list.isEmpty()) {
            write(list);
        }
        return close();
    }

    /**
     * 获取 workbook
     */
    @Override
    public Workbook get() {
        return this.workbook;
    }

    /**
     * 写入数据
     *
     * @return
     */
    @Override
    public MyExcelBatchExportServer write(Collection data) {
        if (sheet.getLastRowNum() + data.size() > entity.getMaxNum()) {
            sheet = workbook.createSheet();
            index = 0;
        }

        for (Object t : data) {
            try {
                int[] result = createCells(patriarch, index, t, excelParams, sheet, workbook, rowHeight, 0);
                index += result[0];
            } catch (Exception e) {
                LOGGER.error("Excel 行写入失败", e);
                throw new ExcelExportException(ExcelExportEnum.EXPORT_ERROR, e);
            }
        }
        return this;
    }

    /**
     * 关闭并完成导出
     */
    @Override
    public Workbook close() {
        if (entity.getFreezeCol() != 0) {
            sheet.createFreezePane(entity.getFreezeCol(), titleHeight, entity.getFreezeCol(), titleHeight);
        }
        mergeCells(sheet, excelParams, titleHeight);
        addStatisticsRow(getExcelExportStyler().getStyles(true, null), sheet);
        return workbook;
    }

    /**
     * 创建序号列
     */
    public ExcelExportEntity indexExcelEntity(ExportParams entity) {
        ExcelExportEntity exportEntity = new ExcelExportEntity();
        exportEntity.setOrderNum(Integer.MIN_VALUE);
        exportEntity.setNeedMerge(true);
        exportEntity.setName(entity.getIndexName());
        exportEntity.setWidth(10);
        exportEntity.setFormat("isAddIndex");
        return exportEntity;
    }
}