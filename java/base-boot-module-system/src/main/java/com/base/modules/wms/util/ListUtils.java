package com.base.modules.wms.util;

import com.base.common.util.StringUtil;
import com.base.modules.wms.config.entity.ConfStorType;
import org.apache.commons.lang.StringUtils;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Field;
import java.text.NumberFormat;
import java.util.*;

/**
 * 在数据库中查出来的列表中，往往需要对不同的字段重新排序。 一般的做法都是使用排序的字段，重新到数据库中查询。
 * 如果不到数据库查询，直接在第一次查出来的list中排序，无疑会提高系统的性能。 下面就写一个通用的方法，对list排序，
 * <p>
 * 至少需要满足以下5点：
 * <p>
 * ①.list元素对象类型任意
 * ---->使用泛型解决
 * <p>
 * ②.可以按照list元素对象的任意多个属性进行排序,即可以同时指定多个属性进行排序
 * --->使用java的可变参数解决
 * <p>
 * ③.list元素对象属性的类型可以是数字(byte、short、int、long、float、double等，包括正数、负数、0)、字符串(char、String)、日期(java.util.Date)
 * --->对于数字：统一转换为固定长度的字符串解决,比如数字3和123，转换为"003"和"123" ;再比如"-15"和"7"转换为"-015"和"007"
 * --->对于日期：可以先把日期转化为long类型的数字，数字的解决方法如上
 * <p>
 * ④.list元素对象的属性可以没有相应的getter和setter方法
 * --->可以使用java反射进行获取private和protected修饰的属性值
 * <p>
 * ⑤.list元素对象的对象的每个属性都可以指定是升序还是降序
 * -->使用2个重写的方法(一个方法满足所有属性都按照升序(降序)，另外一个方法满足每个属性都能指定是升序(降序))
 */
