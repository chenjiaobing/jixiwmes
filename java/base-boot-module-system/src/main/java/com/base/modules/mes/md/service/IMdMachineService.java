package com.base.modules.mes.md.service;

import java.util.List;
import com.base.modules.mes.md.domain.MdMachine;

/**
 * 设备台账 Service 接口
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
public interface IMdMachineService 
{
    /**
     * 查询设备台账
     * 
     * @param machineId 设备台账主键
     * @return 设备台账
     */
    MdMachine selectMdMachineByMachineId(Long machineId);

    /**
     * 查询设备台账列表
     * 
     * @param mdMachine 设备台账
     * @return 设备台账集合
     */
    List<MdMachine> selectMdMachineList(MdMachine mdMachine);

    /**
     * 新增设备台账
     * 
     * @param mdMachine 设备台账
     * @return 结果
     */
    int insertMdMachine(MdMachine mdMachine);

    /**
     * 修改设备台账
     * 
     * @param mdMachine 设备台账
     * @return 结果
     */
    int updateMdMachine(MdMachine mdMachine);

    /**
     * 批量删除设备台账
     * 
     * @param machineIds 需要删除的设备台账主键集合
     * @return 结果
     */
    int deleteMdMachineByMachineIds(Long[] machineIds);

    /**
     * 删除设备台账信息
     * 
     * @param machineId 设备台账主键
     * @return 结果
     */
    int deleteMdMachineByMachineId(Long machineId);
}
