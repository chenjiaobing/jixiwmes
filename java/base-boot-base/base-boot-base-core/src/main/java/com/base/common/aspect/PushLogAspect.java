package com.base.common.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * 消息推送日志切面
 * 拦截 @PushLog 注解方法
 */
@Aspect
@Component
@Slf4j
public class PushLogAspect {

    /**
     * 切点：匹配带有 @PushLog 注解的方法
     */
    @Pointcut("@annotation(com.base.common.aspect.annotation.PushLog)")
    public void logPointCut() {
    }

    /**
     * 环绕通知
     */
    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        // 执行目标方法
        Object result = point.proceed();
        // 执行耗时
        long time = System.currentTimeMillis() - beginTime;

        // 日志打印
        log.info("PushLog 方法执行耗时：{}ms", time);

        // 你原来的逻辑
        System.out.println("123");

        return result;
    }
}