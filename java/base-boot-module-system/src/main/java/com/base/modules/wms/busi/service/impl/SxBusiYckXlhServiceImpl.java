package com.base.modules.wms.busi.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.busi.entity.SXBusiYckXlh;
import com.base.modules.wms.busi.entity.SXPMZCHZTS;
import com.base.modules.wms.busi.mapper.SXPBusiYckXlhMapper;
import com.base.modules.wms.busi.mapper.SXPmzChztsMapper;
import com.base.modules.wms.busi.service.ISxBusiYckXlhService;
import com.base.modules.wms.busi.service.ISxpmzChztsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Slf4j
public class SxBusiYckXlhServiceImpl extends ServiceImpl<SXPBusiYckXlhMapper, SXBusiYckXlh> implements ISxBusiYckXlhService {
    ExecutorService executor = Executors.newFixedThreadPool(8);
}
