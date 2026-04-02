package com.base.modules.mes.md.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.md.domain.MdMachine;
import com.base.modules.mes.md.mapper.MdMachineMapper;
import com.base.modules.mes.md.service.IMdMachineService;

/**
 * 设备台账 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Service
public class MdMachineServiceImpl implements IMdMachineService 
{
    @Autowired
    private MdMachineMapper mdMachineMapper;

    /**
     * 查询设备台账
     * 
     * @param machineId 设备台账主键
     * @return 设备台账
     */
    @Override
    public MdMachine selectMdMachineByMachineId(Long machineId)
    {
        return mdMachineMapper.selectMdMachineByMachineId(machineId);
    }

    /**
     * 查询设备台账列表
     * 
     * @param mdMachine 设备台账
     * @return 设备台账
     */
    @Override
    public List<MdMachine> selectMdMachineList(MdMachine mdMachine)
    {
        return mdMachineMapper.selectMdMachineList(mdMachine);
    }

    /**
     * 新增设备台账
     * 
     * @param mdMachine 设备台账
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertMdMachine(MdMachine mdMachine)
    {
        return mdMachineMapper.insertMdMachine(mdMachine);
    }

    /**
     * 修改设备台账
     * 
     * @param mdMachine 设备台账
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateMdMachine(MdMachine mdMachine)
    {
        return mdMachineMapper.updateMdMachine(mdMachine);
    }

    /**
     * 批量删除设备台账
     * 
     * @param machineIds 需要删除的设备台账主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMdMachineByMachineIds(Long[] machineIds)
    {
        return mdMachineMapper.deleteMdMachineByMachineIds(machineIds);
    }

    /**
     * 删除设备台账信息
     * 
     * @param machineId 设备台账主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMdMachineByMachineId(Long machineId)
    {
        return mdMachineMapper.deleteMdMachineByMachineId(machineId);
    }
}
