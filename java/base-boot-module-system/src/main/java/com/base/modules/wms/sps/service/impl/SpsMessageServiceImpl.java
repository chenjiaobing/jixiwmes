package com.base.modules.wms.sps.service.impl;

import com.base.modules.wms.sps.entity.SpsMessage;
import com.base.modules.wms.sps.mapper.SpsMessageMapper;
import com.base.modules.wms.sps.service.ISpsMessageService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: sps通知表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Service
public class SpsMessageServiceImpl extends ServiceImpl<SpsMessageMapper, SpsMessage> implements ISpsMessageService {

}
