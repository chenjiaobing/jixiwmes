package com.base.modules.wms.aps.service;

import com.base.modules.wms.aps.entity.BusiQitaoItem1;
import com.base.modules.wms.aps.entity.BusiQitaoItem2;
import com.base.modules.wms.aps.entity.BusiQitaoMain;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 齐套
 * @Author: base-boot
 * @Date:   2022-10-12
 * @Version: V1.0
 */
public interface IBusiQitaoMainService extends IService<BusiQitaoMain> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BusiQitaoMain busiQitaoMain, List<BusiQitaoItem1> busiQitaoItem1List, List<BusiQitaoItem2> busiQitaoItem2List) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BusiQitaoMain busiQitaoMain, List<BusiQitaoItem1> busiQitaoItem1List, List<BusiQitaoItem2> busiQitaoItem2List);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

}
