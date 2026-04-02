package com.base.boot.basecloud.wms.basic.mapper;

import java.util.List;
import com.base.boot.basecloud.wms.basic.entity.BaseCheckDesc;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 不良说明
 * @Author: base-boot
 * @Date:   2022-04-08
 * @Version: V1.0
 */
public interface BaseCheckDescMapper extends BaseMapper<BaseCheckDesc> {

	boolean deleteByMainId(@Param("mainId") String mainId);
	boolean deleteByMainIdOracle(@Param("mainId") String mainId);

	List<BaseCheckDesc> selectByMainId(@Param("mainId") String mainId);
}
