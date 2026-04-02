package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseCheckDesc;
import com.base.boot.basecloud.wms.basic.entity.BaseCheckitem;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 检验配置
 * @Author: base-boot
 * @Date:   2022-04-08
 * @Version: V1.0
 */
public interface IBaseCheckitemService extends IService<BaseCheckitem> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BaseCheckitem baseCheckitem, List<BaseCheckDesc> baseCheckDescList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BaseCheckitem baseCheckitem, List<BaseCheckDesc> baseCheckDescList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

	BaseCheckitem getByTaskType(String MaterialType, String taskType);
}
