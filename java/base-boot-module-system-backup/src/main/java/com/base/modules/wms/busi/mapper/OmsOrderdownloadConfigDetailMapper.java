package com.base.modules.wms.busi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.busi.entity.OmsOrderdownloadConfigDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: oms_orderdownload_config_detail
 * @Author: base-boot
 * @Date:   2022-06-30
 * @Version: V1.0
 */
public interface OmsOrderdownloadConfigDetailMapper extends BaseMapper<OmsOrderdownloadConfigDetail> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<OmsOrderdownloadConfigDetail> selectByMainId(@Param("mainId") String mainId);

	List<OmsOrderdownloadConfigDetail> getGatherGroupBy(@Param("omsconfigid") String omsconfigid);
}
