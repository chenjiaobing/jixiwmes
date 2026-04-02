package com.base.modules.lwwms.pdaapi.services;

import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executor;

/**
 * 保存后仓库服务类
 *
 * 功能描述：仓库保存后的业务逻辑分发
 * - 根据功能类型调用不同 Service
 * - 统一异常处理和日志记录
 * - 用户信息设置
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AfterSaveService {

    // ====================== 修复：构造器注入（禁止字段注入）======================
    private final ComprehensiveFunctionService comprehensiveFunctionService;
    private final OmService omService;
    private final JipeiService jipeiService;
    private final QmService qmService;
    private final ImService imService;
    private final ShangjiaService shangjiaService;
    private final TouliaoService touliaoService;
    private final TuiKuService tuikuService;

    // ====================== 修复：指定 Executor Bean，解决多实例冲突 ======================
    @Qualifier("applicationTaskExecutor")
    private final Executor executor;

    // ====================== 修复：去掉无用 login 变量 ======================
    public String afterSave(ApiEntity apiEntity) {
        setCurrentUser(apiEntity);
        String isPrint = "";

        try {
            // 1. 综合功能
            if (isComprehensiveFunction(apiEntity.getListType())) {
                isPrint = handleComprehensiveFunction(apiEntity);
            }

            // 2. OM 出库
            if (CommonConstantLW.TASK_TYPE_XIAJIA.equals(apiEntity.getListType())) {
                isPrint = omService.om(apiEntity);
            }

            // 3. 集配
            if (CommonConstantLW.TASK_TYPE_JIPEI.equals(apiEntity.getListType())) {
                jipeiService.jipei(apiEntity);
            }

            // 4. 质量检验
            if (CommonConstantLW.TASK_TYPE_JIANYAN.equals(apiEntity.getListType())) {
                qmService.qmsave(apiEntity);
            }

            // 5. IM 操作
            if (CommonConstantLW.TASK_TYPE_ACTNARU.equals(apiEntity.getListType())) {
                imService.imAct(apiEntity);
            }

            // 6. 上架
            if (CommonConstantLW.TASK_TYPE_SHANGJIA.equals(apiEntity.getListType())) {
                shangjiaService.shangjia(apiEntity);
            }

            // 7. 投料
            if (CommonConstantLW.TASK_TYPE_TOULIAO.equals(apiEntity.getListType())) {
                touliaoService.touliao(apiEntity);
            }

            // 8. 退库
            if (CommonConstantLW.TASK_TYPE_TUIKU.equals(apiEntity.getListType())) {
                isPrint = tuikuService.tuiku(apiEntity);
            }

            // 9. SX 系列功能
            handleSxFunctions(apiEntity);

        } catch (Exception e) {
            handleException(e);
        }

        return isPrint;
    }

    /**
     * 设置当前用户
     */
    private void setCurrentUser(ApiEntity apiEntity) {
        try {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            apiEntity.setUserNO(loginUser.getWorkNo());
        } catch (Exception e) {
            apiEntity.setUserNO("admin");
            log.warn("获取用户失败，使用默认用户 admin", e);
        }
    }

    /**
     * 判断是否为综合功能
     */
    private boolean isComprehensiveFunction(String listType) {
        return CommonConstantLW.TASK_TYPE_CHAIBAO.equals(listType) ||
                CommonConstantLW.TASK_TYPE_XTZH.equals(listType) ||
                CommonConstantLW.TASK_TYPE_ZMCHAIBAO.equals(listType) ||
                CommonConstantLW.TASK_TYPE_YIKU.equals(listType) ||
                CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU.equals(listType) ||
                CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI.equals(listType) ||
                CommonConstantLW.TASK_TYPE_JSZFXZ.equals(listType) ||
                CommonConstantLW.TASK_TYPE_GDZT.equals(listType) ||
                CommonConstantLW.TASK_TYPE_FXZZJS.equals(listType);
    }

    /**
     * 处理综合功能
     */
    private String handleComprehensiveFunction(ApiEntity apiEntity) {
        long start = System.currentTimeMillis();
        String result = comprehensiveFunctionService.zonghegongneng(apiEntity);
        long end = System.currentTimeMillis();
        log.info("综合功能执行耗时：{}ms", end - start);
        return result;
    }

    /**
     * 处理 SX 系列功能
     */
    private void handleSxFunctions(ApiEntity apiEntity) {
        String listType = apiEntity.getListType();
        log.debug("SX 业务逻辑处理：listType={}", listType);
    }

    /**
     * 统一异常处理
     */
    private void handleException(Exception e) {
        String errorCode = String.valueOf(System.currentTimeMillis());
        log.error("操作失败，错误码：{}", errorCode, e);

        // 异步记录异常
        executor.execute(() -> {
            log.error("保存后接口异常：message={}, code={}", e.getMessage(), errorCode);
        });

        throw new JeecgBootException(
                String.format("T001(106):操作失败！错误：%s 错误代码:%s", e.getMessage(), errorCode)
        );
    }
}