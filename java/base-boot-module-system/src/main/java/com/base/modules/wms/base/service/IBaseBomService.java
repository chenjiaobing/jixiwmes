package com.base.modules.wms.base.service;

import com.base.modules.wms.base.entity.BaseBomChildren;
import com.base.modules.wms.base.entity.BaseBom;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: BOM母件管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseBomService extends IService<BaseBom> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BaseBom baseBom, List<BaseBomChildren> baseBomChildrenList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BaseBom baseBom, List<BaseBomChildren> baseBomChildrenList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

    BaseBom getByMotherNo1(String markNo);
    BaseBom getBySeq(String markNo);

    List<Map<String,String>> getQttj();
}
