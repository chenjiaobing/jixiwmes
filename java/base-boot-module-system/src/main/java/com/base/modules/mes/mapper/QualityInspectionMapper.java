package com.base.modules.mes.mapper;

import com.base.modules.mes.domain.QualityInspection;

import java.util.List;
import java.util.Map;

/**
 * 质量检验 Mapper 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface QualityInspectionMapper {
    
    /**
     * 查询检验单
     */
    QualityInspection selectQualityInspectionById(Long inspectionId);
    
    /**
     * 查询检验单列表
     */
    List<QualityInspection> selectQualityInspectionList(Map<String, Object> params);
    
    /**
     * 插入检验单
     */
    int insertQualityInspection(QualityInspection qualityInspection);
    
    /**
     * 更新检验单
     */
    int updateQualityInspection(QualityInspection qualityInspection);
    
    /**
     * 删除检验单
     */
    int deleteQualityInspectionById(Long inspectionId);
}
