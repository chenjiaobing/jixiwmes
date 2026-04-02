package com.base.boot.basecloud.wms.basic.service;

// @Deprecated - 缺失的依赖，待修复
// import com.base.modules.system.vo.SysUserDepVo;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.boot.basecloud.wms.basic.entity.BaseScheduleInfo;
import com.base.modules.system.vo.SysUserDepVo;

/**
 * @Description: 工厂日历排班表
 * @Author: base-boot
 * @Date:   2022-10-25
 * @Version: V1.0
 */
public interface IBaseScheduleInfoService extends IService<BaseScheduleInfo> {

    BaseScheduleInfo generatePb(SysUserDepVo userNo, String target);

    void deleteByUserName(String tarDate,String userName);
}

