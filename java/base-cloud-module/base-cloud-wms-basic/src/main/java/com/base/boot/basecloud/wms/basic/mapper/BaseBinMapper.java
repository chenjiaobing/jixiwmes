package com.base.boot.basecloud.wms.basic.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import com.base.boot.basecloud.wms.basic.entity.BaseBin;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 仓位定义
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BaseBinMapper extends BaseMapper<BaseBin> {

    List<BaseBin> selectBlankBinList(@Param("warehouseCode") String warehouseCode,@Param("storType") String storType,@Param("excBinNos")List<String> excBinNos);
    List<BaseBin> selectBlankBinListOracle(@Param("warehouseCode") String warehouseCode,@Param("storType") String storType,@Param("excBinNos")List<String> excBinNos,@Param("binType")String binType,@Param("roadWay") List<String> roadWay);
    List<BaseBin> selectBlankBinListmysql(@Param("warehouseCode") String warehouseCode,@Param("storType") String storType);

    String getOverflowBinNumBySupplyNo(@Param("supplierCode") String supplierCode);

    List<BaseBin> selectBlankBinListXYZOrderBy(@Param("warehouseCode") String warehouseCode,@Param("storeType") String storeType,@Param("excBinNos") List<String> excBinNos,@Param("roadWay") String roadWay,@Param("orderBy") String orderBy,@Param("binArea") List<String> binArea,@Param("materialCode") String materialCode,@Param("row") String row);

    List<Map<String,String>> getRecommendRow(@Param("materialCode") String materialCode);

    List<Map<String,String>> getRecommendRows(@Param("roadWay") String roadWay,@Param("materialCode") String materialCode);
}
