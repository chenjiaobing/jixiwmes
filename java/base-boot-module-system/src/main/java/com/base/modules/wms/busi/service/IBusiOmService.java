package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiIm;
import com.base.modules.wms.busi.entity.BusiImInfo;
import com.base.modules.wms.busi.entity.BusiOmInfo;
import com.base.modules.wms.busi.entity.BusiOm;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 出库主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiOmService extends IService<BusiOm> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BusiOm busiOm, List<BusiOmInfo> busiOmInfoList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BusiOm busiOm, List<BusiOmInfo> busiOmInfoList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);


    BusiOm getByOmNo(String omNo);

    Map<String, String> getStatusTotal(List<String> omType,String auth,String sql);

	String getExistsSql();

    List<BusiOmInfo> getOmInfoList(Integer pageSize, String omType,String isSync,String isSync1);

	/**
	 * 第三方仓出库
	 * @param om
	 * @param omInfos
	 */
	void dsfOm(BusiOm om,List<BusiOmInfo> omInfos);
	void dsfOm(BusiIm im, List<BusiImInfo> imInfos);
}
