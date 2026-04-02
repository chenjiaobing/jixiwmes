package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseSupBinItem;
import com.base.boot.basecloud.wms.basic.entity.BaseSupBin;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 供应商签约仓位表
 * @Author: base-boot
 * @Date:   2022-04-21
 * @Version: V1.0
 */
public interface IBaseSupBinService extends IService<BaseSupBin> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BaseSupBin baseSupBin, List<BaseSupBinItem> baseSupBinItemList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BaseSupBin baseSupBin, List<BaseSupBinItem> baseSupBinItemList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

    BaseSupBin getBySupLyCode(String supplierCode);
}
