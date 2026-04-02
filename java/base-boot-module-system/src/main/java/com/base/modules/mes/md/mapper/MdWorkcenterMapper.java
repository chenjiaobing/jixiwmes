package com.base.modules.mes.md.mapper;

import com.base.modules.mes.md.domain.MdWorkcenter;

import java.util.List;

/**
 * 工作中心 Mapper 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface MdWorkcenterMapper 
{
    MdWorkcenter selectMdWorkcenterByWorkcenterId(Long workcenterId);
    List<MdWorkcenter> selectMdWorkcenterList(MdWorkcenter mdWorkcenter);
    int insertMdWorkcenter(MdWorkcenter mdWorkcenter);
    int updateMdWorkcenter(MdWorkcenter mdWorkcenter);
    int deleteMdWorkcenterByWorkcenterIds(Long[] workcenterIds);
    int deleteMdWorkcenterByWorkcenterId(Long workcenterId);
    List<MdWorkcenter> selectMdWorkcenterByWorkcenterCode(String workcenterCode);

    int checkWorkcenterInUse(Long workcenterId);
}
