package com.base.boot.basecloud.wms.inventory.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.inventory.entity.BusiTaskImHis;
import org.apache.ibatis.annotations.Param;
import com.base.boot.basecloud.wms.inventory.entity.BusiStockHis;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 库存历史表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiStockHisMapper extends BaseMapper<BusiStockHis> {
    IPage<BusiTaskImHis> getStockHisNum(Page<BusiTaskImHis> page, @Param("materialCode") String materialCode);

}
