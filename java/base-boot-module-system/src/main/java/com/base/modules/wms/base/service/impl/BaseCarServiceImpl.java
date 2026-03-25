package com.base.modules.wms.base.service.impl;

import com.base.modules.wms.base.entity.BaseCar;
import com.base.modules.wms.base.mapper.BaseCarMapper;
import com.base.modules.wms.base.service.IBaseCarService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 车辆管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseCarServiceImpl extends ServiceImpl<BaseCarMapper, BaseCar> implements IBaseCarService {

}
