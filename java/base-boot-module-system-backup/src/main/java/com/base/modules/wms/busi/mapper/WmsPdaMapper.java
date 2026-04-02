package com.base.modules.wms.busi.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.pdaapi.entity.ApiResultEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface WmsPdaMapper {
    Page<ApiResultEntity> queryListType01(Page<ApiEntity> page, @Param("querySql") String querySql);

    ApiResultEntity queryListType01(@Param("querySql") String querySql);

    List<ApiResultEntity> queryListType02(@Param("querySql") String querySql);
    Page<ApiResultEntity> queryListType02(Page<ApiResultEntity> page, @Param("querySql") String querySql);

    List<ApiEntity> querydetailListType02(@Param("querySql") String querySql);

    List<Map<String,Object>> queryListType03(@Param("querySql") String querySql);

    List<Map<String,Object>> querydetailListType03(@Param("querySql") String querySql);
}
