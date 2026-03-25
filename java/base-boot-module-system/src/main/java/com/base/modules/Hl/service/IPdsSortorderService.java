package com.base.modules.Hl.service;

import com.base.modules.Hl.entity.PdsSortorderdtl;
import com.base.modules.Hl.entity.PdsSortorder;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: pds_sortorder
 * @Author: base-boot
 * @Date:   2023-10-12
 * @Version: V1.0
 */
public interface IPdsSortorderService extends IService<PdsSortorder> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(PdsSortorder pdsSortorder, List<PdsSortorderdtl> pdsSortorderdtlList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(PdsSortorder pdsSortorder, List<PdsSortorderdtl> pdsSortorderdtlList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

}
