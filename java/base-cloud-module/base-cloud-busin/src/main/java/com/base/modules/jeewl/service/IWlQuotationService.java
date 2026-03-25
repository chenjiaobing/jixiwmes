package com.base.modules.jeewl.service;

import com.base.modules.jeewl.entity.WlQuotation;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 报价单主表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
public interface IWlQuotationService extends IService<WlQuotation> {

    void saveWlQuotation(WlQuotation wlQuotation);

    void updateWlQuotation(WlQuotation wlQuotation);

    void removeWlQuotation(String id);
}
