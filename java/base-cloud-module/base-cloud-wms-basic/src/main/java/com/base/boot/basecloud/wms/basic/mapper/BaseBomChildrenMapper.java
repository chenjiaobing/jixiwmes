package com.base.boot.basecloud.wms.basic.mapper;

import java.util.List;
import com.base.boot.basecloud.wms.basic.entity.BaseBomChildren;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: BOM子件管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BaseBomChildrenMapper extends BaseMapper<BaseBomChildren> {

	boolean deleteByMainId(@Param("mainId") String mainId);
	boolean deleteByMainIdOracle(@Param("mainId") String mainId);

	List<BaseBomChildren> selectByMainId(@Param("mainId") String mainId);

    List<BaseBomChildren> getChildrenBySeqBinNo(@Param("seq") String seq,@Param("binNo") String binNo);

    int checkNeedGoods(@Param("needDate") String needDate,@Param("materialCode") String materialCode,@Param("binNo") String binNo);

    List<BaseBomChildren> listGroup(@Param("mesNo") String mesNo,@Param("binNo")  String binNo);
}
