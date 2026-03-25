package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.entity.BusiPlan;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.BusiPlanInfo;
import com.base.modules.wms.busi.entity.vo.SpsPlanReport;
import com.base.modules.wms.ot.entity.OtLyTask;

import java.util.List;
import java.util.Map;

/**
 * @Description: 计划管理
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface IBusiPlanService extends IService<BusiPlan> {

    void cancelPlan(String id, Integer cancelNum);
    void generatePlanByLy(OtLyTask lyId);

    Map<String,String> getJhpccl(String type);

    Map<String,String> getDdzs(String type);

    Map<String, String> getStatusTotal();

    BusiPlan getByMesNo(String mesNo);

    void planCheck(List<BusiPlanInfo> checks);

    IPage<SpsPlanReport> listspsPlan(Page<SpsPlanReport> page, String mesNo, String vsn, String xqsj);
}
