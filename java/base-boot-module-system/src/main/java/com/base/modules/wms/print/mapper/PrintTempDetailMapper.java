package com.base.modules.wms.print.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.print.entity.PrintTempDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 打印子表
 * @Author: base-boot
 * @Date:   2022-07-12
 * @Version: V1.0
 */
public interface PrintTempDetailMapper extends BaseMapper<PrintTempDetail> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<PrintTempDetail> selectByMainId(@Param("mainId") String mainId);
}
