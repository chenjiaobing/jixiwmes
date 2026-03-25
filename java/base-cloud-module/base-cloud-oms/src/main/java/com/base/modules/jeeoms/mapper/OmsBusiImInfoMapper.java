package com.base.modules.jeeoms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.jeeoms.entity.OmsBusiImInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: oms_busi_im_info
 * @Author: base-boot
 * @Date:   2022-07-29
 * @Version: V1.0
 */
public interface OmsBusiImInfoMapper extends BaseMapper<OmsBusiImInfo> {

	public boolean deleteByMainId(@Param("mainId") String mainId);

	public List<OmsBusiImInfo> selectByMainId(@Param("mainId") String mainId);
}
