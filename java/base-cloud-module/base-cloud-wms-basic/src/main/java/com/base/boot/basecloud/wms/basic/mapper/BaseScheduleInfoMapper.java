package com.base.boot.basecloud.wms.basic.mapper;

import org.apache.ibatis.annotations.Param;
import com.base.boot.basecloud.wms.basic.entity.BaseScheduleInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 工厂日历排班表
 * @Author: base-boot
 * @Date:   2022-10-25
 * @Version: V1.0
 */
public interface BaseScheduleInfoMapper extends BaseMapper<BaseScheduleInfo> {

    void deleteByUserName(@Param("tarDate") String tarDate,@Param("userName") String userName);
    void deleteByUserNameOracle(@Param("tarDate") String tarDate,@Param("userName") String userName);
}
