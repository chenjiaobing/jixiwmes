package com.base.modules.jeeoms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.jeeoms.entity.OmsFrontPageDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: oms_front_page_detail
 * @Author: base-boot
 * @Date:   2022-08-02
 * @Version: V1.0
 */
public interface OmsFrontPageDetailMapper extends BaseMapper<OmsFrontPageDetail> {

	public boolean deleteByMainId(@Param("mainId") String mainId);

	public List<OmsFrontPageDetail> selectByMainId(@Param("mainId") String mainId);
}
