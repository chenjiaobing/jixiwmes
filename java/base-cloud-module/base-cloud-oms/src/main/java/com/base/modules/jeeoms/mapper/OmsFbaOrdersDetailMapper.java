package com.base.modules.jeeoms.mapper;

import java.util.List;
import com.base.modules.jeeoms.entity.OmsFbaOrdersDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: oms_fba_orders_detail
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
public interface OmsFbaOrdersDetailMapper extends BaseMapper<OmsFbaOrdersDetail> {

	public boolean deleteByMainId(@Param("mainId") String mainId);

	public List<OmsFbaOrdersDetail> selectByMainId(@Param("mainId") String mainId);
}
