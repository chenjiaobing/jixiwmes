package com.base.common.excel.myimport;

import com.base.common.util.InterExpUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.jeecgframework.core.util.ApplicationContextUtil;
import org.jeecgframework.dict.service.AutoPoiDictServiceI;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import org.jeecgframework.poi.excel.annotation.ExcelEntity;
import org.jeecgframework.poi.excel.annotation.ExcelVerify;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.entity.params.ExcelCollectionParams;
import org.jeecgframework.poi.excel.entity.params.ExcelImportEntity;
import org.jeecgframework.poi.excel.entity.params.ExcelVerifyEntity;
import org.jeecgframework.poi.util.PoiPublicUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Excel 导入基础服务类
 * 提供注解解析、字段反射、字典处理、保存等公共能力
 */
public class MyImportBaseService {

    public MyImportBaseService() {
    }

    /**
     * 将实体字段解析并加入导入映射
     */
    public void addEntityToMap(String targetId, Field field, ExcelImportEntity excelEntity, Class<?> pojoClass,
                               List<Method> getMethods, Map<String, ExcelImportEntity> temp) throws Exception {
        Excel excel = field.getAnnotation(Excel.class);
        excelEntity = new ExcelImportEntity();
        excelEntity.setType(excel.type());
        excelEntity.setSaveUrl(excel.savePath());
        excelEntity.setSaveType(excel.imageType());
        excelEntity.setReplace(excel.replace());
        excelEntity.setDatabaseFormat(excel.databaseFormat());
        excelEntity.setVerify(getImportVerify(field));
        excelEntity.setSuffix(excel.suffix());
        excelEntity.setNumFormat(excel.numFormat());
        excelEntity.setGroupName(excel.groupName());
        excelEntity.setMultiReplace(excel.multiReplace());

        // 字典替换
        if (StringUtils.isNotEmpty(excel.dicCode())) {
            AutoPoiDictServiceI dictService;
            try {
                dictService = ApplicationContextUtil.getContext().getBean(AutoPoiDictServiceI.class);
            } catch (Exception e) {
                dictService = null;
            }
            if (dictService != null) {
                String[] dictReplace = dictService.queryDict(excel.dictTable(), excel.dicCode(), excel.dicText());
                if (excelEntity.getReplace() != null && dictReplace != null && dictReplace.length > 0) {
                    excelEntity.setReplace(dictReplace);
                }
            }
        }

        getExcelField(targetId, field, excelEntity, excel, pojoClass);
        if (getMethods != null) {
            List<Method> newMethods = new ArrayList<>(getMethods);
            newMethods.add(excelEntity.getMethod());
            excelEntity.setMethods(newMethods);
        }

        temp.put(excelEntity.getName(), excelEntity);
    }

    /**
     * 解析字段校验注解
     */
    public ExcelVerifyEntity getImportVerify(Field field) {
        ExcelVerify verify = field.getAnnotation(ExcelVerify.class);
        if (verify != null) {
            ExcelVerifyEntity entity = new ExcelVerifyEntity();
            entity.setEmail(verify.isEmail());
            entity.setInterHandler(verify.interHandler());
            entity.setMaxLength(verify.maxLength());
            entity.setMinLength(verify.minLength());
            entity.setMobile(verify.isMobile());
            entity.setNotNull(verify.notNull());
            entity.setRegex(verify.regex());
            entity.setRegexTip(verify.regexTip());
            entity.setTel(verify.isTel());
            return entity;
        }
        return null;
    }

    /**
     * 递归获取所有 Excel 导入字段
     */
    public void getAllExcelField(String targetId, Field[] fields, Map<String, ExcelImportEntity> excelParams,
                                 List<ExcelCollectionParams> excelCollection, Class<?> pojoClass,
                                 List<Method> getMethods) throws Exception {
        for (Field field : fields) {
            if (!PoiPublicUtil.isNotUserExcelUserThis(null, field, targetId)) {
                // 集合类型（子表）
                if (PoiPublicUtil.isCollection(field.getType())) {
                    ExcelCollectionParams collection = new ExcelCollectionParams();
                    collection.setName(field.getName());
                    Map<String, ExcelImportEntity> temp = new HashMap<>();
                    ParameterizedType pt = (ParameterizedType) field.getGenericType();
                    Class<?> clz = (Class<?>) pt.getActualTypeArguments()[0];
                    collection.setType(clz);
                    getExcelFieldList(targetId, PoiPublicUtil.getClassFields(clz), clz, temp, null);
                    collection.setExcelParams(temp);
                    collection.setExcelName(field.getAnnotation(ExcelCollection.class).name());
                    additionalCollectionName(collection);
                    excelCollection.add(collection);
                }
                // 基础类型
                else if (PoiPublicUtil.isJavaClass(field)) {
                    addEntityToMap(targetId, field, null, pojoClass, getMethods, excelParams);
                }
                // 实体嵌套类型
                else {
                    List<Method> newMethods = new ArrayList<>();
                    if (getMethods != null) {
                        newMethods.addAll(getMethods);
                    }
                    newMethods.add(PoiPublicUtil.getMethod(field.getName(), pojoClass, field.getType()));
                    ExcelEntity excel = field.getAnnotation(ExcelEntity.class);
                    if (excel.show()) {
                        Map<String, ExcelImportEntity> subExcelParams = new HashMap<>();
                        getAllExcelField(targetId, PoiPublicUtil.getClassFields(field.getType()),
                                subExcelParams, excelCollection, field.getType(), newMethods);
                        for (Map.Entry<String, ExcelImportEntity> entry : subExcelParams.entrySet()) {
                            excelParams.put(excel.name() + "_" + entry.getKey(), entry.getValue());
                        }
                    } else {
                        getAllExcelField(targetId, PoiPublicUtil.getClassFields(field.getType()),
                                excelParams, excelCollection, field.getType(), newMethods);
                    }
                }
            }
        }
    }

