package com.base.modules.lwwms.document.mapper;

import org.apache.ibatis.annotations.Param;
import com.base.modules.lwwms.document.entity.LwDocumentBomItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 单据bom子表
 * @Author: base-boot
 * @Date:   2023-05-24
 * @Version: V1.0
 */
public interface LwDocumentBomItemMapper extends BaseMapper<LwDocumentBomItem> {

    boolean deleteByMainId(@Param("mainId") String mainId);
}
