package com.base.modules.sys.service;

import com.base.modules.sys.entity.MailTask;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: mail_task
 * @Author: jeecg-boot
 * @Date:   2024-03-28
 * @Version: V1.0
 */
public interface IMailTaskService extends IService<MailTask> {

    void sendmail(String group) throws Exception;
}
