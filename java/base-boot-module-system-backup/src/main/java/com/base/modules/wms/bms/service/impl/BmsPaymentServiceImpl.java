package com.base.modules.wms.bms.service.impl;

import com.base.modules.wms.bms.entity.BmsPayment;
import com.base.modules.wms.bms.mapper.BmsPaymentMapper;
import com.base.modules.wms.bms.service.IBmsPaymentService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 付款记录
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Service
public class BmsPaymentServiceImpl extends ServiceImpl<BmsPaymentMapper, BmsPayment> implements IBmsPaymentService {

}
