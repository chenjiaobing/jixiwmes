package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.entity.BusiStockHis;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.BusiTaskImHis;

/**
 * @Description: 库存历史表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiStockHisService extends IService<BusiStockHis> {
    IPage<BusiTaskImHis> getStockHisNum(Page<BusiTaskImHis> page, String materialCode);

}
