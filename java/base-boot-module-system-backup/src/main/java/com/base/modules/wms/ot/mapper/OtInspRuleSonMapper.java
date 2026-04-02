package com.base.modules.wms.ot.mapper;

import java.util.List;
import com.base.modules.wms.ot.entity.OtInspRuleSon;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 点检项目
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
public interface OtInspRuleSonMapper extends BaseMapper<OtInspRuleSon> {

	boolean deleteByMainId(@Param("mainId") String mainId);
    
	List<OtInspRuleSon> selectByMainId(@Param("mainId") String mainId);
}
