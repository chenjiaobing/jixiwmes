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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

public class MyExportBase {
    protected IExcelDataHandler dataHanlder;
    protected List<String> needHanlderList;

    public MyExportBase() {
    }

    private ExcelExportEntity createExcelExportEntity(Field field, String targetId, Class<?> pojoClass, List<Method> getMethods,String lan) throws Exception {
        Excel excel = field.getAnnotation(Excel.class);
        ExcelExportEntity excelEntity = new ExcelExportEntity();
        excelEntity.setType(excel.type());
        this.getExcelField(targetId, field, excelEntity, excel, pojoClass,lan);
        if (getMethods != null) {
            List<Method> newMethods = new ArrayList();
            newMethods.addAll(getMethods);
            newMethods.add(excelEntity.getMethod());
            excelEntity.setMethods(newMethods);
        }

        return excelEntity;
    }

    private Object formatValue(Object value, ExcelExportEntity entity) throws Exception {
        Date temp = null;
        if ("".equals(value)) {
            value = null;
        }

        SimpleDateFormat format;
        if (value instanceof String && entity.getDatabaseFormat() != null) {
            format = new SimpleDateFormat(entity.getDatabaseFormat());
            temp = format.parse(value.toString());
        } else if (value instanceof Date) {
            temp = (Date)value;
        }

        if (temp != null) {
            format = new SimpleDateFormat(entity.getFormat());
            value = format.format(temp);
        }

        return value;
    }

    public void getAllExcelField(String[] exclusions, String targetId, Field[] fields, List<ExcelExportEntity> excelParams, Class<?> pojoClass, List<Method> getMethods,String lan) throws Exception {
        List<String> exclusionsList = exclusions != null ? Arrays.asList(exclusions) : null;

        for(int i = 0; i < fields.length; ++i) {
            Field field = fields[i];
            if (!PoiPublicUtil.isNotUserExcelUserThis(exclusionsList, field, targetId)) {
                if (field.getAnnotation(Excel.class) != null) {
                    excelParams.add(this.createExcelExportEntity(field, targetId, pojoClass, getMethods,lan));
                } else {
                    ExcelExportEntity excelEntity;
                    if (PoiPublicUtil.isCollection(field.getType())) {
                        ExcelCollection excel = field.getAnnotation(ExcelCollection.class);
                        ParameterizedType pt = (ParameterizedType)field.getGenericType();
                        Class<?> clz = (Class)pt.getActualTypeArguments()[0];
                        List<ExcelExportEntity> list = new ArrayList();
                        this.getAllExcelField(exclusions, StringUtils.isNotEmpty(excel.id()) ? excel.id() : targetId, PoiPublicUtil.getClassFields(clz), list, clz, (List)null,lan);
                        excelEntity = new ExcelExportEntity();
                        excelEntity.setName(this.getExcelName(excel.name(), targetId));
                        excelEntity.setOrderNum(this.getCellOrder(excel.orderNum(), targetId));
                        excelEntity.setMethod(PoiPublicUtil.getMethod(field.getName(), pojoClass));
                        excelEntity.setList(list);
                        excelParams.add(excelEntity);
                    } else {
                        List<Method> newMethods = new ArrayList();
                        if (getMethods != null) {
                            newMethods.addAll(getMethods);
                        }

                        newMethods.add(PoiPublicUtil.getMethod(field.getName(), pojoClass));
                        ExcelEntity excel = field.getAnnotation(ExcelEntity.class);
                        if (excel.show()) {
                            List<ExcelExportEntity> list = new ArrayList();
                            this.getAllExcelField(exclusions, StringUtils.isNotEmpty(excel.id()) ? excel.id() : targetId, PoiPublicUtil.getClassFields(field.getType()), list, field.getType(), (List)null,lan);
                            excelEntity = new ExcelExportEntity();
                            excelEntity.setName(this.getExcelName(excel.name(), targetId));
                            excelEntity.setMethod(PoiPublicUtil.getMethod(field.getName(), pojoClass));
                            excelEntity.setList(list);
                            excelParams.add(excelEntity);
                        } else {
                            this.getAllExcelField(exclusions, StringUtils.isNotEmpty(excel.id()) ? excel.id() : targetId, PoiPublicUtil.getClassFields(field.getType()), excelParams, field.getType(), newMethods,lan);
                        }
                    }
                }
            }
        }

    }

    public int getCellOrder(String orderNum, String targetId) {
        if (!this.isInteger(orderNum) && targetId != null) {
            String[] arr = orderNum.split(",");
            String[] var5 = arr;
            int var6 = arr.length;

            for(int var7 = 0; var7 < var6; ++var7) {
                String str = var5[var7];
                String[] temp = str.split("_");
                if (targetId.equals(temp[1])) {
                    return Integer.valueOf(temp[0]);
                }
            }

            return 0;
        } else {
            return Integer.valueOf(orderNum);
        }
    }

