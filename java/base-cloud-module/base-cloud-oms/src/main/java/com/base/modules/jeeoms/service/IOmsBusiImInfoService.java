package com.base.modules.jeeoms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.jeeoms.entity.OmsBusiImInfo;

import java.util.List;

/**
 * @Description: oms_busi_im_info
 * @Author: base-boot
 * @Date:   2022-07-29
 * @Version: V1.0
 */
public interface IOmsBusiImInfoService extends IService<OmsBusiImInfo> {

	public List<OmsBusiImInfo> selectByMainId(String mainId);


}
