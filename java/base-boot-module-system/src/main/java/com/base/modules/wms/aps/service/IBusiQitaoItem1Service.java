package com.base.modules.wms.aps.service;

import com.base.modules.wms.aps.entity.BusiQitaoItem1;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 需求详情
 * @Author: base-boot
 * @Date:   2022-10-12
 * @Version: V1.0
 */
public interface IBusiQitaoItem1Service extends IService<BusiQitaoItem1> {

	List<BusiQitaoItem1> selectByMainId(String mainId);
}
