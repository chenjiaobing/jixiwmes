package com.base.modules.jeeoms.mapper;

import java.util.List;
import com.base.modules.jeeoms.entity.OmsOrderDealDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 拆单合单主表
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
public interface OmsOrderDealDetailMapper extends BaseMapper<OmsOrderDealDetail> {

	public boolean deleteByMainId(@Param("mainId") String mainId);

	public List<OmsOrderDealDetail> selectByMainId(@Param("mainId") String mainId);
}
