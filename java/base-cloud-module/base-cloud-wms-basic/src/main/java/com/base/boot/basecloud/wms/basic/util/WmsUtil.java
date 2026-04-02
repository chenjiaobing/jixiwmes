package com.base.boot.basecloud.wms.basic.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.boot.basecloud.wms.basic.entity.BasePdaTaskConf;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.RedisUtil;
import com.base.common.util.SpringContextHolder;
import com.base.common.util.StringUtil;
import com.base.common.util.oConvertUtils;
import com.base.modules.wms.busi.pdaapi.entity.ApiResultEntity;
import com.base.modules.wms.comconf.entity.ComconfShift;
import com.base.modules.wms.comconf.service.IComconfShiftService;
import com.base.modules.wms.comconf.service.impl.ComconfShiftServiceImpl;
import com.base.modules.wms.config.entity.ConfStrategyGiOrderBy;
import com.base.modules.wms.config.entity.ConfStrategyGrOrderBy;
import com.base.modules.wms.util.WmsRedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.jexl3.*;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.beans.BeanInfo;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.BUSI_DEFAULT_CREATE_BY;

// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.entity.BasePdaTaskConf;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.busi.pdaapi.entity.ApiResultEntity;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.comconf.entity.ComconfShift;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.comconf.service.IComconfShiftService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.comconf.service.impl.ComconfShiftServiceImpl;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.config.entity.ConfStrategyGiOrderBy;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.config.entity.ConfStrategyGrOrderBy;

@Slf4j
public class WmsUtil {


    private final StringBuffer context = new StringBuffer() ;

