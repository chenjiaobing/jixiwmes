package com.base.modules.sys.service.impl;

import com.base.modules.sys.entity.MailConfig;
import com.base.modules.sys.mapper.MailConfigMapper;
import com.base.modules.sys.service.IMailConfigService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 邮件基础配置
 * @Author: jeecg-boot
 * @Date:   2024-03-28
 * @Version: V1.0
 */
@Service
public class MailConfigServiceImpl extends ServiceImpl<MailConfigMapper, MailConfig> implements IMailConfigService {

}
