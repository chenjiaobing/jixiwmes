package com.base.modules.jeeoms.mapper;

import java.util.List;
import com.base.modules.jeeoms.entity.OmsSaleOrdersDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: oms_sale_orders_detail
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
public interface OmsSaleOrdersDetailMapper extends BaseMapper<OmsSaleOrdersDetail> {

	public boolean deleteByMainId(@Param("mainId") String mainId);

	public List<OmsSaleOrdersDetail> selectByMainId(@Param("mainId") String mainId);
}
