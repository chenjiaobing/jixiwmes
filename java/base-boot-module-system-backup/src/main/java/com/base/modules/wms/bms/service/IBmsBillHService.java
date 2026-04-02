package com.base.modules.wms.bms.service;

import com.base.modules.wms.bms.entity.BmsBillI;
import com.base.modules.wms.bms.entity.BmsBillH;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 账单详情主
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface IBmsBillHService extends IService<BmsBillH> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BmsBillH bmsBillH, List<BmsBillI> bmsBillIList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BmsBillH bmsBillH, List<BmsBillI> bmsBillIList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

}
