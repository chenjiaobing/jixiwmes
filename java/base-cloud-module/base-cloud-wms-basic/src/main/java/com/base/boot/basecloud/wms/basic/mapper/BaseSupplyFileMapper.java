package com.base.boot.basecloud.wms.basic.mapper;

import java.util.List;
import com.base.boot.basecloud.wms.basic.entity.BaseSupplyFile;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 供应商附件
 * @Author: base-boot
 * @Date:   2022-05-14
 * @Version: V1.0
 */
public interface BaseSupplyFileMapper extends BaseMapper<BaseSupplyFile> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BaseSupplyFile> selectByMainId(@Param("mainId") String mainId);

}
