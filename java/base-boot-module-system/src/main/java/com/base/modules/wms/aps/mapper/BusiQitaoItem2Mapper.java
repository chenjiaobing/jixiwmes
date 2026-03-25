package com.base.modules.wms.aps.mapper;

import java.util.List;
import com.base.modules.wms.aps.entity.BusiQitaoItem2;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 齐套详情
 * @Author: base-boot
 * @Date:   2022-10-12
 * @Version: V1.0
 */
public interface BusiQitaoItem2Mapper extends BaseMapper<BusiQitaoItem2> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BusiQitaoItem2> selectByMainId(@Param("mainId") String mainId);
}
