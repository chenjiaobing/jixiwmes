package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BasePdaTaskConfSon;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 任务配置表子
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
public interface IBasePdaTaskConfSonService extends IService<BasePdaTaskConfSon> {

	List<BasePdaTaskConfSon> selectByMainId(String mainId);
}