    public Object getCellValue(ExcelExportEntity entity, Object obj) throws Exception {
        Object value;
        if (obj instanceof Map) {
            value = ((Map)obj).get(entity.getKey());
        } else {
            value = entity.getMethods() != null ? this.getFieldBySomeMethod(entity.getMethods(), obj) : entity.getMethod().invoke(obj);
        }

        value = Optional.ofNullable(value).orElse("");
        if (StringUtils.isEmpty(value.toString())) {
            return "";
        } else {
            if (StringUtils.isNotEmpty(entity.getNumFormat()) && value != null) {
                value = (new DecimalFormat(entity.getNumFormat())).format(value);
            }

            if (StringUtils.isNotEmpty(entity.getFormat())) {
                value = this.formatValue(value, entity);
            }

            if (entity.getReplace() != null && entity.getReplace().length > 0) {
                if (value == null) {
                    value = "";
                }

                String oldVal = value.toString();
                if (entity.isMultiReplace()) {
                    value = this.multiReplaceValue(entity.getReplace(), String.valueOf(value));
                } else {
                    value = this.replaceValue(entity.getReplace(), String.valueOf(value));
                }

                if (oldVal.equals(value)) {
                }
            }

            if (this.needHanlderList != null && this.needHanlderList.contains(entity.getName())) {
                value = this.dataHanlder.exportHandler(obj, entity.getName(), value);
            }

            if (StringUtils.isNotEmpty(entity.getSuffix()) && value != null) {
                value = value + entity.getSuffix();
            }

            return value == null ? "" : value.toString();
        }
    }

    public Collection<?> getListCellValue(ExcelExportEntity entity, Object obj) throws Exception {
        Object value;
        if (obj instanceof Map) {
            value = ((Map)obj).get(entity.getKey());
            return (Collection)value;
        } else {
            value = entity.getMethod().invoke(obj);
            if (value instanceof Collection) {
                return (Collection)value;
            } else {
                List list = new ArrayList();
                list.add(value);
                return list;
            }
        }
    }

    private void getExcelField(String targetId, Field field, ExcelExportEntity excelEntity, Excel excel, Class<?> pojoClass,String lan) throws Exception {
        excelEntity.setName(this.getExcelName(excel.name(), targetId));
        excelEntity.setWidth(excel.width());
        excelEntity.setHeight(excel.height());
        excelEntity.setNeedMerge(excel.needMerge());
        excelEntity.setMergeVertical(excel.mergeVertical());
        excelEntity.setMergeRely(excel.mergeRely());
        excelEntity.setReplace(excel.replace());
        if (StringUtils.isNotEmpty(excel.dicCode())) {
            AutoPoiDictServiceI jeecgDictService = null;

            try {
                jeecgDictService = ApplicationContextUtil.getContext().getBean(AutoPoiDictServiceI.class);
            } catch (Exception var8) {
            }

            if (jeecgDictService != null) {
                String diccode = excel.dicCode();
                if(StringUtil.isNotEmpty(lan) && !"CN".equals(lan)){
                    diccode = diccode+"_"+lan;
                }
                String[] dictReplace = jeecgDictService.queryDict(excel.dictTable(), diccode , excel.dicText());
                if (excelEntity.getReplace() != null && dictReplace != null && dictReplace.length != 0) {
                    excelEntity.setReplace(dictReplace);
                }
            }
        }

        excelEntity.setOrderNum(this.getCellOrder(excel.orderNum(), targetId));
        excelEntity.setWrap(excel.isWrap());
        excelEntity.setExportImageType(excel.imageType());
        excelEntity.setSuffix(excel.suffix());
        excelEntity.setDatabaseFormat(excel.databaseFormat());
        excelEntity.setFormat(StringUtils.isNotEmpty(excel.exportFormat()) ? excel.exportFormat() : excel.format());
        excelEntity.setStatistics(excel.isStatistics());
        String fieldname = field.getName();
        excelEntity.setKey(fieldname);
        excelEntity.setNumFormat(excel.numFormat());
        excelEntity.setColumnHidden(excel.isColumnHidden());
        excelEntity.setMethod(PoiPublicUtil.getMethod(fieldname, pojoClass, excel.exportConvert()));
        excelEntity.setMultiReplace(excel.multiReplace());
        if (StringUtils.isNotEmpty(excel.groupName())) {
            excelEntity.setGroupName(InterExpUtil.exp(excel.groupName()));
            excelEntity.setColspan(true);
        }

    }

