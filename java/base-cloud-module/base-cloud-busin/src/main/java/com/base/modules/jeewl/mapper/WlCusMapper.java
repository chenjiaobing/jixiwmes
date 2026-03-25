package com.base.modules.jeewl.mapper;

import com.base.modules.jeewl.entity.WlCus;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

/**
 * @Description: 客户表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
public interface WlCusMapper extends BaseMapper<WlCus> {

    @Select("SELECT RIGHT ( MAX( a.cus_code ), 5 ) + 1 AS maxNumber FROM  wl_cus a")
    public String queryMaxNo();

}
