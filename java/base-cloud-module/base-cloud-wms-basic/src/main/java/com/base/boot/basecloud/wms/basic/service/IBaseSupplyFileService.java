package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseSupplyFile;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 供应商附件
 * @Author: base-boot
 * @Date:   2022-05-14
 * @Version: V1.0
 */
public interface IBaseSupplyFileService extends IService<BaseSupplyFile> {

	List<BaseSupplyFile> selectByMainId(String mainId);
}
