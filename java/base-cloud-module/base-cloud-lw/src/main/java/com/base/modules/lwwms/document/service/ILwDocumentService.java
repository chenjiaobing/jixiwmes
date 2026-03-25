package com.base.modules.lwwms.document.service;

import com.base.modules.lwwms.document.entity.LwDocument;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.Serializable;
import java.util.Collection;

/**
 * @Description: 单据表
 * @Author: base-boot
 * @Date:   2023-05-18
 * @Version: V1.0
 */
public interface ILwDocumentService extends IService<LwDocument> {

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

	LwDocument selectByOrderCode(String orderCode);

}
