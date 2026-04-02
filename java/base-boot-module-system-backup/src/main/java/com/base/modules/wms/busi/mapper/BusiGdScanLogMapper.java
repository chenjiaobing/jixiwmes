package com.base.modules.wms.busi.mapper;

import java.util.Map;

import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.busi.entity.BusiGdScanLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: mes过点信息扫描表
 * @Author: base-boot
 * @Date:   2022-08-16
 * @Version: V1.0
 */
public interface BusiGdScanLogMapper extends BaseMapper<BusiGdScanLog> {

    Map<String,String> getSxcl(@Param("dtype") String dtype,@Param("type") String type);

    Map<String, String> getWxxcl(@Param("type") String type);
}
