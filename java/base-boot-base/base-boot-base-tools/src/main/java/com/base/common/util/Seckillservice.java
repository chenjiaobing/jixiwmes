package com.base.common.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class Seckillservice {

    @Autowired
    RedisTemplate redisTemplate;

    public boolean seckill_service(Map<String,String> map){
        //这个对象一次被一个线程调用，所有操作redistemplate都必须放在这个
        SessionCallback<List> sessionCallback = new SessionCallback() {
            @Override
            public Object execute(RedisOperations redisOperations) throws DataAccessException {
                //1,判断物料id和用户id是否为空
                if(map == null || map.size()==0 ){
                    return null;
                }

                //开启事务
                redisOperations.multi();

                for (String s : map.keySet()) {
                    redisOperations.opsForValue().set(s, map.get(s));
                }

                List exec = redisOperations.exec();
                return exec;
            }
        };

        redisTemplate.multi();
        //提交事务
        List execute = (List) redisTemplate.execute(sessionCallback);
        return execute != null && execute.size() != 0;
    }
}
