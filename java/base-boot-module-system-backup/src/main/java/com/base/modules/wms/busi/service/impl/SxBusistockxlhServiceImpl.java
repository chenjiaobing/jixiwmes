package com.base.modules.wms.busi.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.busi.entity.SxBusistockxlh;
import com.base.modules.wms.busi.mapper.SXXhlBusiStockMapper;
import com.base.modules.wms.busi.service.ISxxhBusistockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Slf4j
public class SxBusistockxlhServiceImpl extends ServiceImpl<SXXhlBusiStockMapper, SxBusistockxlh> implements ISxxhBusistockService {
    ExecutorService executor = Executors.newFixedThreadPool(8);
}
