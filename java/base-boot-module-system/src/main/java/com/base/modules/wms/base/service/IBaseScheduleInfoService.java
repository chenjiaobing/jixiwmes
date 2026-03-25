package com.base.modules.wms.base.service;

import com.base.modules.system.vo.SysUserDepVo;
import com.base.modules.wms.base.entity.BaseScheduleInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 工厂日历排班表
 * @Author: base-boot
 * @Date:   2022-10-25
 * @Version: V1.0
 */
public interface IBaseScheduleInfoService extends IService<BaseScheduleInfo> {

    BaseScheduleInfo generatePb(SysUserDepVo userNo,String target);

    void deleteByUserName(String tarDate,String userName);
}
