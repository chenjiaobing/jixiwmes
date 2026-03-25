package com.base.modules.wms.bms.service;

import com.base.modules.wms.bms.entity.BmsCostRuleI;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 计费规则子
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface IBmsCostRuleIService extends IService<BmsCostRuleI> {

	List<BmsCostRuleI> selectByMainId(String mainId);
}
