package com.base.common.util;

import com.base.common.constant.RedisKeyConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.SpringContextUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author q
 */
@Slf4j
public class InterExpUtil {

    public static String exp(String instr,String ... contition){
        String res = instr;
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        RedisUtil redisUtil = SpringContextUtils.getApplicationContext().getBean(RedisUtil.class);
        if(sysUser == null){
            log.error("翻译失败，sysuser为null");
            return res;
        }
        String lan = (String)redisUtil.get(RedisKeyConstant.USER_INTER_EXP_PREFIX+sysUser.getUsername());
        if(!StringUtil.isEmpty(lan) && !"CN".equals(lan)){
            //需要翻译
            List<Object> cnlist = redisUtil.lGet(RedisKeyConstant.INTER_PREFIX,0,-1);
            if(cnlist!=null && !cnlist.isEmpty()){
                final List<Object> cnlist1 = Collections.unmodifiableList((List<Object>) cnlist.get(0));
                Map<Object,Object> lanmap = redisUtil.hmget(RedisKeyConstant.INTER_EXP_PREFIX+lan);
                for(Object obj : cnlist1){
                    String keyword = (String)obj;
                    if(res.contains(keyword)){
                        String lankey = lan+":"+keyword;
                        String exp = (String)lanmap.get(lankey);
                        if(StringUtil.isNotEmpty(exp)){
                            res = res.replace(keyword,exp);
                        }
                    }
                }
            }
        }
        if(contition!=null && contition.length>0){
           res = String.format(res, contition);
        }
        return res;
    }
}
