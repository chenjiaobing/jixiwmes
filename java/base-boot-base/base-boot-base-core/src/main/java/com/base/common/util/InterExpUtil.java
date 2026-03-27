package com.base.common.util;

import com.base.common.constant.RedisKeyConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.SpringContextUtils;

import java.util.List;
import java.util.Map;

/**
 * 国际化文案翻译工具类
 *
 * @author base-boot
 */
@Slf4j
public class InterExpUtil {

    /**
     * 国际化文案翻译（支持占位符替换）
     *
     * @param instr      原始文案
     * @param conditions 占位符参数
     * @return 翻译后文案
     */
    @SuppressWarnings("unchecked")
    public static String exp(String instr, String... conditions) {
        if (StringUtil.isEmpty(instr)) {
            return instr;
        }

        String res = instr;
        Object principal = SecurityUtils.getSubject().getPrincipal();

        // 非登录用户不翻译
        if (!(principal instanceof LoginUser)) {
            return formatResult(res, conditions);
        }

        try {
            LoginUser sysUser = (LoginUser) principal;
            RedisUtil redisUtil = SpringContextUtils.getBean(RedisUtil.class);
            String username = sysUser.getUsername();

            // 获取用户语言
            String lan = (String) redisUtil.get(RedisKeyConstant.USER_INTER_EXP_PREFIX + username);
            if (StringUtil.isEmpty(lan) || "CN".equalsIgnoreCase(lan)) {
                return formatResult(res, conditions);
            }

            // 获取中文关键词列表
            List<Object> cnList = redisUtil.lGet(RedisKeyConstant.INTER_PREFIX, 0, -1);
            if (cnList == null || cnList.isEmpty()) {
                return formatResult(res, conditions);
            }

            List<Object> keyList = (List<Object>) cnList.get(0);
            Map<Object, Object> lanMap = redisUtil.hmget(RedisKeyConstant.INTER_EXP_PREFIX + lan);

            // 替换关键词
            for (Object obj : keyList) {
                String keyword = String.valueOf(obj);
                if (res.contains(keyword)) {
                    String lanKey = lan + ":" + keyword;
                    String target = String.valueOf(lanMap.get(lanKey));
                    if (StringUtil.isNotEmpty(target) && !"null".equals(target)) {
                        res = res.replace(keyword, target);
                    }
                }
            }

        } catch (Exception e) {
            log.error("国际化翻译异常", e);
        }

        return formatResult(res, conditions);
    }

    /**
     * 统一处理占位符替换
     */
    private static String formatResult(String res, String... conditions) {
        if (conditions != null && conditions.length > 0) {
            try {
                return String.format(res, (Object) conditions);
            } catch (Exception e) {
                log.warn("国际化占位符替换失败: {}", res, e);
            }
        }
        return res;
    }
}