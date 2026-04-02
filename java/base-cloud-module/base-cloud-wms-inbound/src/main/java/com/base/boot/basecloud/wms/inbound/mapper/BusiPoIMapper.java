package com.base.boot.basecloud.wms.inbound.mapper;

import java.util.List;
import com.base.boot.basecloud.wms.inbound.entity.BusiPoI;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 采购订单详情
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
public interface BusiPoIMapper extends BaseMapper<BusiPoI> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BusiPoI> selectByMainId(@Param("mainId") String mainId);
}
