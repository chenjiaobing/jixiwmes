package com.base.common.excel;

import com.base.common.util.InterExpUtil;
import com.base.common.util.StringUtil;
import org.apache.commons.lang3.StringUtils;
import org.jeecgframework.core.util.ApplicationContextUtil;
import org.jeecgframework.dict.service.AutoPoiDictServiceI;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import org.jeecgframework.poi.excel.annotation.ExcelEntity;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.params.ExcelExportEntity;
import org.jeecgframework.poi.handler.inter.IExcelDataHandler;
import org.jeecgframework.poi.util.PoiPublicUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

public class MyExportBase {
    private static final Logger LOGGER = LoggerFactory.getLogger(MyExportBase.class);

    protected IExcelDataHandler dataHanlder;
    protected List<String> needHanlderList;

    public MyExportBase() {
    }

    private ExcelExportEntity createExcelExportEntity(Field field, String targetId, Class<?> pojoClass,
                                                      List<Method> getMethods, String lan) throws Exception {
        Excel excel = field.getAnnotation(Excel.class);
        ExcelExportEntity excelEntity = new ExcelExportEntity();
        excelEntity.setType(excel.type());
        getExcelField(targetId, field, excelEntity, excel, pojoClass, lan);

        if (getMethods != null) {
            List<Method> newMethods = new ArrayList<>(getMethods);
            newMethods.add(excelEntity.getMethod());
            excelEntity.setMethods(newMethods);
        }
        return excelEntity;
    }

    private Object formatValue(Object value, ExcelExportEntity entity) throws Exception {
        if (value == null || "".equals(value)) {
            return null;
        }
        Date temp = null;
        SimpleDateFormat format;

        if (value instanceof String && entity.getDatabaseFormat() != null) {
            format = new SimpleDateFormat(entity.getDatabaseFormat());
            temp = format.parse(value.toString());
        } else if (value instanceof Date) {
            temp = (Date) value;
        }

        if (temp != null) {
            format = new SimpleDateFormat(entity.getFormat());
            value = format.format(temp);
        }
        return value;
    }

    public void getAllExcelField(String[] exclusions, String targetId, Field[] fields,
                                 List<ExcelExportEntity> excelParams, Class<?> pojoClass,
                                 List<Method> getMethods, String lan) throws Exception {
        List<String> exclusionsList = (exclusions != null) ? Arrays.asList(exclusions) : null;

        for (Field field : fields) {
            if (!PoiPublicUtil.isNotUserExcelUserThis(exclusionsList, field, targetId)) {
                if (field.getAnnotation(Excel.class) != null) {
                    excelParams.add(createExcelExportEntity(field, targetId, pojoClass, getMethods, lan));
                } else {
                    if (PoiPublicUtil.isCollection(field.getType())) {
                        ExcelCollection excel = field.getAnnotation(ExcelCollection.class);
                        ParameterizedType pt = (ParameterizedType) field.getGenericType();
                        Class<?> clz = (Class<?>) pt.getActualTypeArguments()[0];

                        List<ExcelExportEntity> list = new ArrayList<>();
                        String subTarget = StringUtils.isNotEmpty(excel.id()) ? excel.id() : targetId;
                        getAllExcelField(exclusions, subTarget, PoiPublicUtil.getClassFields(clz),
                                list, clz, null, lan);

                        ExcelExportEntity excelEntity = new ExcelExportEntity();
                        excelEntity.setName(getExcelName(excel.name(), targetId));
                        excelEntity.setOrderNum(getCellOrder(excel.orderNum(), targetId));
                        excelEntity.setMethod(PoiPublicUtil.getMethod(field.getName(), pojoClass));
                        excelEntity.setList(list);
                        excelParams.add(excelEntity);

                    } else {
                        List<Method> newMethods = new ArrayList<>();
                        if (getMethods != null) {
                            newMethods.addAll(getMethods);
                        }
                        newMethods.add(PoiPublicUtil.getMethod(field.getName(), pojoClass));

                        ExcelEntity excel = field.getAnnotation(ExcelEntity.class);
                        String subTarget = StringUtils.isNotEmpty(excel.id()) ? excel.id() : targetId;

                        if (excel.show()) {
                            List<ExcelExportEntity> list = new ArrayList<>();
                            getAllExcelField(exclusions, subTarget, PoiPublicUtil.getClassFields(field.getType()),
                                    list, field.getType(), null, lan);

                            ExcelExportEntity excelEntity = new ExcelExportEntity();
                            excelEntity.setName(getExcelName(excel.name(), targetId));
                            excelEntity.setMethod(PoiPublicUtil.getMethod(field.getName(), pojoClass));
                            excelEntity.setList(list);
                            excelParams.add(excelEntity);
                        } else {
                            getAllExcelField(exclusions, subTarget, PoiPublicUtil.getClassFields(field.getType()),
                                    excelParams, field.getType(), newMethods, lan);
                        }
                    }
                }
            }
        }
    }

