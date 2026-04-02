package com.base.boot.basecloud.wms.basic.service.impl;

import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.vo.SysUserDepVo;
import com.base.boot.basecloud.wms.basic.entity.BaseScheduleInfo;
import com.base.boot.basecloud.wms.basic.mapper.BaseScheduleInfoMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseScheduleInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 工厂日历排班表
 * @Author: base-boot
 * @Date:   2022-10-25
 * @Version: V1.0
 */
@Service
public class BaseScheduleInfoServiceImpl extends ServiceImpl<BaseScheduleInfoMapper, BaseScheduleInfo> implements IBaseScheduleInfoService {

    @Autowired
    private BaseScheduleInfoMapper scheduleInfoMapper;

// @Deprecated - 缺失的依赖，待实现 Feign Client
    // @Override
    // public BaseScheduleInfo generatePb(SysUserDepVo user,String target) {
    //     BaseScheduleInfo info = new BaseScheduleInfo();
    //     info.setWarehouseCode(user.getWarehouseCode());
    //     info.setUserNo(user.getUserNo());
    //     info.setUserName(user.getRealname());
    //     info.setUserSkill(user.getConfItem());
    //     info.setOrgCode(user.getOrgCode());
    //     info.setOrgCodeName(user.getDepartName());
    //     info.setPriority(user.getPriority());
    //     info.setGroupType(user.getGoodsGroup());
    //     info.setBinGroup(user.getBinGroup());
    //     info.setSupplierCode(user.getSupplierCode());
    // 
    //     if (StringUtils.isBlank(target)) {
    //         Date date = DateUtil.addMonths(new Date(), 1);
    //         target = DateUtils.date2Str(date,DateUtils.yyyyMM.get());
    //     }
    // 
    //     info.setPlanDate(target);
    //     info.setPlanDay(0);
    //     info.setOccupyTime(0);
    //     info.setFreeTime(0);
    //     info.setPbType(CommonConstant.STATUS_0); // 未排班
    //     return info;
    // 
    // }

    @Override
    public void deleteByUserName(String tarDate,String userName) {
        if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
            scheduleInfoMapper.deleteByUserNameOracle(tarDate,userName);
        }else {
            scheduleInfoMapper.deleteByUserName(tarDate,userName);
        }
    }
}

