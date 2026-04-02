package com.base.modules.lwwms.pdaapi.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.lwwms.pdaapi.entity.ApiResultEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface LWWmsPdaMapper {
    Page<ApiResultEntity> queryListTypelw01(Page<ApiEntity> page, @Param("querySql") String querySql);

    ApiResultEntity queryListTypelw01(@Param("querySql") String querySql);

    List<ApiResultEntity> queryListTypelw02(@Param("querySql") String querySql);
    Page<ApiResultEntity> queryListTypelw02(Page<ApiResultEntity> page, @Param("querySql") String querySql);

    List<ApiEntity> querydetailListTypelw02(@Param("querySql") String querySql);

    List<Map<String,Object>> queryListTypelw03(@Param("querySql") String querySql);

    List<Map<String,Object>> querydetailListTypelw03(@Param("querySql") String querySql);
}
