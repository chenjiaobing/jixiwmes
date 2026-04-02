package com.base.modules.wms.sup.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.sup.entity.SupDeliveryNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 送货通知单表 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-10
 */
@Mapper
public interface SupDeliveryNoticeMapper extends BaseMapper<SupDeliveryNotice> {

    /**
     * 查询送货通知列表
     * @param supplierCode 供应商编码
     * @param params 其他参数
     * @return 送货通知列表
     */
    List<SupDeliveryNotice> selectDeliveryNoticeList(@Param("supplierCode") String supplierCode,
                                                      @Param("params") Map<String, Object> params);

    /**
     * 统计送货通知数量
     * @param supplierCode 供应商编码
     * @param deliveryStatus 送货状态
     * @return 数量
     */
    int countDeliveryNotices(@Param("supplierCode") String supplierCode,
                             @Param("deliveryStatus") String deliveryStatus);
}
