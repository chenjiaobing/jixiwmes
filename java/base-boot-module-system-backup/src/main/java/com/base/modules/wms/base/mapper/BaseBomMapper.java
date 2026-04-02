package com.base.modules.wms.base.mapper;

import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.base.entity.BaseBom;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: BOM母件管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BaseBomMapper extends BaseMapper<BaseBom> {

    BaseBom getOneBomByVsn(@Param("vsn") String vsn);

}
