package com.base.modules.wms.busi.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.busi.entity.BusiScanLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 硬件扫描记录表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiScanLogMapper extends BaseMapper<BusiScanLog> {

    @Override
    List<BusiScanLog> selectList(@Param("ew") Wrapper queryWrapper);
}
