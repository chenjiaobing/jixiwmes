package com.base.modules.wms.busi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.SXBusiStock;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 库存表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface SXBusiStockMapper extends BaseMapper<SXBusiStock> {

}
