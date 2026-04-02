package com.base.modules.wms.sup.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.sup.entity.SupReconciliation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 对账单表 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-10
 */
@Mapper
public interface SupReconciliationMapper extends BaseMapper<SupReconciliation> {

    /**
     * 查询对账单列表
     * @param supplierCode 供应商编码
     * @param params 其他参数
     * @return 对账单列表
     */
    List<SupReconciliation> selectReconciliationList(@Param("supplierCode") String supplierCode,
                                                      @Param("params") Map<String, Object> params);

    /**
     * 统计对账单金额
     * @param supplierCode 供应商编码
     * @param reconcileMonth 对账月份
     * @return 总金额
     */
    Double sumReconciliationAmount(@Param("supplierCode") String supplierCode,
                                   @Param("reconcileMonth") String reconcileMonth);
}
