package com.base.modules.mes.md.service.impl;

import com.base.common.utils.StringUtils;
import com.base.modules.mes.md.domain.MdWorkcenter;
import com.base.modules.mes.md.mapper.MdWorkcenterMapper;
import com.base.modules.mes.md.service.IMdWorkcenterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 工作中心 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Service
public class MdWorkcenterServiceImpl implements IMdWorkcenterService 
{
    @Autowired
    private MdWorkcenterMapper mdWorkcenterMapper;

    /**
     * 查询工作中心
     * 
     * @param workcenterId 工作中心主键
     * @return 工作中心
     */
    @Override
    public MdWorkcenter selectMdWorkcenterByWorkcenterId(Long workcenterId)
    {
        return mdWorkcenterMapper.selectMdWorkcenterByWorkcenterId(workcenterId);
    }

    /**
     * 查询工作中心列表
     * 
     * @param mdWorkcenter 工作中心
     * @return 工作中心
     */
    @Override
    public List<MdWorkcenter> selectMdWorkcenterList(MdWorkcenter mdWorkcenter)
    {
        return mdWorkcenterMapper.selectMdWorkcenterList(mdWorkcenter);
    }

    /**
     * 新增工作中心
     * 
     * @param mdWorkcenter 工作中心
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertMdWorkcenter(MdWorkcenter mdWorkcenter)
    {
        return mdWorkcenterMapper.insertMdWorkcenter(mdWorkcenter);
    }

    /**
     * 修改工作中心
     * 
     * @param mdWorkcenter 工作中心
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateMdWorkcenter(MdWorkcenter mdWorkcenter)
    {
        return mdWorkcenterMapper.updateMdWorkcenter(mdWorkcenter);
    }

    /**
     * 批量删除工作中心
     * 
     * @param workcenterIds 需要删除的工作中心主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMdWorkcenterByWorkcenterIds(Long[] workcenterIds)
    {
        return mdWorkcenterMapper.deleteMdWorkcenterByWorkcenterIds(workcenterIds);
    }

    /**
     * 删除工作中心信息
     * 
     * @param workcenterId 工作中心主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMdWorkcenterByWorkcenterId(Long workcenterId)
    {
        return mdWorkcenterMapper.deleteMdWorkcenterByWorkcenterId(workcenterId);
    }

    /**
     * 校验工作中心编码唯一性
     * 
     * @param mdWorkcenter 工作中心
     * @return 结果
     */
    @Override
    public String checkWorkcenterCodeUnique(MdWorkcenter mdWorkcenter)
    {
        Long workcenterId = StringUtils.isNull(mdWorkcenter.getWorkcenterId()) ? -1L : mdWorkcenter.getWorkcenterId();
        List<MdWorkcenter> list = mdWorkcenterMapper.selectMdWorkcenterByWorkcenterCode(mdWorkcenter.getWorkcenterCode());
        if (list.size() > 0) {
            for (MdWorkcenter wc : list) {
                if (wc.getWorkcenterId().longValue() != workcenterId.longValue()) {
                    return "NOT_UNIQUE";
                }
            }
        }
        return "UNIQUE";
    }

    @Override
    public boolean checkWorkcenterInUse(Long workcenterId) {
        return mdWorkcenterMapper.checkWorkcenterInUse(workcenterId) > 0;
    }
}
