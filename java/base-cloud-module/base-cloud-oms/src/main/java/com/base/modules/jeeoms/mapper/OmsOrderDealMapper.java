package com.base.modules.jeeoms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.jeeoms.entity.OmsOrderDeal;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 拆单合单
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
public interface OmsOrderDealMapper extends BaseMapper<OmsOrderDeal> {
    List<OmsOrderDeal> listOrderNum(@Param("datetoday") String datetoday);
}
