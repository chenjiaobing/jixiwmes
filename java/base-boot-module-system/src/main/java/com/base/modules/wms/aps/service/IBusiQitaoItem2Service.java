package com.base.modules.wms.aps.service;

import com.base.modules.wms.aps.entity.BusiQitaoItem2;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 齐套详情
 * @Author: base-boot
 * @Date:   2022-10-12
 * @Version: V1.0
 */
public interface IBusiQitaoItem2Service extends IService<BusiQitaoItem2> {

	List<BusiQitaoItem2> selectByMainId(String mainId);
}
