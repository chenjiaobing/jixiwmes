package com.base.modules.mes.md.service;

import java.util.List;
import com.base.modules.mes.md.domain.MdBom;

/**
 * BOM 主表 Service 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface IMdBomService 
{
    MdBom selectMdBomByBomId(Long bomId);
    List<MdBom> selectMdBomList(MdBom mdBom);
    int insertMdBom(MdBom mdBom);
    int updateMdBom(MdBom mdBom);
    int deleteMdBomByBomIds(Long[] bomIds);
    String checkBomCodeUnique(MdBom mdBom);
}
