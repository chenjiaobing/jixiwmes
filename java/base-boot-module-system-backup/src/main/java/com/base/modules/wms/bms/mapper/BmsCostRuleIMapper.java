package com.base.modules.wms.bms.mapper;

import java.util.List;
import com.base.modules.wms.bms.entity.BmsCostRuleI;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 计费规则子
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface BmsCostRuleIMapper extends BaseMapper<BmsCostRuleI> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BmsCostRuleI> selectByMainId(@Param("mainId") String mainId);
}
