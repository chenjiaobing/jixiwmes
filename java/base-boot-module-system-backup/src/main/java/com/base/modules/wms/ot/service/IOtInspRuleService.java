package com.base.modules.wms.ot.service;

import com.base.modules.wms.ot.entity.OtInspRuleSon;
import com.base.modules.wms.ot.entity.OtInspRule;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 设备点检规则
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
public interface IOtInspRuleService extends IService<OtInspRule> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(OtInspRule otInspRule, List<OtInspRuleSon> otInspRuleSonList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(OtInspRule otInspRule, List<OtInspRuleSon> otInspRuleSonList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

}
