package com.base.modules.wms.ot.service;

import com.base.modules.wms.ot.entity.OtInspRecordSon;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 点检项目
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
public interface IOtInspRecordSonService extends IService<OtInspRecordSon> {

	List<OtInspRecordSon> selectByMainId(String mainId);
}
