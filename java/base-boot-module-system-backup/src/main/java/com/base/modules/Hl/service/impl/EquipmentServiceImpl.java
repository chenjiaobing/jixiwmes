package com.base.modules.Hl.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.modules.Hl.entity.Equipment;
import com.base.modules.Hl.service.EquipmentService;
import com.base.modules.Hl.mapper.EquipmentMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author Administrator
* @description 针对表【EQUIPMENT】的数据库操作Service实现
* @createDate 2023-11-04 13:56:47
*/
@Service
public class EquipmentServiceImpl extends ServiceImpl<EquipmentMapper, Equipment> implements EquipmentService{

    @Override
    public List<Equipment> getListStart() {
        LambdaQueryWrapper<Equipment> qwEquni = new LambdaQueryWrapper<>();
        qwEquni.eq(Equipment::getEquipmentstatus, CommonConstant.BUSI_DEFAULT_STATUS_0);
        qwEquni.eq(Equipment::getStatecode, CommonConstant.EQUIPMENT_EQ_OK);
        qwEquni.orderByAsc(Equipment::getAttr1);
        return list(qwEquni);
    }
}




