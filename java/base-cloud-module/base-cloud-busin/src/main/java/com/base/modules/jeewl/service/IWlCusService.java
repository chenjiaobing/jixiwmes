package com.base.modules.jeewl.service;

import com.base.modules.jeewl.entity.WlCus;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 客户表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
public interface IWlCusService extends IService<WlCus> {

    void saveWlCus(WlCus wlCus);

}
