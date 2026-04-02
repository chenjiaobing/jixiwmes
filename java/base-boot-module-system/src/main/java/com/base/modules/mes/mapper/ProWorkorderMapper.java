package com.base.modules.mes.mapper;

import com.base.modules.mes.domain.ProWorkorder;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 生产工单 Mapper 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface ProWorkorderMapper {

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
     * 删除生产工单
     * @param workorderId 工单 ID
     * @return 结果
     */
    int deleteProWorkorderById(Long workorderId);

    /**
     * 批量删除生产工单
     * @param workorderIds 需要删除的工单 ID 数组
     * @return 结果
     */
    int deleteProWorkorderByIds(Long[] workorderIds);

    /**
     * 根据编码查询工单
     * @param workorderCode 工单编码
     * @return 生产工单
     */
    ProWorkorder selectProWorkorderByCode(@Param("workorderCode") String workorderCode);

    /**
     * 确认工单
     * @param workorderId 工单 ID
     * @return 结果
     */
    int confirmWorkorder(@Param("workorderId") Long workorderId);

    /**
     * 开始生产
     * @param workorderId 工单 ID
     * @return 结果
     */
    int startWorkorder(@Param("workorderId") Long workorderId);

    /**
     * 完成工单
     * @param workorderId 工单 ID
     * @return 结果
     */
    int finishWorkorder(@Param("workorderId") Long workorderId);

    /**
     * 取消工单
     * @param workorderId 工单 ID
     * @return 结果
     */
    int cancelWorkorder(@Param("workorderId") Long workorderId);
}
