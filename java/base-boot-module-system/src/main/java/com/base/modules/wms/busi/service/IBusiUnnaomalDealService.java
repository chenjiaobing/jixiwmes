package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiUnnaomalDeal;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 异常处理表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiUnnaomalDealService extends IService<BusiUnnaomalDeal> {

	List<BusiUnnaomalDeal> selectByMainId(String mainId);

    BusiUnnaomalDeal getDescCreateTimeOne(String unnarmalNo);
}
