package com.base.boot.basecloud.wms.outbound.mapper;

import java.util.List;
import java.util.Map;

import com.base.boot.basecloud.wms.outbound.entity.BusiOmInfo;
import org.apache.ibatis.annotations.Param;
import com.base.boot.basecloud.wms.outbound.entity.BusiOm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 出库主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiOmMapper extends BaseMapper<BusiOm> {

    Map<String, String> getStatusTotal(@Param("omType") List<String> omType,
                                       @Param("auth") String auth,
                                       @Param("sql") String sql);

    List<BusiOmInfo> getOmInfoList(@Param("pageSize") Integer pageSize,@Param("omType")  String omType,@Param("isSync") String isSync,@Param("isSync1") String isSync1);
}
