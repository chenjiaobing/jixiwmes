package com.base.modules.wms.base.service;

import com.base.modules.wms.base.entity.BaseContainerType;
import com.base.modules.wms.base.entity.BaseContainer;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 盛具管理(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseContainerService extends IService<BaseContainer> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BaseContainer baseContainer, List<BaseContainerType> baseContainerTypeList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BaseContainer baseContainer, List<BaseContainerType> baseContainerTypeList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

    BaseContainer getByConType(String conType,String supply);
}
