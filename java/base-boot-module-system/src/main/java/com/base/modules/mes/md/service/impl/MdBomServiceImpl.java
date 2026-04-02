package com.base.modules.mes.md.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.md.domain.MdBom;
import com.base.modules.mes.md.mapper.MdBomMapper;
import com.base.modules.mes.md.service.IMdBomService;

/**
 * BOM 主表 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
@Service
public class MdBomServiceImpl implements IMdBomService 
{
    @Autowired
    private MdBomMapper mdBomMapper;

    @Override
    public MdBom selectMdBomByBomId(Long bomId)
    {
        return mdBomMapper.selectMdBomByBomId(bomId);
    }

    @Override
    public List<MdBom> selectMdBomList(MdBom mdBom)
    {
        return mdBomMapper.selectMdBomList(mdBom);
    }

    @Override
    @Transactional
    public int insertMdBom(MdBom mdBom)
    {
        return mdBomMapper.insertMdBom(mdBom);
    }

    @Override
    @Transactional
    public int updateMdBom(MdBom mdBom)
    {
        return mdBomMapper.updateMdBom(mdBom);
    }

    @Override
    @Transactional
    public int deleteMdBomByBomIds(Long[] bomIds)
    {
        return mdBomMapper.deleteMdBomByBomIds(bomIds);
    }

    @Override
    public String checkBomCodeUnique(MdBom mdBom)
    {
        Long bomId = mdBom.getBomId() == null ? -1L : mdBom.getBomId();
        MdBom info = mdBomMapper.checkBomCodeUnique(mdBom);
        if (info != null && info.getBomId().longValue() != bomId.longValue())
        {
            return "NOT_UNIQUE";
        }
        return "UNIQUE";
    }
}
