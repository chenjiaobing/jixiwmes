package com.base.common.aspect;

import com.base.common.api.CommonAPI;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.system.util.BaseDataAutorUtils;
import com.base.common.util.oConvertUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.system.vo.SysPermissionDataRuleModel;
import org.jeecg.common.system.vo.SysUserCacheInfo;
import org.jeecg.common.util.SpringContextUtils;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.List;

/**
 * 数据权限切面处理类
 * 当方法含有 @PermissionData 注解时，自动注入数据权限规则
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class PermissionDataAspect {

    private final CommonAPI commonAPI;

    @Pointcut("@annotation(com.base.common.aspect.annotation.PermissionData)")
    public void pointCut() {
    }

    @Around("pointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        HttpServletRequest request = SpringContextUtils.getHttpServletRequest();
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        PermissionData pd = method.getAnnotation(PermissionData.class);
        String component = pd.pageComponent();

        String requestMethod = request.getMethod();
        String requestPath = request.getRequestURI().substring(request.getContextPath().length());
        requestPath = filterUrl(requestPath);
        log.debug("拦截请求 >> {}; 请求类型 >> {}", requestPath, requestMethod);

        String username = JwtUtil.getUserNameByToken(request);
        List<SysPermissionDataRuleModel> dataRules = commonAPI.queryPermissionDataRule(component, requestPath, username);

        if (dataRules != null && !dataRules.isEmpty()) {
            BaseDataAutorUtils.installDataSearchConditon(request, dataRules);
            SysUserCacheInfo userInfo = commonAPI.getCacheUser(username);
            BaseDataAutorUtils.installUserInfo(request, userInfo);
        }

        return point.proceed();
    }

    /**
     * 过滤URL多余斜杠
     */
    private String filterUrl(String requestPath) {
        if (oConvertUtils.isEmpty(requestPath)) {
            return "";
        }
        String url = requestPath.replace("\\", "/");
        url = url.replace("//", "/");
        if (url.contains("//")) {
            url = filterUrl(url);
        }
        return url;
    }
}