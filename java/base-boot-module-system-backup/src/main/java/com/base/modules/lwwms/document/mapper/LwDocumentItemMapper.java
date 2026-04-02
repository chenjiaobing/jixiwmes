package com.base.modules.lwwms.document.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: lw_document_item
 * @Author: base-boot
 * @Date:   2023-05-18
 * @Version: V1.0
 */
public interface LwDocumentItemMapper extends BaseMapper<LwDocumentItem> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<LwDocumentItem> selectByMainId(@Param("mainId") String mainId);

}
