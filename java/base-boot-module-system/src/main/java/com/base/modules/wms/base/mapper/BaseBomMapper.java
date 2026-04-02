package com.base.modules.wms.base.mapper;

import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.base.entity.BaseBom;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @Description: BOM母件管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BaseBomMapper extends BaseMapper<BaseBom> {

    BaseBom getOneBomByVsn(@Param("vsn") String vsn);

    com.base.modules.mes.domain.BaseBom selectBaseBomByBomId(Long bomId);

    List<com.base.modules.mes.domain.BaseBom> selectBaseBomList(com.base.modules.mes.domain.BaseBom baseBom);

    String insertBaseBom(com.base.modules.mes.domain.BaseBom baseBom);

    int updateBaseBom(com.base.modules.mes.domain.BaseBom baseBom);

    int deleteBaseBomByBomIds(Long[] bomIds);

    int deleteBaseBomByBomId(Long bomId);

    List<com.base.modules.mes.domain.BaseBom> selectAll();
}
