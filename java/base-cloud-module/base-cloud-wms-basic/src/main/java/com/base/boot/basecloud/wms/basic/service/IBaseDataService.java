package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseData;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 采集数据中间表
 * @Author: base-boot
 * @Date:   2022-08-04
 * @Version: V1.0
 */
public interface IBaseDataService extends IService<BaseData> {

    void deleteByType(String type);

}
