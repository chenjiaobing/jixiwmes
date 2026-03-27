package com.base.common.excel.myimport;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jeecgframework.core.util.ApplicationContextUtil;
import org.jeecgframework.poi.excel.annotation.ExcelTarget;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.entity.params.ExcelCollectionParams;
import org.jeecgframework.poi.excel.entity.params.ExcelImportEntity;
import org.jeecgframework.poi.excel.entity.result.ExcelImportResult;
import org.jeecgframework.poi.excel.entity.result.ExcelVerifyHanlderResult;
import org.jeecgframework.poi.excel.imports.CellValueServer;
import org.jeecgframework.poi.excel.imports.base.ImportFileServiceI;
import org.jeecgframework.poi.excel.imports.verifys.VerifyHandlerServer;
import org.jeecgframework.poi.exception.excel.ExcelImportException;
import org.jeecgframework.poi.exception.excel.enums.ExcelImportEnum;
import org.jeecgframework.poi.util.ExcelUtil;
import org.jeecgframework.poi.util.PoiPublicUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

/**
 * 自定义 Excel 导入核心处理类
 * 扩展 jeecg poi 导入功能，支持：
 * 1. 复杂表头解析
 * 2. 图片导入
 * 3. 数据校验
 * 4. 子表/集合导入
 * 5. 错误标注
 */
