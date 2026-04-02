package com.base.modules.mes.md.service;

import com.base.modules.mes.md.domain.MdWorkcenter;

import java.util.List;

/**
 * 工作中心 Service 接口
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
public interface IMdWorkcenterService 
{
    /**
     * 查询工作中心
     * 
     * @param workcenterId 工作中心主键
     * @return 工作中心
     */
    MdWorkcenter selectMdWorkcenterByWorkcenterId(Long workcenterId);

    /**
     * 查询工作中心列表
     * 
     * @param mdWorkcenter 工作中心
     * @return 工作中心集合
     */
    List<MdWorkcenter> selectMdWorkcenterList(MdWorkcenter mdWorkcenter);

    /**
     * 新增工作中心
     * 
     * @param mdWorkcenter 工作中心
     * @return 结果
     */
    int insertMdWorkcenter(MdWorkcenter mdWorkcenter);

    /**
     * 修改工作中心
     * 
     * @param mdWorkcenter 工作中心
     * @return 结果
     */
    int updateMdWorkcenter(MdWorkcenter mdWorkcenter);

    /**
     * 批量删除工作中心
     * 
     * @param workcenterIds 需要删除的工作中心主键集合
     * @return 结果
     */
    int deleteMdWorkcenterByWorkcenterIds(Long[] workcenterIds);

    /**
     * 删除工作中心信息
     * 
     * @param workcenterId 工作中心主键
     * @return 结果
     */
    int deleteMdWorkcenterByWorkcenterId(Long workcenterId);

    /**
     * 校验工作中心编码唯一性
     * 
     * @param mdWorkcenter 工作中心
     * @return 结果
     */
    String checkWorkcenterCodeUnique(MdWorkcenter mdWorkcenter);

    boolean checkWorkcenterInUse(Long workcenterId);
}
