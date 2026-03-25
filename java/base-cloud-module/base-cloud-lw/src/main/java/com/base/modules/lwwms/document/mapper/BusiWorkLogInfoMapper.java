package com.base.modules.lwwms.document.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.lwwms.document.entity.BusiWorkLogInfo;
import org.apache.ibatis.annotations.Param;


/**
 * @Description: 加工日志详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiWorkLogInfoMapper extends BaseMapper<BusiWorkLogInfo> {

    boolean deletelogInfos(@Param("mainId") String mainId, @Param("seq") String seq);
    boolean deletelogInfo(@Param("mainId") String mainId);
}
