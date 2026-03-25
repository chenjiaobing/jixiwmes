package com.base.common.excel;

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

public class MyExcelExportBase extends MyExportBase {
    private static final Logger LOGGER = LoggerFactory.getLogger(MyExcelExportBase.class);
    private int currentIndex = 0;
    protected ExcelType type;
    private final Map<Integer, Double> statistics;
    private static final DecimalFormat DOUBLE_FORMAT = new DecimalFormat("######0.00");
    private IExcelExportStyler excelExportStyler;

    public MyExcelExportBase() {
        this.type = ExcelType.HSSF;
        this.statistics = new HashMap();
    }

    public int createCells(Drawing patriarch, int index, Object t, List<ExcelExportEntity> excelParams, Sheet sheet, Workbook workbook, short rowHeight) throws Exception {
        Row row = sheet.createRow(index);
        row.setHeight(rowHeight);
        int maxHeight = 1;
        int cellNum = 0;
        int indexKey = this.createIndexCell(row, index, excelParams.get(0));
        cellNum = cellNum + indexKey;
        int k = indexKey;

        ExcelExportEntity entity;
        int paramSize;
        for(paramSize = excelParams.size(); k < paramSize; ++k) {
            entity = excelParams.get(k);
            if (!entity.isSubColumn()) {
                Iterator var17;
                if (entity.isMergeColumn()) {
                    Map<String, Object> subColumnMap = new HashMap();
                    List<String> mapKeys = entity.getSubColumnList();

                    Object subKeyValue;
                    String subKey;
                    for(var17 = mapKeys.iterator(); var17.hasNext(); subColumnMap.put(subKey, subKeyValue)) {
                        subKey = (String)var17.next();
                        subKeyValue = null;
                        if (t instanceof Map) {
                            subKeyValue = ((Map)t).get(subKey);
                        } else {
                            subKeyValue = PoiPublicUtil.getParamsValue(subKey, t);
                        }
                    }

                    this.createListCells(patriarch, index, cellNum, subColumnMap, entity.getList(), sheet, workbook);
                    cellNum += entity.getSubColumnList().size();
                } else if (entity.getList() == null) {
                    Object value = this.getCellValue(entity, t);
                    if (entity.getType() == 1) {
                        this.createStringCell(row, cellNum++, value == null ? "" : value.toString(), index % 2 == 0 ? this.getStyles(false, entity) : this.getStyles(true, entity), entity);
                    } else if (entity.getType() == 4) {
                        this.createNumericCell(row, cellNum++, value == null ? "" : value.toString(), index % 2 == 0 ? this.getStyles(false, entity) : this.getStyles(true, entity), entity);
                    } else {
                        this.createImageCell(patriarch, entity, row, cellNum++, value == null ? "" : value.toString(), t);
                    }
                } else {
                    Collection<?> list = this.getListCellValue(entity, t);
                    int listC = 0;

                    for(var17 = list.iterator(); var17.hasNext(); ++listC) {
                        Object obj = var17.next();
                        this.createListCells(patriarch, index + listC, cellNum, obj, entity.getList(), sheet, workbook);
                    }

                    cellNum += entity.getList().size();
                    if (list != null && list.size() > maxHeight) {
                        maxHeight = list.size();
                    }
                }
            }
        }

        cellNum = 0;
        k = indexKey;

        for(paramSize = excelParams.size(); k < paramSize; ++k) {
            entity = excelParams.get(k);
            if (entity.getList() != null) {
                cellNum += entity.getList().size();
            } else if (entity.isNeedMerge()) {
                for(int i = index + 1; i < index + maxHeight; ++i) {
                    sheet.getRow(i).createCell(cellNum);
                    sheet.getRow(i).getCell(cellNum).setCellStyle(this.getStyles(false, entity));
                }

                try {
                    sheet.addMergedRegion(new CellRangeAddress(index, index + maxHeight - 1, cellNum, cellNum));
                } catch (IllegalArgumentException var20) {
                    LOGGER.error("合并单元格错误日志：" + var20.getMessage());
                    var20.fillInStackTrace();
                }

                ++cellNum;
            }
        }

        return maxHeight;
    }

