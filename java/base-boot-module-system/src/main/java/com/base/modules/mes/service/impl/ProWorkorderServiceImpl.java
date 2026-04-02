package com.base.modules.mes.service.impl;

import com.base.modules.mes.domain.ProWorkorder;
import com.base.modules.mes.mapper.ProWorkorderMapper;
import com.base.modules.mes.service.IProWorkorderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 生产工单 Service 业务层处理
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Service
public class ProWorkorderServiceImpl implements IProWorkorderService {


    private ProWorkorderMapper proWorkorderMapper;

    /**
     * 查询生产工单
     * @param workorderId 工单 ID
     * @return 生产工单
     */
    @Override
    public ProWorkorder selectProWorkorderById(Long workorderId) {
        return proWorkorderMapper.selectProWorkorderById(workorderId);
    }

    /**
     * 根据编码查询工单
     * @param workorderCode 工单编码
     * @return 生产工单
     */
    @Override
    public ProWorkorder selectProWorkorderByCode(String workorderCode) {
        return proWorkorderMapper.selectProWorkorderByCode(workorderCode);
    }

    /**
     * 查询生产工单列表
     * @param proWorkorder 生产工单
     * @return 生产工单集合
     */
    @Override
    public List<ProWorkorder> selectProWorkorderList(ProWorkorder proWorkorder) {
        return proWorkorderMapper.selectProWorkorderList(proWorkorder);
    }

    /**
     * 新增生产工单
     * @param proWorkorder 生产工单
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertProWorkorder(ProWorkorder proWorkorder) {
        proWorkorder.setCreateTime(new Date());
        return proWorkorderMapper.insertProWorkorder(proWorkorder);
    }

    /**
     * 修改生产工单
     * @param proWorkorder 生产工单
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateProWorkorder(ProWorkorder proWorkorder) {
        proWorkorder.setUpdateTime(new Date());
        return proWorkorderMapper.updateProWorkorder(proWorkorder);
    }

    /**
     * 删除生产工单信息
     * @param workorderId 工单 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteProWorkorderById(Long workorderId) {
        return proWorkorderMapper.deleteProWorkorderById(workorderId);
    }

    /**
     * 批量删除生产工单
     * @param workorderIds 需要删除的工单 ID 数组
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteProWorkorderByIds(Long[] workorderIds) {
        return proWorkorderMapper.deleteProWorkorderByIds(workorderIds);
    }

    /**
     * 确认工单（触发自动排产）
     * @param workorderId 工单 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int confirmWorkorder(Long workorderId) {
        log.info("开始确认工单，ID: {}", workorderId);
        
        // 1. 更新工单状态为已确认
        ProWorkorder workorder = new ProWorkorder();
        workorder.setWorkorderId(workorderId);
        workorder.setStatus("CONFIRMED");
        workorder.setUpdateTime(new Date());
        int result = proWorkorderMapper.updateProWorkorder(workorder);
        
        // 2. TODO: 触发 APS 自动排产
        // autoScheduleService.schedule(workorderId);
        
        log.info("工单确认完成，ID: {}, 结果：{}", workorderId, result > 0 ? "成功" : "失败");
        return result;
    }

    /**
     * 开始生产
     * @param workorderId 工单 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int startWorkorder(Long workorderId) {
        ProWorkorder workorder = new ProWorkorder();
        workorder.setWorkorderId(workorderId);
        workorder.setStatus("RUNNING");
        workorder.setUpdateTime(new Date());
        return proWorkorderMapper.updateProWorkorder(workorder);
    }

    /**
     * 完成工单
     * @param workorderId 工单 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int finishWorkorder(Long workorderId) {
        ProWorkorder workorder = new ProWorkorder();
        workorder.setWorkorderId(workorderId);
        workorder.setStatus("FINISHED");
        workorder.setFinishDate(new Date());
        workorder.setUpdateTime(new Date());
        return proWorkorderMapper.updateProWorkorder(workorder);
    }

    /**
     * 取消工单
     * @param workorderId 工单 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelWorkorder(Long workorderId) {
        ProWorkorder workorder = new ProWorkorder();
        workorder.setWorkorderId(workorderId);
        workorder.setStatus("CANCELLED");
        workorder.setCancelDate(new Date());
        workorder.setUpdateTime(new Date());
        return proWorkorderMapper.updateProWorkorder(workorder);
    }

    /**
     * 更新工单进度
     * @param workorderId 工单 ID
     * @param quantityProduced 已生产数量
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateWorkorderProgress(Long workorderId, Object quantityProduced) {
        // 将 Object 转换为 BigDecimal
        java.math.BigDecimal producedQty = null;
        if (quantityProduced instanceof java.math.BigDecimal) {
            producedQty = (java.math.BigDecimal) quantityProduced;
        } else if (quantityProduced instanceof Number) {
            producedQty = new java.math.BigDecimal(quantityProduced.toString());
        }
        
        if (producedQty == null) {
            return 0;
        }
        
        ProWorkorder workorder = new ProWorkorder();
        workorder.setWorkorderId(workorderId);
        workorder.setQuantityProduced(producedQty);
        workorder.setUpdateTime(new Date());
        return proWorkorderMapper.updateProWorkorder(workorder);
    }

    @Override
    public ProWorkorder getById(Long workorderId) {
        return proWorkorderMapper.selectProWorkorderById(workorderId);
    }

    @Override
    public ProWorkorder selectByWorkorderCode(String workorderCode) {
        return proWorkorderMapper.selectProWorkorderByCode(workorderCode);
    }
}
