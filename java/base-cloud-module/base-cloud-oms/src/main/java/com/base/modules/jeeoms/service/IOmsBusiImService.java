package com.base.modules.jeeoms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.common.api.vo.Result;
import com.base.modules.jeeoms.entity.OmsBusiIm;
import com.base.modules.jeeoms.entity.OmsBusiImInfo;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: oms_busi_im
 * @Author: base-boot
 * @Date:   2022-07-29
 * @Version: V1.0
 */
public interface IOmsBusiImService extends IService<OmsBusiIm> {

	/**
	 * 添加一对多
	 *
	 */
	public void saveMain(OmsBusiIm omsBusiIm,List<OmsBusiImInfo> omsBusiImInfoList) ;

	/**
	 * 修改一对多
	 *
	 */
	public void updateMain(OmsBusiIm omsBusiIm,List<OmsBusiImInfo> omsBusiImInfoList);

	/**
	 * 删除一对多
	 */
	public void delMain (String id);

	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);


	/**
	 * 同步入库预约
	 * @param omsBusiImInfo
	 * @return
	 */
	Result<?> createInReservation(OmsBusiIm omsBusiIm, List<OmsBusiImInfo> omsBusiImInfo);

}
