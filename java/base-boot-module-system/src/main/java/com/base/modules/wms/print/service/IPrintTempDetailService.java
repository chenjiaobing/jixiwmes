package com.base.modules.wms.print.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.print.entity.PrintTempDetail;

import java.util.List;

/**
 * @Description: 打印子表
 * @Author: base-boot
 * @Date:   2022-07-12
 * @Version: V1.0
 */
public interface IPrintTempDetailService extends IService<PrintTempDetail> {

	List<PrintTempDetail> selectByMainId(String mainId);
}
