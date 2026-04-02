package com.base.modules.wms.config.service.impl;

import com.base.modules.wms.config.entity.ConfCode;
import com.base.modules.wms.config.mapper.ConfCodeMapper;
import com.base.modules.wms.config.service.IConfCodeService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: conf_code
 * @Author: base-boot
 * @Date:   2022-04-06
 * @Version: V1.0
 */
@Service
public class ConfCodeServiceImpl extends ServiceImpl<ConfCodeMapper, ConfCode> implements IConfCodeService {
}
