package com.base.modules.jeeoms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.jeeoms.entity.OmsSaleOrders;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: oms_sale_orders
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
public interface OmsSaleOrdersMapper extends BaseMapper<OmsSaleOrders> {

    List<OmsSaleOrders> listOrderNum(@Param("datetoday") String datetoday);
}
