package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseCheckDesc;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 不良说明
 * @Author: base-boot
 * @Date:   2022-04-08
 * @Version: V1.0
 */
public interface IBaseCheckDescService extends IService<BaseCheckDesc> {

	List<BaseCheckDesc> selectByMainId(String mainId);

    List<BaseCheckDesc> getByCheckCode(String checkCode);
}
