package com.base.modules.jeeoms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.jeeoms.entity.OmsFrontPage;
import com.base.modules.jeeoms.entity.OmsFrontPageDetail;

import java.util.List;

/**
 * @Description: oms_front_page_detail
 * @Author: base-boot
 * @Date:   2022-08-02
 * @Version: V1.0
 */
public interface IOmsFrontPageDetailService extends IService<OmsFrontPageDetail> {

	public List<OmsFrontPageDetail> selectByMainId(String mainId);

	List<OmsFrontPage> queryListType01(String omsSql);

	List<OmsFrontPageDetail> queryListType02(String omsSql);

}