    /**
     * PDAget请求参数规则判断
     * @param param
     */
    public static void checkParam(Map<String,String> param){
        for (String str : param.keySet()) {
            if (StringUtils.isNotBlank(param.get(str))){
                // TODO 参数规则判断后续完成
                param.put(str,param.get(str));
            }
        }
    }
    /**
     * 反射设置值  todo 需要增加泛型
     *
     */
    public static<E> void setEntityValue(String entityName, E obj, String setdata, String value){
        try{
            //1.创建jexl
            JexlEngine jexl = new JexlBuilder().create();
            // 2.做一个jexlContext并把它放入其中, MapConext类clear方法可以清空set过的值
            JexlContext jc = new MapContext();
            // 3.设置变量的值,这个值可以在执行的表达式中调用
            jc.set(entityName,obj);
            jc.set("value",value);
            // 4.创建一个将要执行的表达式
            String operstr = StringUtil.replace(setdata,"value",value);
            // 4.创建一个将要执行的表达式
            JexlExpression e = jexl.createExpression(operstr);
            // 5.执行并返回结果
                e.evaluate(jc);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    /**
     * 生成箱号，托盘号
     */
    public static String getStrNum(String pre,int num,String key) {
        return pre + String.format("%04d", num);
    }
    public static String replaceParam(HashMap<String, String> querymap, BasePdaTaskConf taskConf) {
        StringBuilder sb = new StringBuilder(taskConf.getQuerySql());
        for (String key : querymap.keySet()) {
            if (StringUtils.isNotBlank(querymap.get(key))){
                String value = setBean("taskConf", taskConf, key);
                if (StringUtils.isNotBlank(value)){
                    if(value.startsWith(" and") || value.startsWith("and")){
                        sb.append(" ").append(replaceAll(key,value,querymap.get(key)));
                    }else if(value.startsWith(" or") || value.startsWith("or")){
                        sb.append(" ").append(replaceAll(key,value,querymap.get(key)));
                    }else {
                        sb.append(" and ").append(replaceAll(key,value,querymap.get(key)));
                    }

                }
            }
        }
        String lastSql = taskConf.getLastSql();
        if (StringUtils.isNotBlank(lastSql)){
            sb.append(lastSql);
        }
//        log.info("PDA查询任务SQL：{}",sb);
        return sb.toString();
    }


    public static String replaceAll(String key, String value,String val){
        key = "\\{" + key + "}";

        String str = " '"+val+"' ";
        if (value.contains(" like")) {
            str = " '%"+val+"%' ";
        }
        if (value.contains(" in(")) {
            StringBuilder sb = new StringBuilder();
            String[] split = val.split(",");
            for (String s : split) {
                if (StringUtils.isBlank(sb.toString())) {
                    sb.append("'").append(s).append("'");
                }else{
                    sb.append(",").append("'").append(s).append("'");
                }
            }
            str = sb.toString();
        }
        return value.replaceAll(key,str);
    }

    /**
     *@描述
     *@param objectName 对象名string “lender”
     *@param object 对象 lender
     *@param methond 要运行的方法名 "lender.setIdCard"
     *@return
     *@author xuhow
     *@date 2020/8/26
     */
    public static String setBean(String objectName, Object object, String methond) {
        long start = System.currentTimeMillis();
        log.info("开始执行表达式"+start);
        methond = methond.substring(0, 1).toUpperCase() + methond.substring(1);
        //1.创建jexl
        JexlEngine jexl = new JexlBuilder().create();
        // 2.做一个jexlContext并把它放入其中, MapConext类clear方法可以清空set过的值
        JexlContext jc = new MapContext();
        // 3.设置变量的值,这个值可以在执行的表达式中调用
        jc.set(objectName,object);
        String allM = objectName + ".get" + methond + "(" + ")";
        // 4.创建一个将要执行的表达式
        JexlExpression e = jexl.createExpression(allM);// 5.执行并返回结果
        Object o = e.evaluate(jc);
        long last = System.currentTimeMillis();
        log.info("结束执行表达式"+last);
        log.info("耗时"+(last-start));
        log.info(" >>>> 执行方法====={}",allM);
        log.info(" >>>> 返回结果====={}",o);
        return o != null ? o.toString() : "";
    }

    /**
     * 拷贝并返回指定对象
     * @param info
     * @return
     */
    public static Object copyBean(Object info,Class<?> clazz) {
        try {
            Object obj = clazz.newInstance();
            BeanUtils.copyProperties(info,obj);

            BeanInfo beanInfo = Introspector.getBeanInfo(clazz);
            PropertyDescriptor[] pds = beanInfo.getPropertyDescriptors();

            for (PropertyDescriptor pd : pds) {
                Method wm = pd.getWriteMethod();
                Object defaultValue = null;
                if ("id".equals(pd.getName())){
                    wm.invoke(obj,defaultValue);
                }else if (pd.getName().contains("create")){
                    wm.invoke(obj,defaultValue);
                }else if (pd.getName().contains("update")){
                    wm.invoke(obj,defaultValue);
                }
            }
            return obj;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     *
     * @param defaultUnit 单位
     * @param scale 工时
     * @return 秒
     */
    public static long computeWorkHours(String defaultUnit,BigDecimal scale){
        long workHours = 0;
        if (CommonConstant.DATE_UNIT_DD.equals(defaultUnit)){
            workHours = scale.multiply(new BigDecimal(CommonConstant.ONE_HOUR)).longValue();
        }else if (CommonConstant.DATE_UNIT_MM.equals(defaultUnit)){
            workHours = scale.multiply(new BigDecimal(CommonConstant.ONE_MINUTE)).longValue();
        }else{
            workHours = scale.longValue();
        }
        return workHours;
    }

    /**
     *
     * @param defaultUnit 单位
     * @param scale 工时
     * @return 分
     */
    public static long computeWorkHoursf(String defaultUnit,BigDecimal scale){
        long workHours = 0;
        if (CommonConstant.DATE_UNIT_DD.equals(defaultUnit)){
            workHours = scale.multiply(new BigDecimal(CommonConstant.ONE_MINUTE)).longValue();
        }else if (CommonConstant.DATE_UNIT_MM.equals(defaultUnit)){
            workHours = scale.longValue();
        }else{
            workHours = scale.divide(new BigDecimal(CommonConstant.ONE_SS),0, RoundingMode.UP).longValue();
        }
        return workHours;
    }

    public static String getBc(Date expectTime,List<ComconfShift> list){
        if (list == null || list.isEmpty()) {
            IComconfShiftService comconfShiftService = SpringContextHolder.getBean(ComconfShiftServiceImpl.class);
            list = comconfShiftService.list();
        }
        String bc = "";
        for (ComconfShift shift : list) {
            String shiftBegin = shift.getShiftBegin();
            String shiftEnd = shift.getShiftEnd();
            String shiftCode = shift.getShiftCode();
            String isNextDay = shift.getShiftIsNextDay();

            if (StringUtils.isBlank(shiftBegin) || StringUtils.isBlank(shiftEnd)){
                continue;
            }

            String pre = DateUtil.convert2String(expectTime, "yyyy-MM-dd");
            Date begin = DateUtil.convert2Date(pre + " "+shiftBegin, "yyyy-MM-dd HH:mm");
            Date end = DateUtil.convert2Date(pre + " "+shiftEnd, "yyyy-MM-dd HH:mm");

            if ("0".equals(isNextDay)){
                if (DateUtil.isEffectiveDate(expectTime,begin,end)){
                    return shiftCode;
                }
            }else{
                long time = begin.getTime();
                long time1 = end.getTime();
                long now = expectTime.getTime();

                if (now > time && now > time1){
                    Date end1 = DateUtil.addDays(end, 1);
                    if (DateUtil.isEffectiveDate(expectTime,begin,end1)){
                        return shiftCode;
                    }
                }else{
                    Date begin1 = DateUtil.addDays(begin, -1);
                    if (DateUtil.isEffectiveDate(expectTime,begin1,end)){
                        return shiftCode;
                    }
                }

            }
        }
        return bc;
    }

    public static String getBc(Date expectTime){
        return getBc(expectTime,null);
    }


    /**
     * 返回当前时间所属于的班次日期
     * @param expectTime
     * @param bc
     * @return
     */
    public static Date getGzrByTime(Date expectTime,String bc) {

        IComconfShiftService comconfShiftService = SpringContextHolder.getBean(ComconfShiftServiceImpl.class);
        ComconfShift comconfShift = comconfShiftService.getByShiftCode(bc);
        if (comconfShift == null) {
            return expectTime;
        }
        String dateStr = DateUtil.convert2String(expectTime, "yyyy-MM-dd");
        Date workHours = DateUtil.convert2Date(dateStr + " "+ comconfShift.getShiftBegin(), "yyyy-MM-dd HH:mm");
        Date closingTime = DateUtil.convert2Date(dateStr + " "+comconfShift.getShiftEnd(), "yyyy-MM-dd HH:mm");

        if (CommonConstant.STATUS_1.equals(comconfShift.getShiftIsNextDay()) && expectTime.getTime() < closingTime.getTime()) { // 是否下一天
            if (expectTime.getTime() >= DateUtil.addDays(workHours,-1).getTime()){ // 夜班从开始日期算
                expectTime = DateUtil.addDays(expectTime,-1);
            }else{
                // 时间倒置的 用当前时间
                expectTime = new Date();
            }
        }
        return expectTime;
    }



    /**
     * 根据仓库编号存储类型找到对应的出库排序策略
     * @param warehouseCode
     * @param storType
     */
    public static TreeMap<Integer, Integer> getOmBinStrategy(String warehouseCode, String storType){
        WmsRedisUtil wmsRedisUtil = SpringContextUtils.getBean(WmsRedisUtil.class);
        RedisUtil redisUtil = SpringContextUtils.getBean(RedisUtil.class);
        String redisKey = CommonConstant.PREFIX_REDIS_CONF + CommonConstant.PREFIX_REDIS_GI + warehouseCode + storType;
        TreeMap<Integer, Integer> orderMap = new TreeMap<>();
        if (redisUtil.hasKey(redisKey)){
            orderMap = (TreeMap<Integer, Integer>) redisUtil.get(redisKey);
        }else{
            ConfStrategyGiOrderBy giOrderBy = (ConfStrategyGiOrderBy) wmsRedisUtil.queryConfTableType("conf_strategy_gi_order_by",warehouseCode,storType,null,null,null,null,null,null,null,null);
            if (giOrderBy == null){
                throw new JeecgBootException(storType+":未找到对应出库排序策略！");
            }
            for (int i = 1; i < 11; i++){
                String method = "giOrderBy" + i;
                String orderByNum = WmsUtil.setBean("giOrderBy", giOrderBy, method);
                if (StringUtils.isNotBlank(orderByNum)){
                    orderMap.put(Integer.parseInt(orderByNum),i);
                }
            }
            redisUtil.set(redisKey,orderMap,CommonConstant.REDIS_TIME_SECONDS_20);
        }
        return orderMap;
    }


    /**
     * 根据仓库编号存储类型找到对应的出库排序策略
     * @param warehouseCode
     * @param storType
     */
    public static String strOrder(String warehouseCode, String storType,String binNo,boolean isGi){
        TreeMap<Integer, Integer> orderMap = null;
        if (isGi) { // 出库
            orderMap = WmsUtil.getOmBinStrategy(warehouseCode, storType);
        }else{ // 入库
            orderMap = WmsUtil.getBinStrategy(warehouseCode, storType);
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Integer> next : orderMap.entrySet()) {
            if (binNo.length() > (next.getValue() - 1)){
                sb.append(binNo.charAt(next.getValue() - 1));
            }else{
                sb.append("1");
            }
        }
        return sb.toString();
    }


    /**
     * 根据配置的第几位进行排序
     * @param bins 待排序
     * @param orderMap value 代表取binNo第几位，key 代表 排第几位
     */
    public static TreeMap<String, String> binOrderBy(List<String> bins, TreeMap<Integer, Integer> orderMap){

        // 去重复
        LinkedHashSet<String> hashSet = new LinkedHashSet<>(bins);

        TreeMap<String,String> binTreeMap = new TreeMap<>();
        int i = 0;
        for (String binNo : hashSet) {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<Integer, Integer> next : orderMap.entrySet()) {
                if (binNo.length() > (next.getValue() - 1)){
                    sb.append(binNo.charAt(next.getValue() - 1));
                }else{
                    sb.append("1");
                }
            }
            if (binTreeMap.containsKey(sb.toString())){
                // 防止重复
                sb.append(i++);
                binTreeMap.put(sb.toString(), binNo);
            }else{
                binTreeMap.put(sb.toString(), binNo);
            }
        }
        return binTreeMap;
    }

    /**
     * 根据仓库编号存储类型找到对应的入库排序策略
     * @param warehouseCode
     * @param storType
     */
    public static TreeMap<Integer, Integer> getBinStrategy(String warehouseCode, String storType){
        WmsRedisUtil wmsRedisUtil = SpringContextUtils.getBean(WmsRedisUtil.class);

        RedisUtil redisUtil = SpringContextUtils.getBean(RedisUtil.class);
        String redisKey = CommonConstant.PREFIX_REDIS_CONF + CommonConstant.PREFIX_REDIS_GR + warehouseCode + storType;
        TreeMap<Integer, Integer> orderMap = new TreeMap<>();
        if (redisUtil.hasKey(redisKey)){
            orderMap = (TreeMap<Integer, Integer>) redisUtil.get(redisKey);
        }else{
            ConfStrategyGrOrderBy grOrderBy = (ConfStrategyGrOrderBy) wmsRedisUtil.queryConfTableType("conf_strategy_gr_order_by",warehouseCode,storType,null,null,null,null,null,null,null,null);
            if (grOrderBy == null){
                throw new JeecgBootException(storType+":未找到对应入库排序策略！");
            }
            orderMap = new TreeMap<>();
            for (int i = 1; i < 11; i++){
                String method = "grOrderBy" + i;
                String orderByNum = WmsUtil.setBean("grOrderBy", grOrderBy, method);
                if (StringUtils.isNotBlank(orderByNum)){
                    orderMap.put(Integer.parseInt(orderByNum),i);
                }
            }
            redisUtil.set(redisKey,orderMap,CommonConstant.REDIS_TIME_SECONDS_20);
        }
        return orderMap;
    }
    /**
     *
     * @param list 待排序
     * @param seq 排序类型
     * @return
     */
    public static List<ApiResultEntity> orderBySlg(List<ApiResultEntity> list, String field, String seq) {

        if (CollectionUtils.isEmpty(list)
                || StringUtils.isBlank(field)
                || StringUtils.isBlank(seq)){
            return list;
        }

        String [] sortNameArr = field.split(",");
        String[] seqs = seq.split(",");
        boolean [] isAscArr = new boolean[seqs.length];
        for (int i = 0; i < seqs.length; i++) {
            isAscArr[i] = Boolean.parseBoolean(seqs[i]);
        }
        ListUtils.sortDZ(list,sortNameArr,isAscArr);

        return list;
    }

    /**
     * 通用导出excel
     *
     */
    public static <T,J>  ModelAndView exportXls(Class<J> clazz, String title, T t,IService<T> service, HttpServletRequest request) {
        // Step.1 组装查询条件
        QueryWrapper<T> queryWrapper = QueryGenerator.initQueryWrapper(t, request.getParameterMap());

        // Step.2 获取导出数据
        List<T> pageList = service.list(queryWrapper);
        List<T> exportList = null;

        // 过滤选中数据
        String selections = request.getParameter("selections");
        if (oConvertUtils.isNotEmpty(selections)) {
            List<String> selectionList = Arrays.asList(selections.split(","));
            exportList = pageList.stream().filter(item -> selectionList.contains(getId(item,"id"))).collect(Collectors.toList());
        } else {
            exportList = pageList;
        }

        // Step.1 组装查询条件
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (sysUser == null) {
            sysUser = new LoginUser();
            sysUser.setRealname(BUSI_DEFAULT_CREATE_BY);
        }

        List<J> list = new ArrayList<>();
        for (T t1 : exportList) {
            try {
                J j = clazz.newInstance();
                BeanUtils.copyProperties(t1,j);
                list.add(j);
            } catch (InstantiationException | IllegalAccessException e) {
                e.printStackTrace();
            }
        }

        // Step.3 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, title); //此处设置的filename无效 ,前端会重更新设置一下
        mv.addObject(NormalExcelConstants.CLASS, clazz);
        //update-begin--Author:liusq  Date:20210126 for：图片导出报错，ImageBasePath未设置--------------------
        ExportParams exportParams=new ExportParams(title + "报表", "导出人:" + sysUser.getRealname(), title);

        //update-end--Author:liusq  Date:20210126 for：图片导出报错，ImageBasePath未设置----------------------
        mv.addObject(NormalExcelConstants.PARAMS,exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, list);
        return mv;
    }

    /**
     * 通用导出excel
     *
     */
    public static <J>  ModelAndView exportXls(Class<J> clazz, String title,List<J> pageList,String filedName, HttpServletRequest request) {
        // Step.2 获取导出数据
        List<J> exportList = null;

        // 过滤选中数据
        String selections = request.getParameter("selections");
        if (oConvertUtils.isNotEmpty(selections)) {
            List<String> selectionList = Arrays.asList(selections.split(","));
            exportList = pageList.stream().filter(item -> selectionList.contains(getId(item,filedName))).collect(Collectors.toList());
        } else {
            exportList = pageList;
        }

        // Step.1 组装查询条件
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (sysUser == null) {
            sysUser = new LoginUser();
            sysUser.setRealname(BUSI_DEFAULT_CREATE_BY);
        }

        // Step.3 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, title); //此处设置的filename无效 ,前端会重更新设置一下
        mv.addObject(NormalExcelConstants.CLASS, clazz);
        //update-begin--Author:liusq  Date:20210126 for：图片导出报错，ImageBasePath未设置--------------------
        ExportParams exportParams=new ExportParams(title + "报表", "导出人:" + sysUser.getRealname(), title);

        //update-end--Author:liusq  Date:20210126 for：图片导出报错，ImageBasePath未设置----------------------
        mv.addObject(NormalExcelConstants.PARAMS,exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
        return mv;
    }

    /**
     * 获取对象ID
     *
     * @return
     */
    private static <T> String getId(T item,String filedName) {
        try {
            return PropertyUtils.getProperty(item, filedName).toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
