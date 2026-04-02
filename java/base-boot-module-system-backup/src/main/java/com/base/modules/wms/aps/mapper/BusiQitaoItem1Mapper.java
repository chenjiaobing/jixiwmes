package com.base.modules.wms.aps.mapper;

import java.util.List;
import com.base.modules.wms.aps.entity.BusiQitaoItem1;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 需求详情
 * @Author: base-boot
 * @Date:   2022-10-12
 * @Version: V1.0
 */
public interface BusiQitaoItem1Mapper extends BaseMapper<BusiQitaoItem1> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BusiQitaoItem1> selectByMainId(@Param("mainId") String mainId);
}
