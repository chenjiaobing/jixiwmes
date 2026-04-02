package com.base.modules.mes.md.mapper;

import com.base.modules.mes.md.domain.MdBom;

import java.util.List;

/**
 * BOM 主表 Mapper 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface MdBomMapper 
{
    MdBom selectMdBomByBomId(Long bomId);
    List<MdBom> selectMdBomList(MdBom mdBom);
    int insertMdBom(MdBom mdBom);
    int updateMdBom(MdBom mdBom);
    int deleteMdBomByBomIds(Long[] bomIds);
    MdBom checkBomCodeUnique(MdBom mdBom);
}
