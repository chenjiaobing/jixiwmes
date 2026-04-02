package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiShouhuoConfirm;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiUnnaomalDeal;
import com.base.modules.wms.busi.entity.BusiUnnormal;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 异常登记表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiUnnormalService extends IService<BusiUnnormal> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BusiUnnormal busiUnnormal, List<BusiUnnaomalDeal> busiUnnaomalDealList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BusiUnnormal busiUnnormal, List<BusiUnnaomalDeal> busiUnnaomalDealList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

	void generateUnnormal(BusiTaskIm taskIm);
	void generateUnnormalslyc(BusiTaskIm taskIm, String unnarmalDesc, String unnarmalType);
	void generateUnnormalslyc(BusiShouhuoConfirm taskIm, String unnarmalDesc, String unnarmalType);

	List<Map<String,String>> getByyc();

    Map<String, String> getStatusTotal();

	BusiUnnormal getByLinkItemNo(String linkNo, String lineItemNo);
}