    private byte[] getImageDataByHttps(String imagePath) throws Exception {
        SSLContext sslcontext = SSLContext.getInstance("SSL", "SunJSSE");
        sslcontext.init((KeyManager[])null, new TrustManager[]{new MyX509TrustManager()}, new SecureRandom());
        URL url = new URL(imagePath);
        HttpsURLConnection conn = (HttpsURLConnection)url.openConnection();
        conn.setSSLSocketFactory(sslcontext.getSocketFactory());
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        InputStream inStream = conn.getInputStream();
        byte[] value = this.readInputStream(inStream);
        return value;
    }

    private byte[] getImageDataByHttp(String imagePath) throws Exception {
        URL url = new URL(imagePath);
        HttpURLConnection conn = (HttpURLConnection)url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        InputStream inStream = conn.getInputStream();
        byte[] value = this.readInputStream(inStream);
        return value;
    }

    public void createImageCell(Drawing patriarch, ExcelExportEntity entity, Row row, int i, String imagePath, Object obj) throws Exception {
        row.setHeight((short)((int)(50.0D * entity.getHeight())));
        row.createCell(i);
        Object anchor;
        if (this.type.equals(ExcelType.HSSF)) {
            anchor = new HSSFClientAnchor(0, 0, 0, 0, (short)i, row.getRowNum(), (short)(i + 1), row.getRowNum() + 1);
        } else {
            anchor = new XSSFClientAnchor(0, 0, 0, 0, (short)i, row.getRowNum(), (short)(i + 1), row.getRowNum() + 1);
        }

        if (!StringUtils.isEmpty(imagePath)) {
            int imageType = entity.getExportImageType();
            byte[] value = null;
            if (imageType == 2) {
                value = (byte[]) (entity.getMethods() != null ? this.getFieldBySomeMethod(entity.getMethods(), obj) : entity.getMethod().invoke(obj));
            } else if (imageType != 4 && !imagePath.startsWith("http")) {
                ByteArrayOutputStream byteArrayOut = new ByteArrayOutputStream();
                String path = null;
                if (imageType == 1) {
                    path = PoiPublicUtil.getWebRootPath(imagePath);
                    LOGGER.debug("--- createImageCell getWebRootPath ----filePath--- " + path);
                    path = path.replace("WEB-INF/classes/", "");
                    path = path.replace("file:/", "");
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

                try {
                    BufferedImage bufferImg = ImageIO.read(new File(path));
                    ImageIO.write(bufferImg, imagePath.substring(imagePath.lastIndexOf(".") + 1), byteArrayOut);
                    value = byteArrayOut.toByteArray();
                } catch (Exception var14) {
                    LOGGER.error(var14.getMessage());
                }
            } else {
                try {
                    if (imagePath.indexOf(",") != -1) {
                        if (imagePath.startsWith(",")) {
                            imagePath = imagePath.substring(1);
                        }

                        String[] images = imagePath.split(",");
                        imagePath = images[0];
                    }

                    if (imagePath.startsWith("https")) {
                        value = this.getImageDataByHttps(imagePath);
                    } else {
                        value = this.getImageDataByHttp(imagePath);
                    }
                } catch (Exception var15) {
                    LOGGER.warn(var15.getMessage());
                }
            }

            if (value != null) {
                patriarch.createPicture((ClientAnchor)anchor, row.getSheet().getWorkbook().addPicture(value, this.getImageType(value)));
            }

        }
    }

    private byte[] readInputStream(InputStream inStream) throws Exception {
        if (inStream == null) {
            return null;
        } else {
            ByteArrayOutputStream outStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            boolean var4 = false;

            int len;
            while((len = inStream.read(buffer)) != -1) {
                outStream.write(buffer, 0, len);
            }

            inStream.close();
            return outStream.toByteArray();
        }
    }

    private int createIndexCell(Row row, int index, ExcelExportEntity excelExportEntity) {
        if (excelExportEntity.getName().equals("序号") && "isAddIndex".equals(excelExportEntity.getFormat())) {
            this.createStringCell(row, 0, this.currentIndex + "", index % 2 == 0 ? this.getStyles(false, null) : this.getStyles(true, null), null);
            ++this.currentIndex;
            return 1;
        } else {
            return 0;
        }
    }

    public void createListCells(Drawing patriarch, int index, int cellNum, Object obj, List<ExcelExportEntity> excelParams, Sheet sheet, Workbook workbook) throws Exception {
        Row row;
        if (sheet.getRow(index) == null) {
            row = sheet.createRow(index);
            row.setHeight(this.getRowHeight(excelParams));
        } else {
            row = sheet.getRow(index);
        }

        int k = 0;

        for(int paramSize = excelParams.size(); k < paramSize; ++k) {
            ExcelExportEntity entity = excelParams.get(k);
            Object value = this.getCellValue(entity, obj);
            if (entity.getType() == 1) {
                this.createStringCell(row, cellNum++, value == null ? "" : value.toString(), row.getRowNum() % 2 == 0 ? this.getStyles(false, entity) : this.getStyles(true, entity), entity);
            } else if (entity.getType() == 4) {
                this.createNumericCell(row, cellNum++, value == null ? "" : value.toString(), index % 2 == 0 ? this.getStyles(false, entity) : this.getStyles(true, entity), entity);
            } else {
                this.createImageCell(patriarch, entity, row, cellNum++, value == null ? "" : value.toString(), obj);
            }
        }

    }

    public void createNumericCell(Row row, int index, String text, CellStyle style, ExcelExportEntity entity) {
        Cell cell = row.createCell(index);
        if (StringUtils.isEmpty(text)) {
            cell.setCellValue("");
            cell.setCellType(CellType.BLANK);
        } else {
            cell.setCellValue(Double.parseDouble(text));
            cell.setCellType(CellType.NUMERIC);
        }

        if (style != null) {
            cell.setCellStyle(style);
        }

        this.addStatisticsData(index, text, entity);
    }

    public void createStringCell(Row row, int index, String text, CellStyle style, ExcelExportEntity entity) {
        Cell cell = row.createCell(index);
        if (style != null && style.getDataFormat() > 0 && style.getDataFormat() < 12) {
            cell.setCellValue(Double.parseDouble(text));
            cell.setCellType(CellType.NUMERIC);
        } else {
            Object Rtext;
            if (this.type.equals(ExcelType.HSSF)) {
                Rtext = new HSSFRichTextString(text);
            } else {
                Rtext = new XSSFRichTextString(text);
            }

            cell.setCellValue((RichTextString)Rtext);
        }

        if (style != null) {
            cell.setCellStyle(style);
        }

        this.addStatisticsData(index, text, entity);
    }

    public void addStatisticsRow(CellStyle styles, Sheet sheet) {
        if (this.statistics.size() > 0) {
            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
            Set<Integer> keys = this.statistics.keySet();
            this.createStringCell(row, 0, "合计", styles, null);
            Iterator var5 = keys.iterator();

            while(var5.hasNext()) {
                Integer key = (Integer)var5.next();
                this.createStringCell(row, key, DOUBLE_FORMAT.format(this.statistics.get(key)), styles, null);
            }

            this.statistics.clear();
        }

    }

    private void addStatisticsData(Integer index, String text, ExcelExportEntity entity) {
        if (entity != null && entity.isStatistics()) {
            Double temp = 0.0D;
            if (!this.statistics.containsKey(index)) {
                this.statistics.put(index, temp);
            }

            try {
                temp = Double.valueOf(text);
            } catch (NumberFormatException var6) {
            }

            this.statistics.put(index, this.statistics.get(index) + temp);
        }

    }

    public int getFieldWidth(List<ExcelExportEntity> excelParams) {
        int length = -1;
        Iterator var3 = excelParams.iterator();

        while(true) {
            while(true) {
                ExcelExportEntity entity;
                do {
                    if (!var3.hasNext()) {
                        return length;
                    }

                    entity = (ExcelExportEntity)var3.next();
                } while(entity.getGroupName() != null);

                if (entity.getSubColumnList() != null && entity.getSubColumnList().size() > 0) {
                    length += entity.getSubColumnList().size();
                } else {
                    length += entity.getList() != null ? entity.getList().size() : 1;
                }
            }
        }
    }

    public int getImageType(byte[] value) {
        String type = PoiPublicUtil.getFileExtendName(value);
        if (type.equalsIgnoreCase("JPG")) {
            return 5;
        } else {
            return type.equalsIgnoreCase("PNG") ? 6 : 5;
        }
    }

    private Map<Integer, int[]> getMergeDataMap(List<ExcelExportEntity> excelParams) {
        Map<Integer, int[]> mergeMap = new HashMap();
        int i = 0;
        Iterator var4 = excelParams.iterator();

        while(true) {
            while(var4.hasNext()) {
                ExcelExportEntity entity = (ExcelExportEntity)var4.next();
                if (entity.isMergeVertical()) {
                    mergeMap.put(i, entity.getMergeRely());
                }

                if (entity.getList() != null) {
                    for(Iterator var6 = entity.getList().iterator(); var6.hasNext(); ++i) {
                        ExcelExportEntity inner = (ExcelExportEntity)var6.next();
                        if (inner.isMergeVertical()) {
                            mergeMap.put(i, inner.getMergeRely());
                        }
                    }
                } else {
                    ++i;
                }
            }

            return mergeMap;
        }
    }

    public CellStyle getStyles(boolean needOne, ExcelExportEntity entity) {
        return this.excelExportStyler.getStyles(needOne, entity);
    }

    public void mergeCells(Sheet sheet, List<ExcelExportEntity> excelParams, int titleHeight) {
        Map<Integer, int[]> mergeMap = this.getMergeDataMap(excelParams);
        PoiMergeCellUtil.mergeCells(sheet, mergeMap, titleHeight);
    }

    public void setCellWith(List<ExcelExportEntity> excelParams, Sheet sheet) {
        int index = 0;

        for(int i = 0; i < excelParams.size(); ++i) {
            if (excelParams.get(i).getList() != null) {
                List<ExcelExportEntity> list = excelParams.get(i).getList();

                for(int j = 0; j < list.size(); ++j) {
                    sheet.setColumnWidth(index, (int)(256.0D * list.get(j).getWidth()));
                    ++index;
                }
            } else {
                sheet.setColumnWidth(index, (int)(256.0D * excelParams.get(i).getWidth()));
                ++index;
            }
        }

    }

    public void setColumnHidden(List<ExcelExportEntity> excelParams, Sheet sheet) {
        int index = 0;

        for(int i = 0; i < excelParams.size(); ++i) {
            if (excelParams.get(i).getList() != null) {
                List<ExcelExportEntity> list = excelParams.get(i).getList();

                for(int j = 0; j < list.size(); ++j) {
                    sheet.setColumnHidden(index, list.get(j).isColumnHidden());
                    ++index;
                }
            } else {
                sheet.setColumnHidden(index, excelParams.get(i).isColumnHidden());
                ++index;
            }
        }

    }

    public void setCurrentIndex(int currentIndex) {
        this.currentIndex = currentIndex;
    }

    public void setExcelExportStyler(IExcelExportStyler excelExportStyler) {
        this.excelExportStyler = excelExportStyler;
    }

    public IExcelExportStyler getExcelExportStyler() {
        return this.excelExportStyler;
    }

    public int[] createCells(Drawing patriarch, int index, Object t, List<ExcelExportEntity> excelParams, Sheet sheet, Workbook workbook, short rowHeight, int cellNum) {
        try {
            Row row = sheet.getRow(index) == null ? sheet.createRow(index) : sheet.getRow(index);
            if (rowHeight != -1) {
                row.setHeight(rowHeight);
            }

            int maxHeight = 1;
            int listMaxHeight = 1;
            int margeCellNum = cellNum;
            int indexKey = 0;
            if (excelParams != null && !excelParams.isEmpty()) {
                indexKey = this.createIndexCell(row, index, excelParams.get(0));
            }

            cellNum += indexKey;
            int k = indexKey;

            ExcelExportEntity entity;
            int paramSize;
            for(paramSize = excelParams.size(); k < paramSize; ++k) {
                entity = excelParams.get(k);
                if (entity.getList() == null) {
                    Object value = this.getCellValue(entity, t);
                    if (entity.getType() == 1) {
                        this.createStringCell(row, cellNum++, value == null ? "" : value.toString(), index % 2 == 0 ? this.getStyles(false, entity) : this.getStyles(true, entity), entity);
                    } else if (entity.getType() == 4) {
                        this.createNumericCell(row, cellNum++, value == null ? "" : value.toString(), index % 2 == 0 ? this.getStyles(false, entity) : this.getStyles(true, entity), entity);
                    } else {
                        this.createImageCell(patriarch, entity, row, cellNum++, value == null ? "" : value.toString(), t);
                    }
                } else {
                    Collection<?> list = this.getListCellValue(entity, t);
                    int tmpListHeight = 0;
                    if (list != null && list.size() > 0) {
                        int tempCellNum = 0;

                        int[] temp;
                        for(Iterator var20 = list.iterator(); var20.hasNext(); tmpListHeight += temp[0]) {
                            Object obj = var20.next();
                            temp = this.createCells(patriarch, index + tmpListHeight, obj, entity.getList(), sheet, workbook, rowHeight, cellNum);
                            tempCellNum = temp[1];
                        }

                        cellNum = tempCellNum;
                        listMaxHeight = Math.max(listMaxHeight, tmpListHeight);
                    } else {
                        cellNum += this.getListCellSize(entity.getList());
                    }
                }
            }

            maxHeight = maxHeight + (listMaxHeight - 1);
            if (indexKey == 1 && excelParams.get(1).isNeedMerge()) {
                excelParams.get(0).setNeedMerge(true);
            }

            k = indexKey;

            for(paramSize = excelParams.size(); k < paramSize; ++k) {
                entity = excelParams.get(k);
                if (entity.getList() != null) {
                    margeCellNum += entity.getList().size();
                } else if (entity.isNeedMerge() && maxHeight > 1) {
                    for(int i = index + 1; i < index + maxHeight; ++i) {
                        if (sheet.getRow(i) == null) {
                            sheet.createRow(i);
                        }

                        sheet.getRow(i).createCell(margeCellNum);
                        sheet.getRow(i).getCell(margeCellNum).setCellStyle(this.getStyles(false, entity));
                    }

                    PoiMergeCellUtil.addMergedRegion(sheet, index, index + maxHeight - 1, margeCellNum, margeCellNum);
                    ++margeCellNum;
                }
            }

            return new int[]{maxHeight, cellNum};
        } catch (Exception var23) {
            LOGGER.error("excel cell export error ,data is :{}", ReflectionToStringBuilder.toString(t));
            LOGGER.error(var23.getMessage(), var23);
            throw new ExcelExportException(ExcelExportEnum.EXPORT_ERROR, var23);
        }
    }

    protected int getListCellSize(List<ExcelExportEntity> list) {
        int cellSize = 0;
        Iterator var3 = list.iterator();

        while(var3.hasNext()) {
            ExcelExportEntity ee = (ExcelExportEntity)var3.next();
            if (ee.getList() != null) {
                cellSize += this.getListCellSize(ee.getList());
            } else {
                ++cellSize;
            }
        }

        return cellSize;
    }
}
