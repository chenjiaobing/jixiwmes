package com.base.modules.mes.md.mapper;

import java.util.List;
import com.base.modules.mes.md.domain.MdProcess;

/**
 * 标准工序库 Mapper 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface MdProcessMapper 
{
    MdProcess selectMdProcessByProcessId(Long processId);
    List<MdProcess> selectMdProcessList(MdProcess mdProcess);
    int insertMdProcess(MdProcess mdProcess);
    int updateMdProcess(MdProcess mdProcess);
    int deleteMdProcessByProcessIds(Long[] processIds);
    MdProcess checkProcessCodeUnique(MdProcess mdProcess);
}
