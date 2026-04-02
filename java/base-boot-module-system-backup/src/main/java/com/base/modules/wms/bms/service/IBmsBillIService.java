package com.base.modules.wms.bms.service;

import com.base.modules.wms.bms.entity.BmsBillI;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 账单详情子
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface IBmsBillIService extends IService<BmsBillI> {

	List<BmsBillI> selectByMainId(String mainId);
}
