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
 * 系统日志，切面处理类
 *
 * @Author base-boot
 * @email baseos@163.com
 * @Date 2018年1月14日
 */
@Aspect
@Component
public class DataLogAspect {

    @Resource
    private BaseCommonService baseCommonService;

    @Pointcut("execution (* com.base.*.wms.*.mapper.*.*(..))")
    public void logPointCut() {

    }

    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();

        //执行方法
        Object result = point.proceed();

        //执行时长(毫秒)
        long time = System.currentTimeMillis() - beginTime;

        //保存日志
        saveSysLog(point, time, result);

        return result;
    }

    private void saveSysLog(ProceedingJoinPoint joinPoint, long time, Object obj) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        String methodName = method.getName();

        // 只保存添加和编辑
        if (methodName.contains(CommonConstant.METHOD_NAME_DELETE) || methodName.contains(CommonConstant.METHOD_NAME_INSERT) || methodName.contains(CommonConstant.METHOD_NAME_UPDATE)){
            //获取请求参数
            List<Object> objects = Arrays.asList(joinPoint.getArgs());

            String jsonString = JSON.toJSONString(objects);

            LogDTO dto = new LogDTO();

            if (!CollectionUtils.isEmpty(objects)){
                try {
                    Object o = objects.get(0);
                    if (o == null) {
                        return;
                    }
                    Class<?> aClass = o.getClass();
                    String classPath = aClass.toString();
                    dto.setDataTable(classPath);
                    BeanInfo beanInfo = Introspector.getBeanInfo(aClass);
                    PropertyDescriptor[] pds = beanInfo.getPropertyDescriptors();
                    for (PropertyDescriptor pd : pds) {
                        Method wm = pd.getReadMethod();
                        if (pd.getName().equals("id")){
                            Object invoke = wm.invoke(o);
                            dto.setDataId(invoke.toString());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            //请求的方法名
            String className = joinPoint.getTarget().getClass().getName();

            dto.setMethod(className + "." + methodName + "()");
            dto.setLogType(0);
            if (methodName.contains(CommonConstant.METHOD_NAME_INSERT)) {
                dto.setOperateType(1);
            }
            if (methodName.contains(CommonConstant.METHOD_NAME_UPDATE)) {
                dto.setOperateType(2);
            }

            try{
                //获取request
                HttpServletRequest request = SpringContextUtils.getHttpServletRequest();
                //请求的参数
                dto.setRequestParam(jsonString);
                dto.setLogContent(jsonString);
                //设置IP地址
                dto.setIp(IPUtils.getIpAddr(request));
                //获取登录用户信息
                LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
                if(sysUser!=null){
                    dto.setUserid(sysUser.getUsername());
                    dto.setUsername(sysUser.getRealname());

                }
            }catch (Exception e){

            }
            //耗时
            dto.setCostTime(time);
            dto.setCreateTime(new Date());
            //保存系统日志
            baseCommonService.addDataLog(dto);
        }
    }







}
