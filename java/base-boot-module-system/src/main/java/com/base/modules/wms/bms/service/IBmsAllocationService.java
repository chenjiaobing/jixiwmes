package com.base.modules.wms.bms.service;

import com.base.modules.wms.bms.entity.BmsAllocation;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Description: 成本分摊明细 Service 接口
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
public interface IBmsAllocationService extends IService<BmsAllocation> {

    /**
     * 执行成本分摊
     * @param ruleId 规则 ID
     * @param allocDate 分摊日期
     * @param totalAmount 待分摊总额
     * @return 分摊结果列表
     */
    List<BmsAllocation> executeAllocation(Long ruleId, Date allocDate, BigDecimal totalAmount);

    /**
     * 查询某日期的分摊明细
     * @param allocDate 分摊日期
     * @return 分摊明细列表
     */
    List<BmsAllocation> listByDate(Date allocDate);

    /**
     * 查询某成本对象的分摊明细
     * @param costObjType 成本对象类型
     * @param costObjNo 成本对象编号
     * @return 分摊明细列表
     */
    List<BmsAllocation> listByCostObject(String costObjType, String costObjNo);
}
