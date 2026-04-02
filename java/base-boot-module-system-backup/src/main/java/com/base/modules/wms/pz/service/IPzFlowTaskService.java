package com.base.modules.wms.pz.service;

import com.base.modules.wms.pz.entity.PzFlowTask;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 流程配置子
 * @Author: base-boot
 * @Date:   2022-03-30
 * @Version: V1.0
 */
public interface IPzFlowTaskService extends IService<PzFlowTask> {

	List<PzFlowTask> selectByMainId(String mainId);
}
