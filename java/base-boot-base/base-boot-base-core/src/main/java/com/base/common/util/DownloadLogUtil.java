package com.base.common.util;

import com.base.modules.base.entity.BaseDownloadLog;
import com.base.modules.base.service.IBaseDownloadLogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.util.StringUtils;

import java.io.File;

/**
 * 文件下载日志工具类
 * 统一记录用户下载文件日志
 *
 * @author base-boot
 */
@Slf4j
public class DownloadLogUtil {

    /**
     * 保存下载日志
     *
     * @param savepath 文件保存路径
     * @param type     下载类型/业务类型
     */
    public static void savelog(String savepath, String type) {
        try {
            // 1. 获取当前登录用户
            String username = "system";
            Object principal = SecurityUtils.getSubject().getPrincipal();
            if (principal != null && principal instanceof LoginUser) {
                LoginUser sysUser = (LoginUser) principal;
                username = sysUser.getUsername();
            }

            // 2. 获取Service
            IBaseDownloadLogService downloadLogService = SpringContextHolder.getBean(IBaseDownloadLogService.class);

            // 3. 构建文件对象
            File file = new File(savepath);

            // 4. 构建日志实体
            BaseDownloadLog logEntity = new BaseDownloadLog();
            logEntity.setCreateBy(username);
            logEntity.setFilename(file.getName());
            logEntity.setFilePath(file.getAbsolutePath());
            logEntity.setFileSize(String.valueOf(file.length()));
            if (StringUtils.hasText(type)) {
                logEntity.setDownType(type);
            }

            // 5. 保存日志
            downloadLogService.save(logEntity);
            log.info("下载日志保存成功，文件：{}，用户：{}", file.getName(), username);

        } catch (Exception e) {
            log.error("保存下载日志失败！路径：{}，错误信息：", savepath, e);
        }
    }
}