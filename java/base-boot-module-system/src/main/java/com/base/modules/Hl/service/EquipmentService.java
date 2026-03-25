package com.base.modules.Hl.service;

import com.base.modules.Hl.entity.Equipment;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author Administrator
* @description 针对表【EQUIPMENT】的数据库操作Service
* @createDate 2023-11-04 13:56:47
*/
public interface EquipmentService extends IService<Equipment> {

    List<Equipment> getListStart();
}