public class ListUtils {
    /**
     * 对list的元素按照多个属性名称排序,
     * list元素的属性可以是数字（byte、short、int、long、float、double等，支持正数、负数、0）、char、String、java.util.Date
     *
     * @param list
     * @param sortnameArr list元素的属性名称
     * @param isAsc       true升序，false降序
     */
    public static <E> void sort(List<E> list, final boolean isAsc, final String... sortnameArr) {
        Collections.sort(list, new Comparator<E>() {

            @Override
            public int compare(E a, E b) {
                int ret = 0;
                try {
                    for (int i = 0; i < sortnameArr.length; i++) {
                        ret = ListUtils.compareObject(sortnameArr[i], isAsc, a, b);
                        if (0 != ret) {
                            break;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return ret;
            }
        });
    }

    /**
     * 给list的每个属性都指定是升序还是降序
     *
     * @param list
     * @param sortnameArr 参数数组
     * @param typeArr     每个属性对应的升降序数组， true升序，false降序
     */

    public static <E> void sort(List<E> list, final String[] sortnameArr, final boolean[] typeArr) {
        if (sortnameArr.length != typeArr.length) {
            throw new RuntimeException("属性数组元素个数和升降序数组元素个数不相等");
        }
        Collections.sort(list, new Comparator<E>() {
            @Override
            public int compare(E a, E b) {
                int ret = 0;
                try {
                    for (int i = 0; i < sortnameArr.length; i++) {
                        ret = ListUtils.compareObject(sortnameArr[i], typeArr[i], a, b);
                        if (0 != ret) {
                            break;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return ret;
            }
        });
    }

    /**
     * 给list的每个属性都指定是升序还是降序 兼容出入库策略
     *
     * @param list
     * @param sortnameArr 参数数组
     * @param typeArr     每个属性对应的升降序数组， true升序，false降序
     */

    public static <E> void sortCK(List<E> list, final String[] sortnameArr, final boolean[] typeArr) {
        if (sortnameArr.length != typeArr.length) {
            throw new RuntimeException("属性数组元素个数和升降序数组元素个数不相等");
        }
        Collections.sort(list, new Comparator<E>() {
            @Override
            public int compare(E a, E b) {
                int ret = 0;
                try {
                    for (int i = 0; i < sortnameArr.length; i++) {
                        ret = ListUtils.compareObjectCK(sortnameArr[i], typeArr[i], a, b);
                        if (0 != ret) {
                            break;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return ret;
            }
        });
    }

    /**
     * 给list的每个属性都指定是升序还是降序 兼容出入库策略
     *
     * @param list
     * @param sortnameArr 参数数组
     * @param typeArr     每个属性对应的升降序数组， true升序，false降序
     */

    public static <E> void sortCKHL(List<E> list, final String[] sortnameArr, final boolean[] typeArr) {
        if (sortnameArr.length != typeArr.length) {
            throw new RuntimeException("属性数组元素个数和升降序数组元素个数不相等");
        }
        Collections.sort(list, new Comparator<E>() {
            @Override
            public int compare(E a, E b) {
                int ret = 0;
                try {
                    for (int i = 0; i < sortnameArr.length; i++) {
                        ret = ListUtils.compareObjectCKHL(sortnameArr[i], typeArr[i], a, b);
                        if (0 != ret) {
                            break;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return ret;
            }
        });
    }

    /**
     * 给list的每个属性都指定是升序还是降序 兼容出入库策略
     *
     * @param list
     * @param sortnameArr 参数数组
     * @param typeArr     每个属性对应的升降序数组， true升序，false降序
     */

    public static <E> void sortDZ(List<E> list, final String[] sortnameArr, final boolean[] typeArr) {
        if (sortnameArr.length != typeArr.length) {
            throw new RuntimeException("属性数组元素个数和升降序数组元素个数不相等");
        }
        Collections.sort(list, new Comparator<E>() {
            @Override
            public int compare(E a, E b) {
                int ret = 0;
                try {
                    for (int i = 0; i < sortnameArr.length; i++) {
                        ret = ListUtils.compareObjectDZ(sortnameArr[i], typeArr[i], a, b);
                        if (0 != ret) {
                            break;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return ret;
            }
        });
    }

    /**
     * 对2个对象按照指定属性名称进行排序
     *
     * @param sortname 属性名称
     * @param isAsc    true升序，false降序
     * @param a
     * @param b
     * @return
     * @throws Exception
     */
    private static <E> int compareObject(final String sortname, final boolean isAsc, E a, E b) throws Exception {
        int ret;
        Object value1 = ListUtils.forceGetFieldValue(a, sortname);
        Object value2 = ListUtils.forceGetFieldValue(b, sortname);
        if (value1 == null) {
            value1 = "1";
        }
        if (value2 == null) {
            value2 = "1";
        }
        String str1 = value1.toString();
        String str2 = value2.toString();
        if (value1 instanceof Number && value2 instanceof Number) {
            int maxlen = Math.max(str1.length(), str2.length());
            str1 = ListUtils.addZero2Str((Number) value1, maxlen);
            str2 = ListUtils.addZero2Str((Number) value2, maxlen);
        } else if (value1 instanceof Date && value2 instanceof Date) {
            long time1 = ((Date) value1).getTime();
            long time2 = ((Date) value2).getTime();
            int maxlen = Long.toString(Math.max(time1, time2)).length();
            str1 = ListUtils.addZero2Str(time1, maxlen);
            str2 = ListUtils.addZero2Str(time2, maxlen);
        }
        if (isAsc) {
            ret = str1.compareTo(str2);
        } else {
            ret = str2.compareTo(str1);
        }
        return ret;
    }

    /**
     * 对2个对象按照指定属性名称进行排序 兼容出入库策略
     *
     * @param sortname 属性名称
     * @param isAsc    true升序，false降序
     * @param a
     * @param b
     * @return
     * @throws Exception
     */
    private static <E> int compareObjectCK(final String sortname, final boolean isAsc, E a, E b) throws Exception {
        int ret;
        Object value1 = ListUtils.forceGetFieldValue(a, sortname);
        Object value2 = ListUtils.forceGetFieldValue(b, sortname);
        if (value1 == null) {
            value1 = "1";
        }
        if (value2 == null) {
            value2 = "1";
        }
        String str1 = value1.toString();
        String str2 = value2.toString();
        if ("storageCode".equals(sortname)){
            String warehouseCode = ListUtils.forceGetFieldValue(a, "warehouseCode").toString(); // 仓库编号
            String str3 = ListUtils.forceGetFieldValue(a, "storTypeNo").toString(); // 源类型
            String str4 = ListUtils.forceGetFieldValue(b, "storTypeNo").toString(); // 源类型
            str1 = WmsUtil.strOrder(warehouseCode, str3,str1,true);
            str2 = WmsUtil.strOrder(warehouseCode, str4,str2,true);
        }
        if ("sourceStorage".equals(sortname)){
            String warehouseCode = ListUtils.forceGetFieldValue(a, "warehouseCode").toString(); // 仓库编号
            String str3 = ListUtils.forceGetFieldValue(a, "sourceType").toString(); // 源类型
            String str4 = ListUtils.forceGetFieldValue(b, "sourceType").toString(); // 源类型
            str1 = WmsUtil.strOrder(warehouseCode, str3,str1,true);
            str2 = WmsUtil.strOrder(warehouseCode, str4,str2,true);
        }
        if ("tarStorage".equals(sortname)){
            String warehouseCode = ListUtils.forceGetFieldValue(a, "warehouseCode").toString(); // 仓库编号
            String str3 = ListUtils.forceGetFieldValue(a, "tarType").toString(); // 源类型
            String str4 = ListUtils.forceGetFieldValue(b, "tarType").toString(); // 源类型
            str1 = WmsUtil.strOrder(warehouseCode, str3,str1,true);
            str2 = WmsUtil.strOrder(warehouseCode, str4,str2,true);
        }
        if (value1 instanceof Number && value2 instanceof Number) {
            int maxlen = Math.max(str1.length(), str2.length());
            str1 = ListUtils.addZero2Str((Number) value1, maxlen);
            str2 = ListUtils.addZero2Str((Number) value2, maxlen);
        } else if (value1 instanceof Date && value2 instanceof Date) {
            long time1 = ((Date) value1).getTime();
            long time2 = ((Date) value2).getTime();
            int maxlen = Long.toString(Math.max(time1, time2)).length();
            str1 = ListUtils.addZero2Str(time1, maxlen);
            str2 = ListUtils.addZero2Str(time2, maxlen);
        }
        if (isAsc) {
            ret = str1.compareTo(str2);
        } else {
            ret = str2.compareTo(str1);
        }
        return ret;
    }

    /**
     * 对2个对象按照指定属性名称进行排序 兼容出入库策略
     *
     * @param sortname 属性名称
     * @param isAsc    true升序，false降序
     * @param a
     * @param b
     * @return
     * @throws Exception
     */
    private static <E> int compareObjectCKHL(final String sortname, final boolean isAsc, E a, E b) throws Exception {
        int ret;
        Object value1 = ListUtils.forceGetFieldValue(a, "storageCode");
        Object value2 = ListUtils.forceGetFieldValue(b, "storageCode");
        if (value1 == null) {
            value1 = "1";
        }
        if (value2 == null) {
            value2 = "1";
        }
        String str1 = value1.toString();
        String str2 = value2.toString();
        String[] subNum = sortname.split("-");
        if (subNum.length == 2){
            int start = Integer.parseInt(subNum[0]);
            int end = Integer.parseInt(subNum[1]);
            if (StringUtils.isNotBlank(str1) && StringUtils.isNotBlank(str2)){
                if (str1.length()-1 >= start && str1.length() >= end){
                    str1 = str1.substring(start,end);
                }
                if (str2.length()-1 >= start && str2.length() >= end){
                    str2 = str2.substring(start,end);
                }
            }
        }
        if (isAsc) {
            ret = str1.compareTo(str2);
        } else {
            ret = str2.compareTo(str1);
        }
        return ret;
    }

    public static <E> void movingType(List<E> stockList, ConfStorType confStockTye1,String[] sortNameArr,boolean[] isAscArr){
        String movingType = null;
        String attr5 = null;
        if (confStockTye1 != null) {
            movingType = confStockTye1.getMovingType();
            attr5 = confStockTye1.getAttr5();
        }
        if (StringUtils.isBlank(movingType)){
            movingType = "B";
        }
        if ("A".equals(movingType)){
        }else if ("B".equals(movingType)){
            String field = "";
            String seq = "";
            if (StringUtils.isNotBlank(attr5)){
                String[] strings = attr5.split("_");
                if (strings.length == 2) {
                    field = strings[0];
                    seq = strings[1];
                }
            }
            if (sortNameArr == null || isAscArr == null) {
                sortNameArr = new String[]{"imBatchNo","storTypeNo","stockNum","storageCode","updateTime"};
                isAscArr = new boolean[]{true,false,true,true,true};
            }
            if (StringUtils.isNotBlank(field) && StringUtils.isNotBlank(seq)){
                String[] fields = field.split(",");
                String[] seqs = seq.split(",");
                if (fields.length == seqs.length){
                    sortNameArr = fields;
                    isAscArr = new boolean[seqs.length];
                    for (int i = 0; i < seqs.length; i++) {
                        isAscArr[i] = Boolean.parseBoolean(seqs[i]);
                    }
                }
            }
            // 先进先出
            ListUtils.sortCK(stockList,sortNameArr,isAscArr);
        }else if ("C".equals(movingType)){

        }else if ("D".equals(movingType)){

        }else if ("E".equals(movingType)){

        }else if ("F".equals(movingType)){
            String field = "";
            String seq = "";
            if (StringUtils.isNotBlank(attr5)){
                String[] strings = attr5.split("_");
                if (strings.length == 2) {
                    field = strings[0];
                    seq = strings[1];
                }
            }
            if (sortNameArr == null || isAscArr == null) {
                // 004 001 0052 A.AXIS_Z ASC,A.AXIS_Z0 DESC,A.AXIS_Y ASC,A.AXIS_Y ASC,A.AXIS_X ASC   a,b,c_true,false,true
                sortNameArr = new String[]{"0-3","6-9","3-6","9-10"};
                isAscArr = new boolean[]{true,true,true,true};
            }
            if (StringUtils.isNotBlank(field) && StringUtils.isNotBlank(seq)){
                String[] fields = field.split(",");
                String[] seqs = seq.split(",");
                if (fields.length == seqs.length){
                    sortNameArr = fields;
                    isAscArr = new boolean[seqs.length];
                    for (int i = 0; i < seqs.length; i++) {
                        isAscArr[i] = Boolean.parseBoolean(seqs[i]);
                    }
                }
            }
            ListUtils.sortCKHL(stockList,sortNameArr,isAscArr);
        }
    }

    public static void main(String[] args) {
        System.out.println("0040270092".substring(0,"0040270092".length()-1));
    }
    /**
     * 对2个对象按照指定属性名称进行排序 兼容出入库策略
     *
     * @param sortname 属性名称
     * @param isAsc    true升序，false降序
     * @param a
     * @param b
     * @return
     * @throws Exception
     */
    private static <E> int compareObjectDZ(final String sortname, final boolean isAsc, E a, E b) throws Exception {
        int ret;
        Object value1 = ListUtils.forceGetFieldValue(a, sortname);
        Object value2 = ListUtils.forceGetFieldValue(b, sortname);
        if (value1 == null) {
            value1 = "1";
        }
        if (value2 == null) {
            value2 = "1";
        }
        String str1 = value1.toString();
        String str2 = value2.toString();
        if ("query27".equals(sortname)){
            String warehouseCode = ListUtils.forceGetFieldValue(a, "query30").toString(); // 仓库编号
            String str3 = ListUtils.forceGetFieldValue(a, "query26").toString(); // 源类型
            String str4 = ListUtils.forceGetFieldValue(b, "query26").toString(); // 源类型
            str1 = WmsUtil.strOrder(warehouseCode, str3,str1,true);
            str2 = WmsUtil.strOrder(warehouseCode, str4,str2,true);
        }else if ("query25".equals(sortname)){
            String warehouseCode = ListUtils.forceGetFieldValue(a, "query30").toString(); // 仓库编号
            String str3 = ListUtils.forceGetFieldValue(a, "query24").toString(); // 目标类型
            String str4 = ListUtils.forceGetFieldValue(b, "query24").toString(); // 目标类型
            str1 = WmsUtil.strOrder(warehouseCode, str3,str1,false);
            str2 = WmsUtil.strOrder(warehouseCode, str4,str2,false);
        }
        if (value1 instanceof Number && value2 instanceof Number) {
            int maxlen = Math.max(str1.length(), str2.length());
            str1 = ListUtils.addZero2Str((Number) value1, maxlen);
            str2 = ListUtils.addZero2Str((Number) value2, maxlen);
        } else if (value1 instanceof Date && value2 instanceof Date) {
            long time1 = ((Date) value1).getTime();
            long time2 = ((Date) value2).getTime();
            int maxlen = Long.toString(Math.max(time1, time2)).length();
            str1 = ListUtils.addZero2Str(time1, maxlen);
            str2 = ListUtils.addZero2Str(time2, maxlen);
        }
        if (isAsc) {
            ret = str1.compareTo(str2);
        } else {
            ret = str2.compareTo(str1);
        }
        return ret;
    }

    /**
     * 给数字对象按照指定长度在左侧补0.
     * <p>
     * 使用案例: addZero2Str(11,4) 返回 "0011", addZero2Str(-18,6)返回 "-000018"
     *
     * @param numObj 数字对象
     * @param length 指定的长度
     * @return
     */
    public static String addZero2Str(Number numObj, int length) {
        NumberFormat nf = NumberFormat.getInstance();
        // 设置是否使用分组
        nf.setGroupingUsed(false);
        // 设置最大整数位数
        nf.setMaximumIntegerDigits(length);
        // 设置最小整数位数
        nf.setMinimumIntegerDigits(length);
        return nf.format(numObj);
    }

    /**
     * 获取指定对象的指定属性值（去除private,protected的限制）
     *
     * @param obj       属性名称所在的对象
     * @param fieldName 属性名称
     * @return
     * @throws Exception
     */
    public static Object forceGetFieldValue(Object obj, String fieldName) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        Object object = null;
        boolean accessible = field.isAccessible();
        if (!accessible) {
            // 如果是private,protected修饰的属性，需要修改为可以访问的
            field.setAccessible(true);
            object = field.get(obj);
            // 还原private,protected属性的访问性质
            field.setAccessible(accessible);
            return object;
        }
        object = field.get(obj);
        return object;
    }

    public static void sortStr(List<String> binNoList, ConfStorType confStockTye1) {
        Collections.sort(binNoList, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                int ret = 0;
                try {
                    ret = ListUtils.compareObjectStr(a, b,confStockTye1.getWarehouseCode(),confStockTye1.getStorTypeNo());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return ret;
            }
        });
    }


    /**
     * 对2个对象按照指定属性名称进行排序 兼容出入库策略
     * @param a
     * @param b
     * @return
     * @throws Exception
     */
    private static int compareObjectStr(String a,String b,String warehouseCode,String storTypeNo) throws Exception {
        int ret;
        String str1 = a;
        String str2 = b;

        str1 = WmsUtil.strOrder(warehouseCode, storTypeNo,str1,true);
        str2 = WmsUtil.strOrder(warehouseCode, storTypeNo,str2,true);

        ret = str1.compareTo(str2);
        return ret;
    }

    public static TreeMap<Integer, String> binOrderBy(String[] bins, TreeMap<Integer, Integer> orderMap){
        TreeMap<Integer,String> binTreeMap = new TreeMap<>();
        int i = 0;
        for (String binNo : bins) {
            if (StringUtils.isBlank(binNo)){
                continue;
            }
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<Integer, Integer> next : orderMap.entrySet()) {
                if (binNo.length() > (next.getValue() - 1)){
                    sb.append(binNo.charAt(next.getValue() - 1));
                }else{
                    sb.append("1");
                }
            }

            int number = StringUtil.returnNumber(sb.toString());
            while (binTreeMap.containsKey(number)){
                // 防止重复
                number += 1;
            }
            binTreeMap.put(number, binNo);
        }
        return binTreeMap;
    }

    public static String getAboutBinNo(String sbinNo,String[] bins,TreeMap<Integer, Integer> orderMap){
        String binNo = "";
        long start = System.currentTimeMillis();
         TreeMap<Integer, String> binTreeMap =ListUtils.binOrderBy(bins, orderMap);
        long end = System.currentTimeMillis();
         Set<Integer> keySet = binTreeMap.keySet();
        TreeSet<Integer> treeSet = new TreeSet<>(keySet);
        Iterator<Integer> iterator = treeSet.iterator();
        Iterator<Integer> descendingIterator = treeSet.descendingIterator();

        TreeMap<Integer, String> sTreeMap = ListUtils.binOrderBy(new String[]{sbinNo}, orderMap);
        Integer skey = null;
        if (!CollectionUtils.isEmpty(sTreeMap)){
            Optional<Map.Entry<Integer, String>> first = sTreeMap.entrySet().stream().findFirst();
            if (first.isPresent()){
                skey = first.get().getKey();
            }
        }

        if (skey != null) {
            while(iterator.hasNext()){
                Integer next = iterator.next();
                if (next >= skey){
                    binNo = binTreeMap.get(next);
                    break;
                }
            }
            if (StringUtils.isBlank(binNo)){
                while(descendingIterator.hasNext()){
                    Integer next = descendingIterator.next();
                    if (next <= skey){
                        binNo = binTreeMap.get(next);
                        break;
                    }
                }
            }
        }else{
            for (Map.Entry<Integer, String> entry : binTreeMap.entrySet()) {
                binNo = entry.getValue();
                break;
            }
        }
        return binNo;
    }
}
