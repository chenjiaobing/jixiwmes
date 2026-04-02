package com.base.boot.basecloud.wms.inbound.mapper;

import java.util.List;
import java.util.Map;

import com.base.boot.basecloud.wms.inbound.entity.BusiImInfo;
import org.apache.ibatis.annotations.Param;
import com.base.boot.basecloud.wms.inbound.entity.BusiIm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 入库主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiImMapper extends BaseMapper<BusiIm> {

    List<Map<String, String>> getGyscssh();

    Map<String, String> getStatusTotal(@Param("list") List<String> list, @Param("shPlace")  String shPlace,
                                       @Param("auth") String auth,
                                       @Param("orderType") String orderType);

    List<String> getUserName(@Param("warehouseCode") String warehouseCode);

    List<BusiImInfo> getImInfoList(@Param("pageSize") Integer pageSize,@Param("shPlace") String shPlace,@Param("isSync") String isSync,@Param("isSync1") String isSync1);
}
