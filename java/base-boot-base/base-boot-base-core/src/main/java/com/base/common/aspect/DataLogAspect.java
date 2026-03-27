package com.base.common.aspect;

import com.alibaba.fastjson.JSON;
import com.base.common.api.dto.LogDTO;
import com.base.common.constant.CommonConstant;
import com.base.common.util.IPUtils;
import org.apache.shiro.SecurityUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.modules.base.service.BaseCommonService;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.beans.BeanInfo;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 数据操作日志切面（mapper层增删改自动记录）
 */
@Aspect
@Component
public class DataLogAspect {

    @Resource
    private BaseCommonService baseCommonService;

    /**
     * 切点：拦截wms模块mapper层方法
     */
    @Pointcut("execution(* com.base.*.wms.*.mapper.*.*(..))")
    public void logPointCut() {
    }

    /**
     * 环绕通知
     */
    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        Object result = point.proceed();
        long time = System.currentTimeMillis() - beginTime;
        saveSysLog(point, time, result);
        return result;
    }

    /**
     * 保存数据操作日志
     */
    private void saveSysLog(ProceedingJoinPoint joinPoint, long time, Object obj) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodName = method.getName();

        // 只记录增删改
        if (methodName.contains(CommonConstant.METHOD_NAME_DELETE)
                || methodName.contains(CommonConstant.METHOD_NAME_INSERT)
                || methodName.contains(CommonConstant.METHOD_NAME_UPDATE)) {

            List<Object> args = Arrays.asList(joinPoint.getArgs());
            String paramJson = JSON.toJSONString(args);
            LogDTO dto = new LogDTO();

            // 解析实体类信息
            if (!CollectionUtils.isEmpty(args)) {
                try {
                    Object argObj = args.get(0);
                    if (argObj == null) {
                        return;
                    }
                    Class<?> clazz = argObj.getClass();
                    dto.setDataTable(clazz.toString());

                    // 解析ID字段
                    BeanInfo beanInfo = Introspector.getBeanInfo(clazz);
                    PropertyDescriptor[] pds = beanInfo.getPropertyDescriptors();
                    for (PropertyDescriptor pd : pds) {
                        if ("id".equals(pd.getName())) {
                            Method readMethod = pd.getReadMethod();
                            Object idValue = readMethod.invoke(argObj);
                            if (idValue != null) {
                                dto.setDataId(idValue.toString());
                            }
                            break;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            // 设置方法信息
            String className = joinPoint.getTarget().getClass().getName();
            dto.setMethod(className + "." + methodName + "()");
            dto.setLogType(0);

            // 设置操作类型
            if (methodName.contains(CommonConstant.METHOD_NAME_INSERT)) {
                dto.setOperateType(1);
            }
            if (methodName.contains(CommonConstant.METHOD_NAME_UPDATE)) {
                dto.setOperateType(2);
            }
            if (methodName.contains(CommonConstant.METHOD_NAME_DELETE)) {
                dto.setOperateType(3);
            }

            try {
                HttpServletRequest request = SpringContextUtils.getHttpServletRequest();
                dto.setRequestParam(paramJson);
                dto.setLogContent(paramJson);
                dto.setIp(IPUtils.getIpAddr(request));

                // 获取登录用户
                LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
                if (loginUser != null) {
                    dto.setUserid(loginUser.getUsername());
                    dto.setUsername(loginUser.getRealname());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            // 保存日志
            dto.setCostTime(time);
            dto.setCreateTime(new Date());
            baseCommonService.addDataLog(dto);
        }
    }
}