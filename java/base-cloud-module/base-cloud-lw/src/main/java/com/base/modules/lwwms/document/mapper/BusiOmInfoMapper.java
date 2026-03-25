package com.base.modules.lwwms.document.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.base.modules.lwwms.document.entity.BusiOmInfo;
import org.apache.ibatis.annotations.Param;


/**
 * @Description: 出库详细表
 * @Author: base-boot c5668
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiOmInfoMapper extends BaseMapper<BusiOmInfo> {

    boolean deleteByMainId(@Param("mainId") String mainId);

    boolean deleteOmInfos(@Param("mainId") String mainId, @Param("lineItemNo") String lineItemNo);
    boolean deleteOm(@Param("mainId") String mainId);

}
