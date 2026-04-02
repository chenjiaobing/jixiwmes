package com.base.modules.wms.busi.mapper;

import java.util.List;
import com.base.modules.wms.busi.entity.BusiUnnaomalDeal;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 异常处理表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiUnnaomalDealMapper extends BaseMapper<BusiUnnaomalDeal> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BusiUnnaomalDeal> selectByMainId(@Param("mainId") String mainId);
}
