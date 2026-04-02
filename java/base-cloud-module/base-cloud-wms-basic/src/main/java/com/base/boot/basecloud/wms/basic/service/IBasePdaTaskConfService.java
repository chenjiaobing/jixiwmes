package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BasePdaTaskConfSon;
import com.base.boot.basecloud.wms.basic.entity.BasePdaTaskConf;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 任务配置表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
public interface IBasePdaTaskConfService extends IService<BasePdaTaskConf> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BasePdaTaskConf basePdaTaskConf, List<BasePdaTaskConfSon> basePdaTaskConfSonList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BasePdaTaskConf basePdaTaskConf, List<BasePdaTaskConfSon> basePdaTaskConfSonList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

}
