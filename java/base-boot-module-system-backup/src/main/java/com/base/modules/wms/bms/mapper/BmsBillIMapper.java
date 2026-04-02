package com.base.modules.wms.bms.mapper;

import java.util.List;
import com.base.modules.wms.bms.entity.BmsBillI;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 账单详情子
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface BmsBillIMapper extends BaseMapper<BmsBillI> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BmsBillI> selectByMainId(@Param("mainId") String mainId);
}
