package com.base.modules.mes.md.mapper;

import java.util.List;
import com.base.modules.mes.md.domain.MdMachine;

/**
 * 设备台账 Mapper 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface MdMachineMapper 
{
    MdMachine selectMdMachineByMachineId(Long machineId);
    List<MdMachine> selectMdMachineList(MdMachine mdMachine);
    int insertMdMachine(MdMachine mdMachine);
    int updateMdMachine(MdMachine mdMachine);
    int deleteMdMachineByMachineIds(Long[] machineIds);
    int deleteMdMachineByMachineId(Long machineId);
}
