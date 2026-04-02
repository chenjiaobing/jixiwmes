package com.base.boot.basecloud.wms.inbound.mapper;

import java.util.Map;

import com.base.boot.basecloud.wms.inbound.entity.BusiShouhuoConfirm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.data.repository.query.Param;

/**
 * @Description: 收货确认表
 * @Author: base-boot
 * @Date:   2022-07-27
 * @Version: V1.0
 */
public interface BusiShouhuoConfirmMapper extends BaseMapper<BusiShouhuoConfirm> {

    Map<String, String> getJjdTotalNum(@Param("workNo") String workNo);
}
