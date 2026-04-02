package com.base.modules.mes.md.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.md.domain.MdProcess;
import com.base.modules.mes.md.mapper.MdProcessMapper;
import com.base.modules.mes.md.service.IMdProcessService;

/**
 * 标准工序库 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
@Service
public class MdProcessServiceImpl implements IMdProcessService 
{
    @Autowired
    private MdProcessMapper mdProcessMapper;

    @Override
    public MdProcess selectMdProcessByProcessId(Long processId)
    {
        return mdProcessMapper.selectMdProcessByProcessId(processId);
    }

    @Override
    public List<MdProcess> selectMdProcessList(MdProcess mdProcess)
    {
        return mdProcessMapper.selectMdProcessList(mdProcess);
    }

    @Override
    @Transactional
    public int insertMdProcess(MdProcess mdProcess)
    {
        return mdProcessMapper.insertMdProcess(mdProcess);
    }

    @Override
    @Transactional
    public int updateMdProcess(MdProcess mdProcess)
    {
        return mdProcessMapper.updateMdProcess(mdProcess);
    }

    @Override
    @Transactional
    public int deleteMdProcessByProcessIds(Long[] processIds)
    {
        return mdProcessMapper.deleteMdProcessByProcessIds(processIds);
    }

    @Override
    public String checkProcessCodeUnique(MdProcess mdProcess)
    {
        Long processId = mdProcess.getProcessId() == null ? -1L : mdProcess.getProcessId();
        MdProcess info = mdProcessMapper.checkProcessCodeUnique(mdProcess);
        if (info != null && info.getProcessId().longValue() != processId.longValue())
        {
            return "NOT_UNIQUE";
        }
        return "UNIQUE";
    }
}
