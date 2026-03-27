package com.base.common.excel;

import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.entity.params.ExcelExportEntity;
import org.jeecgframework.poi.excel.export.styler.IExcelExportStyler;
import org.jeecgframework.poi.exception.excel.ExcelExportException;
import org.jeecgframework.poi.exception.excel.enums.ExcelExportEnum;
import org.jeecgframework.poi.util.MyX509TrustManager;
import org.jeecgframework.poi.util.PoiMergeCellUtil;
import org.jeecgframework.poi.util.PoiPublicUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.util.*;

public abstract class MyExcelExportBase extends MyExportBase {
    private static final Logger LOGGER = LoggerFactory.getLogger(MyExcelExportBase.class);

    @Setter
    private int currentIndex = 0;
    protected ExcelType type;
    private final Map<Integer, Double> statistics;
    private static final DecimalFormat DOUBLE_FORMAT = new DecimalFormat("######0.00");
    @Setter
    @Getter
    private IExcelExportStyler excelExportStyler;

    public MyExcelExportBase() {
        this.type = ExcelType.HSSF;
        this.statistics = new HashMap<>();
    }

    public int createCells(Drawing<?> patriarch, int index, Object t, List<ExcelExportEntity> excelParams,
                           Sheet sheet, Workbook workbook, short rowHeight) {
        Row row = sheet.createRow(index);
        row.setHeight(rowHeight);
        int maxHeight = 1;
        int cellNum = 0;

        int indexKey = createIndexCell(row, index, excelParams.get(0));
        cellNum += indexKey;

        for (int k = indexKey; k < excelParams.size(); k++) {
            ExcelExportEntity entity = excelParams.get(k);
            if (!entity.isSubColumn()) {
                if (entity.isMergeColumn()) {
                    Map<String, Object> subColumnMap = new HashMap<>();
                    List<String> mapKeys = entity.getSubColumnList();

                    for (String subKey : mapKeys) {
                        Object subKeyValue;
                        if (t instanceof Map) {
                            subKeyValue = ((Map<?, ?>) t).get(subKey);
                        } else {
                            try {
                                subKeyValue = PoiPublicUtil.getParamsValue(subKey, t);
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }
                        subColumnMap.put(subKey, subKeyValue);
                    }
                    createListCells(patriarch, index, cellNum, subColumnMap, entity.getList(), sheet, workbook);
                    cellNum += entity.getSubColumnList().size();

                } else if (entity.getList() == null) {
                    Object value = null;
                    try {
                        value = getCellValue(entity, t);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    CellStyle style = (index % 2 == 0) ? getStyles(false, entity) : getStyles(true, entity);

                    if (entity.getType() == 1) {
                        createStringCell(row, cellNum++, value == null ? "" : value.toString(), style, entity);
                    } else if (entity.getType() == 4) {
                        createNumericCell(row, cellNum++, value == null ? "" : value.toString(), style, entity);
                    } else {
                        createImageCell(patriarch, entity, row, cellNum++, value == null ? "" : value.toString(), t);
                    }

                } else {
                    Collection<?> list = null;
                    try {
                        list = getListCellValue(entity, t);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    int listC = 0;

                    for (Object obj : list) {
                        createListCells(patriarch, index + listC, cellNum, obj, entity.getList(), sheet, workbook);
                        listC++;
                    }
                    cellNum += entity.getList().size();
                    if (list != null && list.size() > maxHeight) {
                        maxHeight = list.size();
                    }
                }
            }
        }

        cellNum = 0;
        for (int k = indexKey; k < excelParams.size(); k++) {
            ExcelExportEntity entity = excelParams.get(k);
            if (entity.getList() != null) {
                cellNum += entity.getList().size();
            } else if (entity.isNeedMerge()) {
                for (int i = index + 1; i < index + maxHeight; i++) {
                    Row tempRow = sheet.getRow(i);
                    if (tempRow == null) tempRow = sheet.createRow(i);
                    Cell cell = tempRow.createCell(cellNum);
                    cell.setCellStyle(getStyles(false, entity));
                }
                try {
                    sheet.addMergedRegion(new CellRangeAddress(index, index + maxHeight - 1, cellNum, cellNum));
                } catch (Exception e) {
                    LOGGER.error("合并单元格错误：{}", e.getMessage());
                }
                cellNum++;
            }
        }
        return maxHeight;
    }

    private byte[] getImageDataByHttps(String imagePath) throws Exception {
        SSLContext sslcontext = SSLContext.getInstance("SSL", "SunJSSE");
        sslcontext.init((KeyManager[]) null, new TrustManager[]{new MyX509TrustManager()}, new SecureRandom());
        URL url = new URL(imagePath);
        HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
        conn.setSSLSocketFactory(sslcontext.getSocketFactory());
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);

        try (InputStream inStream = conn.getInputStream()) {
            return readInputStream(inStream);
        }
    }

    private byte[] getImageDataByHttp(String imagePath) throws Exception {
        URL url = new URL(imagePath);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);

        try (InputStream inStream = conn.getInputStream()) {
            return readInputStream(inStream);
        }
    }

    public void createImageCell(Drawing<?> patriarch, ExcelExportEntity entity, Row row,
                                int i, String imagePath, Object obj) {
        row.setHeight((short) (50 * entity.getHeight()));
        row.createCell(i);

        ClientAnchor anchor;
        if (type.equals(ExcelType.HSSF)) {
            anchor = new HSSFClientAnchor(0, 0, 0, 0, (short) i, row.getRowNum(), (short) (i + 1), row.getRowNum() + 1);
        } else {
            anchor = new XSSFClientAnchor(0, 0, 0, 0, (short) i, row.getRowNum(), (short) (i + 1), row.getRowNum() + 1);
        }

        if (StringUtils.isNotEmpty(imagePath)) {
            int imageType = entity.getExportImageType();
            byte[] value = null;

            try {
                if (imageType == 2) {
                    if (entity.getMethods() != null) {
                        value = (byte[]) getFieldBySomeMethod(entity.getMethods(), obj);
                    } else {
                        value = (byte[]) entity.getMethod().invoke(obj);
                    }
                } else if (!imagePath.startsWith("http")) {
                    try (ByteArrayOutputStream byteArrayOut = new ByteArrayOutputStream()) {
                        String path = null;
                        if (imageType == 1) {
                            path = PoiPublicUtil.getWebRootPath(imagePath)
                                    .replace("WEB-INF/classes/", "")
                                    .replace("file:/", "");
                        } else if (imageType == 3) {
                            if (StringUtils.isNotBlank(entity.getImageBasePath())) {
                                if (!entity.getImageBasePath().endsWith(File.separator) && !imagePath.startsWith(File.separator)) {
                                    path = entity.getImageBasePath() + File.separator + imagePath;
                                } else {
                                    path = entity.getImageBasePath() + imagePath;
                                }
                            } else {
                                path = imagePath;
                            }
                        }
                        BufferedImage bufferImg = ImageIO.read(new File(path));
                        ImageIO.write(bufferImg, imagePath.substring(imagePath.lastIndexOf(".") + 1), byteArrayOut);
                        value = byteArrayOut.toByteArray();
                    }
                } else {
                    if (imagePath.contains(",")) {
                        imagePath = imagePath.startsWith(",") ? imagePath.substring(1) : imagePath;
                        imagePath = imagePath.split(",")[0];
                    }
                    if (imagePath.startsWith("https")) {
                        value = getImageDataByHttps(imagePath);
                    } else {
                        value = getImageDataByHttp(imagePath);
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("图片加载失败：{}", e.getMessage());
            }

            if (value != null) {
                patriarch.createPicture(anchor, row.getSheet().getWorkbook().addPicture(value, getImageType(value)));
            }
        }
    }

    private byte[] readInputStream(InputStream inStream) throws Exception {
        if (inStream == null) return null;

        try (ByteArrayOutputStream outStream = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = inStream.read(buffer)) != -1) {
                outStream.write(buffer, 0, len);
            }
            return outStream.toByteArray();
        }
    }

    private int createIndexCell(Row row, int index, ExcelExportEntity excelExportEntity) {
        if ("序号".equals(excelExportEntity.getName()) && "isAddIndex".equals(excelExportEntity.getFormat())) {
            CellStyle style = (index % 2 == 0) ? getStyles(false, null) : getStyles(true, null);
            createStringCell(row, 0, String.valueOf(currentIndex), style, null);
            currentIndex++;
            return 1;
        }
        return 0;
    }

    public void createListCells(Drawing<?> patriarch, int index, int cellNum, Object obj,
                                List<ExcelExportEntity> excelParams, Sheet sheet, Workbook workbook) {
        Row row = (sheet.getRow(index) == null) ? sheet.createRow(index) : sheet.getRow(index);
        row.setHeight(getRowHeight(excelParams));

        for (ExcelExportEntity entity : excelParams) {
            Object value = null;
            try {
                value = getCellValue(entity, obj);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            CellStyle style = (row.getRowNum() % 2 == 0) ? getStyles(false, entity) : getStyles(true, entity);

            if (entity.getType() == 1) {
                createStringCell(row, cellNum++, value == null ? "" : value.toString(), style, entity);
            } else if (entity.getType() == 4) {
                createNumericCell(row, cellNum++, value == null ? "" : value.toString(), style, entity);
            } else {
                createImageCell(patriarch, entity, row, cellNum++, value == null ? "" : value.toString(), obj);
            }
        }
    }

    public void createNumericCell(Row row, int index, String text, CellStyle style, ExcelExportEntity entity) {
        Cell cell = row.createCell(index);
        if (StringUtils.isEmpty(text)) {
            cell.setCellType(CellType.BLANK);
        } else {
            try {
                cell.setCellValue(Double.parseDouble(text));
                cell.setCellType(CellType.NUMERIC);
            } catch (Exception e) {
                cell.setCellValue(text);
            }
        }
        if (style != null) cell.setCellStyle(style);
        addStatisticsData(index, text, entity);
    }

    public void createStringCell(Row row, int index, String text, CellStyle style, ExcelExportEntity entity) {
        Cell cell = row.createCell(index);
        if (style != null && style.getDataFormat() > 0 && style.getDataFormat() < 12) {
            try {
                cell.setCellValue(Double.parseDouble(text));
                cell.setCellType(CellType.NUMERIC);
            } catch (Exception e) {
                cell.setCellValue(text);
            }
        } else {
            RichTextString richText;
            if (type.equals(ExcelType.HSSF)) {
                richText = new HSSFRichTextString(text);
            } else {
                richText = new XSSFRichTextString(text);
            }
            cell.setCellValue(richText);
        }
        if (style != null) cell.setCellStyle(style);
        addStatisticsData(index, text, entity);
    }

    public void addStatisticsRow(CellStyle styles, Sheet sheet) {
        if (!statistics.isEmpty()) {
            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
            createStringCell(row, 0, "合计", styles, null);
            for (Map.Entry<Integer, Double> entry : statistics.entrySet()) {
                createStringCell(row, entry.getKey(), DOUBLE_FORMAT.format(entry.getValue()), styles, null);
            }
            statistics.clear();
        }
    }

    private void addStatisticsData(Integer index, String text, ExcelExportEntity entity) {
        if (entity != null && entity.isStatistics()) {
            double temp = 0.0;
            try {
                temp = Double.parseDouble(text);
            } catch (Exception ignored) {
            }
            statistics.put(index, statistics.getOrDefault(index, 0.0) + temp);
        }
    }

    public int getFieldWidth(List<ExcelExportEntity> excelParams) {
        int length = -1;
        for (ExcelExportEntity entity : excelParams) {
            if (entity.getGroupName() != null) continue;
            if (entity.getSubColumnList() != null && !entity.getSubColumnList().isEmpty()) {
                length += entity.getSubColumnList().size();
            } else {
                length += (entity.getList() != null) ? entity.getList().size() : 1;
            }
        }
        return length;
    }

    public int getImageType(byte[] value) {
        String type = PoiPublicUtil.getFileExtendName(value);
        if (type.equalsIgnoreCase("JPG")) {
            return Workbook.PICTURE_TYPE_JPEG;
        } else if (type.equalsIgnoreCase("PNG")) {
            return Workbook.PICTURE_TYPE_PNG;
        } else {
            return Workbook.PICTURE_TYPE_JPEG;
        }
    }

    private Map<Integer, int[]> getMergeDataMap(List<ExcelExportEntity> excelParams) {
        Map<Integer, int[]> mergeMap = new HashMap<>();
        int i = 0;
        for (ExcelExportEntity entity : excelParams) {
            if (entity.isMergeVertical()) {
                mergeMap.put(i, entity.getMergeRely());
            }
            if (entity.getList() != null) {
                for (ExcelExportEntity inner : entity.getList()) {
                    if (inner.isMergeVertical()) {
                        mergeMap.put(i, inner.getMergeRely());
                    }
                    i++;
                }
            } else {
                i++;
            }
        }
        return mergeMap;
    }

    public CellStyle getStyles(boolean needOne, ExcelExportEntity entity) {
        return excelExportStyler.getStyles(needOne, entity);
    }

    public void mergeCells(Sheet sheet, List<ExcelExportEntity> excelParams, int titleHeight) {
        Map<Integer, int[]> mergeMap = getMergeDataMap(excelParams);
        PoiMergeCellUtil.mergeCells(sheet, mergeMap, titleHeight);
    }

    public void setCellWith(List<ExcelExportEntity> excelParams, Sheet sheet) {
        int index = 0;
        for (ExcelExportEntity entity : excelParams) {
            if (entity.getList() != null) {
                for (ExcelExportEntity e : entity.getList()) {
                    sheet.setColumnWidth(index++, (int) (256 * e.getWidth()));
                }
            } else {
                sheet.setColumnWidth(index++, (int) (256 * entity.getWidth()));
            }
        }
    }

    public void setColumnHidden(List<ExcelExportEntity> excelParams, Sheet sheet) {
        int index = 0;
        for (ExcelExportEntity entity : excelParams) {
            if (entity.getList() != null) {
                for (ExcelExportEntity e : entity.getList()) {
                    sheet.setColumnHidden(index++, e.isColumnHidden());
                }
            } else {
                sheet.setColumnHidden(index++, entity.isColumnHidden());
            }
        }
    }

    public int[] createCells(Drawing<?> patriarch, int index, Object t, List<ExcelExportEntity> excelParams,
                             Sheet sheet, Workbook workbook, short rowHeight, int cellNum) {
        try {
            Row row = (sheet.getRow(index) == null) ? sheet.createRow(index) : sheet.getRow(index);
            if (rowHeight != -1) row.setHeight(rowHeight);

            int maxHeight = 1;
            int listMaxHeight = 1;
            int margeCellNum = cellNum;
            int indexKey = 0;

            if (excelParams != null && !excelParams.isEmpty()) {
                indexKey = createIndexCell(row, index, excelParams.get(0));
            }
            cellNum += indexKey;

            for (int k = indexKey; k < excelParams.size(); k++) {
                ExcelExportEntity entity = excelParams.get(k);
                if (entity.getList() == null) {
                    Object value = getCellValue(entity, t);
                    CellStyle style = (index % 2 == 0) ? getStyles(false, entity) : getStyles(true, entity);

                    if (entity.getType() == 1) {
                        createStringCell(row, cellNum++, value == null ? "" : value.toString(), style, entity);
                    } else if (entity.getType() == 4) {
                        createNumericCell(row, cellNum++, value == null ? "" : value.toString(), style, entity);
                    } else {
                        createImageCell(patriarch, entity, row, cellNum++, value == null ? "" : value.toString(), t);
                    }
                } else {
                    Collection<?> list = getListCellValue(entity, t);
                    int tmpListHeight = 0;

                    if (list != null && !list.isEmpty()) {
                        int tempCellNum = 0;
                        for (Object obj : list) {
                            int[] temp = createCells(patriarch, index + tmpListHeight, obj, entity.getList(), sheet, workbook, rowHeight, cellNum);
                            tmpListHeight += temp[0];
                            tempCellNum = temp[1];
                        }
                        cellNum = tempCellNum;
                        listMaxHeight = Math.max(listMaxHeight, tmpListHeight);
                    } else {
                        cellNum += getListCellSize(entity.getList());
                    }
                }
            }

            maxHeight += (listMaxHeight - 1);
            if (indexKey == 1 && excelParams.get(1).isNeedMerge()) {
                excelParams.get(0).setNeedMerge(true);
            }

            for (int k = indexKey; k < excelParams.size(); k++) {
                ExcelExportEntity entity = excelParams.get(k);
                if (entity.getList() != null) {
                    margeCellNum += entity.getList().size();
                } else if (entity.isNeedMerge() && maxHeight > 1) {
                    for (int i = index + 1; i < index + maxHeight; i++) {
                        Row tempRow = sheet.getRow(i);
                        if (tempRow == null) tempRow = sheet.createRow(i);
                        tempRow.createCell(margeCellNum).setCellStyle(getStyles(false, entity));
                    }
                    PoiMergeCellUtil.addMergedRegion(sheet, index, index + maxHeight - 1, margeCellNum, margeCellNum);
                    margeCellNum++;
                }
            }
            return new int[]{maxHeight, cellNum};
        } catch (Exception e) {
            LOGGER.error("Excel 单元格导出错误，数据：{}", ReflectionToStringBuilder.toString(t));
            LOGGER.error(e.getMessage(), e);
            throw new ExcelExportException(ExcelExportEnum.EXPORT_ERROR, e);
        }
    }

    protected int getListCellSize(List<ExcelExportEntity> list) {
        int cellSize = 0;
        for (ExcelExportEntity ee : list) {
            cellSize += (ee.getList() != null) ? getListCellSize(ee.getList()) : 1;
        }
        return cellSize;
    }

    public abstract MyExcelBatchExportServer write(Collection<?> data);
}