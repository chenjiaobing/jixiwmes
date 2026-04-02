package com.base.modules.wms.mes.service;

import com.base.modules.wms.mes.entity.MesWorkCenter;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: MES 工作中心服务接口
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
public interface IMesWorkCenterService extends IService<MesWorkCenter> {
    
    /**
     * 计算产能负荷
     * @param workCenterCode 工作中心编码
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 产能负荷数据
     */
    java.util.Map<String, Object> calculateLoad(String workCenterCode, java.util.Date startDate, java.util.Date endDate);
    
    /**
     * 更新排班计划
     * @param workCenterCode 工作中心编码
     * @param schedules 排班计划列表
     * @return 是否成功
     */
    boolean updateSchedule(String workCenterCode, java.util.List<Object> schedules);
}