public class MyExcelImportServer extends MyImportBaseService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MyImportBaseService.class);

    /**
     * 单元格值解析处理器
     */
    private final CellValueServer cellValueServer = new CellValueServer();

    /**
     * 数据校验处理器
     */
    private final VerifyHandlerServer verifyHandlerServer = new VerifyHandlerServer();

    /**
     * 是否存在校验失败
     */
    private boolean verfiyFail = false;

    /**
     * 错误提示单元格样式
     */
    private CellStyle errorCellStyle;

    public MyExcelImportServer() {
    }

    /**
     * 处理集合类型字段（子表）的连续行数据
     *
     * @param object      父实体对象
     * @param param       集合字段参数
     * @param row         当前行
     * @param titlemap    表头映射
     * @param targetId    导入目标ID
     * @param pictures    图片数据
     * @param params      导入参数
     */
    private void addListContinue(Object object, ExcelCollectionParams param, Row row, Map<Integer, String> titlemap,
                                 String targetId, Map<String, PictureData> pictures, ImportParams params) throws Exception {
        // 获取集合对象
        Collection collection = (Collection) PoiPublicUtil.getMethod(param.getName(), object.getClass()).invoke(object);
        // 创建子表实体
        Object entity = PoiPublicUtil.createObject(param.getType(), targetId);
        boolean isUsed = false;

        // 遍历单元格，读取子表数据
        for (int i = row.getFirstCellNum(); i < row.getLastCellNum(); ++i) {
            Cell cell = row.getCell(i);
            String titleString = titlemap.get(i);
            if (param.getExcelParams().containsKey(titleString)) {
                // 处理图片类型
                if (param.getExcelParams().get(titleString).getType() == 2) {
                    String picId = row.getRowNum() + "_" + i;
                    this.saveImage(object, picId, param.getExcelParams(), titleString, pictures, params);
                } else {
                    // 处理普通字段
                    this.saveFieldValue(params, entity, cell, param.getExcelParams(), titleString, row);
                }
                isUsed = true;
            }
        }

        // 有数据则加入集合
        if (isUsed) {
            collection.add(entity);
        }
    }

    /**
     * 获取单元格字符串值（自动处理类型）
     */
    private String getKeyValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        Object obj = null;
        switch (cell.getCellTypeEnum()) {
            case STRING:
                obj = cell.getStringCellValue();
                break;
            case BOOLEAN:
                obj = cell.getBooleanCellValue();
                break;
            case NUMERIC:
                obj = cell.getNumericCellValue();
                break;
            case FORMULA:
                obj = cell.getCellFormula();
                break;
            default:
                break;
        }
        return obj == null ? null : obj.toString().trim();
    }

    /**
     * 获取图片保存路径
     */
    private String getSaveUrl(ExcelImportEntity excelImportEntity, Object object) throws Exception {
        String url = "";
        if (excelImportEntity.getSaveUrl().equals("upload")) {
            // 多级方法调用获取字段值
            if (excelImportEntity.getMethods() != null && !excelImportEntity.getMethods().isEmpty()) {
                object = this.getFieldBySomeMethod(excelImportEntity.getMethods(), object);
            }
            // 生成默认路径
            String className = object.getClass().getSimpleName();
            url = excelImportEntity.getSaveUrl() + "/" + className.replace("Entity", "");
            return url;
        } else {
            return excelImportEntity.getSaveUrl();
        }
    }

    /**
     * 读取单个 sheet 并解析成实体集合
     */
    private <T> List<T> importExcel(Collection<T> result, Sheet sheet, Class<?> pojoClass, ImportParams params,
                                    Map<String, PictureData> pictures) throws Exception {
        List<Object> collection = new ArrayList<>();
        Map<String, ExcelImportEntity> excelParams = new HashMap<>();
        List<ExcelCollectionParams> excelCollection = new ArrayList<>();
        String targetId = null;

        // 非Map类型，解析实体注解
        if (!Map.class.equals(pojoClass)) {
            Field[] fileds = PoiPublicUtil.getClassFields(pojoClass);
            ExcelTarget etarget = pojoClass.getAnnotation(ExcelTarget.class);
            if (etarget != null) {
                targetId = etarget.value();
            }
            // 获取所有@Excel注解字段
            this.getAllExcelField(targetId, fileds, excelParams, excelCollection, pojoClass, null);
        }

        // 处理忽略表头
        this.ignoreHeaderHandler(excelParams, params);
        Iterator<Row> rows = sheet.rowIterator();
        // 获取表头映射关系 <列号, 表头名>
        Map<Integer, String> titlemap = this.getTitleMap(sheet, rows, params, excelCollection);

        // 获取最大/小列索引
        Set<Integer> columnIndexSet = titlemap.keySet();
        Integer maxColumnIndex = Collections.max(columnIndexSet);
        Integer minColumnIndex = Collections.min(columnIndexSet);

        // 跳过标题行
        Row row = null;
        for (int j = 0; j < params.getTitleRows() + params.getHeadRows(); ++j) {
            row = rows.next();
        }

        Object object = null;

        // 逐行读取数据
        while (rows.hasNext() && (row == null || sheet.getLastRowNum() - row.getRowNum() > params.getLastOfInvalidRow())) {
            row = rows.next();
            Cell keyIndexCell = row.getCell(params.getKeyIndex());
            String keyValue = this.getKeyValue(keyIndexCell);

            // ====================== 处理子表/集合连续行 ======================
            if (excelCollection.size() > 0 && StringUtils.isEmpty(keyValue) && object != null && !Map.class.equals(pojoClass)) {
                for (ExcelCollectionParams param : excelCollection) {
                    this.addListContinue(object, param, row, titlemap, targetId, pictures, params);
                }
            }
            // ====================== 处理新行主表数据 ======================
            else {
                object = PoiPublicUtil.createObject(pojoClass, targetId);
                try {
                    // 确保遍历所有列
                    int firstCellNum = Math.max(row.getFirstCellNum(), minColumnIndex);
                    int lastCellNum = Math.max(row.getLastCellNum(), maxColumnIndex + 1);

                    for (int i = firstCellNum; i < lastCellNum; ++i) {
                        Cell cell = row.getCell(i);
                        String titleString = titlemap.get(i);
                        if (excelParams.containsKey(titleString) || Map.class.equals(pojoClass)) {
                            // 处理图片字段
                            if (excelParams.get(titleString) != null && excelParams.get(titleString).getType() == 2) {
                                String picId = row.getRowNum() + "_" + i;
                                this.saveImage(object, picId, excelParams, titleString, pictures, params);
                            }
                            // 处理外部图片列表
                            else if (params.getImageList() != null && params.getImageList().contains(titleString)) {
                                if (pictures != null) {
                                    String picId = row.getRowNum() + "_" + i;
                                    PictureData image = pictures.get(picId);
                                    if (image != null) {
                                        byte[] data = image.getData();
                                        params.getDataHanlder().setMapValue((Map) object, titleString, data);
                                    }
                                }
                            }
                            // 处理普通字段
                            else {
                                this.saveFieldValue(params, object, cell, excelParams, titleString, row);
                            }
                        }
                    }

                    // 处理子表/集合
                    for (ExcelCollectionParams param : excelCollection) {
                        this.addListContinue(object, param, row, titlemap, targetId, pictures, params);
                    }

                    // 判断是否为空对象，非空则加入结果
                    if (this.isNotNullObject(pojoClass, object)) {
                        collection.add(object);
                    }
                } catch (ExcelImportException e) {
                    // 只抛出非校验异常
                    if (!e.getType().equals(ExcelImportEnum.VERIFY_ERROR)) {
                        throw new ExcelImportException(e.getType(), e);
                    }
                }
            }
        }
        return (List<T>) collection;
    }

    /**
     * 判断对象是否为空对象（通过 isNullObject 方法）
     */
    private boolean isNotNullObject(Class pojoClass, Object object) {
        try {
            Method method = pojoClass.getMethod("isNullObject");
            if (method != null) {
                Object flag = method.invoke(object);
                return !Boolean.parseBoolean(flag.toString());
            }
        } catch (NoSuchMethodException e) {
            LOGGER.debug("未定义方法 isNullObject");
        } catch (Exception e) {
            LOGGER.warn("isNullObject 调用异常", e);
        }
        return true;
    }

    /**
     * 处理忽略表头（分组名自动加入忽略列表）
     */
    private void ignoreHeaderHandler(Map<String, ExcelImportEntity> excelParams, ImportParams params) {
        List<String> ignoreList = new ArrayList<>();
        for (String key : excelParams.keySet()) {
            String groupName = excelParams.get(key).getGroupName();
            if (groupName != null && !groupName.isEmpty()) {
                ignoreList.add(groupName);
            }
        }
        params.setIgnoreHeaderList(ignoreList);
    }

    /**
     * 获取表头映射：列号 → 表头名
     */
    private Map<Integer, String> getTitleMap(Sheet sheet, Iterator<Row> rows, ImportParams params,
                                             List<ExcelCollectionParams> excelCollection) throws Exception {
        Map<Integer, String> titlemap = new HashMap<>();
        Iterator<Cell> cellTitle;
        Row headRow = null;
        int headBegin = params.getTitleRows();

        // 找到有效表头行
        int allRowNum = sheet.getPhysicalNumberOfRows();
        while (headBegin < allRowNum && headRow == null) {
            headRow = sheet.getRow(headBegin++);
        }

        if (headRow == null) {
            throw new Exception("Excel 无有效表头");
        }

        // 判断是否是合并单元格（多行表头）
        if (ExcelUtil.isMergedRegion(sheet, headRow.getRowNum(), 0)) {
            params.setHeadRows(2);
        } else {
            params.setHeadRows(1);
        }

        // 读取第一行表头
        cellTitle = headRow.cellIterator();
        while (cellTitle.hasNext()) {
            Cell cell = cellTitle.next();
            String value = this.getKeyValue(cell);
            if (StringUtils.isNotEmpty(value)) {
                titlemap.put(cell.getColumnIndex(), value);
            }
        }

        // 处理第二行表头（合并单元格场景）
        for (int j = headBegin; j < headBegin + params.getHeadRows() - 1; ++j) {
            headRow = sheet.getRow(j);
            cellTitle = headRow.cellIterator();
            while (cellTitle.hasNext()) {
                Cell cell = cellTitle.next();
                String value = this.getKeyValue(cell);
                if (StringUtils.isEmpty(value)) {
                    continue;
                }
                int columnIndex = cell.getColumnIndex();

                // 处理合并单元格（父表头_子表头）
                if (ExcelUtil.isMergedRegion(sheet, cell.getRowIndex() - 1, columnIndex)) {
                    String collectionName = ExcelUtil.getMergedRegionValue(sheet, cell.getRowIndex() - 1, columnIndex);
                    if (params.isIgnoreHeader(collectionName)) {
                        titleMapPut(titlemap, columnIndex, value);
                    } else {
                        titleMapPut(titlemap, columnIndex, collectionName + "_" + value);
                    }
                } else {
                    String prefix = titlemap.get(columnIndex);
                    titleMapPut(titlemap, columnIndex, prefix + "_" + value);
                }
            }
        }
        return titlemap;
    }

    /**
     * 安全放入 titleMap
     */
    private void titleMapPut(Map<Integer, String> titleMap, int index, String value) {
        if (StringUtils.isNotBlank(value)) {
            titleMap.put(index, value);
        }
    }

    /**
     * 根据集合名称获取集合参数
     */
    private ExcelCollectionParams getCollectionParams(List<ExcelCollectionParams> excelCollection, String collectionName) {
        for (ExcelCollectionParams params : excelCollection) {
            if (collectionName.equals(params.getExcelName())) {
                return params;
            }
        }
        return null;
    }

    /**
     * 对外核心方法：根据流导入Excel
     */
    public ExcelImportResult importExcelByIs(InputStream inputstream, Class<?> pojoClass, ImportParams params) throws Exception {
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Excel import start, class is {}", pojoClass);
        }

        List<Object> result = new ArrayList<>();
        Workbook book;
        boolean isXSSFWorkbook;

        // 包装流，支持mark
        if (!inputstream.markSupported()) {
            inputstream = new PushbackInputStream(inputstream, 8);
        }

        // 创建 workbook
        book = WorkbookFactory.create(inputstream);
        isXSSFWorkbook = book instanceof XSSFWorkbook;

        // 默认读取所有 sheet
        if (params.getSheetNum() == 0) {
            params.setSheetNum(book.getNumberOfSheets());
        }

        // 创建错误样式
        this.createErrorCellStyle(book);

        // 遍历所有 sheet
        for (int i = 0; i < params.getSheetNum(); ++i) {
            Map<String, PictureData> pictures;
            // 读取图片（03/07兼容）
            if (isXSSFWorkbook) {
                pictures = PoiPublicUtil.getSheetPictrues07((XSSFSheet) book.getSheetAt(i), (XSSFWorkbook) book);
            } else {
                pictures = PoiPublicUtil.getSheetPictrues03((HSSFSheet) book.getSheetAt(i), (HSSFWorkbook) book);
            }
            // 解析sheet
            result.addAll(this.importExcel(result, book.getSheetAt(i), pojoClass, params, pictures));
        }

        // 是否保存错误文件
        if (params.isNeedSave()) {
            this.saveThisExcel(params, pojoClass, isXSSFWorkbook, book);
        }

        return new ExcelImportResult(result, this.verfiyFail, book);
    }

    /**
     * 流转字节数组
     */
    public static byte[] getBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[100000];
        int len;
        while ((len = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, len);
        }
        buffer.flush();
        return buffer.toByteArray();
    }

    /**
     * 保存单元格值到实体字段，并执行校验
     */
    private void saveFieldValue(ImportParams params, Object object, Cell cell, Map<String, ExcelImportEntity> excelParams,
                                String titleString, Row row) throws Exception {
        // 获取单元格值
        Object value = this.cellValueServer.getValue(params.getDataHanlder(), object, cell, excelParams, titleString);

        // Map类型直接赋值
        if (object instanceof Map) {
            if (params.getDataHanlder() != null) {
                params.getDataHanlder().setMapValue((Map) object, titleString, value);
            } else {
                ((Map) object).put(titleString, value);
            }
        }
        // 实体类型执行数据校验
        else {
            ExcelVerifyHanlderResult verifyResult = this.verifyHandlerServer.verifyData(
                    object, value, titleString,
                    excelParams.get(titleString).getVerify(),
                    params.getVerifyHanlder()
            );

            // 校验失败 → 标注错误
            if (!verifyResult.isSuccess()) {
                Cell errorCell = row.createCell(row.getLastCellNum());
                errorCell.setCellValue(verifyResult.getMsg());
                errorCell.setCellStyle(this.errorCellStyle);
                this.verfiyFail = true;
                throw new ExcelImportException(ExcelImportEnum.VERIFY_ERROR);
            }

            // 赋值到实体
            this.setValues(excelParams.get(titleString), object, value);
        }
    }

    /**
     * 保存图片到本地/数据库
     */
    private void saveImage(Object object, String picId, Map<String, ExcelImportEntity> excelParams, String titleString,
                           Map<String, PictureData> pictures, ImportParams params) throws Exception {
        if (pictures == null || pictures.get(picId) == null) {
            return;
        }

        PictureData image = pictures.get(picId);
        byte[] data = image.getData();
        String fileName = "pic" + System.currentTimeMillis() + "." + PoiPublicUtil.getFileExtendName(data);
        ExcelImportEntity entity = excelParams.get(titleString);

        // 保存类型 1：文件系统
        if (entity.getSaveType() == 1) {
            String path = PoiPublicUtil.getWebRootPath(this.getSaveUrl(entity, object));
            File dir = new File(path);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File saveFile = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(saveFile)) {
                fos.write(data);
            }
            this.setValues(entity, object, path + "/" + fileName);
        }
        // 保存类型 2：字节数组
        else if (entity.getSaveType() == 2) {
            this.setValues(entity, object, data);
        }
        // 保存类型 3：自定义上传
        else {
            try {
                ImportFileServiceI service = ApplicationContextUtil.getContext().getBean(ImportFileServiceI.class);
                String dbPath = service.doUpload(data);
                this.setValues(entity, object, dbPath);
            } catch (Exception e) {
                LOGGER.error("图片上传服务未找到", e);
            }
        }
    }

    /**
     * 创建错误提示单元格样式（红色字体）
     */
    private void createErrorCellStyle(Workbook workbook) {
        this.errorCellStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setColor(Font.COLOR_RED);
        this.errorCellStyle.setFont(font);
    }
}