    /**
     * 给集合字段增加前缀
     */
    private void additionalCollectionName(ExcelCollectionParams collection) {
        Set<String> keys = new HashSet<>(collection.getExcelParams().keySet());
        for (String key : keys) {
            ExcelImportEntity entity = collection.getExcelParams().remove(key);
            collection.getExcelParams().put(collection.getExcelName() + "_" + key, entity);
        }
    }

    /**
     * 解析单个字段配置
     */
    public void getExcelField(String targetId, Field field, ExcelImportEntity excelEntity, Excel excel, Class<?> pojoClass) throws Exception {
        excelEntity.setName(getExcelName(excel.name(), targetId));
        String fieldname = field.getName();
        excelEntity.setMethod(PoiPublicUtil.getMethod(fieldname, pojoClass, field.getType(), excel.importConvert()));
        if (StringUtils.isNotEmpty(excel.importFormat())) {
            excelEntity.setFormat(excel.importFormat());
        } else {
            excelEntity.setFormat(excel.format());
        }
    }

    /**
     * 获取对象字段列表
     */
    public void getExcelFieldList(String targetId, Field[] fields, Class<?> pojoClass,
                                  Map<String, ExcelImportEntity> temp, List<Method> getMethods) throws Exception {
        for (Field field : fields) {
            if (!PoiPublicUtil.isNotUserExcelUserThis(null, field, targetId)) {
                if (PoiPublicUtil.isJavaClass(field)) {
                    addEntityToMap(targetId, field, null, pojoClass, getMethods, temp);
                } else {
                    List<Method> newMethods = new ArrayList<>();
                    if (getMethods != null) {
                        newMethods.addAll(getMethods);
                    }
                    newMethods.add(PoiPublicUtil.getMethod(field.getName(), pojoClass, field.getType()));
                    getExcelFieldList(targetId, PoiPublicUtil.getClassFields(field.getType()),
                            field.getType(), temp, newMethods);
                }
            }
        }
    }

    /**
     * 获取多语言表头名
     */
    public String getExcelName(String exportName, String targetId) {
        if (exportName.indexOf('_') < 0) {
            return InterExpUtil.exp(exportName);
        } else if (StringUtils.isBlank(targetId)) {
            return InterExpUtil.exp(exportName);
        } else {
            String[] arr = exportName.split(",");
            for (String str : arr) {
                if (str.contains(targetId)) {
                    return InterExpUtil.exp(str.replace("_" + targetId, ""));
                }
            }
            return null;
        }
    }

    /**
     * 多级方法调用获取值
     */
    public Object getFieldBySomeMethod(List<Method> list, Object t) throws Exception {
        for (int i = 0; i < list.size() - 1; ++i) {
            Method m = list.get(i);
            t = m.invoke(t);
        }
        return t;
    }

    /**
     * 保存错误Excel到服务器
     */
    public void saveThisExcel(ImportParams params, Class<?> pojoClass, boolean isXSSFWorkbook, Workbook book) throws Exception {
        String path = PoiPublicUtil.getWebRootPath(getSaveExcelUrl(params, pojoClass));
        File savefile = new File(path);
        if (!savefile.exists() && !savefile.mkdirs()) {
            throw new IOException("创建目录失败：" + path);
        }

        SimpleDateFormat format = new SimpleDateFormat("yyyMMddHHmmss");
        String fileName = format.format(new Date()) + "_" + (int) (Math.random() * 100000)
                + (isXSSFWorkbook ? ".xlsx" : ".xls");
        File saveFile = new File(savefile, fileName);

        try (FileOutputStream fos = new FileOutputStream(saveFile)) {
            book.write(fos);
        }
    }

    /**
     * 获取Excel保存路径
     */
    public String getSaveExcelUrl(ImportParams params, Class<?> pojoClass) {
        if ("upload/excelUpload".equals(params.getSaveUrl())) {
            String className = pojoClass.getSimpleName();
            return params.getSaveUrl() + "/" + className;
        } else {
            return params.getSaveUrl();
        }
    }

    /**
     * 多级方法赋值
     */
    public void setFieldBySomeMethod(List<Method> setMethods, Object object, Object value) throws Exception {
        Object t = getFieldBySomeMethod(setMethods, object);
        setMethods.get(setMethods.size() - 1).invoke(t, value);
    }

    /**
     * 给字段赋值
     */
    public void setValues(ExcelImportEntity entity, Object object, Object value) throws Exception {
        if (entity.getMethods() != null) {
            setFieldBySomeMethod(entity.getMethods(), object, value);
        } else {
            entity.getMethod().invoke(object, value);
        }
    }
}