package com.base.modules.wms.bms.service;

import com.base.modules.wms.bms.entity.BmsCostRuleI;
import com.base.modules.wms.bms.entity.BmsCostRuleH;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 计费规则主
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface IBmsCostRuleHService extends IService<BmsCostRuleH> {

	/**
	 * 添加一对多
	 * 
	 */
    void saveMain(BmsCostRuleH bmsCostRuleH, List<BmsCostRuleI> bmsCostRuleIList) ;
	
	/**
	 * 修改一对多
	 * 
	 */
    void updateMain(BmsCostRuleH bmsCostRuleH, List<BmsCostRuleI> bmsCostRuleIList);
	
	/**
	 * 删除一对多
	 */
    void delMain(String id);
	
	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);
	
}
