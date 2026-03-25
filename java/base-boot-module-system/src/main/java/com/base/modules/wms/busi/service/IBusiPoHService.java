package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiPoI;
import com.base.modules.wms.busi.entity.BusiPoH;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 采购订单
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
public interface IBusiPoHService extends IService<BusiPoH> {

	/**
	 * 添加一对多
	 * 
	 */
    void saveMain(BusiPoH busiPoH, List<BusiPoI> busiPoIList) ;
	
	/**
	 * 修改一对多
	 * 
	 */
    void updateMain(BusiPoH busiPoH, List<BusiPoI> busiPoIList);
	
	/**
	 * 删除一对多
	 */
    void delMain(String id);
	
	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

    BusiPoH getByPoNo(String poNo);

    Map<String, String> getStatusTotal();
}
