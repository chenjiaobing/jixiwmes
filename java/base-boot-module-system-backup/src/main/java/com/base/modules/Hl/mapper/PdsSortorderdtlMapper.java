package com.base.modules.Hl.mapper;

import java.util.List;
import com.base.modules.Hl.entity.PdsSortorderdtl;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: pds_sortorderdtl
 * @Author: base-boot
 * @Date:   2023-10-12
 * @Version: V1.0
 */
public interface PdsSortorderdtlMapper extends BaseMapper<PdsSortorderdtl> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	boolean deleteByMainIdOracle(@Param("mainId") String mainId);

	List<PdsSortorderdtl> selectByMainId(@Param("mainId") String mainId);
}
