package com.base.modules.mes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.mes.domain.ProProcess;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 生产工序 Mapper 接口
 * 
 * @author jixiwmes
 * @date 2026-03-28
 */
@Mapper
public interface ProProcessMapper extends BaseMapper<ProProcess> {

    /**
     * 查询生产工序列表
     * 
     * @param proProcess 生产工序
     * @return 生产工序集合
     */
    List<ProProcess> selectProProcessList(ProProcess proProcess);

    /**
     * 根据工序编码查询
     * 
     * @param processCode 工序编码
     * @return 生产工序
     */
    ProProcess selectByProcessCode(@Param("processCode") String processCode);
}
