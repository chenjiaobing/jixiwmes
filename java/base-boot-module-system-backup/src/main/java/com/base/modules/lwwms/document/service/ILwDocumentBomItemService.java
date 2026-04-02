package com.base.modules.lwwms.document.service;

import com.base.modules.lwwms.document.entity.LwDocumentBomItem;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 单据bom子表
 * @Author: base-boot
 * @Date:   2023-05-24
 * @Version: V1.0
 */
public interface ILwDocumentBomItemService extends IService<LwDocumentBomItem> {

    boolean deleteByMainId(String mainId);

}