    public String getExcelName(String exportName, String targetId) {
        if (exportName.indexOf(",") >= 0 && targetId != null) {
            String[] arr = exportName.split(",");
            String[] var4 = arr;
            int var5 = arr.length;

            for(int var6 = 0; var6 < var5; ++var6) {
                String str = var4[var6];
                if (str.indexOf(targetId) != -1) {
                    return InterExpUtil.exp(str.split("_")[0]);
                }
            }

            return null;
        } else {
            return InterExpUtil.exp(exportName);
        }
    }

    public Object getFieldBySomeMethod(List<Method> list, Object t) throws Exception {
        Method m;
        for(Iterator var3 = list.iterator(); var3.hasNext(); t = m.invoke(t)) {
            m = (Method)var3.next();
            if (t == null) {
                t = "";
                break;
            }
        }

        return t;
    }

    public short getRowHeight(List<ExcelExportEntity> excelParams) {
        double maxHeight = 0.0D;

        for(int i = 0; i < excelParams.size(); ++i) {
            maxHeight = maxHeight > excelParams.get(i).getHeight() ? maxHeight : excelParams.get(i).getHeight();
            if (excelParams.get(i).getList() != null) {
                for(int j = 0; j < excelParams.get(i).getList().size(); ++j) {
                    maxHeight = maxHeight > excelParams.get(i).getList().get(j).getHeight() ? maxHeight : excelParams.get(i).getList().get(j).getHeight();
                }
            }
        }

        return (short)((int)(maxHeight * 50.0D));
    }

    public boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException var3) {
            return false;
        }
    }

    private Object replaceValue(String[] replace, String value) {
        String[] var4 = replace;
        int var5 = replace.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            String str = var4[var6];
            String[] temp = this.getValueArr(str);
            if (value.equals(temp[1]) || value.replace("_", "---").equals(temp[1])) {
                value = temp[0];
                break;
            }
        }

        return value;
    }

    private Object multiReplaceValue(String[] replace, String value) {
        if (value.indexOf(",") <= 0) {
            return this.replaceValue(replace, value);
        } else {
            String[] radioVals = value.split(",");
            String result = "";

            for(int i = 0; i < radioVals.length; ++i) {
                String radio = radioVals[i];
                String[] var8 = replace;
                int var9 = replace.length;

                for(int var10 = 0; var10 < var9; ++var10) {
                    String str = var8[var10];
                    String[] temp = str.split("_");
                    temp = this.getValueArr(str);
                    if (radio.equals(temp[1]) || radio.replace("_", "---").equals(temp[1])) {
                        result = result.concat(temp[0]) + ",";
                        break;
                    }
                }
            }

            if (result.equals("")) {
                result = value;
            } else {
                result = result.substring(0, result.length() - 1);
            }

            return result;
        }
    }

    public void sortAllParams(List<ExcelExportEntity> excelParams) {
        Collections.sort(excelParams);
        Iterator var2 = excelParams.iterator();

        while(var2.hasNext()) {
            ExcelExportEntity entity = (ExcelExportEntity)var2.next();
            if (entity.getList() != null) {
                Collections.sort(entity.getList());
            }
        }

    }

    public void reConfigExcelExportParams(List<ExcelExportEntity> excelParams, ExportParams exportParams) {
        new HashSet();
        Map<String, List<String>> groupAndColumnList = new HashMap();
        Map<String, Integer> groupOrder = new HashMap();
        int index = -99;
        Iterator var7 = excelParams.iterator();

        while(var7.hasNext()) {
            ExcelExportEntity entity = (ExcelExportEntity)var7.next();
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
                List<String> ls = groupAndColumnList.get(groupName);
                if (ls == null) {
                    ls = new ArrayList();
                    groupAndColumnList.put(groupName, ls);
                }

                ls.add(entity.getKey().toString());
                Integer order = groupOrder.get(groupName);
                if (order == null || entity.getOrderNum() < order) {
                    order = entity.getOrderNum();
                }

                groupOrder.put(groupName, order);
            }
        }

        var7 = groupAndColumnList.keySet().iterator();

        while(var7.hasNext()) {
            String key = (String)var7.next();
            ExcelExportEntity temp = new ExcelExportEntity(key);
            temp.setColspan(true);
            temp.setSubColumnList(groupAndColumnList.get(key));
            temp.setOrderNum(groupOrder.get(key));
            excelParams.add(temp);
        }

        Collections.sort(excelParams);
    }

    public String[] getValueArr(String val) {
        int i = val.lastIndexOf("_");
        String[] c = new String[]{val.substring(0, i), val.substring(i + 1)};
        return c;
    }
}
