package com.base.boot.basecloud.wms.inbound.mapper;

import java.util.List;
import com.base.boot.basecloud.wms.inbound.entity.BusiImBox;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.boot.basecloud.wms.inbound.pdaapi.entity.ApiEntity;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 入库箱标
 * @Author: base-boot
 * @Date:   2022-05-14
 * @Version: V1.0
 */
public interface BusiImBoxMapper extends BaseMapper<BusiImBox> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BusiImBox> selectByMainId(@Param("mainId") String mainId);
	BusiImBox selectBySum(@Param("busiStock") ApiEntity busiStock);
	List<BusiImBox> selectgetStockNum(@Param("busiStock") ApiEntity busiStock);
}
