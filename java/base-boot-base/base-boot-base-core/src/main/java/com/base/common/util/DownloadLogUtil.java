package com.base.common.util;

import com.base.modules.base.entity.BaseDownloadLog;
import com.base.modules.base.service.IBaseDownloadLogService;
import com.base.modules.base.service.impl.BaseDownloadLogServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;

import java.io.File;

@Slf4j
public class DownloadLogUtil {

    public static void savelog(String savepath,String type){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        IBaseDownloadLogService baseDownloadLogService = SpringContextHolder.getBean(BaseDownloadLogServiceImpl.class);
        File file = new File(savepath);
        BaseDownloadLog downlog = new BaseDownloadLog();
        if(sysUser!=null){
            downlog.setCreateBy(sysUser.getUsername());
        }else{
            downlog.setCreateBy("system");
        }
        downlog.setFilename(file.getName());
        downlog.setFilePath(file.getAbsolutePath());
        downlog.setFileSize(file.length()+"");
        downlog.setDownType(type);
        baseDownloadLogService.save(downlog);
    }
}
