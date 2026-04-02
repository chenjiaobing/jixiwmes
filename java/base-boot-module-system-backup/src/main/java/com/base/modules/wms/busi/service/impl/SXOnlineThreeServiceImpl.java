package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.busi.entity.SXOnlineThree;
import com.base.modules.wms.busi.mapper.SXOnlineThreeMapper;
import com.base.modules.wms.busi.service.ISXOnlineThreeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @Description: 库存表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Service
@Slf4j
public class SXOnlineThreeServiceImpl extends ServiceImpl<SXOnlineThreeMapper, SXOnlineThree> implements ISXOnlineThreeService {
    ExecutorService executor = Executors.newFixedThreadPool(8);

}
