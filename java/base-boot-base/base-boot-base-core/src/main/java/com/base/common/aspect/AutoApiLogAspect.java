package com.base.common.aspect;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.PropertyFilter;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoApiLog;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.enums.ModuleType;
import com.base.common.util.IPUtils;
import com.base.common.util.oConvertUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.modules.base.entity.DiItLog;
import org.jeecg.modules.base.service.BaseCommonService;
import org.springframework.core.LocalVariableTableParameterNameDiscoverer;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.util.Date;

/**
 * 【API自动日志切面】
 * 作用：拦截带有 @AutoApiLog 注解的接口，自动记录接口调用日志
 * 包含：请求参数、IP、耗时、请求来源、模块、操作类型
 *
 * @author base-boot
 * @email baseos@163.com
 * @date 2018年1月14日
 */
@Aspect
@Component
public class AutoApiLogAspect {

    @Resource
    private BaseCommonService baseCommonService;

    /**
     * 切点：拦截带有 @AutoApiLog 注解的方法
     */
    @Pointcut("@annotation(com.base.common.aspect.annotation.AutoApiLog)")
    public void logPointCut() {
    }

    /**
     * 环绕通知
     */
    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        // 执行接口方法
        Object result = point.proceed();
        // 计算执行耗时
        long time = System.currentTimeMillis() - beginTime;
        // 保存日志
        saveSysLog(point, time, result);
        return result;
    }

    /**
     * 保存接口日志
     */
    private void saveSysLog(ProceedingJoinPoint joinPoint, long time, Object obj) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        AutoApiLog syslog = method.getAnnotation(AutoApiLog.class);

        DiItLog dto = new DiItLog();
        try {
            // 日志描述
            if (syslog != null) {
                String content = syslog.value();
                // 在线表单模块日志内容拼接
                if (syslog.module() == ModuleType.ONLINE) {
                    content = getOnlineLogContent(obj, content);
                }
                dto.setAttr4(content);
            }

            // 获取请求信息
            HttpServletRequest request = SpringContextUtils.getHttpServletRequest();
            // 请求来源系统
            String system = request.getHeader("system");
            dto.setAttr1(system);
            // 请求参数
            dto.setDiSdata(getReqestParams(request, joinPoint));
            // IP地址
            dto.setAttr5(IPUtils.getIpAddr(request));
            // 创建时间
            dto.setCreateTime(new Date());

            // 保存日志
            baseCommonService.addDiLog(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 响应输出JSON（备用）
     */
    private void returnJson(HttpServletResponse response, String json) throws Exception {
        PrintWriter writer = null;
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=utf-8");
        try {
            writer = response.getWriter();
            writer.print(json);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    /**
     * 获取操作类型（查询/新增/修改/删除）
     */
    private int getOperateType(String methodName, int operateType) {
        if (operateType > 0) {
            return operateType;
        }
        if (methodName.startsWith("list")) {
            return CommonConstant.OPERATE_TYPE_1;
        }
        if (methodName.startsWith("add")) {
            return CommonConstant.OPERATE_TYPE_2;
        }
        if (methodName.startsWith("edit")) {
            return CommonConstant.OPERATE_TYPE_3;
        }
        if (methodName.startsWith("delete")) {
            return CommonConstant.OPERATE_TYPE_4;
        }
        if (methodName.startsWith("import")) {
            return CommonConstant.OPERATE_TYPE_5;
        }
        if (methodName.startsWith("export")) {
            return CommonConstant.OPERATE_TYPE_6;
        }
        return CommonConstant.OPERATE_TYPE_1;
    }

    /**
     * 获取请求参数（过滤无法序列化对象）
     */
    private String getReqestParams(HttpServletRequest request, JoinPoint joinPoint) {
        String httpMethod = request.getMethod();
        StringBuilder params = new StringBuilder();

        // POST / PUT / PATCH
        if ("POST".equals(httpMethod) || "PUT".equals(httpMethod) || "PATCH".equals(httpMethod)) {
            Object[] paramsArray = joinPoint.getArgs();
            Object[] arguments = new Object[paramsArray.length];

            for (int i = 0; i < paramsArray.length; i++) {
                Object arg = paramsArray[i];
                // 过滤不能序列化的对象
                if (arg instanceof BindingResult || arg instanceof ServletRequest || arg instanceof ServletResponse || arg instanceof MultipartFile) {
                    continue;
                }
                arguments[i] = arg;
            }

            // 超长参数过滤
            PropertyFilter profilter = (o, name, value) -> value == null || value.toString().length() <= 500;
            return JSONObject.toJSONString(arguments, profilter);

        } else {
            // GET 请求参数处理
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            LocalVariableTableParameterNameDiscoverer u = new LocalVariableTableParameterNameDiscoverer();
            String[] paramNames = u.getParameterNames(method);
            Object[] args = joinPoint.getArgs();

            if (args != null && paramNames != null) {
                for (int i = 0; i < args.length; i++) {
                    params.append(" ").append(paramNames[i]).append(": ").append(args[i]);
                }
            }
        }
        return params.toString();
    }

    /**
     * 在线表单日志内容拼接
     */
    private String getOnlineLogContent(Object obj, String content) {
        if (obj instanceof Result) {
            Result<?> res = (Result<?>) obj;
            String tableName = res.getOnlTable();
            if (oConvertUtils.isNotEmpty(tableName)) {
                content += ",表名:" + tableName;
            }
            if (res.isSuccess()) {
                content += "," + (oConvertUtils.isEmpty(res.getMessage()) ? "操作成功" : res.getMessage());
            } else {
                content += "," + (oConvertUtils.isEmpty(res.getMessage()) ? "操作失败" : res.getMessage());
            }
        }
        return content;
    }
}