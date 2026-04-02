package com.base.modules.mes.service;

import com.base.modules.mes.domain.ProWorkorder;

import java.util.List;

/**
 * 生产工单 Service 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface IProWorkorderService {

    /**
     * 查询生产工单
     * @param workorderId 工单 ID
     * @return 生产工单
     */
    ProWorkorder selectProWorkorderById(Long workorderId);

    /**
     * 查询生产工单列表
     * @param proWorkorder 生产工单
     * @return 生产工单集合
     */
    List<ProWorkorder> selectProWorkorderList(ProWorkorder proWorkorder);

    /**
     * 新增生产工单
     * @param proWorkorder 生产工单
     * @return 结果
     */
    int insertProWorkorder(ProWorkorder proWorkorder);

    /**
     * 修改生产工单
     * @param proWorkorder 生产工单
     * @return 结果
     */
    int updateProWorkorder(ProWorkorder proWorkorder);

    /**
     * 批量删除生产工单
     * @param workorderIds 需要删除的工单 ID 数组
     * @return 结果
     */
    int deleteProWorkorderByIds(Long[] workorderIds);

    /**
     * 删除生产工单信息
     * @param workorderId 工单 ID
     * @return 结果
     */
    int deleteProWorkorderById(Long workorderId);

    /**
     * 根据编码查询工单
     * @param workorderCode 工单编码
     * @return 生产工单
     */
    ProWorkorder selectProWorkorderByCode(String workorderCode);

    /**
     * 确认工单（触发自动排产）
     * @param workorderId 工单 ID
     * @return 结果
     */
    int confirmWorkorder(Long workorderId);

    /**
     * 开始生产
     * @param workorderId 工单 ID
     * @return 结果
     */
    int startWorkorder(Long workorderId);

    /**
     * 完成工单
     * @param workorderId 工单 ID
     * @return 结果
     */
    int finishWorkorder(Long workorderId);

    /**
     * 取消工单
     * @param workorderId 工单 ID
     * @return 结果
     */
    int cancelWorkorder(Long workorderId);

    /**
     * 更新工单进度
     * @param workorderId 工单 ID
     * @param quantityProduced 已生产数量
     * @return 结果
     */
    int updateWorkorderProgress(Long workorderId, Object quantityProduced);

    ProWorkorder getById(Long workorderId);

    ProWorkorder selectByWorkorderCode(String workorderCode);
}
