package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsFrontPageDetail;
import com.base.modules.jeeoms.entity.OmsFrontPage;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: oms_front_page
 * @Author: base-boot
 * @Date:   2022-08-02
 * @Version: V1.0
 */
public interface IOmsFrontPageService extends IService<OmsFrontPage> {

	/**
	 * 添加一对多
	 *
	 */
	public void saveMain(OmsFrontPage omsFrontPage,List<OmsFrontPageDetail> omsFrontPageDetailList) ;

	/**
	 * 修改一对多
	 *
	 */
	public void updateMain(OmsFrontPage omsFrontPage,List<OmsFrontPageDetail> omsFrontPageDetailList);

	/**
	 * 删除一对多
	 */
	public void delMain (String id);

	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);

}
