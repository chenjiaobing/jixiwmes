package com.base.modules.wms.busi.mapper;

import java.math.BigDecimal;
import java.util.List;
import com.base.modules.wms.busi.entity.BusiCheckInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 检验明细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiCheckInfoMapper extends BaseMapper<BusiCheckInfo> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BusiCheckInfo> selectByMainId(@Param("mainId") String mainId);

    BigDecimal getAllNgNumByCheckNo(@Param("checkNo") String checkNo);
}
