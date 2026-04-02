package com.base.modules.wms.ot.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.ot.entity.OtMacTaskOper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 设备任务处理
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface OtMacTaskOperMapper extends BaseMapper<OtMacTaskOper> {

    List<OtMacTaskOper> selectByMainId(@Param("mainId") String mainId);
}
