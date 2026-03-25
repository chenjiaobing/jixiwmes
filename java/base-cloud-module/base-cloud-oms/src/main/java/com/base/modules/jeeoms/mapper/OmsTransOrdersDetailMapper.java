package com.base.modules.jeeoms.mapper;

import java.util.List;
import com.base.modules.jeeoms.entity.OmsTransOrdersDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: oms_trans_orders_detail
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
public interface OmsTransOrdersDetailMapper extends BaseMapper<OmsTransOrdersDetail> {

	public boolean deleteByMainId(@Param("mainId") String mainId);

	public List<OmsTransOrdersDetail> selectByMainId(@Param("mainId") String mainId);
}
