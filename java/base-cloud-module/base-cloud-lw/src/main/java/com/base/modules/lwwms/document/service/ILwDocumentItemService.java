package com.base.modules.lwwms.document.service;

import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: lw_document_item
 * @Author: base-boot
 * @Date:   2023-05-18
 * @Version: V1.0
 */
public interface ILwDocumentItemService extends IService<LwDocumentItem> {

	List<LwDocumentItem> selectByMainId(String mainId);

	boolean deleteByMainId(String mainId);
}
