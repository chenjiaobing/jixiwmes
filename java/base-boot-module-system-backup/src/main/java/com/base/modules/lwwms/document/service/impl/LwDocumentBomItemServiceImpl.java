package com.base.modules.lwwms.document.service.impl;

import com.base.modules.lwwms.document.entity.LwDocumentBomItem;
import com.base.modules.lwwms.document.mapper.LwDocumentBomItemMapper;
import com.base.modules.lwwms.document.service.ILwDocumentBomItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 单据bom子表
 * @Author: base-boot
 * @Date:   2023-05-24
 * @Version: V1.0
 */
@Service
public class LwDocumentBomItemServiceImpl extends ServiceImpl<LwDocumentBomItemMapper, LwDocumentBomItem> implements ILwDocumentBomItemService {

    @Autowired
    private LwDocumentBomItemMapper lwDocumentBomItemMapper;
    @Override
    public boolean deleteByMainId(String mainId) {
        boolean b = lwDocumentBomItemMapper.deleteByMainId(mainId);
        return b;
    }
}
