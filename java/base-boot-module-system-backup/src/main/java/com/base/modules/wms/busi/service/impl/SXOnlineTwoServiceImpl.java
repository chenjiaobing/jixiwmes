package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.busi.entity.SXOnlineTwo;
import com.base.modules.wms.busi.mapper.SXOnlineTwoMapper;
import com.base.modules.wms.busi.service.ISXOnlineTwoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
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
public class SXOnlineTwoServiceImpl extends ServiceImpl<SXOnlineTwoMapper, SXOnlineTwo> implements ISXOnlineTwoService {
    ExecutorService executor = Executors.newFixedThreadPool(8);

    @Autowired
    private SXOnlineTwoMapper sxOnlineTwoMapper;

    @Override
    public List<SXOnlineTwo> selectListAll(SXOnlineTwo sxOnlineTwo) {
        return sxOnlineTwoMapper.selectListAll(sxOnlineTwo);
    }
}
