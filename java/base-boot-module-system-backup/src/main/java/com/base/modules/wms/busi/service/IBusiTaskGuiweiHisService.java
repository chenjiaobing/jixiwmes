package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiTaskGuiwei;
import com.base.modules.wms.busi.entity.BusiTaskGuiweiHis;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;

/**
 * @Description: 历史任务-归位
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiTaskGuiweiHisService extends IService<BusiTaskGuiweiHis> {

    void saveTaskGuiweiHis(BusiTaskGuiwei guiwei, BigDecimal completeNum);
}
