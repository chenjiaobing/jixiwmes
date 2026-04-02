package com.base.modules.wms.comconf.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.comconf.entity.ComconfModfunAs;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 模块功能分配
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
public interface ComconfModfunAsMapper extends BaseMapper<ComconfModfunAs> {
    List<Map<String, Object>> executeSelect(@Param("sql") String var1);

}
