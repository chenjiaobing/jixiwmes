package com.base.modules.wms.pz.service;

import com.base.modules.wms.pz.entity.PzFlowTask;
import com.base.modules.wms.pz.entity.PzFlow;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 流程配置主
 * @Author: base-boot
 * @Date:   2022-03-30
 * @Version: V1.0
 */
public interface IPzFlowService extends IService<PzFlow> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(PzFlow pzFlow, List<PzFlowTask> pzFlowTaskList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(PzFlow pzFlow, List<PzFlowTask> pzFlowTaskList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

}
