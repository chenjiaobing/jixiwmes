package com.base.modules.wms.sps.mapper;

import com.base.modules.wms.sps.entity.SpsDevice;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @Description: sps设备管理表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
public interface SpsDeviceMapper extends BaseMapper<SpsDevice> {

    List<Map<String, String>> getCountByAgvCode(@Param("agvCode") String agvCode,@Param("beLine") String beLine);

    Integer getCountByAgvCodeAndBinGroup(@Param("agvCode") String agvCode,@Param("binGroup") String binGroup);
}
