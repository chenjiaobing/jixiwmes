package com.base.common.aspect;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.base.common.api.CommonAPI;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.Dict;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.RedisKeyConstant;
import com.base.common.util.oConvertUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 字典翻译AOP切面
 * 自动翻译带有 @Dict 注解的字段，生成 {field}_dictText 返给前端
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class DictAspect {

    private final CommonAPI commonAPI;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String LAN_CN = "CN";

    /**
     * 切点：拦截所有Controller接口
     */
    @Pointcut("execution(public * org.jeecg.modules..*.*Controller.*(..)) || execution(public * com.base.modules..*.*Controller.*(..))")
    public void excludeService() {
    }

    @Around("excludeService()")
    public Object doAround(ProceedingJoinPoint pjp) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = pjp.proceed();
        long parseTime = System.currentTimeMillis();
        log.debug("获取JSON数据 耗时：{}ms", (parseTime - startTime));
        this.parseDictText(result);
        log.debug("注入字典到JSON数据 耗时：{}ms", (System.currentTimeMillis() - parseTime));
        return result;
    }

    /**
     * 解析字典文本并注入到返回结果
     */
    private void parseDictText(Object result) {
        if (!(result instanceof Result<?>)) {
            return;
        }

        Result<?> apiResult = (Result<?>) result;
        if (!(apiResult.getResult() instanceof IPage<?>)) {
            return;
        }

        IPage<?> page = (IPage<?>) apiResult.getResult();
        List<JSONObject> items = new ArrayList<>();
        String lan = getCurrentUserLanguage();

        List<Field> dictFieldList = new ArrayList<>();
        Map<String, List<String>> dataListMap = new HashMap<>();

        for (Object record : page.getRecords()) {
            ObjectMapper mapper = new ObjectMapper();
            String json;
            try {
                json = mapper.writeValueAsString(record);
            } catch (JsonProcessingException e) {
                log.error("json解析失败: {}", e.getMessage(), e);
                continue;
            }

            JSONObject item = JSONObject.parseObject(json);
            for (Field field : oConvertUtils.getAllFields(record)) {
                String value = item.getString(field.getName());
                if (oConvertUtils.isEmpty(value)) {
                    continue;
                }

                Dict dictAnnotation = field.getAnnotation(Dict.class);
                if (dictAnnotation != null) {
                    if (!dictFieldList.contains(field)) {
                        dictFieldList.add(field);
                    }
                    String dictKey = buildDictKey(dictAnnotation, lan);
                    List<String> dataList = dataListMap.computeIfAbsent(dictKey, k -> new ArrayList<>());
                    listAddAllDeduplicate(dataList, Arrays.asList(value.split(",")));
                }

                if (field.getType().equals(java.util.Date.class)
                        && field.getAnnotation(JsonFormat.class) == null
                        && item.get(field.getName()) != null) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    item.put(field.getName(), sdf.format(new Date((Long) item.get(field.getName()))));
                }
            }
            items.add(item);
        }

        Map<String, List<DictModel>> translText = translateAllDict(dataListMap);
        fillDictTextToItems(items, dictFieldList, translText, lan);
        // 通过反射调用 setRecords 方法，绕过泛型检查
        try {
            Class<?> pageClass = page.getClass();
            pageClass.getMethod("setRecords", List.class).invoke(page, items);
        } catch (Exception e) {
            log.error("设置分页记录失败", e);
        }
    }

    /**
     * 获取当前用户语言
     */
    private String getCurrentUserLanguage() {
        try {
            LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (sysUser != null) {
                String userLan = (String) redisTemplate.opsForValue().get(RedisKeyConstant.USER_INTER_EXP_PREFIX + sysUser.getUsername());
                return oConvertUtils.isEmpty(userLan) ? LAN_CN : userLan;
            }
        } catch (Exception e) {
            log.warn("获取用户语言失败", e);
        }
        return LAN_CN;
    }

    /**
     * 构造字典key（支持普通字典 + 表字典 + 多语言）
     */
    private String buildDictKey(Dict dict, String lan) {
        String code = dict.dicCode();
        String table = dict.dictTable();
        if (StringUtils.hasText(table)) {
            return String.format("%s,%s,%s", table, dict.dicText(), code);
        } else {
            return LAN_CN.equals(lan) ? code : code + "_" + lan;
        }
    }

    /**
     * list去重添加
     */
    private void listAddAllDeduplicate(List<String> dataList, List<String> addList) {
        List<String> filterList = addList.stream().filter(i -> !dataList.contains(i)).collect(Collectors.toList());
        dataList.addAll(filterList);
    }

    /**
     * 批量翻译所有字典
     */
    private Map<String, List<DictModel>> translateAllDict(Map<String, List<String>> dataListMap) {
        Map<String, List<DictModel>> translText = new HashMap<>();
        List<String> needTransCommon = new ArrayList<>();

        for (String dictCode : dataListMap.keySet()) {
            List<String> dataList = dataListMap.get(dictCode);
            if (dataList.isEmpty()) {
                continue;
            }

            List<String> needTransTable = new ArrayList<>();
            for (String val : dataList) {
                String data = val.trim();
                if (data.isEmpty()) {
                    continue;
                }

                if (dictCode.contains(",")) {
                    processTableDict(dictCode, data, translText, needTransTable);
                } else {
                    processCommonDict(dictCode, data, translText, needTransCommon);
                }
            }

            if (!needTransTable.isEmpty()) {
                translateTableDictBatch(dictCode, needTransTable, translText);
            }
        }

        if (!needTransCommon.isEmpty()) {
            translateCommonDictBatch(dataListMap.keySet(), needTransCommon, translText);
        }
        return translText;
    }

    private void translateCommonDictBatch(Set<String> strings, List<String> needTransCommon, Map<String, List<DictModel>> translText) {
        List<String> needTrans = strings.stream().filter(i -> !translText.containsKey(i)).collect(Collectors.toList());
    }

    /**
     * 处理表字典缓存
     */
    private void processTableDict(String dictCode, String data, Map<String, List<DictModel>> translText, List<String> needTransTable) {
        String key = String.format("sys:cache:dictTable::SimpleKey [%s,%s]", dictCode, data);
        if (redisTemplate.hasKey(key)) {
            String text = oConvertUtils.getString(redisTemplate.opsForValue().get(key));
            translText.computeIfAbsent(dictCode, k -> new ArrayList<>()).add(new DictModel(data, text));
        } else if (!needTransTable.contains(data)) {
            needTransTable.add(data);
        }
    }

    /**
     * 处理普通字典缓存
     */
    private void processCommonDict(String dictCode, String data, Map<String, List<DictModel>> translText, List<String> needTransCommon) {
        String key = String.format("sys:cache:dict::%s:%s", dictCode, data);
        if (redisTemplate.hasKey(key)) {
            String text = oConvertUtils.getString(redisTemplate.opsForValue().get(key));
            translText.computeIfAbsent(dictCode, k -> new ArrayList<>()).add(new DictModel(data, text));
        } else if (!needTransCommon.contains(data)) {
            needTransCommon.add(data);
        }
    }

    /**
     * 批量翻译表字典
     */
    private void translateTableDictBatch(String dictCode, List<String> dataList, Map<String, List<DictModel>> translText) {
        String[] arr = dictCode.split(",");
        List<DictModel> dictList = commonAPI.translateDictFromTableByKeys(arr[0], arr[1], arr[2], String.join(",", dataList));
        translText.computeIfAbsent(dictCode, k -> new ArrayList<>()).addAll(dictList);
        for (DictModel dict : dictList) {
            String key = String.format("sys:cache:dictTable::SimpleKey [%s,%s]", dictCode, dict.getValue());
            redisTemplate.opsForValue().set(key, dict.getText());
        }
    }

    /**
     * 批量翻译普通字典
     */
    private void translateCommonDict(Set<String> dictCodes, List<String> dataList, Map<String, List<DictModel>> translText) {
        List<String> filterCodes = dictCodes.stream().filter(k -> !k.contains(",")).collect(Collectors.toList());
        Map<String, List<DictModel>> map = commonAPI.translateManyDict(String.join(",", filterCodes), String.join(",", dataList));
        for (String key : map.keySet()) {
            List<DictModel> list = translText.computeIfAbsent(key, k -> new ArrayList<>());
            list.addAll(map.get(key));
            for (DictModel dict : map.get(key)) {
                String redisKey = String.format("sys:cache:dict::%s:%s", key, dict.getValue());
                redisTemplate.opsForValue().set(redisKey, dict.getText());
            }
        }
    }

    /**
     * 填充字典文本到返回项
     */
    private void fillDictTextToItems(List<JSONObject> items, List<Field> fieldList, Map<String, List<DictModel>> translText, String lan) {
        for (JSONObject item : items) {
            for (Field field : fieldList) {
                Dict dict = field.getAnnotation(Dict.class);
                String dictCode = buildDictKey(dict, lan);
                String val = item.getString(field.getName());
                if (oConvertUtils.isEmpty(val)) {
                    continue;
                }
                List<DictModel> dictModels = translText.get(dictCode);
                if (dictModels == null || dictModels.isEmpty()) {
                    continue;
                }
                String text = translDictText(dictModels, val);
                item.put(field.getName() + CommonConstant.DICT_TEXT_SUFFIX, text);
            }
        }
    }

    /**
     * 字典值翻译为文本
     */
    private String translDictText(List<DictModel> dictModels, String values) {
        List<String> result = new ArrayList<>();
        for (String val : values.split(",")) {
            for (DictModel dict : dictModels) {
                if (val.equals(dict.getValue())) {
                    result.add(dict.getText());
                    break;
                }
            }
        }
        return String.join(",", result);
    }
}