    public int getCellOrder(String orderNum, String targetId) {
        if (!isInteger(orderNum) && targetId != null) {
            String[] arr = orderNum.split(",");
            for (String str : arr) {
                String[] temp = str.split("_");
                if (targetId.equals(temp[1])) {
                    return Integer.parseInt(temp[0]);
                }
            }
            return 0;
        } else {
            return Integer.parseInt(orderNum);
        }
    }

    public Object getCellValue(ExcelExportEntity entity, Object obj) throws Exception {
        Object value;

        if (obj instanceof Map) {
            value = ((Map<?, ?>) obj).get(entity.getKey());
        } else {
            if (entity.getMethods() != null) {
                value = getFieldBySomeMethod(entity.getMethods(), obj);
            } else {
                value = entity.getMethod().invoke(obj);
            }
        }

        value = Optional.ofNullable(value).orElse("");
        String valStr = value.toString().trim();

        if (StringUtils.isEmpty(valStr)) {
            return "";
        }

        // 数字格式化
        if (StringUtils.isNotEmpty(entity.getNumFormat())) {
            value = new DecimalFormat(entity.getNumFormat()).format(value);
        }

        // 日期格式化
        if (StringUtils.isNotEmpty(entity.getFormat())) {
            value = formatValue(value, entity);
        }

        // 替换值
        if (entity.getReplace() != null && entity.getReplace().length > 0) {
            String oldVal = String.valueOf(value);
            if (entity.isMultiReplace()) {
                value = multiReplaceValue(entity.getReplace(), oldVal);
            } else {
                value = replaceValue(entity.getReplace(), oldVal);
            }
        }

        // 数据处理
        if (needHanlderList != null && needHanlderList.contains(entity.getName())) {
            value = dataHanlder.exportHandler(obj, entity.getName(), value);
        }

        // 后缀
        if (StringUtils.isNotEmpty(entity.getSuffix())) {
            value = value + entity.getSuffix();
        }

        return value != null ? value.toString() : "";
    }

    public Collection<?> getListCellValue(ExcelExportEntity entity, Object obj) throws Exception {
        Object value;

        if (obj instanceof Map) {
            value = ((Map<?, ?>) obj).get(entity.getKey());
            return (Collection<?>) value;
        } else {
            value = entity.getMethod().invoke(obj);
            if (value instanceof Collection) {
                return (Collection<?>) value;
            } else {
                List<Object> list = new ArrayList<>();
                list.add(value);
                return list;
            }
        }
    }

