package com.base.modules.mes.md.service;

import java.util.List;
import com.base.modules.mes.md.domain.MdProcess;

/**
 * 标准工序库 Service 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface IMdProcessService 
{
    MdProcess selectMdProcessByProcessId(Long processId);
    List<MdProcess> selectMdProcessList(MdProcess mdProcess);
    int insertMdProcess(MdProcess mdProcess);
    int updateMdProcess(MdProcess mdProcess);
    int deleteMdProcessByProcessIds(Long[] processIds);
    String checkProcessCodeUnique(MdProcess mdProcess);
}
