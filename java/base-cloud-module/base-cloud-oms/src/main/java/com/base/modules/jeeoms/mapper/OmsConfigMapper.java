package com.base.modules.jeeoms.mapper;

import com.base.modules.jeeoms.entity.ApiEntity;
import com.base.modules.jeeoms.entity.OmsFrontPage;
import com.base.modules.jeeoms.entity.OmsFrontPageDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface OmsConfigMapper {
    List<OmsFrontPage> queryListType01(@Param("querySql") String querySql);

    List<OmsFrontPageDetail> queryListType02(@Param("querySql") String querySql);

    List<ApiEntity> querydetailListType02(@Param("querySql") String querySql);

    List<Map<String,Object>> queryListType03(@Param("querySql") String querySql);

    List<Map<String,Object>> querydetailListType03(@Param("querySql") String querySql);
}