    private void getExcelField(String targetId, Field field, ExcelExportEntity excelEntity,
                               Excel excel, Class<?> pojoClass, String lan) throws Exception {
        excelEntity.setName(getExcelName(excel.name(), targetId));
        excelEntity.setWidth(excel.width());
        excelEntity.setHeight(excel.height());
        excelEntity.setNeedMerge(excel.needMerge());
        excelEntity.setMergeVertical(excel.mergeVertical());
        excelEntity.setMergeRely(excel.mergeRely());
        excelEntity.setReplace(excel.replace());

        // 字典国际化处理
        if (StringUtils.isNotEmpty(excel.dicCode())) {
            try {
                AutoPoiDictServiceI dictService = ApplicationContextUtil.getContext().getBean(AutoPoiDictServiceI.class);
                if (dictService != null) {
                    String dicCode = excel.dicCode();
                    if (StringUtil.isNotEmpty(lan) && !"CN".equals(lan)) {
                        dicCode = dicCode + "_" + lan;
                    }
                    String[] dictReplace = dictService.queryDict(excel.dictTable(), dicCode, excel.dicText());
                    if (dictReplace != null && dictReplace.length > 0) {
                        excelEntity.setReplace(dictReplace);
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("字典加载失败：{}", e.getMessage());
            }
        }

        excelEntity.setOrderNum(getCellOrder(excel.orderNum(), targetId));
        excelEntity.setWrap(excel.isWrap());
        excelEntity.setExportImageType(excel.imageType());
        excelEntity.setSuffix(excel.suffix());
        excelEntity.setDatabaseFormat(excel.databaseFormat());
        excelEntity.setFormat(StringUtils.isNotEmpty(excel.exportFormat()) ? excel.exportFormat() : excel.format());
        excelEntity.setStatistics(excel.isStatistics());
        excelEntity.setKey(field.getName());
        excelEntity.setNumFormat(excel.numFormat());
        excelEntity.setColumnHidden(excel.isColumnHidden());
        excelEntity.setMethod(PoiPublicUtil.getMethod(field.getName(), pojoClass, excel.exportConvert()));
        excelEntity.setMultiReplace(excel.multiReplace());

        if (StringUtils.isNotEmpty(excel.groupName())) {
            excelEntity.setGroupName(InterExpUtil.exp(excel.groupName()));
            excelEntity.setColspan(true);
        }
    }

    public String getExcelName(String exportName, String targetId) {
        if (exportName.contains(",") && targetId != null) {
            String[] arr = exportName.split(",");
            for (String str : arr) {
                if (str.contains(targetId)) {
                    return InterExpUtil.exp(str.split("_")[0]);
                }
            }
            return null;
        } else {
            return InterExpUtil.exp(exportName);
        }
    }

    public Object getFieldBySomeMethod(List<Method> list, Object t) throws Exception {
        for (Method m : list) {
            if (t == null) {
                return "";
            }
            t = m.invoke(t);
        }
        return t;
    }

    public short getRowHeight(List<ExcelExportEntity> excelParams) {
        double maxHeight = 0.0D;
        for (ExcelExportEntity entity : excelParams) {
            maxHeight = Math.max(maxHeight, entity.getHeight());
            if (entity.getList() != null) {
                for (ExcelExportEntity sub : entity.getList()) {
                    maxHeight = Math.max(maxHeight, sub.getHeight());
                }
            }
        }
        return (short) (maxHeight * 50);
    }

    public boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private Object replaceValue(String[] replace, String value) {
        for (String str : replace) {
            String[] temp = getValueArr(str);
            if (value.equals(temp[1]) || value.replace("_", "---").equals(temp[1])) {
                return temp[0];
            }
        }
        return value;
    }

    private Object multiReplaceValue(String[] replace, String value) {
        if (!value.contains(",")) {
            return replaceValue(replace, value);
        }

        String[] radioVals = value.split(",");
        StringBuilder result = new StringBuilder();

        for (String radio : radioVals) {
            for (String str : replace) {
                String[] temp = getValueArr(str);
                if (radio.equals(temp[1]) || radio.replace("_", "---").equals(temp[1])) {
                    result.append(temp[0]).append(",");
                    break;
                }
            }
        }

        if (result.length() == 0) {
            return value;
        } else {
            return result.substring(0, result.length() - 1);
        }
    }

    public void sortAllParams(List<ExcelExportEntity> excelParams) {
        Collections.sort(excelParams);
        for (ExcelExportEntity entity : excelParams) {
            if (entity.getList() != null) {
                Collections.sort(entity.getList());
            }
        }
    }

    public void reConfigExcelExportParams(List<ExcelExportEntity> excelParams, ExportParams exportParams) {
        Map<String, List<String>> groupAndColumnList = new HashMap<>();
        Map<String, Integer> groupOrder = new HashMap<>();
        int index = -99;

        for (ExcelExportEntity entity : excelParams) {
            if (entity.getOrderNum() == 0) {
                entity.setOrderNum(index++);
            }
            if (entity.getExportImageType() == 3) {
                entity.setImageBasePath(exportParams.getImageBasePath());
            }
            if (entity.getList() != null) {
                Collections.sort(entity.getList());
            }

            String groupName = entity.getGroupName();
            if (StringUtils.isNotEmpty(groupName)) {
                groupAndColumnList.computeIfAbsent(groupName, k -> new ArrayList<>())
                        .add(entity.getKey().toString());
                groupOrder.put(groupName, Math.min(entity.getOrderNum(),
                        groupOrder.getOrDefault(groupName, Integer.MAX_VALUE)));
            }
        }

        for (Map.Entry<String, List<String>> entry : groupAndColumnList.entrySet()) {
            ExcelExportEntity temp = new ExcelExportEntity(entry.getKey());
            temp.setColspan(true);
            temp.setSubColumnList(entry.getValue());
            temp.setOrderNum(groupOrder.get(entry.getKey()));
            excelParams.add(temp);
        }

        Collections.sort(excelParams);
    }

    public String[] getValueArr(String val) {
        int i = val.lastIndexOf("_");
        return new String[]{val.substring(0, i), val.substring(i + 1)};
    }
}