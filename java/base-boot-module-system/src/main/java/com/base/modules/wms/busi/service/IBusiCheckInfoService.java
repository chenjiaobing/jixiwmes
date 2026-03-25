package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiCheckInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 检验明细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiCheckInfoService extends IService<BusiCheckInfo> {

	List<BusiCheckInfo> selectByMainId(String mainId);

    BigDecimal getAllNgNumByCheckNo(String checkNo);
}
