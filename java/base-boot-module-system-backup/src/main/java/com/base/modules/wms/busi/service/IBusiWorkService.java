package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiProcessInfo;
import com.base.modules.wms.busi.entity.BusiWorkInfo;
import com.base.modules.wms.busi.entity.BusiWork;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 加工主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiWorkService extends IService<BusiWork> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BusiWork busiWork, List<BusiWorkInfo> busiWorkInfoList) ;
	void copyMain(String workNo, BigDecimal planNum, String boxNoS, String workLine, String linkNo) ;
	void saveMainall(BusiWork busiWork, List<BusiWorkInfo> busiWorkInfoList, List<BusiProcessInfo> busiProcessInfoList) ;

 	void batchOm(String id, String userName) throws Exception;
	void batchSAP(String id, String userName) throws Exception;


	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BusiWork busiWork, List<BusiWorkInfo> busiWorkInfoList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

    BusiWork getByWorkNo(String workNo);

    Map<String, String> getStatusTotal(String auth);
}
